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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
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

    // Setup the basic tool parameters
    var brushSize by rememberSaveable { mutableIntStateOf(5) }
    var brushColor by remember { mutableStateOf(CanvasColor.Black) }
    var backgroundColor by remember { mutableStateOf(CanvasColor.White) }
    var erasing by rememberSaveable { mutableStateOf(false) }
    var brushPosition by remember { mutableStateOf<Offset?>(null) }
    // The image is stored in a bitmap for optimization
    val bitmap =
        rememberSaveable { createBitmap(width, height).apply { eraseColor(Color.White.toArgb()) } }
    // A counter that increases when an action is taken
    var actionCount by remember { mutableIntStateOf(0) }
    // Render the bitmap to an image for the canvas when an action is taken
    val image = remember(actionCount) { bitmap.asImageBitmap() }
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Brush size
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Slider(
                    modifier = Modifier.fillMaxWidth(0.8f),
                    value = brushSize.toFloat(),
                    steps = 50,
                    onValueChange = { v -> brushSize = v.roundToInt() },
                    valueRange = 1f..50f
                )
                Text(text = "Size $brushSize")
            }
            // Main toolbar
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth().apply {
                        if (erasing) alpha(0.5f)
                    },
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColorPicker(
                    onColorSelected = { brushColor = it; erasing = false },
                    modifier = Modifier.weight(1f),
                    currentColor = brushColor
                )
                Button(
                    onClick = {
                        erasing = !erasing
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (erasing) Color.Red else Color.Unspecified,
                        contentColor = if (erasing) Color.Black else Color.Unspecified
                    )
                ) {
                    Text("Eraser")
                }
                IconButton(onClick = {
                    bitmap.eraseColor(Color.White.toArgb())
                    actionCount++
                }) {
                    Icon(Icons.Default.Delete, "Clear Canvas")
                }
            }
            // Money shot
            Canvas(
                modifier = Modifier
                    .aspectRatio(width.toFloat() / height.toFloat())
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            while (true) {
                                var previousPosition: Offset? = null
                                // Get the gestures that have recently happened
                                val event = awaitPointerEvent()
                                event.changes.forEach {
                                    // Consume the event
                                    it.consume()
                                    if (!it.previousPressed) {
                                        // Clear the previous position if this is a new stroke
                                        previousPosition = null
                                        // Take a snapshot for undo
                                        // TODO
                                    }
                                    // Create a list with the current and historical changes
                                    val positions = mutableListOf(
                                        it.position,
                                        *it.historical.map { e -> e.position }.toTypedArray()
                                    )
                                    // Calculate the brush parameters
                                    val radius = brushSize.coerceAtLeast(1)
                                    val rSquared = radius * radius // for making the brush a circle
                                    val rHalf = radius / 2 // for checking gaps
                                    for (position in positions) {
                                        // Convert the absolute pixel values to the canvas scale
                                        val x = (position.x / size.width * width).roundToInt()
                                        val y = (position.y / size.height * height).roundToInt()
                                        // TODO bridge gaps
                                        // Draw the blob
                                        for (oX in -radius..radius) {
                                            val pX = x + oX
                                            // Horizontal bounds check
                                            if (pX !in 0 until width) continue

                                            for (oY in -radius..radius) {
                                                val pY = y + oY
                                                // Vertical bounds check
                                                if (pY !in 0 until height) continue
                                                // Make the brush a circle
                                                if (oX * oX + oY * oY <= rSquared) {
                                                    // Set the bitmap depending on the mode
                                                    bitmap[pX, pY] =
                                                        if (erasing)
                                                            backgroundColor.color.toArgb()
                                                        else
                                                            brushColor.color.toArgb()
                                                }
                                            }
                                        }
                                        // Save this as the previous position
                                        previousPosition = position
                                        // Update the action counter to rerender
                                        actionCount++
                                        // update the brush position
                                        brushPosition = if (it.pressed) {
                                            // current position if we're still pressing
                                            it.position
                                        } else {
                                            // unset it if we're not
                                            null
                                        }

                                    }
                                }
                            }
                        }
                    }
            ) {
                drawImage(image, dstSize = size.toIntSize())
                brushPosition?.let {
                    drawCircle(
                        Color.Black,
                        radius = brushSize.toFloat() * 2,
                        center = it,
                        style = Stroke(width = (brushSize / 10f).coerceAtLeast(1f))
                    )
                }
            }
        }
    }
}

@Composable
fun ColorPicker(
    onColorSelected: (CanvasColor) -> Unit,
    modifier: Modifier = Modifier,
    currentColor: CanvasColor? = null
) {
    Row(
        modifier = modifier
            .dropShadow(RoundedCornerShape(10.dp), Shadow(radius = 1.dp, color = Color.LightGray))
            .padding(10.dp, 4.dp)
            .aspectRatio(CanvasColor.entries.size / 1.1f),
        horizontalArrangement = Arrangement.spacedBy(
            0.dp,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CanvasColor.entries.forEach { c ->
            Button(
                shape = AbsoluteCutCornerShape(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.color),
                onClick = { onColorSelected(c) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(
                        if (currentColor != null && currentColor.name != c.name)
                            0.8f
                        else
                            1f
                    ),
            ) { }
        }
    }
}

enum class CanvasColor(val color: Color) {
    Black(Color.Black),
    Gray(Color.Gray),
    White(Color.White),
    Red(Color.Red),
    Green(Color.Green),
    Blue(Color.Blue),
    Yellow(Color.Yellow),
    Cyan(Color.Cyan),
    Magenta(Color.Magenta)
}