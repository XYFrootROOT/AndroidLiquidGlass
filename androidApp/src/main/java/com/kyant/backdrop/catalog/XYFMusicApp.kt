
package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

private val Blue = Color(0xFF668BFF)
private val Purple = Color(0xFFAD83F5)
private val DarkText = Color(0xFF25263A)
private val SoftText = Color(0xFF85869A)

@Composable
fun XYFMusicApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFE8EDFF),
                        Color(0xFFF7F5FF),
                        Color(0xFFFFF8FC)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .padding(top = 38.dp, bottom = 18.dp)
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
                            color = Blue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    )
                    Spacer(Modifier.height(5.dp))
                    BasicText(
                        "让音乐自由流动",
                        style = TextStyle(
                            color = DarkText,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                BasicText(
                    "⌕",
                    style = TextStyle(
                        color = DarkText,
                        fontSize = 30.sp
                    )
                )
            }

            Spacer(Modifier.height(28.dp))

            BasicText(
                "NOW PLAYING",
                style = TextStyle(
                    color = SoftText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            )

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF82A4FF),
                                Color(0xFF9D91F5),
                                Color(0xFFD1A5F5)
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
                            letterSpacing = 5.sp
                        )
                    )
                    BasicText(
                        "MUSIC EXPERIENCE",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 10.sp,
                            letterSpacing = 4.sp
                        )
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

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
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    BasicText(
                        "从你的音乐库选择一首音乐",
                        style = TextStyle(
                            color = SoftText,
                            fontSize = 13.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Blue, Purple))
                        )
                        .clickable { isPlaying = !isPlaying },
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        if (isPlaying) "Ⅱ" else "▶",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            BasicText(
                "我的音乐",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(Modifier.height(14.dp))

            listOf("本地音乐", "最近播放", "我的收藏").forEach { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.75f))
                        .clickable { }
                        .padding(18.dp)
                ) {
                    BasicText(
                        item,
                        style = TextStyle(
                            color = DarkText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White.copy(alpha = 0.8f))
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("首页", "音乐库", "播放列表", "设置").forEachIndexed { index, label ->
                    Column(
                        modifier = Modifier.clickable {
                            selectedTab = index
                        },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BasicText(
                            label,
                            style = TextStyle(
                                color = if (selectedTab == index) Blue else SoftText,
                                fontSize = 12.sp,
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
}
