package com.example.gameoflife

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gameoflife.ui.theme.GameOfLifeTheme
import kotlinx.coroutines.delay
import kotlin.collections.get

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameOfLifeTheme {
                GameOfLife()
            }
        }
    }
}

@Composable
fun GameOfLife() {
    var playing by remember { mutableStateOf(false) }
    val height = 75
    val width = 38

    val life = remember { GameOfLife(height, width) }
    var startGameState = remember {
        Array(height) {
            IntArray(width)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .windowInsetsPadding(WindowInsets.navigationBars),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            TextButton(
                onClick = {
                    if (!playing) { life.cells.copyArrayIntoDst(startGameState) }
                    playing = !playing
                },
            ) {
                Text(
                    text = (
                            if (!playing) {
                                "|>"
                            } else {
                                "||"
                            }
                            ),
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 9.sp
                )
            }

            TextButton(
                onClick = {
                    startGameState.copyArrayIntoDst(life.cells)
                },
            ) {
                Text(
                    text = "<--",
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 9.sp
                )
            }
        }
        if (!playing) {
            GameMenu(height, width, life)
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                for (i in 0 until height) {
                    for (j in 0 until width) {
                        if (life.cells[i][j].intValue == 1) {
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(j * 27f, i * 27f), // Was using 10f as size
                                size = Size(27f, 27f)
                            )
                        }
                    }
                }
            }
        }

        LaunchedEffect(playing) {
            while (playing) {
                life.createNextGeneration()
                delay(50)
            }
        }
    }
}

@Composable
fun GameMenu(height: Int, width: Int, life: GameOfLife) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        for (i in 0 until height) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10f.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                for (j in 0 until width) {
                    Canvas(
                        modifier = Modifier
                            .size(10f.dp)
                            .clickable {
                                if (life.cells[i][j].intValue == 0) {
                                    life.cells[i][j].intValue = 1
                                } else {
                                    life.cells[i][j].intValue = 0
                                }
                            }
                    ) {
                        drawRect(
                            color = Color.White,
                            topLeft = Offset(0f, 0f),
                            style = (
                                    if (life.cells[i][j].intValue == 0) {
                                        Stroke(0f)
                                    } else {
                                        Fill
                                    }
                                    )
                        )
                    }
                }
            }
        }
    }
}

fun Array<Array<MutableIntState>>.copyArrayIntoDst(dst: Array<IntArray>) {
    for (i in 0 until this.size) {
        for (j in 0 until this[i].size) {
            dst[i][j] = this[i][j].intValue
        }
    }
}

fun Array<IntArray>.copyArrayIntoDst(dst: Array<Array<MutableIntState>>) {
    for (i in 0 until this.size) {
        for (j in 0 until this[i].size) {
            dst[i][j].intValue = this[i][j]
        }
    }
}