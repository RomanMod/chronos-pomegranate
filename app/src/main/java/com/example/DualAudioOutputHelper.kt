package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build

internal data class DualOutputDeviceSnapshot(
    val btConnected: Boolean,
    val btDeviceName: String?,
    val speakerAvailable: Boolean,
    val summaryText: String
)

internal object DualAudioOutputHelper {

    fun findBluetoothOutputDevice(context: Context): AudioDeviceInfo? {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return null
        val devices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val a2dp = devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP }
        if (a2dp != null) return a2dp
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
            }
        }
        return null
    }

    fun findBuiltinSpeakerDevice(context: Context): AudioDeviceInfo? {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return null
        return am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
    }

    fun inspectDevices(context: Context): DualOutputDeviceSnapshot {
        val bt = findBluetoothOutputDevice(context)
        val speaker = findBuiltinSpeakerDevice(context)
        val btName = bt?.productName?.toString()?.takeIf { it.isNotBlank() }
        val summary = when {
            bt != null && speaker != null -> "Bluetooth «${btName ?: "колонка"}» + встроенный динамик готовы"
            bt != null -> "Bluetooth «${btName ?: "колонка"}» подключён, динамик не найден"
            speaker != null -> "Bluetooth-колонка не подключена (ожидание подключения)"
            else -> "Аудиовыходы не определены"
        }
        return DualOutputDeviceSnapshot(
            btConnected = bt != null,
            btDeviceName = btName,
            speakerAvailable = speaker != null,
            summaryText = summary
        )
    }

    fun applyPrimaryBluetoothAttributes(player: MediaPlayer, context: Context, preferBt: Boolean) {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            player.setAudioAttributes(attrs)
        } catch (_: Exception) {
        }
        if (preferBt && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val btDevice = findBluetoothOutputDevice(context)
                if (btDevice != null) {
                    player.setPreferredDevice(btDevice)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun applySpeakerAttributes(player: MediaPlayer, context: Context, mode: DualOutputRoutingMode) {
        try {
            val usage = when (mode) {
                DualOutputRoutingMode.PREFERRED_SPEAKER -> AudioAttributes.USAGE_MEDIA
                DualOutputRoutingMode.ALARM_CHANNEL -> AudioAttributes.USAGE_ALARM
                DualOutputRoutingMode.RINGTONE_CHANNEL -> AudioAttributes.USAGE_NOTIFICATION_RINGTONE
            }
            val attrs = AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            player.setAudioAttributes(attrs)
        } catch (_: Exception) {
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val speaker = findBuiltinSpeakerDevice(context)
                if (speaker != null) {
                    player.setPreferredDevice(speaker)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun describeRoutedPair(primary: MediaPlayer?, speaker: MediaPlayer?): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return "Двойной вывод активен (API < 28, без отчёта маршрута)"
        }
        val primaryDev = try { primary?.routedDevice } catch (_: Exception) { null }
        val speakerDev = try { speaker?.routedDevice } catch (_: Exception) { null }
        val primaryLabel = formatDeviceLabel(primaryDev)
        val speakerLabel = formatDeviceLabel(speakerDev)
        if (primaryDev != null && speakerDev != null && primaryDev.id == speakerDev.id) {
            return "Прошивка направила оба потока на $primaryLabel. Попробуйте «Канал Alarm» или «Канал Ring»."
        }
        return "Основной: $primaryLabel • Второй: $speakerLabel"
    }

    private fun formatDeviceLabel(device: AudioDeviceInfo?): String {
        if (device == null) return "ожидание"
        val kind = when (device.type) {
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Динамик"
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth"
            AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Проводные"
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    (device.type == AudioDeviceInfo.TYPE_BLE_HEADSET || device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER)
                ) {
                    "BT LE"
                } else {
                    "Выход"
                }
            }
        }
        val name = device.productName?.toString()?.takeIf { it.isNotBlank() }
        return if (name != null) "$kind ($name)" else kind
    }
}
