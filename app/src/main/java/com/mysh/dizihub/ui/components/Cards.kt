package com.mysh.dizihub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.BrandLight
import com.mysh.dizihub.ui.theme.OnBrand
import com.mysh.dizihub.ui.theme.TextPrimary
import com.mysh.dizihub.ui.theme.TextSecondary

/** بطاقة بوستر سينمائية: الصورة تملأ البطاقة، تدرّج داكن أسفلها للعنوان. */
@Composable
fun PosterCard(
    title: String,
    poster: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    progress: Float? = null,
    badge: String? = null,
    onClick: () -> Unit
) {
    FocusableCard(modifier = modifier, onClick = onClick) { _ ->
        Box(Modifier.fillMaxSize()) {
            PosterImage(poster, Modifier.fillMaxSize())
            PosterScrim(Modifier.fillMaxSize())
            if (badge != null) {
                Badge(badge, Modifier.align(Alignment.TopStart).padding(8.dp))
            }
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }
            if (progress != null && progress > 0f) {
                ProgressLine(progress, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

/** شريط تقدّم رقيق بتدرّج برتقالي. */
@Composable
fun ProgressLine(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(Color(0x4D000000))
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(Brush.horizontalGradient(listOf(BrandLight, Brand)))
        )
    }
}

/** بطاقة حلقة أفقية 16:9 مع شارة رقم الحلقة. */
@Composable
fun EpisodeCard(
    episode: Episode,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    onClick: () -> Unit
) {
    FocusableCard(modifier = modifier, onClick = onClick) { _ ->
        Box(Modifier.fillMaxSize()) {
            PosterImage(episode.poster, Modifier.fillMaxSize())
            PosterScrim(Modifier.fillMaxSize())
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brand)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    "الحلقة ${episode.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnBrand
                )
            }
            PlayBubble(Modifier.align(Alignment.Center))
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    episode.seriesTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    episode.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progress != null && progress > 0f) {
                ProgressLine(progress, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

/** بطاقة أفقية عريضة (متابعة المشاهدة) بصورة يمين والنص يسارًا. */
@Composable
fun ContinueCard(
    title: String,
    subtitle: String,
    poster: String,
    progress: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FocusableCard(modifier = modifier, shape = RoundedCornerShape(16.dp), onClick = onClick) { _ ->
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.width(150.dp).fillMaxHeight()) {
                PosterImage(poster, Modifier.fillMaxSize(), RoundedCornerShape(16.dp))
                PosterScrim(Modifier.fillMaxSize())
                PlayBubble(Modifier.align(Alignment.Center))
            }
            Column(
                Modifier.weight(1f).padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Box(Modifier.padding(top = 10.dp).fillMaxWidth()) {
                    ProgressLine(progress)
                }
            }
        }
    }
}

@Composable
fun PlayBubble(modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(38.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xB3000000)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Icon(
            painter = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_media_play),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.width(18.dp).height(18.dp)
        )
    }
}
