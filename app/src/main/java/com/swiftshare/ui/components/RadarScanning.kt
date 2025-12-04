package com.swiftshare.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.swiftshare.ui.theme.AccentBlue
import com.swiftshare.ui.theme.AccentPurple

@Composable
fun RadarScanning(
    modifier: Modifier = Modifier,
    isScanning: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeating(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeating(
            animation = tween(2000, easing = EaseOut),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale1"
    )
    
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeating(
            animation = tween(2000, easing = EaseOut, delayMillis = 666),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale2"
    )
    
    val scale3 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeating(
            animation = tween(2000, easing = EaseOut, delayMillis = 1333),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale3"
    )
    
    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isScanning) {
            // Ripple circles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = size.center
                val maxRadius = size.minDimension / 2
                
                // Draw ripple 1
                drawCircle(
                    color = AccentBlue.copy(alpha = (1f - scale1) * 0.5f),
                    radius = maxRadius * scale1,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // Draw ripple 2
                drawCircle(
                    color = AccentPurple.copy(alpha = (1f - scale2) * 0.5f),
                    radius = maxRadius * scale2,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // Draw ripple 3
                drawCircle(
                    color = AccentBlue.copy(alpha = (1f - scale3) * 0.5f),
                    radius = maxRadius * scale3,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
