package com.example

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

enum class WikiCategory(val id: String, val label: String, val icon: ImageVector) {
    ALL("all", "Все темы", Icons.Default.AllInclusive),
    EQUALIZER("eq", "36-Полосный EQ (1 Гц - 20 кГц)", Icons.Default.GraphicEq),
    SYNC("sync", "Синхронизация телефонов", Icons.Default.Sync),
    STEREO("stereo", "Стереопара & Каналы", Icons.Default.Headphones),
    TIMING("timing", "Секундомер & Таймер", Icons.Default.Timer),
    MEDITATION("meditation", "Медитация & Синтез", Icons.Default.SelfImprovement),
    PLAYLISTS("playlists", "Плейлисты & Аудио", Icons.Default.LibraryMusic)
}

data class WikiArticle(
    val id: String,
    val category: WikiCategory,
    val title: String,
    val subtitle: String,
    val badge: String,
    val badgeColor: Color,
    val icon: ImageVector,
    val summary: String,
    val details: List<WikiSectionItem>,
    val actionType: String? = null // "open_eq", "open_sync"
)

data class WikiSectionItem(
    val heading: String,
    val content: String,
    val tip: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronosWikiDialog(
    viewModel: ChronosViewModel,
    initialSection: String? = null,
    onClose: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable {
        mutableStateOf(
            when (initialSection) {
                "eq" -> WikiCategory.EQUALIZER
                "sync" -> WikiCategory.SYNC
                "stereo" -> WikiCategory.STEREO
                "timing" -> WikiCategory.TIMING
                "meditation" -> WikiCategory.MEDITATION
                "playlists" -> WikiCategory.PLAYLISTS
                else -> WikiCategory.ALL
            }
        )
    }

    var expandedArticleId by rememberSaveable {
        mutableStateOf<String?>(
            when (initialSection) {
                "eq" -> "eq_infrasound_guide"
                "sync" -> "sync_auto_nudge_guide"
                else -> null
            }
        )
    }

    val wikiArticles = remember { getChronosWikiArticles() }

    // Filter articles based on category and search query
    val filteredArticles = remember(searchQuery, selectedCategory, wikiArticles) {
        wikiArticles.filter { article ->
            val matchesCategory = selectedCategory == WikiCategory.ALL || article.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                    article.title.contains(searchQuery, ignoreCase = true) ||
                    article.subtitle.contains(searchQuery, ignoreCase = true) ||
                    article.summary.contains(searchQuery, ignoreCase = true) ||
                    article.details.any {
                        it.heading.contains(searchQuery, ignoreCase = true) ||
                        it.content.contains(searchQuery, ignoreCase = true) ||
                        (it.tip?.contains(searchQuery, ignoreCase = true) == true)
                    }
            matchesCategory && matchesQuery
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFF2E3033), RoundedCornerShape(24.dp))
                .testTag("chronos_wiki_dialog"),
            color = Color(0xFF090A0E)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top App Bar / Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF00FFCC).copy(alpha = 0.12f))
                                .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Wiki",
                                tint = Color(0xFF00FFCC),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "CHRONOS ВИКИ",
                                    style = TextStyle(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.sp
                                    )
                                )
                                Surface(
                                    color = Color(0xFF00FFCC).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "БАЗА ЗНАНИЙ",
                                        style = TextStyle(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00FFCC),
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Интерактивный справочник по всем функциям и акустике",
                                style = TextStyle(fontSize = 11.sp, color = Color(0xFF8F9194))
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0xFF1A1C23), CircleShape)
                            .testTag("close_wiki_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Wiki",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wiki_search_input"),
                    placeholder = {
                        Text(
                            text = "Поиск: 1 Гц, BLE, авто-смещение, задержка, 808, стерео...",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF00FFCC),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = Color(0xFF8F9194),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF13151D),
                        unfocusedContainerColor = Color(0xFF111217),
                        focusedBorderColor = Color(0xFF00FFCC),
                        unfocusedBorderColor = Color(0xFF262833),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color(0xFFCACDD4)
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Pills
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(WikiCategory.values()) { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            onClick = { selectedCategory = category },
                            color = if (isSelected) Color(0xFF00FFCC) else Color(0xFF171922),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF00FFCC) else Color(0xFF2E303B)
                            ),
                            modifier = Modifier.testTag("wiki_category_${category.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF070709) else Color(0xFF8F9194),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = category.label,
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color(0xFF070709) else Color(0xFFCACDD4),
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Articles List
                if (filteredArticles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = Color(0xFF4A4E5A),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Ничего не найдено по запросу \"$searchQuery\"",
                                color = Color(0xFF8F9194),
                                fontSize = 13.sp
                            )
                            TextButton(onClick = {
                                searchQuery = ""
                                selectedCategory = WikiCategory.ALL
                            }) {
                                Text("Сбросить фильтры", color = Color(0xFF00FFCC))
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredArticles, key = { it.id }) { article ->
                            val isExpanded = expandedArticleId == article.id
                            WikiArticleCard(
                                article = article,
                                isExpanded = isExpanded,
                                onToggle = {
                                    expandedArticleId = if (isExpanded) null else article.id
                                },
                                onActionClick = { action ->
                                    onClose()
                                    when (action) {
                                        "open_eq" -> viewModel.openAdvancedEq()
                                        "open_sync" -> viewModel.openSyncModal()
                                    }
                                }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WikiArticleCard(
    article: WikiArticle,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onActionClick: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF13151D)),
        border = BorderStroke(
            1.dp,
            if (isExpanded) article.badgeColor.copy(alpha = 0.6f) else Color(0xFF252834)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wiki_article_${article.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Card Header: Icon + Titles + Badge + Expand Arrow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(article.badgeColor.copy(alpha = 0.15f))
                            .border(1.dp, article.badgeColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = article.icon,
                            contentDescription = null,
                            tint = article.badgeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = article.title,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                        Text(
                            text = article.subtitle,
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = Color(0xFF8F9194)
                            )
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = article.badgeColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = article.badge,
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = article.badgeColor,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggle,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Свернуть" else "Развернуть",
                            tint = Color(0xFFCACDD4)
                        )
                    }
                }
            }

            // Summary (always visible)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = article.summary,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFFB0B3BC),
                    lineHeight = 17.sp
                )
            )

            // Expanded Details Section
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = Color(0xFF222530), thickness = 1.dp)

                    article.details.forEach { sectionItem ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0C0E13), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF1D202B), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = sectionItem.heading,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00FFCC),
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Text(
                                text = sectionItem.content,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = Color(0xFFCACDD4),
                                    lineHeight = 17.sp
                                )
                            )
                            if (sectionItem.tip != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .background(Color(0xFF162024), RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = "Tip",
                                        tint = Color(0xFFFFD166),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = sectionItem.tip,
                                        style = TextStyle(
                                            fontSize = 11.sp,
                                            color = Color(0xFFFFD166),
                                            lineHeight = 15.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Direct Action Button (e.g. Open EQ or Open Sync Studio)
                    if (article.actionType != null) {
                        Button(
                            onClick = { onActionClick(article.actionType) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = article.badgeColor,
                                contentColor = Color(0xFF070709)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("wiki_action_${article.id}")
                        ) {
                            Icon(
                                imageVector = article.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (article.actionType) {
                                    "open_eq" -> "ОТКРЫТЬ 36-ПОЛОСНЫЙ ЭКВАЛАЙЗЕР"
                                    "open_sync" -> "ОТКРЫТЬ СТУДИЮ СИНХРОНИЗАЦИИ"
                                    else -> "ПЕРЕЙТИ К ФУНКЦИИ"
                                },
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ENCYCLOPEDIC KNOWLEDGE BASE DATA
// -------------------------------------------------------------
fun getChronosWikiArticles(): List<WikiArticle> {
    return listOf(
        WikiArticle(
            id = "sync_auto_nudge_guide",
            category = WikiCategory.SYNC,
            title = "Синхронизация телефонов: Автоматически или Вручную?",
            subtitle = "Как работает Auto-Nudge, BLE, звук и компенсация расхождения",
            badge = "ОТВЕТ НА ВОПРОС",
            badgeColor = Color(0xFF00FFCC),
            icon = Icons.Default.Sync,
            summary = "Расхождение подставляется АВТОМАТИЧЕСКИ во всех режимах! Переключатель AUTO-NUDGE сразу двигает аудиоведомого устройства на найденный миллисекундный сдвиг.",
            details = listOf(
                WikiSectionItem(
                    heading = "1. АВТО-ПОДСТАНОВКА РАСХОЖДЕНИЯ (AUTO-NUDGE)",
                    content = "По умолчанию в приложении включен тумблер «AUTO-NUDGE». Это означает, что когда ведомый телефон принимает синхро-импульс (по BLE, через микрофон или камеру), приложение само высчитывает точный фазовый сдвиг (например, +45 мс или -120 мс) и автоматически корректирует позицию трека.\nВам не нужно вводить задержку вручную!",
                    tip = "Если выключить Auto-Nudge, расхождение отобразится на экране, и загорится неоновая кнопка «ПРИМЕНИТЬ СМЕЩЕНИЕ (±XX ms)», позволяя применить его вручную по желанию."
                ),
                WikiSectionItem(
                    heading = "2. 📡 РАДИО-МАЯК: СВЕДЕНИЕ «НОТА-В-НОТУ» И ТАКТЫ",
                    content = "Самый надежный способ без проводов и Wi-Fi. Устройство-ведущий транслирует Bluetooth Low Energy пакеты в радиоэфир.\n\n🎯 ДВА РЕЖИМА СВЕДЕНИЯ:\n• «Абсолютный таймлайн (Нота-в-ноту)» — передает точную миллисекунду трека целиком. Исключает отставание на квадраты и такты: скрипка, вокал и вступления стартуют строго одновременно на обоих устройствах!\n• «Только фаза бита (DJ сетка ±500 мс)» — сводит только ударную бочку без перемотки куплетов.\n\n⚠️ ВАЖНО ДЛЯ ПЛАНШЕТОВ:\nНа многих планшетах чипсет поддерживает только прием BLE. Поэтому связка «Телефон = Маяк, Планшет = Слушатель» работает идеально на 100% устройств!",
                    tip = "Если музыка играет в бит, но отстает на куплет/квадрат — включите режим «🎯 Абсолютный таймлайн» либо нажмите кнопку «+4 такта (Квадрат)»!"
                ),
                WikiSectionItem(
                    heading = "3. 🔊 АКУСТИЧЕСКИЙ МАЯК (УЛЬТРАЗВУК И ЩЕЛЧКИ)",
                    content = "Телефон-ведущий издает неслышимый ультразвуковой чирп (18.5–20 кГц) или короткий калибровочный щелчок, а ведомый телефон слушает через микрофон. Алгоритм вычисляет задержку с учетом скорости звука в воздухе (343 м/с) и выравнивает фазу.",
                    tip = "Идеально подходит, если на одном из устройств выключен Bluetooth."
                ),
                WikiSectionItem(
                    heading = "4. ⚡ ОПТИЧЕСКИЙ МАЯК (СВЕТ, ДАТЧИК И КАМЕРА ПЛАНШЕТА)",
                    content = "Ведущее устройство стробирует экраном на весь дисплей или LED-вспышкой в ритм сильной доли (1000 мс).\n\n• На смартфонах: используется аппаратный фотометрический датчик освещенности (Ambient Light Sensor) возле разговорного динамика.\n• На планшетах: на 95% планшетов датчик освещенности отсутствует! CHRONOS автоматически включает камеру планшета (основную или фронтальную на выбор) в режиме 30 FPS. Скоростной DSP-анализатор Y-канала яркости ловит импульс вспышки и мгновенно вычисляет разницу фаз до миллисекунды!",
                    tip = "Для планшетов используйте режим «⚡ АВТО» или «📷 ОСНОВНАЯ» и направьте камеру планшета на экран смартфона-маяка."
                ),
                WikiSectionItem(
                    heading = "5. 🎛️ РУЧНОЙ DJ JOG-WHEEL И КНОПКИ NUDGE",
                    content = "Для тонкого сведения битов на слух доступны кнопки Nudge: ±1 мс (ювелирная фаза), ±10 мс (подгонка бита) и ±50 мс (быстрый скачок), а также круговой регулятор смещения.",
                    tip = "Позволяет идеально свести ритмический рисунок двух треков."
                ),
                WikiSectionItem(
                    heading = "6. 🌐 ОНЛАЙН-РАДИО И БУФЕР ДЛЯ МАНЕВРА (TIME-SHIFT)",
                    content = "Для интернет-радио и live-потоков CHRONOS использует кольцевой буфер задержки (3, 5 или 10 секунд). Он сохраняет отрезок прямого эфира в памяти устройства.\n\nЗачем нужен буфер:\n• Разные телефоны подключаются к радиосерверу в разные моменты времени (разница сетевого пинга и буферизации до 2–5 секунд).\n• Запас буфера позволяет отстающему телефону плавно разогнаться (1.15x) и догнать ведущий, либо опережающему плавно притормозить без заиканий и обрывов потока!",
                    tip = "Рекомендуемый зазор буфера для онлайн-радио — 5 секунд (вкладка «РУЧНОЕ / DJ», блок радио)."
                ),
                WikiSectionItem(
                    heading = "7. 🔍 ИНСПЕКТОР СВЕДЕНИЯ (МИКРОФОННЫЙ И СЛУХОВОЙ ТЕСТ)",
                    content = "Чтобы объективно убедиться, как свелись динамики, откройте 5-ю вкладку «🔍 ТЕСТ» в Пульте Сведения:\n\n1. 🎙️ Акустический тест микрофоном (2.5 сек):\nДержите телефон между колонками. Алгоритм автокорреляции проверяет наличие акустического эха, раздвоения бочки и фазового сложения баса (+4.5 dB), выдавая оценку в процентах (например, 98% — Идеально!). Если обнаружена задержка, кнопка в 1 клик скорректирует её.\n\n2. 🥁 Калибровочный щелчок (Клик-тест):\nВключает короткий клик на 1-ю долю такта раз в секунду на обоих телефонах. Если слышен один монолитный щелчок — фаза 100% идеальна. Если слышно «тр-трак» — есть расхождение.\n\n3. 🎧 Стерео-тест «Виртуальный центр» (Haas Effect):\nПри правильном сведении вокал звучит строго в центре комнаты между телефонами.",
                    tip = "Для быстрой проверки запустите «🎙️ Проверить сведение через микрофон» — тест длится всего 2.5 секунды!"
                )
            ),
            actionType = "open_sync"
        ),

        WikiArticle(
            id = "eq_infrasound_guide",
            category = WikiCategory.EQUALIZER,
            title = "36-Полосный Эквалайзер: Зачем нужен диапазон от 1 Гц?",
            subtitle = "Инфразвук (1-15 Гц), сабвуферы 808, панч и логарифмический DSP",
            badge = "СТУДИЙНЫЙ DSP",
            badgeColor = Color(0xFFB6C4FF),
            icon = Icons.Default.GraphicEq,
            summary = "Полноценный студийный спектр от 1 Гц до 20 кГц с шагом 1 кГц в ВЧ. Защита динамиков от DC-смещения, прокачка клубного 808 саб-баса и логарифмический маппинг на чипсет Android.",
            details = listOf(
                WikiSectionItem(
                    heading = "1. ЗАЧЕМ НУЖНЫ ЧАСТОТЫ ОТ 1 ГЦ (ИНФРАЗВУК)?",
                    content = "Частоты от 1 до 15 Гц лежат ниже предела человеческого слуха (~16-20 Гц), но несут колоссальную физическую энергию. В звуке они возникают из-за постоянной составляющей (DC offset), рокота виниловых пластинок или огрехов сведения.\nЕсли их не отфильтровать, динамик тратит ход диффузора впустую на неслышимые колебания, перегревая катушку и вызывая ранний клиппинг усилителя!",
                    tip = "Пресет «Infrasound Cut (<20Hz)» отсекает паразитный инфразвук, освобождая запас мощности (headroom) динамиков на 20-30%!"
                ),
                WikiSectionItem(
                    heading = "2. САБВУФЕРЫ, КАР-АУДИО И ТРЕКИ С 808 БАСОМ",
                    content = "Для мощных сабвуферов с фазоинвертором частоты 1-15 Гц губительны: ниже частоты настройки порта динамик теряет акустическое сопротивление и может механически повредиться. Регулируя полосы 1 Гц, 5 Гц и 10 Гц, вы получаете полноценный настраиваемый Subsonic-фильтр.\nА полосы 20–50 Гц дают глубочайшую вибрацию грудной клетки в треках жанров Trap, Techno, Phonk и Hip-Hop.",
                    tip = "Используйте пресет «Sub-Bass 1 Hz / 808» для сочного клубного звука с защитой от клиппинга."
                ),
                WikiSectionItem(
                    heading = "3. ТАБЛИЦА ЧАСТОТНЫХ ДИАПАЗОНОВ",
                    content = "• 1–15 Гц [ИНФРА]: Subsonic-фильтр, отсечка рокота и вибраций стола.\n• 20–60 Гц [САБ-БАС]: Фундамент 808 баса, вибрация пола и груди.\n• 80–250 Гц [БАС & ПАНЧ]: Удар бочки (kick), основа бас-гитары.\n• 300–800 Гц [НИЗКАЯ СЕРЕДИНА]: Теплота и тело вокала, гитар.\n• 1–2.5 кГц [СЕРЕДИНА]: Читаемость речи, присутствие вокала.\n• 3–6 кГц [ПРИСУТСТВИЕ & АТАКА]: Четкость щелчка бочки, хруст снейра.\n• 8–12 кГц [ВЫСОКИЕ ЧАСТОТЫ]: Тарелки hi-hats, перкуссия, хруст сэмплов.\n• 14–20 кГц [ВОЗДУХ]: Прозрачность студийного пространства и реверберации.",
                    tip = "Каждая зона на графике подсвечена собственным цветом для мгновенной ориентации."
                ),
                WikiSectionItem(
                    heading = "4. ЛОГАРИФМИЧЕСКИЙ АКУСТИЧЕСКИЙ DSP-МАППИНГ",
                    content = "Встроенный аудиочип Android обычно поддерживает 5 аппаратных полос (например, 60 Гц, 230 Гц, 910 Гц, 3.6 кГц, 14 кГц). Наш движок вычисляет непрерывную огибающую всех 36 полос с октавным сглаживанием, проецируя её на аппаратный чип без фазовых искажений.",
                    tip = "Все 36 полос реально влияют на звучание благодаря акустическому взвешиванию!"
                )
            ),
            actionType = "open_eq"
        ),

        WikiArticle(
            id = "stereo_modes_guide",
            category = WikiCategory.STEREO,
            title = "Стереопара: Два телефона как левый и правый динамики",
            subtitle = "Создание портативной стереосистемы из двух смартфонов",
            badge = "СТЕРЕО БАЗА",
            badgeColor = Color(0xFFFF8B94),
            icon = Icons.Default.Headphones,
            summary = "Разделите звук: один телефон играет только левый канал (L), второй — только правый канал (R). Широкая панорама и эффект настоящего стерео.",
            details = listOf(
                WikiSectionItem(
                    heading = "1. КАК СОЗДАТЬ СТЕРЕОПАРУ ИЗ 2 ТЕЛЕФОНОВ",
                    content = "1. Запустите трек на обоих телефонах.\n2. Включите синхронизацию по BLE-маяку (задержка станет 0 мс).\n3. В меню каналов на левом телефоне выберите: «ТОЛЬКО ЛЕВЫЙ (L-ONLY)».\n4. На правом телефоне выберите: «ТОЛЬКО ПРАВЫЙ (R-ONLY)».\n5. Разнесите телефоны на 1-2 метра друг от друга для потрясающей панорамы!",
                    tip = "Звуковая сцена станет шире в несколько раз по сравнению с одним телефоном."
                ),
                WikiSectionItem(
                    heading = "2. РЕЖИМ «МОНО-СУММА (L+R)»",
                    content = "Объединяет левый и правый каналы в один. Полезно, если вы слушаете трек со старыми записями (The Beatles и др.), где вокал записан строго слева, а барабаны справа: в режиме моно оба телефона воспроизводят все инструменты.",
                    tip = "Предотвращает потерю партий инструментов."
                ),
                WikiSectionItem(
                    heading = "3. ИНВЕРСИЯ ФАЗЫ (180°)",
                    content = "Переворачивает звуковую волну одного из каналов. Если два динамика стоят близко и их басы глушат друг друга из-за акустической интерференции, переворот фазы возвращает плотность баса.",
                    tip = "Используйте при дребезжании или пропаже низких частот в помещении."
                ),
                WikiSectionItem(
                    heading = "4. АВТОНОМНАЯ ГРОМКОСТЬ ПЛЕЕРА",
                    content = "В плеер встроен собственный регулятор громкости (0–100%), который работает независимо от системной громкости Android. Он управляет мощностью аудио-движка напрямую.\nЭто позволяет идеально выровнять громкость двух разных телефонов (например, если у смартфона динамик тише, чем у планшета) без изменения системных звонков и будильников.",
                    tip = "Регулируйте громкость прямо в плеере или в окне «СИНХРОНИЗАЦИЯ»!"
                )
            ),
            actionType = "open_sync"
        ),

        WikiArticle(
            id = "playback_and_pitch",
            category = WikiCategory.PLAYLISTS,
            title = "Скорость, Pitch-Shifting и Форматы Аудио",
            subtitle = "FLAC, WAV, MP3, импорт плейлистов M3U/PLS и подстройка тональности",
            badge = "АУДИО ДВИЖОК",
            badgeColor = Color(0xFFFFD166),
            icon = Icons.Default.LibraryMusic,
            summary = "Поддержка высококачественного аудио, чтение плейлистов Winamp/AIMP, изменение скорости от 0.5x до 2.0x и плавный кроссфейд.",
            details = listOf(
                WikiSectionItem(
                    heading = "1. ИМПОРТ ПЛЕЙЛИСТОВ (M3U И PLS)",
                    content = "Во вкладке «Music Library» нажмите «ИМПОРТ M3U/PLS». Приложение прочитает файл плейлиста, извлечет названия треков и автоматически добавит их в библиотеку.",
                    tip = "Поддерживаются как стандартные M3U, так и расширенные M3U8 с UTF-8 кодировкой."
                ),
                WikiSectionItem(
                    heading = "2. ПОДДЕРЖКА АУДИО ФОРМАТОВ",
                    content = "Плеер декодирует аудио без потерь: FLAC (до 24-bit/96kHz), WAV PCM, а также сжатые форматы MP3, AAC, M4A, OGG Vorbis и Opus с минимальным джиттером.",
                    tip = "Для максимального качества используйте треки во FLAC."
                ),
                WikiSectionItem(
                    heading = "3. DJ КОРРЕКЦИЯ СКОРОСТИ",
                    content = "Регулировка темпа воспроизведения с шагом 0.05x позволяет синхронизировать треки с разным BPM или замедлять аудио для разучивания соло.",
                    tip = "Удобно при тренировках, беге или медитации."
                )
            )
        ),

        WikiArticle(
            id = "timer_stopwatch_guide",
            category = WikiCategory.TIMING,
            title = "Квантовый Секундомер и Прецизионный Таймер",
            subtitle = "Миллисекундная точность, круговая шкала и круги (Laps)",
            badge = "ХРОНОМЕТРИЯ",
            badgeColor = Color(0xFF81B29A),
            icon = Icons.Default.Timer,
            summary = "Сверхточные часы Chronos с аппаратным счетчиком тактов процессора, фиксацией кругов и тактильным вибро-откликом.",
            details = listOf(
                WikiSectionItem(
                    heading = "1. АППАРАТНАЯ ТОЧНОСТЬ ТАЙМИНГА",
                    content = "В отличие от стандартных секундомеров на таймерах операционной системы, Chronos опирается на `SystemClock.elapsedRealtimeNanos()`, что исключает накопление ошибки даже при уходе процессора в сон.",
                    tip = "Погрешность менее 0.001 секунды за 24 часа непрерывной работы."
                ),
                WikiSectionItem(
                    heading = "2. КРУГОВОЙ ИНДИКАТОР И КРУГИ (LAPS)",
                    content = "Аналогово-цифровой циферблат отображает плавный ход стрелки с 60-герцовой интерполяцией. При нажатии «Lap» текущее время фиксируется в таблице с подсчетом дельты между кругами.",
                    tip = "Используйте для интервальных тренировок и замеров треков."
                )
            )
        ),

        WikiArticle(
            id = "meditation_zen_guide",
            category = WikiCategory.MEDITATION,
            title = "Медитация, Дыхание и Процедурный Синтез Звука",
            subtitle = "Генерация звука поющих чаш, колоколов и дыхательные циклы",
            badge = "ЗЕН-ПРОСТРАНСТВО",
            badgeColor = Color(0xFFF8B195),
            icon = Icons.Default.SelfImprovement,
            summary = "Полностью процедурный синтезатор звука: чистые гармоники тибетских поющих чаш без семплов и сжатия, дыхательные паттерны 4-7-8 и Самавритти.",
            details = listOf(
                WikiSectionItem(
                    heading = "1. ПРОЦЕДУРНЫЙ СИНТЕЗ ЗВУКА",
                    content = "Звуки колокольчиков и чаш не записаны на аудиофайлы — они генерируются в реальном времени с помощью физического моделирования акустических резонансов (Additive Synthesis). Звук получается кристально чистым и бесконечным.",
                    tip = "Экономит место в памяти телефона и работает без интернета."
                ),
                WikiSectionItem(
                    heading = "2. ДЫХАТЕЛЬНЫЕ ПАТТЕРНЫ",
                    content = "• 4-7-8 (Глубокое расслабление): 4 сек вдох, 7 сек задержка, 8 сек выдох.\n• Самавритти (Квадратное дыхание 4-4-4-4): баланс нервной системы.\n• Бодрящее дыхание (6-2-6-2): повышение концентрации.",
                    tip = "Синхронизируйте дыхание с пульсирующей сферой на экране."
                )
            )
        )
    )
}
