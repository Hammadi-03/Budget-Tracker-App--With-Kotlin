package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class StorySlide(
    val title: String,
    val description: String,
    val color: Color
)

val storySlides = listOf(
    StorySlide("Take control of your money", "Track every rupiah with ease.", DeepForestGreen),
    StorySlide("Log expenses in seconds", "Fast, organised expense tracking.", Color(0xFF1E5649)),
    StorySlide("Stay within your budget", "Set goals and monitor progress.", Color(0xFF236E5D)),
    StorySlide("Understand your spending", "Beautiful charts and smart insights.", Color(0xFF288570)),
    StorySlide("Meet BudgetKu AI", "Ask questions and receive personalised financial guidance.", Color(0xFF2C9C84))
)

@Composable
fun StoryOnboardingScreen(onFinish: () -> Unit) {
    var currentIndex by remember { mutableStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(currentIndex, isPaused) {
        if (!isPaused) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = ((1f - progress.value) * 3000).toInt(), easing = LinearEasing)
            )
            if (currentIndex < storySlides.size - 1) {
                progress.snapTo(0f)
                currentIndex++
            } else {
                onFinish()
            }
        } else {
            progress.stop()
        }
    }

    val currentSlide = storySlides[currentIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(currentSlide.color)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        val pressStartTime = System.currentTimeMillis()
                        isPaused = true
                        try {
                            awaitRelease()
                        } finally {
                            isPaused = false
                            val pressDuration = System.currentTimeMillis() - pressStartTime
                            if (pressDuration < 200) {
                                // It's a tap
                                if (it.x < size.width / 3) {
                                    if (currentIndex > 0) {
                                        coroutineScope.launch { progress.snapTo(0f) }
                                        currentIndex--
                                    }
                                } else {
                                    if (currentIndex < storySlides.size - 1) {
                                        coroutineScope.launch { progress.snapTo(0f) }
                                        currentIndex++
                                    } else {
                                        onFinish()
                                    }
                                }
                            }
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).systemBarsPadding()
        ) {
            // Progress bars
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in storySlides.indices) {
                    val barProgress = when {
                        i < currentIndex -> 1f
                        i == currentIndex -> progress.value
                        else -> 0f
                    }
                    LinearProgressIndicator(
                        progress = { barProgress },
                        modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(50)),
                        color = PureWhite,
                        trackColor = PureWhite.copy(alpha = 0.3f),
                        drawStopIndicator = {}
                    )
                }
            }

            // Top Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = onFinish) {
                    Text("Skip", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite, RoundedCornerShape(24.dp))
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentSlide.title,
                    color = DeepForestGreen,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = currentSlide.description,
                    color = DeepForestGreen.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                
                if (currentIndex == storySlides.size - 1) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = onFinish,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmYellow),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Let's Go", color = DeepForestGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
