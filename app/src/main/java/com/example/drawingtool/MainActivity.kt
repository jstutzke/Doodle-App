package com.example.drawingtool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import com.example.drawingtool.ui.theme.DrawingToolTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Slider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.material3.Button
import androidx.compose.ui.Alignment
import androidx.compose.material3.ButtonDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrawingToolTheme() {
                DrawingApp()
                }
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
fun CreateCanvas(lines: MutableList<Line>,
                 modifier: Modifier = Modifier,
                 brushSize: Float = 10f,
                 brushColor: Color = Color.Black) {

    val currentBrushSize by rememberUpdatedState(brushSize)

    val currentBrushColor by rememberUpdatedState(brushColor)

    Canvas(modifier = modifier
        .background(Color.White)
        .pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()

                val line = Line(
                    start = change.position - dragAmount,
                    end = change.position,
                    strokeWidth = currentBrushSize,
                    color = currentBrushColor
                ) // creates the line with selected changes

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
        ) } // line is physically drawn
    }
}

@Preview
@Composable
fun DrawingApp() {
    var brushSize by remember {mutableStateOf(10f)}
    // brush size updates based on input

    var brushColor by remember {mutableStateOf(Color.Black)}
    // brush color updates based on input
    val lines = remember {
        mutableStateListOf<Line>() // UI is automatically updated
    }

    var colors = listOf(
        Color.Black,
        Color.Red,
        Color.Cyan,
        Color.Green,
        Color.Magenta
    ) // list of potential colors


    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        CreateCanvas(
            lines = lines,
            brushSize = brushSize,
            brushColor = brushColor,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White)
        ) // canvas setup

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(141,85,36))
                .padding(16.dp)
        ) { // background of the tool panel
            Text(
                text = "Brush Size: ${brushSize.toInt()}",
                color = Color.White
            ) // brush size label

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Slider(
                    value = brushSize,
                    onValueChange = { brushSize = it },
                    valueRange = 1f..50f,
                    modifier = Modifier.weight(1f)
                ) // slider to change brush size

                Button(
                    onClick = {
                        lines.clear()
                    },
                    modifier = Modifier.padding(start = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.LightGray,
                        contentColor = Color.Black
                )) {
                    Text("Clear")
                } // clear button to reset the canvas
            }

            Text(
                text = "Brush Color",
                color = Color.White
            ) // brush color label

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) { // colors listed in a row
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(color, CircleShape)
                            .border(
                                width = if (brushColor == color) 3.dp else 1.dp,
                                color = if (brushColor == color) brushColor else Color.Black,
                                shape = CircleShape
                            )
                            .clickable {
                                brushColor = color
                            }
                    )
                } // each color gets a button
            } // the above lists out the available brush colors
        }
    }
}