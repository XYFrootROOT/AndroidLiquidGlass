
package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.navigationBarsPadding
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidBottomTab

private val Blue = Color(0xFF668BFF)
private val Purple = Color(0xFFAD83F5)
private val DarkText = Color(0xFF292B3D)
private val SoftText = Color(0xFF777B91)

@Composable
fun XYFMusicApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }

    val backdrop = rememberLayerBackdrop()

    Box(Modifier.fillMaxSize()) {

        // 背景采样层：玻璃组件会读取这一层
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF789AFF),
                            Color(0xFFB7A6F5),
                            Color(0xFFFFE9F3),
                            Color(0xFFE5F0FF)
                        )
                    )
                )
        )

        // 首页主体
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp)
                .padding(top = 58.dp, bottom = 112.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    BasicText(
                        "XYF MUSIC",
                        style = TextStyle(
                            color = DarkText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    )
                    Spacer(Modifier.height(5.dp))
                    BasicText(
                        "Music, simply.",
                        style = TextStyle(
                            color = SoftText,
                            fontSize = 13.sp
                        )
                    )
                }

                LiquidButton(
                    onClick = {},
                    backdrop = backdrop,
                    tint = Color.White.copy(alpha = 0.12f)
                ) {
                    BasicText(
                        "•••",
                        style = TextStyle(
                            color = DarkText,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // 专辑封面区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF718FFF),
                                Color(0xFF9C8CEB),
                                Color(0xFFE6A9D4)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BasicText(
                        "XYF",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 76.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 8.sp
                        )
                    )
                    BasicText(
                        "MUSIC",
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            letterSpacing = 6.sp
                        )
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    BasicText(
                        "还没有播放歌曲",
                        style = TextStyle(
                            color = DarkText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    BasicText(
                        "从音乐库选择你喜欢的音乐",
                        style = TextStyle(
                            color = SoftText,
                            fontSize = 13.sp
                        )
                    )
                }

                LiquidButton(
                    onClick = { isPlaying = !isPlaying },
                    backdrop = backdrop,
                    tint = Blue.copy(alpha = 0.78f)
                ) {
                    BasicText(
                        if (isPlaying) "Ⅱ" else "▶",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // 玻璃快捷按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidButton(
                    onClick = {},
                    backdrop = backdrop,
                    tint = Color.White.copy(alpha = 0.12f)
                ) {
                    BasicText("♫ 音乐库", style = TextStyle(color = DarkText, fontSize = 13.sp))
                }

                LiquidButton(
                    onClick = {},
                    backdrop = backdrop,
                    tint = Color.White.copy(alpha = 0.12f)
                ) {
                    BasicText("♡ 收藏", style = TextStyle(color = DarkText, fontSize = 13.sp))
                }
            }
        }

        // 原项目真正的液态玻璃底部导航
        LiquidBottomTabs(
            selectedTabIndex = { selectedTab },
            onTabSelected = { selectedTab = it },
            backdrop = backdrop,
            tabsCount = 4,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp)
                .navigationBarsPadding()
        ) {
            listOf("首页", "音乐库", "播放队列", "设置").forEachIndexed { index, label ->
                LiquidBottomTab(
                    onClick = { selectedTab = index }
                ) {
                    BasicText(
                        label,
                        style = TextStyle(
                            color = if (selectedTab == index) Blue else DarkText,
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == index) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    )
                }
            }
        }
    }
}
