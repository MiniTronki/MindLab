package com.mindlab.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mindlab.app.ui.theme.MlBlue
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun MlCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MlBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun MindLabLogo(modifier: Modifier = Modifier, logoSize: Dp = 44.dp) {
    Box(
        modifier = modifier
            .size(logoSize)
            .clip(RoundedCornerShape(logoSize * 0.28f))
            .background(Brush.linearGradient(listOf(Color(0xFF10131C), Color(0xFF1C2140)))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(logoSize * 0.22f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(0f, h * 0.9f)
                lineTo(0f, h * 0.1f)
                lineTo(w * 0.5f, h * 0.6f)
                lineTo(w, h * 0.1f)
                lineTo(w, h * 0.9f)
            }
            drawPath(
                path = path,
                color = MlBlue,
                style = Stroke(width = w * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(color = MlViolet, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.92f))
        }
    }
}
