package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Chronos", appName)
  }

  @Test
  fun `meditation guide settings are collapsed by default and pinned at bottom for all guides`() {
    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }

    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.waitForIdle()

    // Settings bar is displayed and pinned below the start button and above the bottom nav bar
    val toggleBtn = composeTestRule.onNodeWithTag("toggle_meditation_settings_btn")
    toggleBtn.assertIsDisplayed()
    val startBounds = composeTestRule.onNodeWithTag("meditation_start_btn").getUnclippedBoundsInRoot()
    val toggleBounds = toggleBtn.getUnclippedBoundsInRoot()
    val navTabBounds = composeTestRule.onNodeWithTag("tab_meditation").getUnclippedBoundsInRoot()
    assertTrue(toggleBounds.top >= startBounds.bottom)
    assertTrue(toggleBounds.bottom <= navTabBounds.top)

    // Default state is collapsed for Owl
    assertEquals(0, composeTestRule.onAllNodesWithText("Настройки дыхания «Сокол»").fetchSemanticsNodes().size)

    // Expand settings -> Owl card appears
    toggleBtn.performClick()
    composeTestRule.onNodeWithText("Настройки дыхания «Сокол»").assertIsDisplayed()

    // Switch to Bear -> Bear card appears inside expanded settings
    composeTestRule.onNodeWithTag("guide_btn_bear").performClick()
    composeTestRule.onNodeWithText("Настройки дыхания «Медведь»").assertIsDisplayed()

    // Switch to Turtle -> Turtle card appears inside expanded settings
    composeTestRule.onNodeWithTag("guide_btn_turtle").performClick()
    composeTestRule.onNodeWithText("Tortoise Settings & Stages").assertIsDisplayed()

    // Switch to Chakra -> Chakra card appears inside expanded settings
    composeTestRule.onNodeWithTag("guide_btn_chakra").performClick()
    composeTestRule.onNodeWithText("Настройки дыхания «Чакры»").assertIsDisplayed()

    // Collapse settings -> Chakra card hides again
    toggleBtn.performClick()
    assertEquals(0, composeTestRule.onAllNodesWithText("Настройки дыхания «Чакры»").fetchSemanticsNodes().size)
  }

  @Test
  fun `pip timer background drains downward like an hourglass`() {
    val vm = ChronosViewModel()
    vm.setTimerTotal(2_000L)
    vm.startTimer()
    Thread.sleep(600L)
    vm.pauseTimer()

    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.size(200.dp)) {
          PipTimerScreen(
            viewModel = vm,
            isMeditationPlaying = false,
            currentTab = ChronosTab.TIMER
          )
        }
      }
    }

    val containerBounds = composeTestRule.onNodeWithTag("pip_timer_container").getUnclippedBoundsInRoot()
    val fillNode = composeTestRule.onNodeWithTag("pip_timer_progress_fill")
    fillNode.assertIsDisplayed()
    val fillBounds = fillNode.getUnclippedBoundsInRoot()

    // Full width horizontally, draining downward from the top anchored at the bottom
    assertEquals(containerBounds.left.value, fillBounds.left.value, 1f)
    assertEquals(containerBounds.right.value, fillBounds.right.value, 1f)
    assertEquals(containerBounds.bottom.value, fillBounds.bottom.value, 1f)
    assertTrue(fillBounds.top > containerBounds.top)
  }

  @Test
  fun `active meditation settings are hidden by default and pinned at bottom for all guides`() {
    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }

    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.waitForIdle()

    val guideTags = listOf("guide_btn_owl", "guide_btn_bear", "guide_btn_turtle", "guide_btn_chakra")
    guideTags.forEach { guideTag ->
      composeTestRule.onNodeWithTag(guideTag).performClick()
      composeTestRule.onNodeWithTag("meditation_start_btn").performClick()
      composeTestRule.waitForIdle()

      // Settings & guide pace card hidden by default during active meditation
      assertEquals(0, composeTestRule.onAllNodesWithTag("active_guide_pace_card").fetchSemanticsNodes().size)
      assertEquals(0, composeTestRule.onAllNodesWithText("QUICK SENSORY CONTROLS").fetchSemanticsNodes().size)
      assertEquals(0, composeTestRule.onAllNodesWithText("ACTIVE AUDIO ENVIRONMENT").fetchSemanticsNodes().size)
      assertEquals(0, composeTestRule.onAllNodesWithText("MUSIC COMPANION").fetchSemanticsNodes().size)

      // Breathing sphere is displayed and maximized within available vertical space
      val breathSphere = composeTestRule.onNodeWithTag("meditation_breath_canvas")
      breathSphere.assertIsDisplayed()
      val breathBounds = breathSphere.getUnclippedBoundsInRoot()
      val breathWidthDp = breathBounds.right.value - breathBounds.left.value
      val breathHeightDp = breathBounds.bottom.value - breathBounds.top.value
      assertTrue("Expected maximized sphere width >= 280dp for $guideTag, was $breathWidthDp", breathWidthDp >= 280f)
      assertEquals(breathWidthDp, breathHeightDp, 1f)

      // Bottom-pinned settings toggle sits below pause button and above bottom nav
      val activeToggle = composeTestRule.onNodeWithTag("toggle_active_meditation_settings_btn")
      activeToggle.assertIsDisplayed()
      val pauseBounds = composeTestRule.onNodeWithTag("meditation_pause_btn").getUnclippedBoundsInRoot()
      val toggleBounds = activeToggle.getUnclippedBoundsInRoot()
      val navTabBounds = composeTestRule.onNodeWithTag("tab_meditation").getUnclippedBoundsInRoot()
      assertTrue(pauseBounds.top >= breathBounds.bottom)
      assertTrue(toggleBounds.top >= pauseBounds.bottom)
      assertTrue(toggleBounds.bottom <= navTabBounds.top)

      // Expanding reveals guide pace card & active audio/sensory controls
      activeToggle.performClick()
      composeTestRule.onNodeWithTag("active_guide_pace_card").assertIsDisplayed()
      composeTestRule.onNodeWithText("QUICK SENSORY CONTROLS").assertIsDisplayed()
      composeTestRule.onNodeWithText("ACTIVE AUDIO ENVIRONMENT").assertIsDisplayed()

      // Collapsing hides guide pace card & active audio/sensory controls again
      activeToggle.performClick()
      composeTestRule.waitForIdle()
      assertEquals(0, composeTestRule.onAllNodesWithTag("active_guide_pace_card").fetchSemanticsNodes().size)
      assertEquals(0, composeTestRule.onAllNodesWithText("ACTIVE AUDIO ENVIRONMENT").fetchSemanticsNodes().size)

      // Stop returns to setup screen for next guide
      composeTestRule.onNodeWithTag("meditation_stop_btn").performClick()
      composeTestRule.waitForIdle()
    }
  }

  @Test
  fun `meditation pip hides reset button toggles pause and renders radial sphere`() {
    val vm = ChronosViewModel()
    vm.setCurrentTab(ChronosTab.MEDITATION)
    vm.setMeditationPlaying(true)
    vm.setMeditationPhaseText("Inhale")
    vm.setMeditationBreathProgress(0.6f)

    // PiP RemoteActions: active breathing -> Pause shown, Reset hidden
    val activePip = resolvePipControlsState(
      currentTab = vm.currentTab.value,
      stopwatchRunning = false,
      timerRunning = false,
      isMeditationPlaying = vm.isMeditationPlaying.value,
      isMeditationPaused = vm.isMeditationPaused.value
    )
    assertTrue(activePip.isMeditation)
    assertTrue(activePip.isRunning)
    assertEquals(false, activePip.showResetAction)

    // Stopwatch PiP still keeps Reset action
    val stopwatchPip = resolvePipControlsState(
      currentTab = ChronosTab.STOPWATCH,
      stopwatchRunning = true,
      timerRunning = false,
      isMeditationPlaying = false,
      isMeditationPaused = false
    )
    assertEquals(false, stopwatchPip.isMeditation)
    assertTrue(stopwatchPip.isRunning)
    assertTrue(stopwatchPip.showResetAction)

    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.size(200.dp)) {
          PipTimerScreen(
            viewModel = vm,
            isMeditationPlaying = vm.isMeditationPlaying.collectAsState().value,
            currentTab = ChronosTab.MEDITATION
          )
        }
      }
    }

    composeTestRule.onNodeWithTag("pip_meditation_container").assertIsDisplayed()
    val containerBounds = composeTestRule.onNodeWithTag("pip_meditation_container").getUnclippedBoundsInRoot()
    val breathBounds = composeTestRule.onNodeWithTag("pip_meditation_breath_canvas", useUnmergedTree = true).getUnclippedBoundsInRoot()
    assertEquals(containerBounds.left.value, breathBounds.left.value, 1f)
    assertEquals(containerBounds.right.value, breathBounds.right.value, 1f)
    assertEquals(containerBounds.top.value, breathBounds.top.value, 1f)
    assertEquals(containerBounds.bottom.value, breathBounds.bottom.value, 1f)
    composeTestRule.onNodeWithTag("pip_meditation_breath_canvas", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("INHALE").assertIsDisplayed()

    // Tapping PiP container pauses meditation without ending session
    composeTestRule.onNodeWithTag("pip_meditation_container").performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.isMeditationPlaying.value)
    assertTrue(vm.isMeditationPaused.value)
    composeTestRule.onNodeWithText("PAUSED").assertIsDisplayed()

    val pausedPip = resolvePipControlsState(
      currentTab = vm.currentTab.value,
      stopwatchRunning = false,
      timerRunning = false,
      isMeditationPlaying = vm.isMeditationPlaying.value,
      isMeditationPaused = vm.isMeditationPaused.value
    )
    assertEquals(false, pausedPip.isRunning)
    assertEquals(false, pausedPip.showResetAction)

    // Tapping again resumes breathing
    composeTestRule.onNodeWithTag("pip_meditation_container").performClick()
    composeTestRule.waitForIdle()
    assertEquals(false, vm.isMeditationPaused.value)
    composeTestRule.onNodeWithText("INHALE").assertIsDisplayed()
  }

  @Test
  fun `chakra meditation supports configurable micropause double inhale and mirror reverse mode`() {
    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }

    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.onNodeWithTag("guide_btn_chakra").performClick()
    composeTestRule.onNodeWithTag("toggle_meditation_settings_btn").performClick()
    composeTestRule.waitForIdle()

    // Standard double-inhale mode is default with 0.8 + 0.2 + 0.8 / 5.0s and 1h duration
    composeTestRule.onNodeWithTag("chakra_mode_standard").assertIsDisplayed()
    composeTestRule.onNodeWithTag("chakra_mode_mirror").assertIsDisplayed()
    composeTestRule.onNodeWithText("Первый вдох").assertIsDisplayed()
    composeTestRule.onNodeWithText("Микропауза").assertIsDisplayed()
    composeTestRule.onNodeWithText("0.2 с").assertIsDisplayed()
    composeTestRule.onNodeWithText("5.0 с").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("1 ч").performScrollTo().assertIsDisplayed()

    // Adjust micro-pause from 0.2s -> 0.3s and phase 1 from 0.8s -> 0.9s
    composeTestRule.onNodeWithTag("chakra_pause_plus").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("chakra_phase1_plus").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("0.3 с").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("0.9 с").performScrollTo().assertIsDisplayed()

    // Toggle to Mirror reverse mode -> labels update to long inhale + double exhale
    composeTestRule.onNodeWithTag("chakra_mode_mirror").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Первый выдох").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Длинный вдох").performScrollTo().assertIsDisplayed()

    // Start active session -> active settings stay hidden initially, expanding shows Chakra Mirror pace card
    composeTestRule.onNodeWithTag("toggle_meditation_settings_btn").performClick()
    composeTestRule.onNodeWithTag("meditation_start_btn").performClick()
    composeTestRule.waitForIdle()

    assertEquals(0, composeTestRule.onAllNodesWithTag("active_guide_pace_card").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("toggle_active_meditation_settings_btn").performClick()
    composeTestRule.onNodeWithTag("active_guide_pace_card").assertIsDisplayed()
    composeTestRule.onNodeWithText("ЧАКРЫ: ЗЕРКАЛЬНЫЙ РЕЖИМ").assertIsDisplayed()
  }

  @Test
  fun `burger menu reminders opens custom reminders screen previews popup and saves new reminder`() {
    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.waitForIdle()

    // Open burger drawer and click "Напоминания"
    composeTestRule.onNodeWithTag("app_menu_side_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("drawer_reminders_item").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Default reminders are listed
    composeTestRule.onNodeWithTag("reminder_card_default_hands_space").assertIsDisplayed()
    composeTestRule.onNodeWithText("Останови внутренний диалог").assertIsDisplayed()

    // Test preview popup shows message and dismisses cleanly
    composeTestRule.onNodeWithTag("reminder_test_default_hands_space").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reminder_popup_overlay").assertIsDisplayed()
    composeTestRule.onNodeWithTag("reminder_popup_message").assertIsDisplayed()
    composeTestRule.onNodeWithTag("reminder_popup_dismiss_btn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("reminder_popup_overlay").fetchSemanticsNodes().size)

    // Expand collision mode & pause settings bar
    composeTestRule.onNodeWithTag("reminder_collision_toggle_bar").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reminder_collision_sequential").assertIsDisplayed()
    composeTestRule.onNodeWithTag("reminder_collision_combined").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("reminder_pause_plus").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Совпадение: В одном окне (пауза 3 мин)").assertIsDisplayed()
    // Collapse back cleanly
    composeTestRule.onNodeWithTag("reminder_collision_toggle_bar").performClick()
    composeTestRule.waitForIdle()

    // Create a custom reminder with custom color, fixed schedule and verify custom sound/melody buttons exist
    composeTestRule.onNodeWithTag("reminders_add_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reminder_editor_message_input").performTextInput("Дыши глубоко")
    composeTestRule.onNodeWithTag("reminder_color_coral").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("reminder_mode_fixed").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("reminder_pick_custom_sound_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("reminder_pick_custom_melody_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("reminder_editor_save_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Дыши глубоко").performScrollTo().assertIsDisplayed()

    // Verify JSON roundtrip preserves custom color, schedule, sensory settings, and custom audio paths
    val custom = AwarenessReminder(
      id = "r_custom",
      message = "Дыши глубоко",
      accentColor = ReminderAccentColor.CORAL,
      scheduleMode = ReminderScheduleMode.FIXED,
      fixedIntervalSec = 1200,
      displayDurationSec = 15,
      transitionSound = TransitionSound.CUSTOM_CHIME,
      customSoundPath = "/tmp/my_bell.mp3",
      customSoundName = "my_bell.mp3",
      melodyEnabled = true,
      reminderMelody = ReminderMelody.CUSTOM_MELODY,
      customMelodyPath = "/tmp/my_zen.mp3",
      customMelodyName = "my_zen.mp3",
      flashlightEnabled = false
    )
    val json = serializeAwarenessRemindersJson(listOf(custom))
    val restored = deserializeAwarenessRemindersJson(json)
    assertEquals(1, restored.size)
    assertEquals("Дыши глубоко", restored[0].message)
    assertEquals(ReminderAccentColor.CORAL, restored[0].accentColor)
    assertEquals(ReminderScheduleMode.FIXED, restored[0].scheduleMode)
    assertEquals(1200, restored[0].fixedIntervalSec)
    assertEquals(15, restored[0].displayDurationSec)
    assertEquals(TransitionSound.CUSTOM_CHIME, restored[0].transitionSound)
    assertEquals("/tmp/my_bell.mp3", restored[0].customSoundPath)
    assertEquals("my_bell.mp3", restored[0].customSoundName)
    assertEquals(ReminderMelody.CUSTOM_MELODY, restored[0].reminderMelody)
    assertEquals("/tmp/my_zen.mp3", restored[0].customMelodyPath)
    assertEquals("my_zen.mp3", restored[0].customMelodyName)
    assertEquals(false, restored[0].flashlightEnabled)
  }

  @Test
  fun `play button triggers screen blink overlay only when screen sensory feedback is enabled`() {
    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.mainClock.advanceTimeBy(100L)

    // Switch to Meditation (screen brightness sync enabled by default) and press Play
    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.mainClock.advanceTimeBy(100L)
    composeTestRule.onNodeWithTag("meditation_start_btn").performClick()
    composeTestRule.mainClock.advanceTimeBy(50L)

    // Root screen blink overlay flashes immediately on Play
    composeTestRule.onNodeWithTag("root_screen_blink_overlay").assertIsDisplayed()

    // Blink finishes after ~170ms
    composeTestRule.mainClock.advanceTimeBy(250L)
    assertEquals(0, composeTestRule.onAllNodesWithTag("root_screen_blink_overlay").fetchSemanticsNodes().size)
  }

  @Test
  fun `burger menu belly opens sensor screen runs auto calibration and skips via accumulated history`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ChronosViewModel()
    context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
      .edit()
      .putString("belly_last_posture", BellyPosture.LYING.name)
      .apply()
    // Seed 1 historical LYING session for Chakra so Skip Auto-Calibration is available for (Chakra, Lying)
    // while (Owl, Lying) and (Chakra, Sitting) remain independent and empty
    vm.initBellyBreathing(context)
    vm.clearBellyHistoryForGuide(context, MeditationGuide.OWL, BellyPosture.LYING)
    vm.clearBellyHistoryForGuide(context, MeditationGuide.OWL, BellyPosture.SITTING)
    vm.clearBellyHistoryForGuide(context, MeditationGuide.CHAKRA, BellyPosture.LYING)
    vm.clearBellyHistoryForGuide(context, MeditationGuide.CHAKRA, BellyPosture.SITTING)
    vm.saveBellyPracticeRecord(
      context,
      BellyPracticeRecord(
        id = "seed_chakra_1",
        guide = MeditationGuide.CHAKRA,
        posture = BellyPosture.LYING,
        timestampMs = 1_700_000_000_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 2.6f,
        calibratedAmplitudeDeg = 2.6f,
        workingAmplitudeDeg = 2.5f,
        targetCycleSec = 6.8f,
        measuredCycleSec = 6.8f,
        durationSec = 180,
        remindersTriggered = 0,
        qualityScore = 94
      )
    )

    composeTestRule.setContent { MyApplicationTheme { ChronosApp(viewModel = vm) } }
    composeTestRule.waitForIdle()

    // Open burger drawer and click "Живот"
    composeTestRule.onNodeWithTag("app_menu_side_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("drawer_belly_item").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Posture selector ("Лёжа" / "Сидя"), 4 guides, gyro canvas, and auto-calibration button are visible
    composeTestRule.onNodeWithTag("belly_posture_lying").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_posture_sitting").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_guide_turtle").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_guide_owl").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_guide_bear").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_guide_chakra").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_gyro_waveform_canvas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_auto_calibrate_btn").assertIsDisplayed()

    // Start Voice Auto-Calibration on Owl -> enters calibration sequence banner, and can be stopped cleanly
    composeTestRule.onNodeWithTag("belly_auto_calibrate_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_calibration_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_stop_btn").performClick()
    composeTestRule.waitForIdle()

    // Switch to Chakra (Sitting first -> 0/10 history so Skip button is disabled; Lying -> seeded record & Skip enabled)
    composeTestRule.onNodeWithTag("belly_guide_chakra").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_posture_sitting").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_skip_calibrate_btn").performScrollTo().assertIsNotEnabled()

    composeTestRule.onNodeWithTag("belly_lazy_column").performScrollToNode(hasTestTag("belly_posture_lying"))
    composeTestRule.onNodeWithTag("belly_posture_lying").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_lazy_column").performScrollToNode(hasTestTag("belly_history_item_0"))
    composeTestRule.onNodeWithTag("belly_history_item_0").assertIsDisplayed()

    composeTestRule.onNodeWithTag("belly_lazy_column").performScrollToNode(hasTestTag("belly_skip_calibrate_btn"))
    composeTestRule.onNodeWithTag("belly_skip_calibrate_btn").assertIsEnabled().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_monitoring_status_card").performScrollTo().assertIsDisplayed()

    // Finish & save increments (Chakra, Lying) history to 2/10 without polluting (Chakra, Sitting)
    composeTestRule.onNodeWithTag("belly_finish_save_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    val chakraLyingKey = BellyProfileKey(MeditationGuide.CHAKRA, BellyPosture.LYING)
    val chakraSittingKey = BellyProfileKey(MeditationGuide.CHAKRA, BellyPosture.SITTING)
    assertEquals(2, vm.bellyHistoryByGuide.value[chakraLyingKey].orEmpty().size)
    assertEquals(0, vm.bellyHistoryByGuide.value[chakraSittingKey].orEmpty().size)

    // Expand settings toggle cleanly
    composeTestRule.onNodeWithTag("belly_settings_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_voice_switch").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("belly_close_btn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(false, vm.isBellyBreathingOpen.value)

    // Verify JSON roundtrip preserves per-(guide, posture) histories & alert settings
    val restoredHistory = deserializeBellyHistoryJson(serializeBellyHistoryJson(vm.bellyHistoryByGuide.value))
    assertEquals(2, restoredHistory[chakraLyingKey].orEmpty().size)
    assertEquals(0, restoredHistory[chakraSittingKey].orEmpty().size)

    // Verify legacy pre-posture JSON key ("CHAKRA") migrates cleanly to LYING
    val legacyJson = """{"CHAKRA":[{"id":"leg_1","exhaleTroughDeg":0,"inhalePeakDeg":2.2,"calibratedAmplitudeDeg":2.2,"workingAmplitudeDeg":2.1,"targetCycleSec":6.8,"measuredCycleSec":6.8,"durationSec":120,"remindersTriggered":0,"qualityScore":90,"cyclesCompleted":15}]}"""
    val migrated = deserializeBellyHistoryJson(legacyJson)
    assertEquals(1, migrated[chakraLyingKey].orEmpty().size)
    assertEquals(BellyPosture.LYING, migrated[chakraLyingKey]!!.first().posture)

    val customSettings = BellyAlertSettings(
      voiceGuidanceEnabled = false,
      chimeSoundEnabled = true,
      vibrationEnabled = false,
      amplitudeSensitivityPct = 60,
      rhythmTolerancePct = 20,
      reminderCooldownSec = 24
    )
    assertEquals(customSettings, deserializeBellyAlertSettingsJson(serializeBellyAlertSettingsJson(customSettings)))
    assertEquals(30, deserializeBellyAlertSettingsJson("{}").reminderCooldownSec)
    assertEquals(15, deserializeBellyAlertSettingsJson("""{"reminderCooldownSec":5}""").reminderCooldownSec)
    assertEquals(120, deserializeBellyAlertSettingsJson("""{"reminderCooldownSec":240}""").reminderCooldownSec)
  }

  @Test
  fun `belly fullscreen visualizer opens adjusts min max bounds live and closes back cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ChronosViewModel()
    context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
      .edit()
      .putString("belly_last_posture", BellyPosture.LYING.name)
      .apply()
    vm.initBellyBreathing(context)
    vm.clearBellyHistoryForGuide(context, MeditationGuide.TURTLE, BellyPosture.LYING)
    vm.saveBellyPracticeRecord(
      context,
      BellyPracticeRecord(
        id = "seed_turtle_fs",
        guide = MeditationGuide.TURTLE,
        posture = BellyPosture.LYING,
        timestampMs = 1_700_000_000_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 2.0f,
        calibratedAmplitudeDeg = 2.0f,
        workingAmplitudeDeg = 2.0f,
        targetCycleSec = 10.0f,
        measuredCycleSec = 10.0f,
        durationSec = 180,
        remindersTriggered = 0,
        qualityScore = 95
      )
    )
    vm.setMeditationGuide(MeditationGuide.TURTLE)

    composeTestRule.setContent { MyApplicationTheme { ChronosApp(viewModel = vm) } }
    composeTestRule.waitForIdle()

    // Open Живот from drawer and select Turtle (seeded with 1 record)
    composeTestRule.onNodeWithTag("app_menu_side_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("drawer_belly_item").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_guide_turtle").performClick()
    composeTestRule.waitForIdle()

    // Verify compact top-of-graph telemetry bar is displayed
    composeTestRule.onNodeWithTag("belly_compact_telemetry_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_compact_hr_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_compact_pace_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_compact_phases_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_compact_expected_hint").assertIsDisplayed()

    // Toggle expected trajectory & invert axis polarity in compact view -> persist in SharedPreferences
    composeTestRule.onNodeWithTag("belly_toggle_expected_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("belly_compact_expected_hint").fetchSemanticsNodes().size)
    assertEquals(false, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getBoolean("belly_show_expected_wave", true))
    composeTestRule.onNodeWithTag("belly_toggle_expected_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_compact_expected_hint").assertIsDisplayed()
    assertEquals(true, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getBoolean("belly_show_expected_wave", false))

    composeTestRule.onNodeWithTag("belly_invert_axis_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(true, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getBoolean("belly_axis_inverted", false))

    // Open fullscreen visualizer
    composeTestRule.onNodeWithTag("belly_fullscreen_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_fullscreen_overlay").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_telemetry_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_hr_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_pace_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_phases_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fullscreen_canvas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_expected_hint").assertIsDisplayed()

    // Toggle axis invert back to normal via fullscreen dock button
    composeTestRule.onNodeWithTag("belly_fs_invert_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(false, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getBoolean("belly_axis_inverted", true))

    // Toggle expected trajectory off and back on in fullscreen view
    composeTestRule.onNodeWithTag("belly_fs_toggle_expected_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("belly_fs_expected_hint").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("belly_fs_toggle_expected_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_fs_expected_hint").assertIsDisplayed()

    // Old MAX / MIN / ZERO / THRESHOLD graph pills and steppers must be removed
    composeTestRule.onNodeWithTag("belly_fs_max_plus").assertDoesNotExist()
    composeTestRule.onNodeWithTag("belly_fs_min_minus").assertDoesNotExist()
    composeTestRule.onNodeWithTag("belly_fs_zero_pill").assertDoesNotExist()
    composeTestRule.onNodeWithTag("belly_fs_zero_plus").assertDoesNotExist()
    composeTestRule.onNodeWithTag("belly_fs_thresh_plus").assertDoesNotExist()

    // Verify X-axis +/- 1s buttons adjust time scale and persist in SharedPreferences
    composeTestRule.onNodeWithTag("belly_fs_x_value").assertIsDisplayed().assertTextEquals("Ось X: 20 с")
    composeTestRule.onNodeWithTag("belly_fs_x_plus").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_fs_x_value").assertTextEquals("Ось X: 21 с")
    assertEquals(21, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getInt("belly_x_window_sec", -1))
    composeTestRule.onNodeWithTag("belly_fs_x_minus").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_fs_x_value").assertTextEquals("Ось X: 20 с")

    // Verify Hide/Show bottom controls dock expands/collapses cleanly
    composeTestRule.onNodeWithTag("belly_fs_controls_dock").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_toggle_controls_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("belly_fs_controls_dock").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithText("Кнопки").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_toggle_controls_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_fs_controls_dock").assertIsDisplayed()

    // Start monitoring right from fullscreen ("Старт"), finish practice ("Завершить"), verify saved record
    composeTestRule.onNodeWithText("Старт").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_action_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Завершить").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_action_btn").performClick()
    composeTestRule.waitForIdle()

    val savedList = vm.bellyHistoryByGuide.value[BellyProfileKey(MeditationGuide.TURTLE, BellyPosture.LYING)].orEmpty()
    assertEquals(2, savedList.size)
    assertTrue("Baseline 2.0 deg amplitude should be saved with the practice", savedList.any { it.calibratedAmplitudeDeg >= 1.95f })

    // Collapse fullscreen returns cleanly to main Живот dialog
    composeTestRule.onNodeWithTag("belly_fullscreen_close_btn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("belly_fullscreen_overlay").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("belly_gyro_waveform_canvas").assertIsDisplayed()
  }

  @Test
  fun `belly orientation play pause and quick voice toggle work across main and fullscreen`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ChronosViewModel()
    context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
      .edit()
      .putString("belly_last_posture", BellyPosture.LYING.name)
      .putString("belly_last_orientation", BellyPhoneOrientation.VERTICAL.name)
      .apply()
    vm.initBellyBreathing(context)
    vm.updateBellyAlertSettings(context, BellyAlertSettings(voiceGuidanceEnabled = true))
    vm.clearBellyHistoryForGuide(context, MeditationGuide.TURTLE, BellyPosture.LYING)
    vm.saveBellyPracticeRecord(
      context,
      BellyPracticeRecord(
        id = "seed_orient_test",
        guide = MeditationGuide.TURTLE,
        posture = BellyPosture.LYING,
        phoneOrientation = BellyPhoneOrientation.VERTICAL,
        timestampMs = 1_700_000_000_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 2.0f,
        calibratedAmplitudeDeg = 2.0f,
        workingAmplitudeDeg = 2.0f,
        targetCycleSec = 10.0f,
        measuredCycleSec = 10.0f,
        durationSec = 180,
        remindersTriggered = 0,
        qualityScore = 95
      )
    )
    vm.setMeditationGuide(MeditationGuide.TURTLE)

    composeTestRule.setContent { MyApplicationTheme { ChronosApp(viewModel = vm) } }
    composeTestRule.waitForIdle()

    // Open Живот and select Turtle
    composeTestRule.onNodeWithTag("app_menu_side_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("drawer_belly_item").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_guide_turtle").performClick()
    composeTestRule.waitForIdle()

    // 1. Auto (3D) mode + live detection badge are available, and switching to Horizontal works cleanly
    composeTestRule.onNodeWithTag("belly_orient_auto").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_orient_detected_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_orient_vertical").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_orient_horizontal").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // 2. Quick Voice On/Off toggle in main header turns voice off & syncs with ViewModel settings
    composeTestRule.onNodeWithTag("belly_voice_quick_btn").assertIsDisplayed()
    composeTestRule.onNodeWithText("Голос вкл").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_voice_quick_btn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(false, vm.bellyAlertSettings.value.voiceGuidanceEnabled)
    composeTestRule.onNodeWithText("Голос выкл").assertIsDisplayed()

    // 3. Play/Pause button starts monitoring from IDLE, then toggles to Paused
    composeTestRule.onNodeWithTag("belly_play_pause_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Плэй").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_play_pause_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_monitoring_status_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Пауза").assertIsDisplayed()

    composeTestRule.onNodeWithTag("belly_play_pause_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Продолжить (Плэй)").assertIsDisplayed()

    // 4. Open Fullscreen -> verify Horizontal badge, Voice Off state, resume via Play/Pause, re-enable voice, finish & save
    composeTestRule.onNodeWithTag("belly_fullscreen_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("belly_fullscreen_overlay").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_orient_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("belly_fs_voice_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(true, vm.bellyAlertSettings.value.voiceGuidanceEnabled)

    // Resume via fullscreen Play/Pause button
    composeTestRule.onNodeWithTag("belly_fs_play_pause_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Finish and verify saved record records HORIZONTAL orientation and survives JSON serialization
    composeTestRule.onNodeWithTag("belly_fs_action_btn").performClick()
    composeTestRule.waitForIdle()
    val savedList = vm.bellyHistoryByGuide.value[BellyProfileKey(MeditationGuide.TURTLE, BellyPosture.LYING)].orEmpty()
    assertTrue(savedList.any { it.phoneOrientation == BellyPhoneOrientation.HORIZONTAL })
    val restored = deserializeBellyHistoryJson(serializeBellyHistoryJson(vm.bellyHistoryByGuide.value))
    assertTrue(
      restored[BellyProfileKey(MeditationGuide.TURTLE, BellyPosture.LYING)]
        .orEmpty()
        .any { it.phoneOrientation == BellyPhoneOrientation.HORIZONTAL }
    )

    // 5. DIAGONAL ("наискосок") orientation persists cleanly in JSON serialization
    val diagRecord = BellyPracticeRecord(
      id = "diag_1",
      guide = MeditationGuide.TURTLE,
      posture = BellyPosture.LYING,
      phoneOrientation = BellyPhoneOrientation.DIAGONAL,
      exhaleTroughDeg = 0f,
      inhalePeakDeg = 2.6f,
      calibratedAmplitudeDeg = 2.6f,
      workingAmplitudeDeg = 2.5f,
      targetCycleSec = 10f,
      measuredCycleSec = 10f,
      durationSec = 120,
      remindersTriggered = 0,
      qualityScore = 93,
      cyclesCompleted = 12
    )
    val diagJson = serializeBellyHistoryJson(mapOf(BellyProfileKey(MeditationGuide.TURTLE, BellyPosture.LYING) to listOf(diagRecord)))
    val diagRestored = deserializeBellyHistoryJson(diagJson)[BellyProfileKey(MeditationGuide.TURTLE, BellyPosture.LYING)].orEmpty()
    assertEquals(1, diagRestored.size)
    assertEquals(BellyPhoneOrientation.DIAGONAL, diagRestored.first().phoneOrientation)

    // 6. AwarenessReminder JSON preserves all newly added built-in melodies
    val customMelodies = listOf(
      AwarenessReminder(id = "m_solar", message = "Проверка ритма", reminderMelody = ReminderMelody.SOLAR_TRIPLE),
      AwarenessReminder(id = "m_box", message = "Шкатулка", reminderMelody = ReminderMelody.STARLIGHT_BOX),
      AwarenessReminder(id = "m_tap", message = "Импульс", reminderMelody = ReminderMelody.ZEN_DOUBLE_TAP)
    )
    val restoredMelodies = deserializeAwarenessRemindersJson(serializeAwarenessRemindersJson(customMelodies))
    assertEquals(listOf(ReminderMelody.SOLAR_TRIPLE, ReminderMelody.STARLIGHT_BOX, ReminderMelody.ZEN_DOUBLE_TAP), restoredMelodies.map { it.reminderMelody })
  }

  @Test
  fun `meditation live gyro graph and per-guide on-off toggles work for all four practices`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).edit().clear().commit()

    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.waitForIdle()

    val guideCases = listOf(
      "guide_btn_owl" to "meditation_settings_graph_toggle_owl",
      "guide_btn_bear" to "meditation_settings_graph_toggle_bear",
      "guide_btn_turtle" to "meditation_settings_graph_toggle_turtle",
      "guide_btn_chakra" to "meditation_settings_graph_toggle_chakra"
    )

    // 1. Verify Setup quick toggle + Settings per-guide toggle work independently for all 4 guides
    guideCases.forEach { (guideBtnTag, settingsToggleTag) ->
      composeTestRule.onNodeWithTag(guideBtnTag).performClick()
      composeTestRule.waitForIdle()

      // Default OFF -> graph hidden
      assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_gyro_graph_card").fetchSemanticsNodes().size)

      // Turn ON via setup bar -> graph & canvas visible
      composeTestRule.onNodeWithTag("meditation_setup_graph_toggle_btn").assertIsDisplayed().performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("meditation_gyro_graph_card").assertIsDisplayed()
      composeTestRule.onNodeWithTag("meditation_gyro_waveform_canvas").assertIsDisplayed()

      // Turn OFF inside guide settings card -> graph hides
      composeTestRule.onNodeWithTag("toggle_meditation_settings_btn").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag(settingsToggleTag).performScrollTo().assertIsDisplayed().performClick()
      composeTestRule.waitForIdle()
      assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_gyro_graph_card").fetchSemanticsNodes().size)
      composeTestRule.onNodeWithTag("toggle_meditation_settings_btn").performClick()
      composeTestRule.waitForIdle()
    }

    // 2. Enable for OWL and CHAKRA only, keep BEAR/TURTLE OFF -> confirm independent persistence on switch
    composeTestRule.onNodeWithTag("guide_btn_owl").performClick()
    composeTestRule.onNodeWithTag("meditation_setup_graph_toggle_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("meditation_gyro_graph_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("guide_btn_bear").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_gyro_graph_card").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("guide_btn_chakra").performClick()
    composeTestRule.onNodeWithTag("meditation_setup_graph_toggle_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("meditation_gyro_graph_card").assertIsDisplayed()

    // 3. Test Active Meditation graph toggle & controls across all 4 guides
    val activeGuides = listOf("guide_btn_owl", "guide_btn_bear", "guide_btn_turtle", "guide_btn_chakra")
    activeGuides.forEachIndexed { index, guideBtnTag ->
      composeTestRule.onNodeWithTag(guideBtnTag).performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("meditation_start_btn").performClick()
      composeTestRule.waitForIdle()

      // OWL (0) and CHAKRA (3) start ON; BEAR (1) and TURTLE (2) start OFF
      val startsOn = index == 0 || index == 3
      if (startsOn) {
        composeTestRule.onNodeWithTag("meditation_gyro_graph_card").assertIsDisplayed()
      } else {
        assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_gyro_graph_card").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("meditation_toggle_graph_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("meditation_gyro_graph_card").assertIsDisplayed()
      }

      if (index == 0) {
        // Test X-axis +1s/-1s, Expected Trajectory toggle, and Fullscreen overlay on OWL
        composeTestRule.onNodeWithTag("meditation_graph_x_plus").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("meditation_graph_x_value").assertTextEquals("21 с")

        composeTestRule.onNodeWithTag("meditation_graph_x_minus").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("meditation_graph_x_value").assertTextEquals("20 с")

        composeTestRule.onNodeWithTag("meditation_graph_toggle_expected_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_graph_expected_hint").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("meditation_graph_toggle_expected_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("meditation_graph_expected_hint").assertIsDisplayed()

        composeTestRule.onNodeWithTag("meditation_graph_invert_btn").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(true, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getBoolean("belly_axis_inverted", false))

        composeTestRule.onNodeWithTag("meditation_graph_fullscreen_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("meditation_graph_fullscreen_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("meditation_graph_fs_invert_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(false, context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE).getBoolean("belly_axis_inverted", true))
        composeTestRule.onNodeWithTag("meditation_graph_fullscreen_close_btn").performClick()
        composeTestRule.waitForIdle()
      }

      // Toggle OFF cleanly from active mode
      composeTestRule.onNodeWithTag("meditation_toggle_graph_btn").performClick()
      composeTestRule.waitForIdle()
      assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_gyro_graph_card").fetchSemanticsNodes().size)

      composeTestRule.onNodeWithTag("meditation_stop_btn").performClick()
      composeTestRule.waitForIdle()
    }
  }

  @Test
  fun `stopwatch hides heart rate badge when phone has no pulse`() {
    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.onNodeWithTag("tab_stopwatch").performClick()
    composeTestRule.waitForIdle()

    // On a stationary bed / emulator with no cardiac gyro pulse, heart rate badge must NOT appear
    assertEquals(0, composeTestRule.onAllNodesWithTag("stopwatch_heart_rate_badge").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("stopwatch_start_pause_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("stopwatch_reset_btn").assertIsDisplayed()
  }

  @Test
  fun `stopwatch heart rate badge shows only when verified bpm is non-null`() {
    val simulatedBpm = androidx.compose.runtime.mutableStateOf<Int?>(null)
    composeTestRule.setContent {
      MyApplicationTheme {
        StopwatchHeartRateBadge(bpm = simulatedBpm.value)
      }
    }
    assertEquals(0, composeTestRule.onAllNodesWithTag("stopwatch_heart_rate_badge").fetchSemanticsNodes().size)

    simulatedBpm.value = 72
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("stopwatch_heart_rate_badge").assertIsDisplayed()
    composeTestRule.onNodeWithText("72").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithText("72 уд/мин").fetchSemanticsNodes().size)

    simulatedBpm.value = null
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("stopwatch_heart_rate_badge").fetchSemanticsNodes().size)
  }

  @Test
  fun `belly fullscreen upper and lower turnaround pills are placed on the left side`() {
    val now = 1_000_000L
    val samples = listOf(
      BellyWaveSample(now - 16_000L, 1.0f),
      BellyWaveSample(now - 13_000L, 3.8f),
      BellyWaveSample(now - 9_000L, 1.2f),
      BellyWaveSample(now - 6_000L, 3.9f),
      BellyWaveSample(now - 2_000L, 1.1f),
      BellyWaveSample(now, 2.5f)
    )
    composeTestRule.setContent {
      MyApplicationTheme {
        BellyFullscreenVisualizerOverlay(
          stage = BellyCalibrationStage.MONITORING,
          isPaused = false,
          selectedPosture = BellyPosture.LYING,
          selectedPhoneOrientation = BellyPhoneOrientation.AUTO,
          detectedAxisInfo = BellyAxisDetectionResult(1f, 0f, 0f, BellyPhoneOrientation.HORIZONTAL, 90, 2.8f, true),
          selectedGuide = MeditationGuide.CHAKRA,
          sensorSource = BellySensorSource.GYROSCOPE,
          individualBaseline = BellyIndividualBaseline(MeditationGuide.CHAKRA, BellyPosture.LYING, 2, 2, true, true, 1.1f, 3.8f, 2.7f, 8.8f, 90),
          settings = BellyAlertSettings(),
          currentEval = BellyDriftEvaluation(BellyAlertType.NONE, false, "В норме", "", "", 1f, 8.8f),
          calibrationPromptText = "",
          calibrationCountdownSec = 0,
          waveSamples = samples,
          liveDisplacementDeg = 2.5f,
          expectedSpanDeg = 2.7f,
          heartRateEstimate = BellyHeartRateEstimate(72, 0.9f, true, 8f),
          targetInhaleSec = 1.8f,
          targetExhaleSec = 7.0f,
          chakraPhase1Sec = 0.8f,
          chakraMicroPauseSec = 0.2f,
          chakraPhase2Sec = 0.8f,
          chakraMirrorMode = false,
          monitoringStartedAtMs = now - 20_000L,
          showExpectedTrajectory = true,
          polarityInverted = false,
          xWindowSec = 20,
          showControlsDock = true,
          minCorridorSpanDeg = 0.45f,
          targetCycleSec = 8.8f,
          cyclesCompleted = 2,
          onToggleVoice = {},
          onToggleExpectedTrajectory = {},
          onInvertPolarity = {},
          onToggleOrientation = {},
          onTogglePlayPause = {},
          onAdjustTimeWindow = {},
          onToggleControlsDock = {},
          onRecenterZero = {},
          onResetBounds = {},
          onStartAutoCalibrate = {},
          onSkipCalibrate = {},
          onStopCalibration = {},
          onFinishAndSave = {},
          onExitFullscreen = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    val canvasBounds = composeTestRule.onNodeWithTag("belly_fullscreen_canvas").getUnclippedBoundsInRoot()
    val upperBounds = composeTestRule.onNodeWithTag("belly_fs_upper_turn_pill").assertIsDisplayed().getUnclippedBoundsInRoot()
    val lowerBounds = composeTestRule.onNodeWithTag("belly_fs_lower_turn_pill").assertIsDisplayed().getUnclippedBoundsInRoot()
    val canvasCenterX = canvasBounds.left + (canvasBounds.right - canvasBounds.left) / 2f

    assertTrue("Upper Вдох pill should stay on left half: ${upperBounds.right} vs center $canvasCenterX", upperBounds.right < canvasCenterX)
    assertTrue("Lower Выдох pill should stay on left half: ${lowerBounds.right} vs center $canvasCenterX", lowerBounds.right < canvasCenterX)
  }

  @Test
  fun `telemetry bar and stopwatch render live synced heart icon when pulse available`() {
    val telemetryHr = androidx.compose.runtime.mutableStateOf(
      BellyHeartRateEstimate(bpm = null, confidence = 0f, hasEnoughData = false, sampleDurationSec = 2f)
    )
    val stopwatchPulse = androidx.compose.runtime.mutableStateOf(StopwatchPulseState())

    composeTestRule.setContent {
      MyApplicationTheme {
        androidx.compose.foundation.layout.Column {
          BellyGraphTelemetryBar(
            heartRate = telemetryHr.value,
            phaseTiming = BellyBreathPhaseTiming(
              lastInhaleSec = null,
              lastExhaleSec = null,
              targetInhaleSec = 4f,
              targetExhaleSec = 4f,
              paceStatus = BellyPaceStatus.COLLECTING,
              paceLabel = "Сбор"
            ),
            tagPrefix = "belly_compact"
          )
          StopwatchHeartRateBadge(
            bpm = stopwatchPulse.value.bpm,
            lastBeatTimestampMs = stopwatchPulse.value.lastBeatTimestampMs,
            beatCount = stopwatchPulse.value.beatCount
          )
        }
      }
    }

    composeTestRule.onNodeWithTag("belly_compact_hr_heart_icon").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("stopwatch_hr_heart_icon").fetchSemanticsNodes().size)

    telemetryHr.value = BellyHeartRateEstimate(
      bpm = 74,
      confidence = 0.88f,
      hasEnoughData = true,
      sampleDurationSec = 8.0f,
      lastBeatTimestampMs = 1_000_800L,
      beatCount = 9L
    )
    stopwatchPulse.value = StopwatchPulseState(
      bpm = 74,
      lastBeatTimestampMs = 1_000_800L,
      beatCount = 9L
    )
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("belly_compact_hr_heart_icon").assertIsDisplayed()
    composeTestRule.onNodeWithTag("stopwatch_hr_heart_icon").assertIsDisplayed()
    assertEquals(2, composeTestRule.onAllNodesWithText("74").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("74 уд/мин").fetchSemanticsNodes().size)
  }

  @Test
  fun `stopwatch dial places heart rate badge above seconds digits inside circle without shifting digits`() {
    val vm = ChronosViewModel()
    val pulseState = androidx.compose.runtime.mutableStateOf(StopwatchPulseState())
    composeTestRule.setContent {
      MyApplicationTheme {
        StopwatchScreen(
          viewModel = vm,
          pulseOverride = pulseState.value
        )
      }
    }
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("stopwatch_heart_rate_badge").fetchSemanticsNodes().size)
    val timeBoundsBefore = composeTestRule.onNodeWithTag("stopwatch_dial_time", useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()

    pulseState.value = StopwatchPulseState(bpm = 76, lastBeatTimestampMs = 1_000_000L, beatCount = 4L)
    composeTestRule.waitForIdle()

    val ringBounds = composeTestRule.onNodeWithTag("stopwatch_dial_ring").getUnclippedBoundsInRoot()
    val badgeBounds = composeTestRule.onNodeWithTag("stopwatch_heart_rate_badge").assertIsDisplayed().getUnclippedBoundsInRoot()
    val timeBoundsAfter = composeTestRule.onNodeWithTag("stopwatch_dial_time", useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()

    composeTestRule.onNodeWithText("76").assertIsDisplayed()
    assertEquals(timeBoundsBefore.top.value, timeBoundsAfter.top.value, 0.5f)
    assertEquals(timeBoundsBefore.bottom.value, timeBoundsAfter.bottom.value, 0.5f)
    assertTrue("Heart badge must sit inside the stopwatch circle top: ${badgeBounds.top} vs ${ringBounds.top}", badgeBounds.top >= ringBounds.top)
    assertTrue("Heart badge bottom (${badgeBounds.bottom}) must sit above seconds digits top (${timeBoundsAfter.top})", badgeBounds.bottom <= timeBoundsAfter.top)
  }

  @Test
  fun `minimized pip mini screen places heart rate badge above seconds digits without shifting digits`() {
    val vm = ChronosViewModel()
    val pulseState = androidx.compose.runtime.mutableStateOf(StopwatchPulseState())

    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.size(200.dp)) {
          PipTimerScreen(
            viewModel = vm,
            isMeditationPlaying = false,
            currentTab = ChronosTab.STOPWATCH,
            pulseOverride = pulseState.value
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("stopwatch_heart_rate_badge").fetchSemanticsNodes().size)
    val pipTimeBefore = composeTestRule.onNodeWithTag("pip_stopwatch_time", useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()

    pulseState.value = StopwatchPulseState(bpm = 78, lastBeatTimestampMs = 2_000_000L, beatCount = 6L)
    composeTestRule.waitForIdle()

    val badgeBounds = composeTestRule.onNodeWithTag("stopwatch_heart_rate_badge").assertIsDisplayed().getUnclippedBoundsInRoot()
    val pipTimeAfter = composeTestRule.onNodeWithTag("pip_stopwatch_time", useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()
    composeTestRule.onNodeWithText("78").assertIsDisplayed()
    assertEquals(pipTimeBefore.top.value, pipTimeAfter.top.value, 0.5f)
    assertEquals(pipTimeBefore.bottom.value, pipTimeAfter.bottom.value, 0.5f)
    assertTrue("PiP heart badge (${badgeBounds.bottom}) must sit above PiP time (${pipTimeAfter.top})", badgeBounds.bottom <= pipTimeAfter.top)
  }

  @Test
  fun `belly pip mini screen shows only graph and optional pulse when calculated`() {
    val bellyControls = resolvePipControlsState(
      currentTab = ChronosTab.STOPWATCH,
      stopwatchRunning = true,
      timerRunning = false,
      isMeditationPlaying = false,
      isMeditationPaused = false,
      isBellyOpen = true
    )
    assertTrue(bellyControls.isBelly)
    assertEquals(false, bellyControls.isMeditation)
    assertEquals(false, bellyControls.showResetAction)

    val hrState = androidx.compose.runtime.mutableStateOf(
      BellyHeartRateEstimate(bpm = null, confidence = 0f, hasEnoughData = false, sampleDurationSec = 0f)
    )
    val sampleWave = listOf(
      BellyWaveSample(1000L, 0.2f),
      BellyWaveSample(3000L, 2.0f),
      BellyWaveSample(7000L, 0.3f)
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.size(width = 240.dp, height = 180.dp)) {
          PipBellyBreathingScreen(
            visibleWave = sampleWave,
            reversalSummary = BellyReversalSummary(
              points = listOf(BellyReversalPoint(3000L, 2.0f, BellyReversalKind.INHALE_PEAK)),
              upperExcursionDeg = 2.0f,
              lowerExcursionDeg = 0.2f
            ),
            expectedWave = emptyList(),
            showExpectedTrajectory = false,
            viewMin = 0f,
            viewMax = 2.5f,
            plotStartTs = 0L,
            windowMsLong = 20_000L,
            guideTint = androidx.compose.ui.graphics.Color(0xFF00E5C4),
            heartRateEstimate = hrState.value
          )
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pip_belly_container").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pip_belly_waveform_canvas").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("pip_belly_hr_badge").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("уд/мин", substring = true).fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("Ось X", substring = true).fetchSemanticsNodes().size)

    hrState.value = BellyHeartRateEstimate(
      bpm = 72,
      confidence = 0.85f,
      hasEnoughData = true,
      sampleDurationSec = 8.0f,
      lastBeatTimestampMs = 6_500L,
      beatCount = 9L
    )
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pip_belly_hr_badge").assertIsDisplayed()
    composeTestRule.onNodeWithText("72").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithText("уд/мин", substring = true).fetchSemanticsNodes().size)
  }

  @Test
  fun `chronos app in pip renders belly mini screen instead of timer when belly screen is open`() {
    val vm = ChronosViewModel()
    vm.openBellyBreathing()

    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.size(width = 240.dp, height = 180.dp)) {
          ChronosApp(
            viewModel = vm,
            isInPipMode = true
          )
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pip_belly_container").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pip_belly_waveform_canvas").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("pip_timer_container").fetchSemanticsNodes().size)
  }

  @Test
  fun `per meditation guide chime trigger condition is independent and defaults to BOTH`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
    prefs.edit()
      .clear()
      .putString("chime_trigger_condition", ChimeTriggerCondition.EXHALE_ONLY.name)
      .apply()

    val loaded = loadChimeTriggerByGuide(prefs)
    assertEquals(ChimeTriggerCondition.BOTH, loaded[MeditationGuide.OWL])
    assertEquals(ChimeTriggerCondition.BOTH, loaded[MeditationGuide.BEAR])
    assertEquals(ChimeTriggerCondition.BOTH, loaded[MeditationGuide.TURTLE])
    assertEquals(ChimeTriggerCondition.BOTH, loaded[MeditationGuide.CHAKRA])

    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.waitForIdle()

    // Open guide #1 (Сокол / OWL) settings and choose "Только выдох" (EXHALE_ONLY)
    composeTestRule.onNodeWithTag("toggle_meditation_settings_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("guide_chime_trigger_owl_exhale_only").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(
      ChimeTriggerCondition.EXHALE_ONLY.name,
      prefs.getString(meditationChimeTriggerPrefKey(MeditationGuide.OWL), null)
    )

    // Switch to guide #3 (Черепаха / TURTLE) -> its setting must stay BOTH, not EXHALE_ONLY
    composeTestRule.onNodeWithTag("guide_btn_turtle").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("guide_chime_trigger_turtle_both").performScrollTo().assertIsDisplayed()
    assertEquals(
      ChimeTriggerCondition.BOTH,
      loadChimeTriggerByGuide(prefs)[MeditationGuide.TURTLE]
    )
    assertEquals(
      ChimeTriggerCondition.EXHALE_ONLY,
      loadChimeTriggerByGuide(prefs)[MeditationGuide.OWL]
    )
  }

  @Test
  fun `settings dialog toggles keep screen on and stopwatch gyro pulse and persists flags`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
    prefs.edit().clear().apply()
    val vm = ChronosViewModel()

    composeTestRule.setContent { MyApplicationTheme { ChronosApp(viewModel = vm) } }
    composeTestRule.waitForIdle()

    assertTrue(vm.keepScreenOnEnabled.value)

    composeTestRule.onNodeWithTag("app_settings_side_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("settings_switch_keep_screen_on")
      .assertIsDisplayed()
      .assertIsOn()
      .performClick()
    composeTestRule.waitForIdle()

    assertFalse(vm.keepScreenOnEnabled.value)
    assertFalse(prefs.getBoolean("keep_screen_on_enabled", true))
    composeTestRule.onNodeWithTag("settings_switch_keep_screen_on").assertIsOff()

    composeTestRule.onNodeWithTag("settings_switch_stopwatch_gyro_pulse")
      .assertIsDisplayed()
      .assertIsOn()
      .performClick()
    composeTestRule.waitForIdle()

    assertFalse(prefs.getBoolean("stopwatch_gyro_pulse_enabled", true))
    composeTestRule.onNodeWithTag("settings_switch_stopwatch_gyro_pulse").assertIsOff()
  }

  @Test
  fun `chakra active meditation bottom audio sliders update preferences and ZenSynthesizer`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
    prefs.edit().clear().apply()

    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("guide_btn_chakra").performClick()
    composeTestRule.onNodeWithTag("meditation_start_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("toggle_active_meditation_settings_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("ГРОМКОСТЬ ФОНА (МЕЛОДИЯ)").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("ГРОМКОСТЬ КОРОТКИХ ЗВУКОВ").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("active_prompt_volume_test_btn").performScrollTo().assertIsDisplayed().performClick()

    composeTestRule.onNodeWithTag("active_bg_music_volume_slider")
      .performScrollTo()
      .assertIsDisplayed()
      .performSemanticsAction(SemanticsActions.SetProgress) { it(0.25f) }
    composeTestRule.waitForIdle()

    assertEquals(0.25f, prefs.getFloat("bg_music_volume", -1f), 1e-4f)
    assertEquals(0.25f, ZenSynthesizer.getInstance().bgMusicVolume, 1e-4f)

    composeTestRule.onNodeWithTag("active_prompt_volume_slider")
      .performScrollTo()
      .assertIsDisplayed()
      .performSemanticsAction(SemanticsActions.SetProgress) { it(0.35f) }
    composeTestRule.waitForIdle()

    assertEquals(0.35f, prefs.getFloat("prompt_volume", -1f), 1e-4f)
    assertEquals(0.35f, ZenSynthesizer.getInstance().promptVolume, 1e-4f)

    composeTestRule.onNodeWithTag("meditation_stop_btn").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `inner gaze fifth practice appears in meditation setup shows custom object buttons and runs active session`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE)
    prefs.edit().clear().apply()

    composeTestRule.setContent { MyApplicationTheme { ChronosApp() } }
    composeTestRule.onNodeWithTag("tab_meditation").performClick()
    composeTestRule.waitForIdle()

    // 5th practice button exists and opens Inner Gaze setup
    val innerGazeBtn = composeTestRule.onNodeWithTag("guide_btn_inner_gaze")
    innerGazeBtn.performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Breath graph toggle is omitted for Inner Gaze visualization practice
    assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_setup_graph_toggle_btn").fetchSemanticsNodes().size)

    // Expand bottom setup settings for Inner Gaze
    composeTestRule.onNodeWithTag("toggle_meditation_settings_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("inner_gaze_daily_progress_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("inner_gaze_level_custom_object").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("inner_gaze_mode_micro_impulse").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("inner_gaze_add_camera_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("inner_gaze_add_gallery_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("inner_gaze_add_url_btn").performScrollTo().assertIsDisplayed()

    // Switch back to Contours & verify preference persistence
    composeTestRule.onNodeWithTag("inner_gaze_level_contours").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(InnerGazeLevel.CONTOURS.name, prefs.getString("inner_gaze_level", null))
    assertEquals(InnerGazeSessionMode.MICRO_IMPULSE.name, prefs.getString("inner_gaze_mode", null))

    // Start Inner Gaze session
    composeTestRule.onNodeWithTag("meditation_start_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("meditation_breath_canvas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("inner_gaze_active_cue_card").assertIsDisplayed()
    // Graph toggle button is hidden in active Inner Gaze session
    assertEquals(0, composeTestRule.onAllNodesWithTag("meditation_toggle_graph_btn").fetchSemanticsNodes().size)

    // Active settings drawer still works
    composeTestRule.onNodeWithTag("toggle_active_meditation_settings_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("active_guide_pace_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("meditation_stop_btn").performClick()
    composeTestRule.waitForIdle()
  }
}


