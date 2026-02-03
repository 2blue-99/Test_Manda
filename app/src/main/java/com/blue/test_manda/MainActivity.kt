package com.blue.test_manda

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.blue.test_manda.ui.theme.Test_MandaTheme
import kotlin.math.log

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

@Composable
fun MandaScreen(modifier: Modifier = Modifier) {
    val dampingRatio = 0.8f // 클수록 스프링 효과 감소
    val stiffness = 1600f // 클수록 빨리 확대, 축소
    val gestureAccuracy = 100f

    var currentPosition by remember { mutableIntStateOf(0) }
    var mandaSize by remember { mutableStateOf(Size.Zero) }

    // 화면 확대 (확대 3f, 축소 1f)
    var scaleX by remember { mutableFloatStateOf(1f) }
    var scaleY by remember { mutableFloatStateOf(1f) }

    // 화면 이동
    var translateX by remember { mutableFloatStateOf(0f) }
    var translateY by remember { mutableFloatStateOf(0f) }

    val animatedScaleX by animateFloatAsState(
        targetValue = scaleX,
        animationSpec = spring(
            dampingRatio = dampingRatio,
            stiffness = stiffness
        ), label = ""
    )
    val animatedScaleY by animateFloatAsState(
        targetValue = scaleY,
        animationSpec = spring(
            dampingRatio = dampingRatio,
            stiffness = stiffness
        ), label = ""
    )
    val animatedTranslateX by animateFloatAsState(
        targetValue = translateX,
        label = "",
    )
    val animatedTranslateY by animateFloatAsState(
        targetValue = translateY,
        label = "",
    )

    Box(
        contentAlignment = Alignment.BottomEnd
    ) {
        Column (
            modifier = modifier
                .onGloballyPositioned {
                    mandaSize = it.size.toSize()
                },
            verticalArrangement = Arrangement.Center
        ) {
            MandaGrid(
                modifier = Modifier
                    .graphicsLayer(
                        scaleX = animatedScaleX,
                        scaleY = animatedScaleY,
                        translationX = animatedTranslateX,
                        translationY = animatedTranslateY,
                    ),
                onChangePosition = {
                    currentPosition = it
                    Log.e("TAG", "posi : $currentPosition",)
                    when(it) {
                        0 -> {
                            scaleX = 3f
                            scaleY = 3f
                            translateX = mandaSize.width
                            translateY = mandaSize.height
                        }
                        1 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        2 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        3 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        4 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        5 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        6 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        7 -> {
                            scaleX = 3f
                            scaleY = 3f
                        }
                        8 -> {
                            scaleX = 3f
                            scaleY = 3f
                            translateX = -mandaSize.width
                            translateY = -mandaSize.height
                        }
                    }
                }
            )
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color.Blue)
                .clickable {
                    scaleX = 1f
                    scaleY = 1f
                    translateX = 0f
                    translateY = 0f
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




