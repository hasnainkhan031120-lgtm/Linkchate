package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentPage by remember { mutableIntStateOf(0) }
    
    val pages = listOf(
        OnboardingPageData(
            title = "Welcome to LinkChat AI",
            description = "A next-generation chat platform that connects you anywhere, combining powerful AI and robust hybrid online/offline messaging.",
            primaryColor = Color(0xFF673AB7),
            secondaryColor = Color(0xFF512DA8),
            illustration = { CanvasIllustrationType1() }
        ),
        OnboardingPageData(
            title = "Hybrid Offline Communication",
            description = "No internet? No problem. Automatically switch to Bluetooth and Wi-Fi Direct to message nearby friends. Messages sync once you return online.",
            primaryColor = Color(0xFF00bcd4),
            secondaryColor = Color(0xFF0097a7),
            illustration = { CanvasIllustrationType2() }
        ),
        OnboardingPageData(
            title = "Advanced AI Intelligence",
            description = "Enhance your chats with Smart Reply, Grammar check, Real-time translation, scam detection, and a friendly personal AI assistant powered by Gemini.",
            primaryColor = Color(0xFFE91E63),
            secondaryColor = Color(0xFFC2185B),
            illustration = { CanvasIllustrationType3() }
        )
    )

    val currentPageData = pages[currentPage]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        currentPageData.primaryColor.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp)
    ) {
        // Skip Button
        if (currentPage < pages.lastIndex) {
            TextButton(
                onClick = onFinish,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("skip_onboarding_button")
            ) {
                Text(
                    text = "Skip",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Center Content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Illustration
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(currentPageData.primaryColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                currentPageData.illustration()
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Text
            Text(
                text = currentPageData.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentPageData.description,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )
        }

        // Bottom Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page Indicators
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEachIndexed { index, _ ->
                    val isSelected = index == currentPage
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (isSelected) 18.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) currentPageData.primaryColor
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action Button
            Button(
                onClick = {
                    if (currentPage < pages.lastIndex) {
                        currentPage++
                    } else {
                        onFinish()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = currentPageData.primaryColor
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_action_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentPage == pages.lastIndex) "Get Started" else "Next",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (currentPage == pages.lastIndex) Icons.Default.Check else Icons.AutoMirrored.Default.ArrowForward,
                        contentDescription = "Next Icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

data class OnboardingPageData(
    val title: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val illustration: @Composable () -> Unit
)

@Composable
fun CanvasIllustrationType1() {
    Canvas(modifier = Modifier.size(180.dp)) {
        // Draw decorative abstract mesh bubbles
        drawCircle(
            color = Color(0xFF673AB7).copy(alpha = 0.8f),
            radius = 45.dp.toPx(),
            center = Offset(size.width / 2, size.height / 2)
        )
        drawCircle(
            color = Color(0xFF9C27B0).copy(alpha = 0.4f),
            radius = 30.dp.toPx(),
            center = Offset(size.width / 2 - 40.dp.toPx(), size.height / 2 - 30.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF3F51B5).copy(alpha = 0.4f),
            radius = 25.dp.toPx(),
            center = Offset(size.width / 2 + 50.dp.toPx(), size.height / 2 + 25.dp.toPx())
        )
        // Connect lines
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = Offset(size.width / 2, size.height / 2),
            end = Offset(size.width / 2 - 40.dp.toPx(), size.height / 2 - 30.dp.toPx()),
            strokeWidth = 3.dp.toPx()
        )
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = Offset(size.width / 2, size.height / 2),
            end = Offset(size.width / 2 + 50.dp.toPx(), size.height / 2 + 25.dp.toPx()),
            strokeWidth = 3.dp.toPx()
        )
    }
}

@Composable
fun CanvasIllustrationType2() {
    Canvas(modifier = Modifier.size(180.dp)) {
        // Offline / Radar pulse concentric rings
        drawCircle(
            color = Color(0xFF00BCD4).copy(alpha = 0.15f),
            radius = 70.dp.toPx(),
            center = Offset(size.width / 2, size.height / 2)
        )
        drawCircle(
            color = Color(0xFF00BCD4).copy(alpha = 0.3f),
            radius = 45.dp.toPx(),
            center = Offset(size.width / 2, size.height / 2)
        )
        drawCircle(
            color = Color(0xFF00BCD4),
            radius = 18.dp.toPx(),
            center = Offset(size.width / 2, size.height / 2)
        )
        // Draw bluetooth node dots
        drawCircle(
            color = Color(0xFF0097A7),
            radius = 10.dp.toPx(),
            center = Offset(size.width / 2 - 50.dp.toPx(), size.height / 2 - 20.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF0097A7),
            radius = 10.dp.toPx(),
            center = Offset(size.width / 2 + 45.dp.toPx(), size.height / 2 + 30.dp.toPx())
        )
    }
}

@Composable
fun CanvasIllustrationType3() {
    Canvas(modifier = Modifier.size(180.dp)) {
        // AI Star/Sparkle shapes
        val center = Offset(size.width / 2, size.height / 2)
        // Core glow
        drawCircle(
            color = Color(0xFFE91E63).copy(alpha = 0.2f),
            radius = 55.dp.toPx(),
            center = center
        )
        // Giant sparkle
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(center.x, center.y - 45.dp.toPx())
            quadraticTo(center.x, center.y, center.x + 45.dp.toPx(), center.y)
            quadraticTo(center.x, center.y, center.x, center.y + 45.dp.toPx())
            quadraticTo(center.x, center.y, center.x - 45.dp.toPx(), center.y)
            quadraticTo(center.x, center.y, center.x, center.y - 45.dp.toPx())
            close()
        }
        drawPath(p, color = Color(0xFFE91E63))
        
        // Small satellite sparkles
        drawCircle(
            color = Color(0xFFFFEB3B),
            radius = 6.dp.toPx(),
            center = Offset(center.x - 40.dp.toPx(), center.y - 40.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF03A9F4),
            radius = 8.dp.toPx(),
            center = Offset(center.x + 45.dp.toPx(), center.y - 35.dp.toPx())
        )
    }
}
