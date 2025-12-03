package com.cisc682.ia8doodle

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.collection.intListOf
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.util.fastForEachIndexed
import com.cisc682.ia8doodle.ui.theme.Ia8doodleTheme
import kotlin.math.roundToInt
import kotlin.random.Random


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

    var bsize by rememberSaveable { mutableFloatStateOf(1F) }
    var canvas by rememberSaveable {
        mutableStateOf(List(width * height) { Color.White })
    }
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Row {
                Button(onClick = {
                    val newCanvas = canvas.toMutableList()
                    newCanvas[index(Random.nextInt(width), Random.nextInt(height))] =
                        Color(Random.nextInt(0xFFFFFF))
                    canvas = newCanvas
                }) {
                    Text("Tool")
                }
            }
            Canvas(
                modifier = Modifier
                    .aspectRatio(width.toFloat() / height.toFloat())
                    .fillMaxSize().pointerInput(Unit) {
                        awaitEachGesture {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach {
                                    it.consume()
                                    val newCanvas = canvas.toMutableList()
                                    val positions = mutableListOf(it.position, *it.historical.map { e -> e.position }.toTypedArray())
                                    for (position in positions) {
                                        val x = position.x / size.width * width;
                                        val y = position.y / size.height * height;
                                        newCanvas[index(x.roundToInt(), y.roundToInt())] = Color.Red
                                    }
                                    canvas = newCanvas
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