package com.cisc682.ia8doodle

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import com.cisc682.ia8doodle.ui.theme.Ia8doodleTheme
import kotlin.math.roundToInt
import androidx.core.graphics.createBitmap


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
    val width = 100;
    val height = 100;
    fun index(x: Int, y: Int): Int {
        return x + y * width
    }

    var bsize by rememberSaveable { mutableStateOf(3F) }
//    val bitmap = rememberSaveable { createBitmap(width, height).apply { eraseColor(Color.White.toArgb()) }}
//    val image = remember(bitmap) { bitmap.asImageBitmap() }
    val canvas = rememberSaveable {
        mutableStateListOf(*Array(width * height) { Color.White })
    }
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Row {
                Slider(
                    value = bsize,
                    steps = 3,
                    onValueChange = { v -> bsize = v },
                    valueRange = 1f..9f
                )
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
                                    for (position in positions) {
                                        val offset = (bsize / 2).toInt()
                                        val x = (position.x / size.width * width).roundToInt();
                                        val y = (position.y / size.height * height).roundToInt();
                                        if (offset == 0) {
                                            canvas[index(x, y)] =
                                                Color.Red
                                        } else {
                                            for (oX in -offset..offset) {
                                                for (oY in -offset..offset) {
                                                    canvas[index(x + oX, y + oY)] = Color.Red
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            ) {
                val pxW = size.width / width;
                val pxH = size.height / height;
                for (x in 0..<width) {
                    for (y in 0..<height) {
                        val color = canvas[index(x, y)]
                        drawRect(
                            color = color,
                            size = Size(pxW, pxH),
                            topLeft = Offset(x * pxW, y * pxH),
                        )
                    }
                }
            }
        }
    }
}