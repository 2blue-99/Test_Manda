package com.blue.test_manda

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.blue.test_manda.ui.theme.Test_MandaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Test_MandaTheme {
                MandaScreen()
            }
        }
    }
}

enum class MandaGestureState {
    Left, Right, Up, Down, ZoomOut
}

class MandalartState(
    private val scope: CoroutineScope
) {
    var currentPosition by mutableIntStateOf(-1)
    var mandaSize by mutableStateOf(Size.Zero)
    var isZoom by mutableStateOf(false)
    var direction by mutableStateOf(MandaGestureState.Down)

    private val _scale = Animatable(1f)
    val scale: Float get() = _scale.value

    private val _translationX = Animatable(0f)
    val translationX: Float get() = _translationX.value

    private val _translationY = Animatable(0f)
    val translationY: Float get() = _translationY.value

    private val springSpec = spring<Float>(
        dampingRatio = 0.8f,
        stiffness = 1600f
    )
    val gestureAccuracy = 100f

    var offsetX by mutableFloatStateOf(0f)
    var offsetY by mutableFloatStateOf(0f)

    fun zoomTo(index: Int) {
        isZoom = true
        currentPosition = index
        val targetX = (1 - (index % 3)) * mandaSize.width
        val targetY = (1 - (index / 3)) * mandaSize.height

        scope.launch {
            launch { _scale.animateTo(3f, springSpec) }
            launch { _translationX.animateTo(targetX, springSpec) }
            launch { _translationY.animateTo(targetY, springSpec) }
        }
    }

    fun dragStart(dragAmount: Offset) {
        val (x, y) = dragAmount
        if (abs(x) > abs(y)) {
            when {
                x > 0 -> {
                    offsetX += x
                    direction = MandaGestureState.Left
                }

                x < 0 -> {
                    offsetX += x
                    direction = MandaGestureState.Right
                }
            }
        } else {
            when {
                y > 0 -> {
                    offsetY += y
                    direction = MandaGestureState.Up
                }

                y < 0 -> {
                    offsetY += y
                    direction = MandaGestureState.Down
                }
            }
        }

        Log.e("TAG", "dragStart: $direction / offsetX : $offsetX / offsetY : $offsetY", )
    }

    fun dragEnd() {
        scope.launch {
            when (direction) {
                MandaGestureState.Left -> {
                    if (offsetX > gestureAccuracy && translationX < mandaSize.width) {
                        _translationX.animateTo(translationX + mandaSize.width, springSpec)
                        currentPosition -= 1
                    }
                }

                MandaGestureState.Right -> {
                    if (offsetX < -gestureAccuracy && translationX > -mandaSize.width) {
                        _translationX.animateTo(translationX - mandaSize.width, springSpec)
                        currentPosition += 1
                    }
                }

                MandaGestureState.Up -> {
                    if (offsetY > gestureAccuracy && translationY < mandaSize.height) {
                        _translationY.animateTo(translationY + mandaSize.height, springSpec)
                        currentPosition -= 3
                    }
                }

                MandaGestureState.Down -> {
                    if (offsetY < -gestureAccuracy && translationY > -mandaSize.height) {
                        _translationY.animateTo(translationY - mandaSize.height)
                        currentPosition += 3
                    }
                }

                MandaGestureState.ZoomOut -> {}
            }
            offsetX = 0f
            offsetY = 0f
        }
    }

    fun reset() {
        isZoom = false
        currentPosition = -1
        scope.launch {
            launch { _scale.animateTo(1f, springSpec) }
            launch { _translationX.animateTo(0f, springSpec) }
            launch { _translationY.animateTo(0f, springSpec) }
        }
    }
}

@Composable
fun rememberMandalartState(
    scope: CoroutineScope = rememberCoroutineScope()
): MandalartState {
    return remember { MandalartState(scope) }
}

@Composable
fun MandaScreen(modifier: Modifier = Modifier) {

    val mandaState = rememberMandalartState()

    Box(
        contentAlignment = Alignment.BottomEnd
    ) {
        Column (
            modifier = modifier
                .onGloballyPositioned {
                    mandaState.mandaSize = it.size.toSize()
                },
            verticalArrangement = Arrangement.Center
        ) {
            MandaGrid(
                modifier = Modifier
                    .pointerInput(mandaState.isZoom) {
                        if (mandaState.isZoom) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    mandaState.dragStart(dragAmount)
                                },
                                onDragEnd = {
                                    mandaState.dragEnd()
                                }
                            )
                        }
                    }
                    .graphicsLayer(
                        scaleX = mandaState.scale,
                        scaleY = mandaState.scale,
                        translationX = mandaState.translationX,
                        translationY = mandaState.translationY,
                    ),
                onChangePosition = { index ->
                    mandaState.zoomTo(index)
                }
            )
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color.Blue)
                .clickable {
                    mandaState.reset()
                },
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = ""
            )
        }
    }
}

// (3X9) X 3
@Composable
fun MandaGrid(
    modifier: Modifier = Modifier,
    onChangePosition: (Int) -> Unit
) {
    Column(
        modifier = modifier
    ) {
        repeat(3) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(3) { col ->
                    MandaSubGrid(
                        modifier = Modifier
                            .clickable {
                                val currentIndex = (row * 3) + col
                                onChangePosition(currentIndex)
                            }
                            .weight(1f)
                            .padding(2.dp)
                    )
                }
            }
        }
    }
}

// (3X3) X 3
@Composable
fun MandaSubGrid(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .border(2.dp, Color.DarkGray, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        repeat(3) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                repeat(3) { col ->
                    ItemBox(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun MandaBox(modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier
    ) {
        for(i in 0..2){
            Row(
                modifier = modifier.fillMaxWidth()
            ) {
                for(i in 0..2){
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp)
                            .border(2.dp, Color.DarkGray, RoundedCornerShape(8.dp))
                            .padding(4.dp)
                        ,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        for(i in 0..2){
                            Row(
                                modifier = modifier.fillMaxWidth()
                            ) {
                                for(i in 0..2){
                                    ItemBox(
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Text"
        )
    }
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun MandaGridPreview() {
    MandaScreen()
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun MandaPreview() {
    MandaBox()
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun ItemBoxPreview() {
    ItemBox()
}




