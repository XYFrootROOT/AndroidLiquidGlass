
package com.kyant.backdrop.catalog

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidBottomTab

private val Blue = Color(0xFF668BFF)
private val Purple = Color(0xFFAD83F5)
private val DarkText = Color(0xFF292B3D)
private val SoftText = Color(0xFF777B91)

private data class LocalSong(
    val uri: Uri,
    val title: String
)

@Composable
fun XYFMusicApp() {
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    val songs = remember { mutableStateListOf<LocalSong>() }

    var currentIndex by remember { mutableIntStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }

    val player = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onMediaItemTransition(
                mediaItem: MediaItem?,
                reason: Int
            ) {
                currentIndex = player.currentMediaItemIndex
            }
        }

        player.addListener(listener)

        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    val musicPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            val title = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)
                } else {
                    null
                }
            } ?: "未知歌曲"

            if (songs.none { it.uri == uri }) {
                songs.add(LocalSong(uri, title))
            }
        }
    }

    fun playSong(index: Int) {
        if (index !in songs.indices) return

        currentIndex = index
        player.setMediaItems(
            songs.map { MediaItem.fromUri(it.uri) },
            index,
            0L
        )
        player.prepare()
        player.play()
    }

    val backdrop = rememberLayerBackdrop()

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF789AFF),
                            Color(0xFFB7A6F5),
                            Color(0xFFFFE9F3),
                            Color(0xFFE5F0FF)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 58.dp,
                    bottom = 112.dp
                )
                .verticalScroll(rememberScrollState())
        ) {
            when (selectedTab) {
                0 -> HomePage(
                    song = songs.getOrNull(currentIndex)?.title,
                    isPlaying = isPlaying,
                    onPlay = {
                        if (currentIndex >= 0) {
                            if (isPlaying) player.pause()
                            else player.play()
                        } else if (songs.isNotEmpty()) {
                            playSong(0)
                        } else {
                            selectedTab = 1
                        }
                    },
                    onLibrary = { selectedTab = 1 },
                    onPrevious = {
                        if (songs.isNotEmpty()) {
                            playSong(
                                if (currentIndex > 0) currentIndex - 1
                                else songs.lastIndex
                            )
                        }
                    },
                    onNext = {
                        if (songs.isNotEmpty()) {
                            playSong(
                                if (currentIndex < songs.lastIndex) currentIndex + 1
                                else 0
                            )
                        }
                    }
                )

                1 -> LibraryPage(
                    songs = songs,
                    currentIndex = currentIndex,
                    onImport = {
                        musicPicker.launch(arrayOf("audio/*"))
                    },
                    onPlay = { playSong(it) }
                )

                2 -> QueuePage(
                    songs = songs,
                    currentIndex = currentIndex,
                    onPlay = { playSong(it) }
                )

                3 -> SettingsPage()
            }
        }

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

@Composable
private fun HomePage(
    song: String?,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onLibrary: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PageHeading("XYF MUSIC", "Music, simply.")

        Spacer(Modifier.height(35.dp))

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
                        color = Color.White,
                        fontSize = 12.sp,
                        letterSpacing = 6.sp
                    )
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        BasicText(
            song ?: "还没有播放歌曲",
            style = TextStyle(
                color = DarkText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(Modifier.height(8.dp))

        BasicText(
            if (song == null) "从音乐库选择一首歌曲"
            else "正在播放",
            style = TextStyle(color = SoftText, fontSize = 13.sp)
        )

        Spacer(Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionText("上一首", onPrevious)
            ActionText(
                if (isPlaying) "暂停" else "播放",
                onPlay,
                large = true
            )
            ActionText("下一首", onNext)
        }

        Spacer(Modifier.height(28.dp))

        ActionText("♫  打开音乐库", onLibrary)
    }
}

@Composable
private fun LibraryPage(
    songs: List<LocalSong>,
    currentIndex: Int,
    onImport: () -> Unit,
    onPlay: (Int) -> Unit
) {
    Column {
        PageHeading("音乐库", "YOUR MUSIC COLLECTION")

        Spacer(Modifier.height(24.dp))

        ActionText("+ 导入本地音乐", onImport, large = true)

        Spacer(Modifier.height(20.dp))

        if (songs.isEmpty()) {
            GlassPanel {
                BasicText(
                    "还没有音乐",
                    style = TextStyle(
                        color = DarkText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                BasicText(
                    "点击上方按钮，从手机选择音频文件",
                    style = TextStyle(color = SoftText, fontSize = 13.sp)
                )
            }
        } else {
            songs.forEachIndexed { index, song ->
                SongRow(
                    title = song.title,
                    subtitle = if (index == currentIndex) "正在播放" else "点击播放",
                    onClick = { onPlay(index) }
                )
            }
        }
    }
}

@Composable
private fun QueuePage(
    songs: List<LocalSong>,
    currentIndex: Int,
    onPlay: (Int) -> Unit
) {
    Column {
        PageHeading("播放队列", "UP NEXT")
        Spacer(Modifier.height(24.dp))

        if (songs.isEmpty()) {
            GlassPanel {
                BasicText(
                    "队列还是空的",
                    style = TextStyle(color = DarkText, fontSize = 20.sp)
                )
                BasicText(
                    "先从音乐库导入歌曲",
                    style = TextStyle(color = SoftText, fontSize = 13.sp)
                )
            }
        } else {
            songs.forEachIndexed { index, song ->
                SongRow(
                    title = song.title,
                    subtitle = if (index == currentIndex) "正在播放" else "播放队列",
                    onClick = { onPlay(index) }
                )
            }
        }
    }
}

@Composable
private fun SettingsPage() {
    Column {
        PageHeading("设置", "PERSONALIZE YOUR MUSIC")
        Spacer(Modifier.height(24.dp))

        GlassPanel {
            SettingRow("应用名称", "XYF Music")
            SettingRow("设计风格", "Liquid Glass")
            SettingRow("主题颜色", "蓝紫渐变")
            SettingRow("音乐来源", "本地音乐")
            SettingRow("版本", "1.0.0")
        }
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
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

@Composable
private fun GlassPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.30f))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun SongRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.30f))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText("♫", style = TextStyle(color = Blue, fontSize = 24.sp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            BasicText(
                title,
                style = TextStyle(
                    color = DarkText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            BasicText(
                subtitle,
                style = TextStyle(color = SoftText, fontSize = 11.sp)
            )
        }
        BasicText("▶", style = TextStyle(color = Blue, fontSize = 16.sp))
    }
}

@Composable
private fun ActionText(
    text: String,
    onClick: () -> Unit,
    large: Boolean = false
) {
    BasicText(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.35f))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 13.dp),
        style = TextStyle(
            color = DarkText,
            fontSize = if (large) 17.sp else 13.sp,
            fontWeight = FontWeight.Bold
        )
    )
}

@Composable
private fun SettingRow(title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BasicText(title, style = TextStyle(color = DarkText, fontSize = 14.sp))
        BasicText(value, style = TextStyle(color = SoftText, fontSize = 13.sp))
    }
}
