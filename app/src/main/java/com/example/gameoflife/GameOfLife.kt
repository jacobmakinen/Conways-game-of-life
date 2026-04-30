package com.example.gameoflife

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class GameOfLife(
    private val height: Int,
    private val width: Int,
) {
    // Rules:
    // A neighbour can be diagonal
    // Dead cell with 3 alive neighbours -> alive
    // Alive cell with < 2 alive neighbours -> dead
    // Alive cell with > 3 neighbours -> dead
    // Alive cell with 2 | 3 alive neighbours -> alive
    var cells by mutableStateOf(
        Array(height) {
            Array(width) {
                mutableIntStateOf(0)
            }
        }
    )

    init {
        // Cross:
        // - # -
        // - # -
        // - # -
//        cells[25][15].intValue = 1
//        cells[26][15].intValue = 1
//        cells[27][15].intValue = 1

        // Glider:
        // - # -
        // - - #
        // # # #
//        cells[25][14].intValue = 1
//        cells[26][15].intValue = 1
//        cells[27][13].intValue = 1
//        cells[27][14].intValue = 1
//        cells[27][15].intValue = 1

        // Random
//        cells[25][13].intValue = 1
//        cells[25][14].intValue = 1
//        cells[25][15].intValue = 1
//        cells[26][16].intValue = 1
//        cells[26][17].intValue = 1
//        cells[27][16].intValue = 1
//        cells[28][16].intValue = 1
//        cells[29][17].intValue = 1
//        cells[29][18].intValue = 1
//        cells[29][19].intValue = 1
//        cells[29][20].intValue = 1
//        cells[29][21].intValue = 1
//        cells[29][22].intValue = 1
//        cells[30][23].intValue = 1
//        cells[31][16].intValue = 1
//        cells[32][16].intValue = 1
//        cells[33][16].intValue = 1
//        cells[34][16].intValue = 1
//        cells[35][16].intValue = 1
    }

    fun createNextGeneration() {
        val tmpCells = Array(height) { IntArray(width) }
        for (i in 0 until height) {
            for (j in 0 until width) {
                // Check life
                if (cells[i][j].intValue == 1) {
                    if (
                        // Overpopulation
                        checkNeighbours(i, j) { neighbours ->
                            neighbours > 3
                        }
                        ||
                        // Underpopulation
                        checkNeighbours(i, j) { neighbours ->
                            neighbours < 2
                        }
                    ) {
                        tmpCells[i][j] = 0
                    } else {
                        tmpCells[i][j] = 1
                    }
                } else {
                    if (
                        // Birth
                        checkNeighbours(i, j) { neighbours ->
                            neighbours == 3
                        }
                    ) { tmpCells[i][j] = 1 }
                }
            }
        }
        for (i in 0 until height) {
            for (j in 0 until width) {
                cells[i][j].intValue = tmpCells[i][j]
            }
        }
    }

    private fun checkNeighbours(row: Int, column: Int, check: Function1<Int, Boolean>): Boolean {
        var aliveNeighbours = 0

        for (i in 0..7) {
            // Position
            // 0 1 2
            // 3 x 4
            // 5 6 7
            try {
                when (i) {
                    0 -> if (cells[row - 1][column - 1].intValue == 1) {
                        aliveNeighbours++
                    }

                    1 -> if (cells[row - 1][column].intValue == 1) {
                        aliveNeighbours++
                    }

                    2 -> if (cells[row - 1][column + 1].intValue == 1) {
                        aliveNeighbours++
                    }

                    3 -> if (cells[row][column - 1].intValue == 1) {
                        aliveNeighbours++
                    }

                    4 -> if (cells[row][column + 1].intValue == 1) {
                        aliveNeighbours++
                    }

                    5 -> if (cells[row + 1][column - 1].intValue == 1) {
                        aliveNeighbours++
                    }

                    6 -> if (cells[row + 1][column].intValue == 1) {
                        aliveNeighbours++
                    }

                    7 -> if (cells[row + 1][column + 1].intValue == 1) {
                        aliveNeighbours++
                    }
                }
            } catch (_: Exception) {  }
        }

        return check(aliveNeighbours)
    }
}