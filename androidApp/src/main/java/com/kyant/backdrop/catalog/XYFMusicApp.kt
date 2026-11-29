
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

        // 液态玻璃背景采样层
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

        // 页面内容：根据底部导航切换
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 58.dp,
                    bottom = 112.dp
                )
        ) {
            when (selectedTab) {
                0 -> HomePage(
                    isPlaying = isPlaying,
                    onPlayClick = { isPlaying = !isPlaying },
                    onLibraryClick = { selectedTab = 1 }
                )

                1 -> LibraryPage()

                2 -> QueuePage()

                3 -> SettingsPage()
            }
        }

        // 原项目真实液态玻璃底部导航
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
            listOf("首页", "音乐库", "播放队列", "设置")
                .forEachIndexed { index, label ->
                    LiquidBottomTab(
                        onClick = { selectedTab = index }
                    ) {
                        BasicText(
                            label,
                            style = TextStyle(
                                color = if (selectedTab == index) {
                                    Blue
                                } else {
                                    DarkText
                                },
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

// 首页
@Composable
private fun HomePage(
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onLibraryClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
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
            BasicText(
                "♫",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 26.sp
                )
            )
        }

        Spacer(Modifier.weight(1f))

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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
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
                onClick = onPlayClick,
                tint = Blue.copy(alpha = 0.78f),
                backdrop = rememberLayerBackdrop()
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

        LiquidButton(
            onClick = onLibraryClick,
            tint = Color.White.copy(alpha = 0.12f),
            backdrop = rememberLayerBackdrop()
        ) {
            BasicText(
                "♫  打开音乐库",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 13.sp
                )
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

// 音乐库页面
@Composable
private fun LibraryPage() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        PageHeading(
            title = "音乐库",
            subtitle = "YOUR MUSIC COLLECTION"
        )

        Spacer(Modifier.height(28.dp))

        GlassPanel {
            BasicText(
                "♫",
                style = TextStyle(
                    color = Blue,
                    fontSize = 36.sp
                )
            )
            Spacer(Modifier.height(16.dp))
            BasicText(
                "还没有音乐",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(8.dp))
            BasicText(
                "你的本地歌曲将在这里显示",
                style = TextStyle(
                    color = SoftText,
                    fontSize = 13.sp
                )
            )
            Spacer(Modifier.height(18.dp))
            BasicText(
                "下一步将加入本地音乐导入功能",
                style = TextStyle(
                    color = Blue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

// 播放队列页面
@Composable
private fun QueuePage() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        PageHeading(
            title = "播放队列",
            subtitle = "UP NEXT"
        )

        Spacer(Modifier.height(28.dp))

        GlassPanel {
            BasicText(
                "≡",
                style = TextStyle(
                    color = Blue,
                    fontSize = 36.sp
                )
            )
            Spacer(Modifier.height(16.dp))
            BasicText(
                "队列还是空的",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(8.dp))
            BasicText(
                "选择歌曲后，它们会出现在这里",
                style = TextStyle(
                    color = SoftText,
                    fontSize = 13.sp
                )
            )
        }
    }
}

// 设置页面
@Composable
private fun SettingsPage() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        PageHeading(
            title = "设置",
            subtitle = "PERSONALIZE YOUR MUSIC"
        )

        Spacer(Modifier.height(24.dp))

        GlassPanel {
            SettingRow("应用名称", "XYF Music")
            SettingRow("设计风格", "Liquid Glass")
            SettingRow("主题颜色", "蓝紫渐变")
            SettingRow("音乐来源", "本地音乐")
            SettingRow("版本", "1.0.0")
        }

        Spacer(Modifier.height(20.dp))

        BasicText(
            "XYF MUSIC",
            style = TextStyle(
                color = SoftText,
                fontSize = 12.sp,
                letterSpacing = 3.sp
            )
        )
        Spacer(Modifier.height(6.dp))
        BasicText(
            "把音乐变得简单。",
            style = TextStyle(
                color = SoftText,
                fontSize = 12.sp
            )
        )
    }
}

// 页面标题
@Composable
private fun PageHeading(
    title: String,
    subtitle: String
) {
    Column {
        BasicText(
            title,
            style = TextStyle(
                color = DarkText,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(Modifier.height(7.dp))
        BasicText(
            subtitle,
            style = TextStyle(
                color = SoftText,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
        )
    }
}

// 玻璃风格内容面板
@Composable
private fun GlassPanel(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.30f))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

// 设置项目
@Composable
private fun SettingRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            title,
            style = TextStyle(
                color = DarkText,
                fontSize = 14.sp
            )
        )
        BasicText(
            value,
            style = TextStyle(
                color = SoftText,
                fontSize = 13.sp
            )
        )
    }
}
