
package com.kyant.backdrop.catalog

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

                GlassCircle("⌕")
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
                    .height(285.dp)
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
                            color = Color.White.copy(alpha = 0.85f),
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
                            fontSize = 20.sp,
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
                            Brush.linearGradient(
                                listOf(Blue, Purple)
                            )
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
   
