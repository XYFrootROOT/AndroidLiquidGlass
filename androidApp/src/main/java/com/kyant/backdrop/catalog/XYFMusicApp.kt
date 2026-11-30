
package com.kyant.backdrop.catalog

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast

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

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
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
    var playbackStatus by remember { mutableStateOf("准备就绪") }

    val player = remember {
        ExoPlayer.Builder(context.applicationContext)
            .build()
            .apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .build(),
                    true
                )
                volume = 1.0f
            }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                playbackStatus =
                    if (playing) "正在播放" else "已暂停"
            }

            override fun onPlaybackStateChanged(state: Int) {
                playbackStatus = when (state) {
                    Player.STATE_IDLE -> "等待播放"
                    Player.STATE_BUFFERING -> "正在加载音频"
                    Player.STATE_READY ->
                        if (player.isPlaying) "正在播放" else "准备就绪"
                    Player.STATE_ENDED -> "播放结束"
                    else -> "准备就绪"
                }
            }

            override fun onMediaItemTransition(
                mediaItem: MediaItem?,
                reason: Int
            ) {
                currentIndex = player.currentMediaItemIndex
            }

            override fun onPlayerError(error: PlaybackException) {
                isPlaying = false
                playbackStatus = "播放失败"

                Toast.makeText(
                    context,
                    "播放失败：${error.errorCodeName}\n${error.message ?: "未知错误"}",
                    Toast.LENGTH_LONG
                ).show()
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
            } catch (_: Exception) {
            }

            val title = try {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        cursor.getString(0)
                    } else null
                } ?: "未知歌曲"
            } catch (_: Exception) {
                "未知歌曲"
            }

            if (songs.none { it.uri == uri }) {
                songs.add(LocalSong(uri, title))
            }
        }

        if (uris.isNotEmpty()) {
            Toast.makeText(
                context,
                "已添加 ${uris.size} 个音频文件",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun importMusic() {
        musicPicker.launch(arrayOf("audio/*"))
    }

    fun playSong(index: Int) {
        if (index !in songs.indices) return

        try {
            isPlaying = false
            playbackStatus = "正在加载音频"

            player.stop()
            player.clearMediaItems()

            val mediaItems = songs.map { song ->
                MediaItem.Builder()
                    .setUri(song.uri)
                    .build()
            }

            player.setMediaItems(mediaItems, index, 0L)
            player.volume = 1.0f
            player.prepare()
            player.playWhenReady = true
            player.play()

            currentIndex = index

        } catch (e: Exception) {
            isPlaying = false
            playbackStatus = "播放失败"

            Toast.makeText(
                context,
                "无法播放：${e.message ?: "未知错误"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun previousSong() {
        if (songs.isEmpty()) return

        val next = if (currentIndex > 0) {
            currentIndex - 1
        } else {
            songs.lastIndex
        }

        playSong(next)
    }

    fun nextSong() {
        if (songs.isEmpty()) return

        val next =
            if (currentIndex < songs.lastIndex && currentIndex >= 0) {
                currentIndex + 1
            } else {
                0
            }

        playSong(next)
    }

    val backdrop = rememberLayerBackdrop()

    Box(Modifier.fillMaxSize()) {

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

        Box(
            Modifier
                .size(230.dp)
                .offset(x = 190.dp, y = 100.dp)
                .clip(RoundedCornerShape(120.dp))
                .background(Color.White.copy(alpha = 0.17f))
        )

        Box(
            Modifier
                .size(180.dp)
                .offset(x = (-80).dp, y = 420.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(Purple.copy(alpha = 0.12f))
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
                    status = playbackStatus,
                    onPlay = {
                        if (currentIndex >= 0) {
                            if (isPlaying) {
                                player.pause()
                            } else {
                                player.play()
                            }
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
    status: String,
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

        Spacer(Modifier.height(25.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            padding = 16.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.12f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.35f),
                                Color(0xFF9DB8FF).copy(alpha = 0.35f),
                                Color(0xFFD5B8F4).copy(alpha = 0.32f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.65f),
                        RoundedCornerShape(30.dp)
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
                            letterSpacing = 8.sp
                        )
                    )

                    BasicText(
                        "LIQUID MUSIC",
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 11.sp,
                            letterSpacing = 5.sp
                        )
                    )

                    Spacer(Modifier.height(15.dp))

                    BasicText(
                        "✦",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 28.sp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // 全新液态玻璃播放控制区域
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            padding = 22.dp
        ) {
            BasicText(
                song ?: "还没有播放歌曲",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            BasicText(
                status,
                style = TextStyle(
                    color = SoftText,
                    fontSize = 12.sp
                )
            )

            Spacer(Modifier.height(15.dp))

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

        // 液态玻璃音乐库入口
        ActionButton(
            "♫  打开音乐库",
            onLibrary,
            true
        )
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

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onImport() }
        ) {
            BasicText(
                "＋",
                style = TextStyle(
                    color = Blue,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            BasicText(
                "导入本地音乐",
                style = TextStyle(
                    color = DarkText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            BasicText(
                "选择手机中的音频文件 · 支持多选",
                style = TextStyle(
                    color = SoftText,
                    fontSize = 12.sp
                )
            )
        }

        Spacer(Modifier.height(22.dp))

        BasicText(
            "我的歌曲 · ${songs.size}",
            style = TextStyle(
                color = DarkText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(Modifier.height(12.dp))

        if (songs.isEmpty()) {
            GlassCard {
                BasicText("这里还没有歌曲")
                BasicText(
                    "点击上方按钮导入自己的音乐",
                    style = TextStyle(color = SoftText)
                )
            }
        } else {
            songs.forEachIndexed { index, song ->
                SongRow(
                    title = song.title,
                    subtitle = if (index == currentIndex)
                        "当前选择"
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
                    style = TextStyle(color = SoftText)
                )
            }
        } else {
            songs.forEachIndexed { index, song ->
                SongRow(
                    title = song.title,
                    subtitle = if (index == currentIndex)
                        "当前选择"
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
            SettingRow("版本", "1.2.0")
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

// 增强版 Liquid Glass 卡片
@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    padding: androidx.compose.ui.unit.Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(30.dp)
            )
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.12f),
                        Color(0xFFB8C9FF).copy(alpha = 0.18f),
                        Color(0xFFE7C9FF).copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                1.4.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.75f)
                    )
                ),
                RoundedCornerShape(30.dp)
            )
            .padding(padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp),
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
            .shadow(9.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.22f),
                        Color(0xFFE4E8FF).copy(alpha = 0.30f)
                    )
                )
            )
            .border(
                1.dp,
                Color.White.copy(alpha = 0.75f),
                RoundedCornerShape(22.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(15.dp))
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

// 增强版 Liquid Glass 按钮
@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean = false
) {
    Box(
        modifier = Modifier
            .shadow(
                elevation = if (primary) 12.dp else 7.dp,
                shape = RoundedCornerShape(28.dp)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    if (primary) {
                        listOf(
                            Color(0xFF789AFF).copy(alpha = 0.82f),
                            Color(0xFFAD83F5).copy(alpha = 0.78f),
                            Color(0xFF8F9FFF).copy(alpha = 0.72f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.48f),
                            Color.White.copy(alpha = 0.18f),
                            Color(0xFFDDE5FF).copy(alpha = 0.30f)
                        )
                    }
                )
            )
            .border(
                1.3.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.82f)
                    )
                ),
                RoundedCornerShape(28.dp)
            )
            .clickable { onClick() }
            .padding(
                horizontal = if (primary) 25.dp else 17.dp,
                vertical = 14.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text,
            style = TextStyle(
                color = if (primary) Color.White else DarkText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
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
