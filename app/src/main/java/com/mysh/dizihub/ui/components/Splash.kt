package com.mysh.dizihub.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.BrandDeep
import com.mysh.dizihub.ui.theme.BrandLight
import com.mysh.dizihub.ui.theme.CinematicBackground
import com.mysh.dizihub.ui.theme.TextMuted
import kotlinx.coroutines.delay

/** شاشة بداية سينمائية: الشعار ينبض ثم يظهر الاسم وشريط تحميل رقيق. */
@Composable
fun SplashScreen() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60)
        visible = true
    }
    val scale by animateFloatAsState(if (visible) 1f else 0.82f, tween(700), label = "splashScale")
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(600), label = "splashAlpha")

    CinematicBackground {
        Column(
            Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
                DiziLogo(dimension = 118.dp)
            }
            Box(Modifier.padding(top = 26.dp)) {
                DiziWordmark(fontSize = 38.sp)
            }
            Text(
                "مشاهدة بلا حدود",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(top = 8.dp)
            )
            Box(
                Modifier
                    .padding(top = 34.dp)
                    .width(150.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(BrandDeep, BrandLight, Brand)))
            )
        }
    }
}
