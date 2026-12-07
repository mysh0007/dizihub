package com.mysh.dizihub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.BrandDeep
import com.mysh.dizihub.ui.theme.BrandLight
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary

/** شعار DiziHub مرسوم بالكامل بـ Canvas: مربّع بتدرّج برتقالي + حلقة + مثلّث تشغيل أبيض. */
@Composable
fun DiziLogo(modifier: Modifier = Modifier, dimension: Dp = 46.dp) {
    Canvas(modifier.size(dimension)) {
        val s = size.minDimension
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(BrandDeep, Brand, BrandLight),
                start = Offset.Zero,
                end = Offset(s, s)
            ),
            size = Size(s, s),
            cornerRadius = CornerRadius(s * 0.30f, s * 0.30f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.20f),
            radius = s * 0.34f,
            center = Offset(s / 2f, s / 2f),
            style = Stroke(width = s * 0.055f)
        )
        val tri = Path().apply {
            moveTo(s * 0.42f, s * 0.30f)
            lineTo(s * 0.74f, s * 0.50f)
            lineTo(s * 0.42f, s * 0.70f)
            close()
        }
        drawPath(tri, Color.White)
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = s * 0.055f,
            center = Offset(s * 0.80f, s * 0.20f)
        )
    }
}

/** كلمة DiziHub: Dizi بالأبيض و Hub بالبرتقالي. */
@Composable
fun DiziWordmark(modifier: Modifier = Modifier, fontSize: TextUnit = 28.sp) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = TextPrimary)) { append("Dizi") }
            withStyle(SpanStyle(color = Brand)) { append("Hub") }
        },
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp
        ),
        modifier = modifier
    )
}

@Composable
fun DiziBrandHeader(
    modifier: Modifier = Modifier,
    showTagline: Boolean = true,
    logoSize: Dp = 44.dp,
    stacked: Boolean = false
) {
    if (stacked) {
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            DiziLogo(dimension = logoSize)
            DiziWordmark(fontSize = 22.sp, modifier = Modifier.padding(top = 10.dp))
            if (showTagline) {
                Text(
                    "مشاهدة بلا حدود",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            DiziLogo(dimension = logoSize)
            Column(Modifier.padding(start = 10.dp), verticalArrangement = Arrangement.Center) {
                DiziWordmark(fontSize = 21.sp)
                if (showTagline) {
                    Text(
                        "مشاهدة بلا حدود",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

/** شارة صغيرة بخلفية زجاجية تُستخدم أعلى الشاشات. */
@Composable
fun GlassPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x1FFFFFFF))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
    }
}
