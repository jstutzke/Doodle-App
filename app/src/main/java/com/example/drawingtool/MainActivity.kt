package com.example.drawingtool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import com.example.drawingtool.ui.theme.DrawingToolTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.StrokeCap

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CreateCanvas() // creating the canvas
            }
        }
    }
data class Line(
    val start: Offset, // where the line starts
    val end: Offset, // where the line ends
    val color: androidx.compose.ui.graphics.Color = Color.Black, // default color: black
    val strokeWidth: Float = 10f // default width: 10f
)

@Composable
fun CreateCanvas() {
    val lines = remember {
        mutableStateListOf<Line>() // UI is automatically updated
    }
    Canvas(modifier = Modifier
        .fillMaxSize()
        .background(color = Color.White)
        .pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()

                val line = Line(
                    start = change.position - dragAmount,
                    end = change.position
                ) // creates the line with change

                lines.add(line) // saves the line
            }
        }
    ) { lines.forEach { line ->
        drawLine(
            color = line.color,
            start = line.start,
            end = line.end,
            strokeWidth = line.strokeWidth,
            cap = StrokeCap.Round
        ) }
    }
}