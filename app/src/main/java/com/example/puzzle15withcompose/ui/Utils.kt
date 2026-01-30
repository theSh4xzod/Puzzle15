package com.example.puzzle15withcompose.ui


import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

object Utils {

    val spaceOfBetweenCells = 8.dp
    val textSizeOfNumberInCell = 24.sp

    const val TEXT_CONGRATULATIONS = "\nCongratulations\nYou are won!\n\nAre you ready to play again?\n"

    private var isCellMoved = false

    fun fillList(puzzleState: MutableList<String>, n: Int): MutableList<String> {
        puzzleState.clear()
        repeat(n * n) { puzzleState.add("${it + 1}") }
        puzzleState[puzzleState.size - 1] = ""
        return solvabilityPuzzle(puzzleState)
    }

    fun swapCell(puzzleState: MutableList<String>, index: Int): MutableList<String> {
        val n: Int = sqrt(puzzleState.size.toDouble()).toInt()
        val emptyIndex = puzzleState.indexOf("")
        if ((index - 1 == emptyIndex && index % n != 0) ||
            (index + 1 == emptyIndex && (index + 1) % n != 0) ||
            index - n == emptyIndex ||
            index + n == emptyIndex) {
            puzzleState[index] = puzzleState[emptyIndex].also {
                puzzleState[emptyIndex] = puzzleState[index]
            }
            isCellMoved = true
        } else isCellMoved = false
        return puzzleState
    }

    fun checkWin(puzzleState: MutableList<String>): Boolean {
        val n: Int = sqrt(puzzleState.size.toDouble()).toInt()
        for (i in 0 until n * n - 1) {
            if (puzzleState[i] != (i + 1).toString()) return false
        }
        return true
    }

    fun countMoves(moves: Int) = if (isCellMoved) moves + 1 else moves

    fun formatTimer(timer: Int) : String {
        val minutes = timer / 60
        val seconds = timer % 60
        val formattedTimer = if (minutes < 10) {
            if (seconds < 10) "0$minutes:0$seconds" else "0$minutes:$seconds"
        } else {
            if (seconds < 10) "$minutes:0$seconds" else "$minutes:$seconds"
        }
        return formattedTimer
    }

    private fun solvabilityPuzzle(puzzleState: MutableList<String>): MutableList<String> {
        puzzleState.shuffle()
        while (!isSolvable(puzzleState)) puzzleState.shuffle()
        return puzzleState
    }

    private fun isSolvable(puzzleState: MutableList<String>): Boolean {
        val n: Int = sqrt(puzzleState.size.toDouble()).toInt()
        val inversionCount = getInversionCount(puzzleState)
        if (n % 2 == 1) {
            return inversionCount % 2 == 0
        } else {
            val emptyCellPosition = getEmptyCellPosition(puzzleState)
            return if (emptyCellPosition % 2 == 1) {
                inversionCount % 2 == 0
            } else {
                inversionCount % 2 == 1
            }
        }
    }

    private fun getInversionCount(puzzleState: List<String>): Int {
        var inversionCount = 0
        for (i in 0 until puzzleState.size - 1) {
            for (j in i + 1 until puzzleState.size) {
                if (puzzleState[i].isEmpty()) break
                if (puzzleState[j].isNotEmpty() && puzzleState[i].toInt() > puzzleState[j].toInt()) {
                    inversionCount++
                }
            }
        }
        return inversionCount
    }

    private fun getEmptyCellPosition(puzzleState: List<String>): Int {
        val emptyIndex = puzzleState.indexOf("")
        val n: Int = sqrt(puzzleState.size.toDouble()).toInt()
        var emptyPosition = n
        for (i in 0 until puzzleState.size step n) {
            if (emptyIndex in i until i + n) return emptyPosition
            emptyPosition--
        }
        return emptyPosition
    }

}
