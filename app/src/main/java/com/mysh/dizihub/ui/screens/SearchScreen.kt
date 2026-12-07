package com.mysh.dizihub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.ui.components.AppGlyph
import com.mysh.dizihub.ui.components.AppIcon
import com.mysh.dizihub.ui.components.EmptyState
import com.mysh.dizihub.ui.components.PosterCard
import com.mysh.dizihub.ui.components.SectionHeader
import com.mysh.dizihub.ui.components.seriesSubtitle
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    container: AppContainer,
    onOpenSeries: (Series) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Series>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        if (query.isBlank()) {
            results = emptyList()
            searched = false
            loading = false
            return@LaunchedEffect
        }
        loading = true
        delay(350)
        results = runCatching { container.content.search(query, 1) }.getOrDefault(emptyList())
        searched = true
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 16.dp)) {
        SectionHeader("البحث", subtitle = "اكتب اسم المسلسل بالعربية أو الإنجليزية")
        SearchBox(query = query, onQueryChange = { query = it })
        Spacer(Modifier.height(10.dp))
        Text(
            when {
                loading -> "جارٍ البحث…"
                searched -> "عدد النتائج: ${results.size}"
                else -> "ابدأ بالكتابة لعرض النتائج"
            },
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().weight(1f)) {
            when {
                searched && results.isEmpty() -> EmptyState(
                    title = "لا توجد نتائج مطابقة",
                    subtitle = "جرّب كلمة بحث أخرى أو تحقّق من الإملاء",
                    icon = AppIcon.SEARCH
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(180.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(results, key = { it.id }) { s ->
                        PosterCard(
                            title = s.title,
                            poster = s.poster,
                            subtitle = seriesSubtitle(s),
                            modifier = Modifier.fillMaxWidth().height(268.dp),
                            onClick = { onOpenSeries(s) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBox(query: String, onQueryChange: (String) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
        cursorBrush = SolidColor(Brand),
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        decorationBox = { innerTextField ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (focused) Color(0x1FFFFFFF) else Color(0x0DFFFFFF))
                    .border(
                        width = 1.5.dp,
                        color = if (focused) Brand else GlassStroke,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppGlyph(AppIcon.SEARCH, tint = Brand, dimension = 18.dp)
                Box(Modifier.weight(1f).padding(start = 12.dp)) {
                    if (query.isEmpty()) {
                        Text(
                            "ابحث عن مسلسل بالاسم…",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextMuted
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}
