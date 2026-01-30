package com.example.puzzle15withcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import com.example.puzzle15withcompose.ui.Utils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PuzzleUI()
        }
    }
}

@Composable
fun PuzzleUI() {

    val timer = remember { mutableIntStateOf(0) }
    val isTimerRunning = remember { mutableStateOf(true) }
    val formattedTimerText = remember { mutableStateOf(Utils.formatTimer(timer.intValue)) }

    LaunchedEffect(isTimerRunning.value) {
        if (isTimerRunning.value) {
            while (true) {
                delay(1000)
                timer.intValue++
                formattedTimerText.value = Utils.formatTimer(timer.intValue)
            }
        }
    }

    val isWin = remember { mutableStateOf(false) }
    val isVisible = remember { mutableStateOf(true) }
    val moves = remember { mutableIntStateOf(0) }
    val movesText = remember { mutableStateOf("Moves: ${moves.intValue}") }
    val n = remember { mutableIntStateOf(3) }
    val color = remember { mutableStateOf(Color.Gray) }
    val puzzleState = remember {
        mutableStateListOf<String>().apply {
            Utils.fillList(this, n.intValue)
        }
    }

    val scope = rememberCoroutineScope()

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f)
                .background(Color.LightGray)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.Transparent)
                        .padding(Utils.spaceOfBetweenCells),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = movesText.value,
                        style = TextStyle(
                            color = Color.White,
                            fontSize = Utils.textSizeOfNumberInCell
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(Utils.spaceOfBetweenCells)
                            .background(Color.Gray)
                    )
                    Text(
                        text = formattedTimerText.value,
                        style = TextStyle(
                            color = Color.White,
                            fontSize = Utils.textSizeOfNumberInCell
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(Utils.spaceOfBetweenCells)
                            .background(Color.Gray)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(n.intValue),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f)
                    .background(Color.DarkGray),
                horizontalArrangement = Arrangement.spacedBy(Utils.spaceOfBetweenCells),
                verticalArrangement = Arrangement.spacedBy(Utils.spaceOfBetweenCells),
                userScrollEnabled = false,
                contentPadding = PaddingValues(Utils.spaceOfBetweenCells)
            ) {
                items(puzzleState.size) { index ->
                    val offsetX = remember { Animatable(0f) }
                    val offsetY = remember { Animatable(0f) }

                    color.value = if (puzzleState[index].isEmpty()) Color.Transparent else Color.Gray

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(offsetX.value.toInt(), offsetY.value.toInt()) }
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(color.value)
                            .pointerInput(Unit) {

                                var isCorrectDirection = false

                                detectDragGestures(
                                    onDrag = { change, dragAmount ->

                                        val emptyIndex = puzzleState.indexOf("")
                                        val emptyRow = emptyIndex / n.intValue
                                        val emptyCol = emptyIndex % n.intValue

                                        val row = index / n.intValue
                                        val col = index % n.intValue

                                        change.consume()

                                        if (row == emptyRow && col - emptyCol == -1 &&
                                            offsetX.value + dragAmount.x > 0) {
                                            isCorrectDirection = true
                                            scope.launch { offsetX.snapTo(offsetX.value + dragAmount.x) }
                                        }
                                        else if (row == emptyRow && col - emptyCol == 1 &&
                                            offsetX.value + dragAmount.x < 0) {
                                            isCorrectDirection = true
                                            scope.launch { offsetX.snapTo(offsetX.value + dragAmount.x) }
                                        }
                                        else if (col == emptyCol && row - emptyRow == -1 &&
                                            offsetY.value + dragAmount.y > 0) {
                                            isCorrectDirection = true
                                            scope.launch { offsetY.snapTo(offsetY.value + dragAmount.y) }
                                        }
                                        else if (col == emptyCol && row - emptyRow == 1 &&
                                            offsetY.value + dragAmount.y < 0    ) {
                                            isCorrectDirection = true
                                            scope.launch { offsetY.snapTo(offsetY.value + dragAmount.y) }
                                        }
                                        else isCorrectDirection = false

                                    },
                                    onDragEnd = {
                                        if (isCorrectDirection) {
                                            Utils.swapCell(puzzleState, index)
                                            isWin.value = Utils.checkWin(puzzleState)
                                            moves.intValue = Utils.countMoves(moves.intValue)
                                            movesText.value = "Moves: ${moves.intValue}"
                                            scope.launch {
                                                offsetX.animateTo(0f)
                                                offsetY.animateTo(0f)
                                            }
                                        }
                                        else {
                                            scope.launch {
                                                offsetX.animateTo(0f)
                                                offsetY.animateTo(0f)
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = puzzleState[index],
                            style = TextStyle(
                                color = Color.White, fontSize = Utils.textSizeOfNumberInCell
                            ),
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.LightGray)
                .padding(Utils.spaceOfBetweenCells),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (isWin.value) {
                isTimerRunning.value = false
                isVisible.value = false
                Text(
                    text = Utils.TEXT_CONGRATULATIONS,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = Utils.textSizeOfNumberInCell,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Yes",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = Utils.textSizeOfNumberInCell,
                            textAlign = TextAlign.Center
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .background(Color.DarkGray)
                            .padding(Utils.spaceOfBetweenCells)
                            .clickable {
                                moves.intValue = 0
                                movesText.value = "Moves: ${moves.intValue}"
                                timer.intValue = 0
                                formattedTimerText.value = Utils.formatTimer(timer.intValue)
                                isTimerRunning.value = true
                                n.intValue++
                                Utils.fillList(puzzleState, n.intValue)
                                isWin.value = false
                                isVisible.value = true
                            }
                    )
                }
            }
        }
    }

}
