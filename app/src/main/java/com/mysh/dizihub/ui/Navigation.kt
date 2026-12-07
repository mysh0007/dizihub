package com.mysh.dizihub.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mysh.dizihub.BuildConfig
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.ui.components.AppIcon
import com.mysh.dizihub.ui.components.DividerLine
import com.mysh.dizihub.ui.components.DiziLogo
import com.mysh.dizihub.ui.components.DiziWordmark
import com.mysh.dizihub.ui.components.NavItem
import com.mysh.dizihub.ui.screens.PlayerRequest
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.TextMuted

enum class Destination(val label: String, val icon: AppIcon) {
    HOME("الرئيسية", AppIcon.HOME),
    LATEST("أحدث الحلقات", AppIcon.LATEST),
    SERIES("المسلسلات", AppIcon.SERIES),
    FAVORITES("المفضلة", AppIcon.FAVORITE),
    CONTINUE("متابعة المشاهدة", AppIcon.HISTORY),
    SEARCH("البحث", AppIcon.SEARCH),
    SETTINGS("الإعدادات", AppIcon.SETTINGS)
}

sealed interface Screen {
    data object Main : Screen
    data class Detail(val series: Series) : Screen
    data class Player(val request: PlayerRequest) : Screen
}

data class PendingResume(
    val series: Series,
    val episodes: List<Episode>,
    val index: Int,
    val positionMs: Long
)

/** شريط تنقّل جانبي زجاجي قابل للطيّ مع مؤشّر نشِط برتقالي. */
@Composable
fun Sidebar(
    selected: Destination,
    onSelect: (Destination) -> Unit,
    collapsed: Boolean = false,
    onToggle: () -> Unit = {}
) {
    val width by animateDpAsState(
        targetValue = if (collapsed) 96.dp else 248.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "railWidth"
    )

    Box(
        Modifier
            .fillMaxHeight()
            .width(width)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xF20A101C), Color(0xE60C1424))
                )
            )
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(1.dp)
                .align(Alignment.CenterStart)
                .background(GlassStroke)
        )
        Column(
            Modifier
                .fillMaxHeight()
                .padding(horizontal = if (collapsed) 12.dp else 14.dp, vertical = 18.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggle)
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start
            ) {
                DiziLogo(dimension = if (collapsed) 40.dp else 36.dp)
                if (!collapsed) {
                    Column(Modifier.padding(start = 10.dp)) {
                        DiziWordmark(fontSize = 20.sp)
                        Text(
                            "مشاهدة بلا حدود",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            DividerLine(Modifier.padding(vertical = 14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Destination.entries.forEach { d ->
                    NavItem(
                        label = d.label,
                        selected = selected == d,
                        onClick = { onSelect(d) },
                        icon = d.icon,
                        showLabel = !collapsed
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            if (!collapsed) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(GlassStroke)
                )
                Text(
                    "الإصدار ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 12.dp, start = 4.dp)
                )
            }
        }
    }
}
