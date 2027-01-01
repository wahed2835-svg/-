package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserSettingsState
import com.example.domain.QuranAyah
import com.example.domain.QuranSurah
import com.example.ui.theme.AmiriFontFamily

@Composable
fun QuranScreen(
    surahs: List<QuranSurah>,
    isLoading: Boolean,
    settings: UserSettingsState,
    onSaveBookmark: (surahId: Int, mushafPage: Int) -> Unit,
    onChangeFontSize: (deltaSp: Float) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialSurahId: Int? = null
) {
    var selectedSurahId by remember(initialSurahId) { mutableStateOf(initialSurahId) }

    BackHandler {
        if (selectedSurahId != null) {
            selectedSurahId = null
        } else {
            onBack()
        }
    }

    if (isLoading || surahs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "جاري تجهيز المصحف الشريف (114 سورة)...",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        return
    }

    val activeIndex = selectedSurahId?.let { id ->
        surahs.indexOfFirst { it.id == id }.takeIf { it >= 0 }
    }

    if (activeIndex == null) {
        QuranIndexView(
            surahs = surahs,
            lastSurahId = settings.quranLastSurahId,
            lastPage = settings.quranLastPage,
            onOpenSurah = { surah ->
                selectedSurahId = surah.id
                onSaveBookmark(surah.id, surah.mushafPage)
            },
            onBack = onBack,
            modifier = modifier
        )
    } else {
        val surah = surahs[activeIndex]
        QuranReaderView(
            surah = surah,
            fontSizeSp = settings.quranFontSizeSp,
            hasPrevious = activeIndex > 0,
            hasNext = activeIndex < surahs.lastIndex,
            onPrevious = {
                if (activeIndex > 0) {
                    val prev = surahs[activeIndex - 1]
                    selectedSurahId = prev.id
                    onSaveBookmark(prev.id, prev.mushafPage)
                }
            },
            onNext = {
                if (activeIndex < surahs.lastIndex) {
                    val next = surahs[activeIndex + 1]
                    selectedSurahId = next.id
                    onSaveBookmark(next.id, next.mushafPage)
                }
            },
            onVisiblePageChanged = { page ->
                onSaveBookmark(surah.id, page)
            },
            onDecreaseFont = { onChangeFontSize(-2f) },
            onIncreaseFont = { onChangeFontSize(2f) },
            onBackToIndex = { selectedSurahId = null },
            modifier = modifier
        )
    }
}

