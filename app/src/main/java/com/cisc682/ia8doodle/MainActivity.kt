package com.cisc682.ia8doodle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toIntSize
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.cisc682.ia8doodle.ui.theme.Ia8doodleTheme
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Ia8doodleTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val width = 600
    val height = 600

    var brushSize by rememberSaveable { mutableFloatStateOf(3f) }
    val bitmap =
        rememberSaveable { createBitmap(width, height).apply { eraseColor(Color.White.toArgb()) } }
    var version by remember { mutableIntStateOf(0) }
    val image = remember(version) { bitmap.asImageBitmap() }
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Slider(
                    modifier = Modifier.fillMaxWidth(0.8f),
                    value = brushSize,
                    steps = 50,
                    onValueChange = { v -> brushSize = v },
                    valueRange = 1f..50f
                )
                Text(text = "Size ${brushSize.roundToInt()}")
            }
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

            }
            Canvas(
                modifier = Modifier
                    .aspectRatio(width.toFloat() / height.toFloat())
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach {
                                    it.consume()
                                    val positions = mutableListOf(
                                        it.position,
                                        *it.historical.map { e -> e.position }.toTypedArray()
                                    )
                                    val radius = (brushSize / 2).roundToInt().coerceAtLeast(1)
                                    val rSquared = radius * radius
                                    for (position in positions) {
                                        val x = (position.x / size.width * width).roundToInt()
                                        val y = (position.y / size.height * height).roundToInt()
                                        for (oX in -radius..radius) {
                                            val pX = x + oX
                                            if (pX !in 0 until width) continue
                                            
                                            for (oY in -radius..radius) {
                                                val pY = y + oY
                                                if (pY !in 0 until height) continue
                                                if (oX * oX + oY * oY <= rSquared) {
                                                    bitmap[pX, pY] = Color.Red.toArgb()
                                                }
                                            }
                                        }
                                    }
                                    version++
                                }
                            }
                        }
                    }
            ) {
                drawImage(image, dstSize = size.toIntSize())
            }
        }
    }
}