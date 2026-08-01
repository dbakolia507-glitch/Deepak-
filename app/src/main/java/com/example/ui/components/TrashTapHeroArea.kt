package com.example.ui.components

import android.view.MotionEvent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GameUiState
import com.example.ui.theme.EcoDarkSurface
import com.example.ui.theme.EcoDarkSurfaceVariant
import com.example.ui.theme.EcoEWastePurple
import com.example.ui.theme.EcoGlassBlue
import com.example.ui.theme.EcoMetalGold
import com.example.ui.theme.EcoPlasticGreen
import com.example.ui.theme.EcoPrimaryGreen
import com.example.ui.theme.EcoSecondaryGold
import com.example.ui.theme.EcoTertiaryCyan
import com.example.util.FormatUtils
import kotlin.math.pow

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TrashTapHeroArea(
    state: GameUiState,
    onTapTrash: (Float, Float) -> Unit,
    onUpgradeTapPower: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scaleAnim by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "TrashTapScale"
    )

    val nextTapUpgradeCost = 10.0 * (1.25.pow(state.tapLevel.toDouble()))
    val canAffordTapUpgrade = state.playerCash >= nextTapUpgradeCost

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("trash_tap_hero_area"),
        color = EcoDarkSurface,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header hint
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Tap",
                    tint = EcoSecondaryGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TAP TRASH HEAP FOR INSTANT CASH!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EcoSecondaryGold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tappable Heap Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                EcoDarkSurfaceVariant,
                                Color(0xFF0F382A)
                            )
                        )
                    )
                    .border(2.dp, EcoPrimaryGreen.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .pointerInteropFilter { motionEvent ->
                        when (motionEvent.action) {
                            MotionEvent.ACTION_DOWN -> {
                                isPressed = true
                                onTapTrash(motionEvent.x, motionEvent.y)
                                true
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                isPressed = false
                                true
                            }

                            else -> false
                        }
                    }
                    .testTag("trash_heap_tap_target"),
                contentAlignment = Alignment.Center
            ) {
                // 2D Canvas Art: Recycled Heap & Solar Panels Graphic
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(scaleAnim)
                ) {
                    val w = size.width
                    val h = size.height

                    // Background glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                EcoPrimaryGreen.copy(alpha = 0.25f),
                                Color.Transparent
                            ),
                            center = Offset(w / 2f, h / 2f),
                            radius = w * 0.4f
                        ),
                        center = Offset(w / 2f, h / 2f),
                        radius = w * 0.4f
                    )

                    // Base platform / conveyor line
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(w * 0.15f, h * 0.72f),
                        size = Size(w * 0.7f, h * 0.12f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Draw trash items (Plastic bottles, cans, gears, electronic boxes)
                    // Bottle 1 (Green)
                    drawRoundRect(
                        color = EcoPlasticGreen,
                        topLeft = Offset(w * 0.35f, h * 0.45f),
                        size = Size(28f, 55f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.35f + 8f, h * 0.45f - 10f),
                        size = Size(12f, 10f)
                    )

                    // Glass Bottle (Blue)
                    drawRoundRect(
                        color = EcoGlassBlue,
                        topLeft = Offset(w * 0.48f, h * 0.42f),
                        size = Size(32f, 65f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )

                    // Metal Can (Gold/Amber)
                    drawCircle(
                        color = EcoMetalGold,
                        radius = 24f,
                        center = Offset(w * 0.62f, h * 0.58f)
                    )

                    // E-Waste Circuit Card (Purple)
                    drawRoundRect(
                        color = EcoEWastePurple,
                        topLeft = Offset(w * 0.25f, h * 0.55f),
                        size = Size(50f, 30f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Recycling Arrows Circle Overlay
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 32f,
                        center = Offset(w / 2f, h * 0.3f)
                    )
                    drawCircle(
                        color = EcoPrimaryGreen,
                        radius = 26f,
                        center = Offset(w / 2f, h * 0.3f)
                    )
                }

                // Overlay Text: Tap Value
                var boostText = ""
                if (state.isBoostActive) boostText += " [2X]"
                if (state.isPermanentMultiplierActive) boostText += " [PERM 2X]"

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+${FormatUtils.formatCurrency(state.tapPower * (if (state.isBoostActive) 2.0 else 1.0) * (if (state.isPermanentMultiplierActive) 2.0 else 1.0))} PER TAP$boostText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EcoSecondaryGold
                    )
                }

                // Particle Effects Render
                val now = System.currentTimeMillis()
                state.activeTapParticles.forEach { particle ->
                    val age = (now - particle.createdAt).toFloat()
                    val offsetY = -(age * 0.12f)
                    val alpha = (1.0f - (age / 1000f)).coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (particle.x - 60f).toInt().coerceAtLeast(0),
                                    y = (particle.y - 60f + offsetY).toInt()
                                )
                            }
                    ) {
                        Text(
                            text = "+${particle.text}",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = EcoSecondaryGold.copy(alpha = alpha)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tap Power Upgrade Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(EcoDarkSurfaceVariant)
                    .border(1.dp, EcoDarkSurfaceVariant, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EcoTertiaryCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PanTool,
                            contentDescription = "Gloves",
                            tint = EcoTertiaryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Tap Collector Lvl ${state.tapLevel}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Tap Value: ${FormatUtils.formatCurrency(state.tapPower)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onUpgradeTapPower,
                    enabled = canAffordTapUpgrade,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EcoSecondaryGold,
                        contentColor = Color.Black,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.3f),
                        disabledContentColor = Color.LightGray.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("upgrade_tap_power_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Upgrade,
                        contentDescription = "Upgrade",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = FormatUtils.formatCurrency(nextTapUpgradeCost),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