@Composable
private fun QuranIndexView(
    surahs: List<QuranSurah>,
    lastSurahId: Int,
    lastPage: Int,
    onOpenSurah: (QuranSurah) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val normalizedQuery = remember(searchQuery) { stripArabicDiacritics(searchQuery.trim()) }
    val filteredSurahs = remember(surahs, normalizedQuery) {
        if (normalizedQuery.isEmpty()) surahs
        else surahs.filter { surah ->
            surah.id.toString() == normalizedQuery ||
                stripArabicDiacritics(surah.name).contains(normalizedQuery, ignoreCase = true) ||
                surah.revelationType.contains(normalizedQuery)
        }
    }
    val lastSurah = remember(surahs, lastSurahId) {
        surahs.firstOrNull { it.id == lastSurahId } ?: surahs.first()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("quran_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "القرآن الكريم",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "مصحف كامل مرتب (114 سورة • يعمل بدون إنترنت)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Resume Reading Bookmark Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSurah(lastSurah) }
                        .testTag("quran_resume_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "متابعة القراءة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "سورة ${lastSurah.name} • صفحة $lastPage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "فتح",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث باسم السورة أو رقمها (مثال: الكهف أو 18)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input")
                )
            }

            item {
                Text(
                    text = "فهرس السور بترتيب المصحف (${filteredSurahs.size} من 114)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            items(filteredSurahs, key = { it.id }) { surah ->
                val isBookmarked = surah.id == lastSurahId
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isBookmarked) 3.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isBookmarked) 1.5.dp else 1.dp,
                            color = if (isBookmarked) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onOpenSurah(surah) }
                        .testTag("surah_item_${surah.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isBookmarked) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${surah.id}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBookmarked) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "سُورَةُ ${surah.name}",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${surah.revelationType} • ${surah.ayahs.size} آية • الجزء ${surah.startJuz}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isBookmarked) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = "ص ${surah.mushafPage}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private data class QuranDisplayBlock(
    val page: Int,
    val juz: Int,
    val ayahs: List<QuranAyah>
)

@Composable
private fun QuranReaderView(
    surah: QuranSurah,
    fontSizeSp: Float,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onVisiblePageChanged: (Int) -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onBackToIndex: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_quran_header)
    } else null

    val pageBlocks = remember(surah.id) {
        val grouped = LinkedHashMap<Int, MutableList<QuranAyah>>()
        for (ayah in surah.ayahs) {
            grouped.getOrPut(ayah.page) { mutableListOf() }.add(ayah)
        }
        grouped.entries.map { (page, list) ->
            QuranDisplayBlock(page = page, juz = list.first().juz, ayahs = list)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(surah.id) {
        listState.scrollToItem(0)
        onVisiblePageChanged(surah.mushafPage)
    }

    val currentPage by remember(pageBlocks) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            val blockIdx = (firstIdx - 1).coerceIn(0, (pageBlocks.size - 1).coerceAtLeast(0))
            pageBlocks.getOrNull(blockIdx)?.page ?: surah.mushafPage
        }
    }

    LaunchedEffect(currentPage) {
        onVisiblePageChanged(currentPage)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Reader Top Toolbar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackToIndex,
                            modifier = Modifier.testTag("quran_reader_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "فهرس السور",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = "سورة ${surah.name} (${surah.id})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "صفحة $currentPage من 604 • محفوظ تلقائياً",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecreaseFont,
                            modifier = Modifier.testTag("quran_font_decrease")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextDecrease,
                                contentDescription = "تصغير الخط",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onIncreaseFont,
                            modifier = Modifier.testTag("quran_font_increase")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextIncrease,
                                contentDescription = "تكبير الخط",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Smooth Lazy Mushaf Reader (handles even Al-Baqarah 286 ayahs at 60fps)
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Ornate Surah Header Banner
                item(key = "surah_header_${surah.id}") {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF6EC)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.5.dp,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                                RoundedCornerShape(22.dp)
                            )
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = R.drawable.img_quran_header,
                                contentDescription = "زخرفة قرآنية",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                alpha = 0.42f,
                                modifier = Modifier.matchParentSize()
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF0B503B).copy(alpha = 0.08f),
                                    modifier = Modifier.border(
                                        1.dp,
                                        Color(0xFFC29547).copy(alpha = 0.7f),
                                        RoundedCornerShape(50)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = Color(0xFF0B503B),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "سُورَةُ ${surah.name}",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0B503B)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${surah.revelationType} • ${surah.ayahs.size} آية • ترتيب المصحف: ${surah.id}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF4A3D29)
                                )
                                if (surah.showBismillah) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = (fontSizeSp * 0.94f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF221A0E),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Page-by-page Uthmani Mushaf blocks
                itemsIndexed(pageBlocks, key = { _, block -> "${surah.id}_p${block.page}" }) { _, block ->
                    val annotated = remember(block, fontSizeSp) {
                        buildAnnotatedString {
                            block.ayahs.forEachIndexed { idx, ayah ->
                                append(ayah.text)
                                append(" ")
                                withStyle(
                                    SpanStyle(
                                        color = Color(0xFF9A6F26),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (fontSizeSp * 0.85f).sp
                                    )
                                ) {
                                    append("\uFD3F${ayah.number}\uFD3E")
                                }
                                if (idx < block.ayahs.lastIndex) append(" ")
                            }
                        }
                    }
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF6EC)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                                RoundedCornerShape(22.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "الجزء ${block.juz}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6B5A3F)
                                )
                                Text(
                                    text = "صفحة ${block.page}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B503B)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = annotated,
                                fontFamily = AmiriFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 2.0f).sp,
                                color = Color(0xFF1E1A14),
                                textAlign = TextAlign.Justify,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Bottom Surah Navigation Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = hasPrevious,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_prev_surah")
                    ) {
                        Text("السورة السابقة")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.FormatSize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${fontSizeSp.toInt()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onNext,
                        enabled = hasNext,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_next_surah")
                    ) {
                        Text("السورة التالية")
                    }
                }
            }
        }
    }
}

private fun stripArabicDiacritics(input: String): String {
    val diacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED]")
    return input
        .replace(diacriticsRegex, "")
        .replace('ٱ', 'ا')
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
}
