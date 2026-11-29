
package com.kyant.backdrop.catalog

import android.net.Uri
import android.provider.OpenableColumns
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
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
private val GlassWhite = Color.White.copy(alpha = 0.34f)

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
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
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
                if (cursor.moveToFirst()) cursor.getString(0)
                else null
            } ?: "未知歌曲"

            if (songs.none { it.uri == uri }) {
                songs.add(LocalSong(uri, title))
            }
        }
    }

    fun importMusic() {
        musicPicker.launch(arrayOf("audio/*"))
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

    fun previousSong() {
        if (songs.isEmpty()) return
        val next = if (currentIndex > 0) currentIndex - 1
        else songs.lastIndex
        playSong(next)
    }

    fun nextSong() {
        if (songs.isEmpty()) return
        val next = if (currentIndex < songs.lastIndex) currentIndex + 1
        else 0
        playSong(next)
    }

    val backdrop = rememberLayerBackdrop()

    Box(Modifier.fillMaxSize()) {

        // 背景渐变与采样层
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

        // 柔和装饰光斑
        Box(
            Modifier
                .size(230.dp)
                .offset(x = 190.dp, y = 100.dp)
                .clip(RoundedCornerShape(120.dp))
                .background(Color.White.copy(alpha = 0.12f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 22.dp,
                    end = 22.dp,
                    top = 52.dp,
                    bottom = 108.dp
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
                    onPrevious = { previousSong() },
                    onNext = { nextSong() },
                    onLibrary = { selectedTab = 1 }
                )

                1 -> LibraryPage(
                    songs = songs,
                    currentIndex = currentIndex,
                    onImport = { importMusic() },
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

        // 液态玻璃底部导航
        LiquidBottomTabs(
            selectedTabIndex = { selectedTab },
            onTabSelected = { selectedTab = it },
            backdrop = backdrop,
            tabsCount = 4,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 10.dp)
                .navigationBarsPadding()
        ) {
            listOf("首页", "音乐库", "队列", "设置")
                .forEachIndexed { index, label ->
                    LiquidBottomTab(
                        onClick = { selectedTab = index }
                    ) {
                        BasicText(
                            label,
                            style = TextStyle(
                                color = if (selectedTab == index) Blue
                                else DarkText,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index)
                                    FontWeight.Bold
                                else FontWeight.Medium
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
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onLibrary: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PageHeading("XYF MUSIC", "Music, simply.")

        Spacer(Modifier.height(28.dp))

        // 专辑视觉
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(18.dp, RoundedCornerShape(34.dp))
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF648EFF),
                            Color(0xFF9D8BEF),
                            Color(0xFFE6A9D4)
                        )
                    )
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.65f),
                    RoundedCornerShape(34.dp)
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
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        letterSpacing = 7.sp
                    )
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        GlassCard {
            BasicText(
                song ?: "还没有播放歌曲",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(Modifier.height(6.dp))

            BasicText(
                if (song == null) "从音乐库选择你喜欢的音乐"
                else "正在播放",
                style = TextStyle(
                    color = SoftText,
                    fontSize = 13.sp
                )
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionButton("上一首", onPrevious)
                ActionButton(
                    if (isPlaying) "暂停" else "播放",
                    onPlay,
                    true
                )
                ActionButton("下一首", onNext)
            }
        }

        Spacer(Modifier.height(22.dp))

        ActionButton("＋  导入本地音乐", onLibrary, true)
    }
}

@Composable
private fun LibraryPage(
    songs: List<LocalSong>,
    currentIndex: Int,
    onImport: () -> Unit,
    onPlay: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        PageHeading("音乐库", "YOUR MUSIC COLLECTION")

        Spacer(Modifier.height(20.dp))

        // 明显的本地导入按钮
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF668BFF),
                            Color(0xFF987EEB)
                        )
                    )
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.65f),
                    RoundedCornerShape(24.dp)
                )
                .clickable { onImport() }
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    "＋",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(Modifier.width(14.dp))

                Column {
                    BasicText(
                        "导入本地音乐",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        "选择手机中的音频文件 · 支持多选",
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        BasicText(
            "我的歌曲  ·  ${songs.size}",
            style = TextStyle(
                color = DarkText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(Modifier.height(12.dp))

        if (songs.isEmpty()) {
            GlassCard {
                BasicText(
                    "♫",
                    style = TextStyle(
                        color = Blue,
                        fontSize = 38.sp
                    )
                )
                BasicText(
                    "这里还没有歌曲",
                    style = TextStyle(
                        color = DarkText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                BasicText(
                    "点击上方按钮导入自己的音乐",
                    style = TextStyle(
                        color = SoftText,
                        fontSize = 13.sp
                    )
                )
            }
        } else {
            songs.forEachIndexed { index, song ->
                SongRow(
                    title = song.title,
                    subtitle = if (index == currentIndex)
                        "正在播放"
                    else "点击播放",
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
    Column(Modifier.fillMaxWidth()) {
        PageHeading("播放队列", "UP NEXT")

        Spacer(Modifier.height(22.dp))

        if (songs.isEmpty()) {
            GlassCard {
                BasicText(
                    "队列还是空的",
                    style = TextStyle(
                        color = DarkText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                BasicText(
                    "导入音乐后会在这里显示",
                    style = TextStyle(color = SoftText, fontSize = 13.sp)
                )
            }
        } else {
            songs.forEachIndexed { index, song ->
                SongRow(
                    title = song.title,
                    subtitle = if (index == currentIndex)
                        "正在播放"
                    else "播放队列",
                    onClick = { onPlay(index) }
                )
            }
        }
    }
}

@Composable
private fun SettingsPage() {
    Column(Modifier.fillMaxWidth()) {
        PageHeading("设置", "PERSONALIZE YOUR MUSIC")

        Spacer(Modifier.height(22.dp))

        GlassCard {
            SettingRow("应用名称", "XYF Music")
            SettingRow("界面设计", "Liquid Glass")
            SettingRow("主题颜色", "Blue / Purple")
            SettingRow("音乐来源", "本地音乐")
            SettingRow("播放器", "Media3 ExoPlayer")
            SettingRow("版本", "1.1.0")
        }
    }
}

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
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        )

        Spacer(Modifier.height(6.dp))

        BasicText(
            subtitle,
            style = TextStyle(
                color = SoftText,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        )
    }
}

@Composable
private fun GlassCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(26.dp)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.48f),
                        Color.White.copy(alpha = 0.20f),
                        Color(0xFFE5E9FF).copy(alpha = 0.25f)
                    )
                )
            )
            .border(
                1.dp,
                Color.White.copy(alpha = 0.70f),
                RoundedCornerShape(26.dp)
            )
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
            .padding(vertical = 5.dp)
            .shadow(4.dp, RoundedCornerShape(19.dp))
            .clip(RoundedCornerShape(19.dp))
            .background(GlassWhite)
            .border(
                1.dp,
                Color.White.copy(alpha = 0.55f),
                RoundedCornerShape(19.dp)
            )
            .clickable { onClick() }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Blue, Purple)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                "♫",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 22.sp
                )
            )
        }

        Spacer(Modifier.width(13.dp))

        Column(Modifier.weight(1f)) {
            BasicText(
                title,
                style = TextStyle(
                    color = DarkText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(4.dp))
            BasicText(
                subtitle,
                style = TextStyle(
                    color = SoftText,
                    fontSize = 11.sp
                )
            )
        }

        BasicText(
            "▶",
            style = TextStyle(
                color = Blue,
                fontSize = 16.sp
            )
        )
    }
}

@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (primary) {
                    Brush.linearGradient(
                        listOf(Blue, Purple)
                    )
                } else {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.25f)
                        )
                    )
                }
            )
            .border(
                1.dp,
                Color.White.copy(alpha = 0.65f),
                RoundedCornerShape(24.dp)
            )
            .clickable { onClick() }
            .padding(
                horizontal = if (primary) 22.dp else 15.dp,
                vertical = 13.dp
            )
    ) {
        BasicText(
            text,
            style = TextStyle(
                color = if (primary) Color.White else DarkText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun SettingRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BasicText(
            title,
            style = TextStyle(
                color = DarkText,
                fontSize = 13.sp
            )
        )

        BasicText(
            value,
            style = TextStyle(
                color = SoftText,
                fontSize = 12.sp
            )
        )
    }
}
