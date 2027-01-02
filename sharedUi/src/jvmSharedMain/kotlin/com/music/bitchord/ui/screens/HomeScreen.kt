package com.music.bitchord.ui.screens

import com.music.bitchord.ui.components.trackArtSize
import com.music.bitchord.ui.components.contextClick
import com.music.bitchord.ui.AppUi
import com.music.bitchord.sharedui.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.music.bitchord.ui.components.longPressMenuClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.music.bitchord.ui.haptics.HapticsSettings
import com.music.bitchord.ui.components.ShelfRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.random.Random
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.withFrameNanos
import com.music.bitchord.ui.player.PlayerBackHandler
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Storage
import com.music.bitchord.ui.icons.BitChordIcons
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HomeChip
import com.music.bitchord.data.model.HomeLayout
import com.music.bitchord.data.model.HomeSectionPref
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.arrange
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.ShelfLayout
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.TopPick
import com.music.bitchord.data.model.TopPickMood
import com.music.bitchord.data.model.UiState
import java.util.Locale
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.MessageState
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.components.RowMoreButton
import com.music.bitchord.ui.components.PullToRefresh
import com.music.bitchord.ui.components.SHELF_CARD_WIDTH
import com.music.bitchord.ui.components.VideoThumbnails
import com.music.bitchord.ui.components.SearchPlayingBars
import com.music.bitchord.ui.components.SignInBanner
import com.music.bitchord.ui.components.feedMoreSkeleton
import com.music.bitchord.ui.components.feedSkeleton
import com.music.bitchord.ui.components.recentlyPlayedSkeleton
import com.music.bitchord.ui.components.thumbnailBorder
import com.music.bitchord.ui.components.trackColumnWidth
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.canvas.CanvasArtwork
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.player.CanvasArtworkPlayer
import com.music.bitchord.ui.player.MeshGradientBackground
import com.music.bitchord.ui.player.MeshPalette
import com.music.bitchord.ui.player.PlayerPlatform
import com.music.bitchord.ui.player.SyncedLyricsPanel
import com.music.bitchord.ui.player.ThinSlider
import com.music.bitchord.ui.player.rememberArtworkColors
import com.music.bitchord.ui.player.rememberLyricPlayhead
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import kotlinx.coroutines.delay
import com.music.bitchord.ui.components.CAP_BRIM_X
import com.music.bitchord.ui.components.CAP_BRIM_Y
import com.music.bitchord.ui.components.CAP_BRIM_WIDTH
import com.music.bitchord.ui.components.CAP_UNITS_H
import com.music.bitchord.ui.components.CAP_UNITS_W
import com.music.bitchord.ui.components.SantaCap
import com.music.bitchord.ui.components.Snowfall
import com.music.bitchord.ui.components.isHolidaySeason
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch

/** How far the Listen now heading and feed sit above the shared top inset. */
private val HOME_TITLE_LIFT = 28.dp

private const val RECENTS_TITLE = "Recents"
private const val RECENT_TRACKS_PER_COLUMN = 4

internal fun List<ShelfItem>.playingItemMatcher(song: Song?): (ShelfItem) -> Boolean {
    song ?: return { false }
    // The card that was played, when the shelf holds it, and only that one —
    // see [com.music.bitchord.data.model.playingRowMatcher], which rows use.
    if (any { it.videoId == song.videoId }) return { it.videoId == song.videoId }
    val byName = firstOrNull { it.videoId != null && it.title == song.title && it.subtitle == song.artist }
        ?: return { false }
    return { it == byName }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    /** The tapped item and the recommendation shelf it came from. */
    onItemClick: (ShelfItem, String) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    /** The page's heading, or null for none — the desktop's pages carry no heading. */
    title: String?,
    signedIn: Boolean = true,
    onSignIn: (() -> Unit)? = null,
    /**
     * Holding a card rather than tapping it. Every card on the feed answers,
     * whichever kind it is: the caller reads the item the same way it does for
     * a tap, so a track card opens the track menu and a card that points at a
     * collection opens the album / playlist one.
     */
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    // Explore doesn't page — only Home has a continuation worth following.
    onLoadMore: (() -> Unit)? = null,
    loadingMore: Boolean = false,
    recentlyPlayedLoading: Boolean = false,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    /**
     * The "Top Picks for You" row above Recents. Null while it has not been
     * built yet, empty when there is nothing to pick from. The row is only
     * drawn by a caller that can act on it, i.e. passes [onTopPickClick].
     */
    topPicks: List<TopPick>? = null,
    topPicksLoading: Boolean = false,
    /** The signed-in account's name, for the personal station's "Name's Station". */
    listenerName: String? = null,
    onTopPickClick: ((TopPick, String) -> Unit)? = null,
    onTopPickLongPress: ((TopPick) -> Unit)? = null,
    /** A Find Your Mood tile, and its name. The shelf is only drawn when this is set. */
    onMoodClick: ((TopPickMood, String) -> Unit)? = null,
    /** Find Your Mood's Show all: every mood and activity. */
    onMoodsShowAll: () -> Unit = {},
    /** Whether the Top Picks and mood artwork may animate — see [LocalArtworkMotion]. */
    artworkMotion: Boolean = true,
    /** The Replay year story's button beside the wordmark, or null for none. See [ReplayYearButton]. */
    replayYear: ReplayYearBadge? = null,
    /**
     * YouTube Music's chips across the top of Home (Energize, Workout,
     * Relax…). The row is only drawn when [onChipSelect] is set. While one is
     * [selectedChip], [state] is that chip's feed and the page's own shelves
     * (Top Picks, Find Your Mood, Recents) step aside, as on the official app.
     */
    chips: List<HomeChip> = emptyList(),
    selectedChip: HomeChip? = null,
    /** A chip, or null for "All": the whole feed. */
    onChipSelect: ((HomeChip?) -> Unit)? = null,
    /**
     * The listener's own order and visibility for the rows. An empty layout is
     * the default: the feed's order, every row shown. Not applied to a chip's
     * feed, which is YouTube's category page rather than the listener's Home.
     */
    homeLayout: HomeLayout = HomeLayout.Default,
    /**
     * Over the holidays the wordmark wears a Santa cap, and tapping it calls
     * this (the caller plays something festive) while snow falls over Home.
     * Null for no cap, whatever the date.
     */
    onSantaCapTap: (() -> Unit)? = null,
    /** Currently selected top tab: [HOME_TAB_FOR_YOU] or [HOME_TAB_EXPLORE]. */
    selectedHomeTab: Int = HOME_TAB_FOR_YOU,
    /** Live playback position, duration, and lyrics for the Player-style Jelajahi tab. */
    playbackPosition: PlaybackPosition? = null,
    playbackPositionMs: Long = 0L,
    playbackDurationMs: Long = 0L,
    lyrics: List<LyricLine>? = null,
    lyricsChecked: Boolean = false,
    isCurrentLiked: Boolean = false,
    onToggleLike: ((ShelfItem) -> Unit)? = null,
    onPlayPauseToggle: (() -> Unit)? = null,
    onSeekTo: ((Long) -> Unit)? = null,
    /** In-session persistence for the vertical swipeable For You feed (resets on cold app restart). */
    initialExplorePage: Int = 0,
    onExplorePageChanged: (Int) -> Unit = {},
    savedExploreSongId: String? = null,
    savedExplorePositionMs: Long = 0L,
    savedExploreDurationMs: Long = 0L,
    savedExploreLyrics: List<LyricLine>? = null,
    onSaveExplorePlayback: (videoId: String, positionMs: Long, durationMs: Long) -> Unit = { _, _, _ -> },
) {
    // Read once: the season does not turn over while Home is on screen.
    val holiday = remember { isHolidaySeason() }
    // Each tap of the cap starts a fresh flurry.
    var snowBurst by remember { mutableIntStateOf(0) }
    val capTap: (() -> Unit)? = onSantaCapTap?.takeIf { holiday }?.let { tap ->
        {
            snowBurst++
            tap()
        }
    }
    // YouTube's Listen again drawn as Speed dial, a grid at the head of Home
    // (see [SpeedDialShelf]); off leaves the shelf as the feed's other rows are.
    val speedDialOn by SpeedDialSetting.enabled.collectAsState()
    val chipFeed = selectedChip != null
    // Find Your Mood's order: shuffled anew on each launch and each pull to
    // refresh, held still while the page is scrolled or left and come back to.
    var moodSeed by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    LaunchedEffect(refreshing) { if (refreshing) moodSeed = Random.nextInt() }
    // Top Picks' pictures and motion wait for the feed — see LocalArtworkImages.
    val feedReady = state !is UiState.Loading
    val headerTopPadding = contentPadding.calculateTopPadding()
    CompositionLocalProvider(
        LocalArtworkMotion provides (artworkMotion && feedReady),
        LocalArtworkImages provides feedReady,
    ) {
    // The loops also hold still while the feed is being scrolled — see
    // LocalArtworkScrolling for why that is asked rather than provided.
    PausedWhileScrolling(listState) {

    Box(modifier.fillMaxSize()) {
        if (selectedHomeTab == HOME_TAB_EXPLORE) {
            ExploreVerticalFeed(
                state = state,
                contentPadding = contentPadding,
                currentSong = currentSong,
                isPlaying = isPlaying,
                playbackPosition = playbackPosition,
                playbackPositionMs = playbackPositionMs,
                playbackDurationMs = playbackDurationMs,
                lyrics = lyrics,
                lyricsChecked = lyricsChecked,
                isCurrentLiked = isCurrentLiked,
                onToggleLike = onToggleLike,
                onItemClick = onItemClick,
                onPlayPauseToggle = onPlayPauseToggle,
                onSeekTo = onSeekTo,
                onItemLongPress = onItemLongPress,
                onRetry = onRetry,
                onLoadMore = onLoadMore,
                loadingMore = loadingMore,
                initialPage = initialExplorePage,
                onPageChanged = onExplorePageChanged,
                savedSongId = savedExploreSongId,
                savedPositionMs = savedExplorePositionMs,
                savedDurationMs = savedExploreDurationMs,
                savedLyrics = savedExploreLyrics,
                onSavePlayback = onSaveExplorePlayback,
            )
            // Subtle top scrim so the floating top bar tabs stay crisp over any album art.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerTopPadding + 16.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        } else {
            PullToRefresh(
                refreshing = refreshing,
                onRefresh = onRefresh,
                state = pullState,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding,
                ) {
                    if (!signedIn && onSignIn != null) {
                        item {
                            // Read in this item, so a scroll starting or ending
                            // recomposes the banner alone.
                            SignInBanner(
                                onSignIn = onSignIn,
                                modifier = Modifier.padding(bottom = 8.dp),
                                motion = LocalArtworkMotion.current && !listState.isScrollInProgress,
                            )
                        }
                    }
                    if (onChipSelect != null && chips.isNotEmpty()) {
                        item(key = "home-chips") {
                            HomeChipRow(chips, selectedChip, onChipSelect)
                        }
                    }
                    // Speed dial leads Home once the feed lands (see
                    // [withSpeedDialLeading]), so its grid holds that place meanwhile.
                    if (state is UiState.Loading && speedDialOn && !chipFeed) {
                        speedDialSkeleton()
                    }
                    // Top Picks can paint before the feed lands. Once it has, every
                    // row — Top Picks, moods and shelves alike — is drawn in the
                    // listener's own order by [homeRows].
                    if (state !is UiState.Success && onTopPickClick != null && !chipFeed &&
                        homeLayout.isVisible(HomeLayout.TOP_PICKS)
                    ) {
                        when {
                            !topPicks.isNullOrEmpty() -> item(key = "top-picks") {
                                TopPicksShelf(
                                    picks = topPicks,
                                    listenerName = listenerName,
                                    onClick = onTopPickClick,
                                    onLongPress = onTopPickLongPress,
                                )
                            }
                            topPicks == null && topPicksLoading -> topPicksSkeleton()
                        }
                    }
                    when (state) {
                        is UiState.Loading -> {
                            if (recentlyPlayedLoading && !chipFeed) {
                                recentlyPlayedSkeleton()
                            }
                            feedSkeleton()
                        }
                        is UiState.Error -> item {
                            MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
                        }
                        is UiState.Success -> {
                            if (recentlyPlayedLoading && !chipFeed) {
                                recentlyPlayedSkeleton()
                            }
                            if (chipFeed && state.data.isEmpty()) {
                                item { MessageState(stringResource(Res.string.home_chip_empty)) }
                            }
                            // A chip's feed is YouTube's category page: the page's own
                            // rows step aside, and the listener's Home order is not
                            // imposed on shelves it was never arranged for.
                            homeRows(
                                shelves = state.data,
                                layout = if (chipFeed) HomeLayout.Default else homeLayout,
                                topPicks = topPicks,
                                topPicksLoading = topPicksLoading,
                                listenerName = listenerName,
                                onTopPickClick = onTopPickClick.takeUnless { chipFeed },
                                onTopPickLongPress = onTopPickLongPress,
                                onMoodClick = onMoodClick.takeUnless { chipFeed },
                                onMoodsShowAll = onMoodsShowAll,
                                moodSeed = moodSeed,
                                onItemClick = onItemClick,
                                onItemLongPress = onItemLongPress,
                                currentSong = currentSong,
                                isPlaying = isPlaying,
                                // A chip's feed is YouTube's page, not the listener's Home.
                                speedDialGrid = speedDialOn && !chipFeed,
                            )
                            if (loadingMore) feedMoreSkeleton()
                        }
                    }
                }
            }
        }
        // Over the feed; draws only, so taps and scrolls pass through it.
        Snowfall(snowBurst)
    }

    }
    }

    if (selectedHomeTab == HOME_TAB_FOR_YOU && onLoadMore != null && state is UiState.Success) {
        val loadMore by rememberUpdatedState(onLoadMore)
        // Re-checked on every layout change, rather than on the rising edge of
        // "the tail is in view". A page that appends only a shelf or two leaves
        // the list still near its end, so an edge-triggered effect would never
        // fire a second time: the feed dead-ended at the bottom with no
        // skeleton and no request in flight to explain it. Restarting on
        // [loadingMore] re-checks the moment a page settles, so the next one is
        // asked for while the tail is still on screen to show it loading.
        LaunchedEffect(listState, loadingMore) {
            snapshotFlow {
                val layout = listState.layoutInfo
                (layout.visibleItemsInfo.lastOrNull()?.index ?: -1) to layout.totalItemsCount
            }.collect { (lastVisible, total) ->
                if (!loadingMore && total > 0 && lastVisible >= total - 3) loadMore()
            }
        }
    }
}

const val HOME_TAB_FOR_YOU = 0
const val HOME_TAB_EXPLORE = 1

/**
 * Minimal top header with two tabs only ("Untuk kamu" and "Jelajahi") plus the
 * Replay year badge right beside "Jelajahi", aligned horizontally with the
 * top-bar account button.
 */
@Composable
fun HomeTopTabBar(
    forYouLabel: String,
    exploreLabel: String,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    overDarkBackdrop: Boolean,
    replayYear: ReplayYearBadge? = null,
    showExploreTab: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!showExploreTab) {
            Text(
                text = forYouLabel,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
                color = if (overDarkBackdrop) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        } else {
            HomeTopTabPill(
                label = forYouLabel,
                selected = selectedTab == HOME_TAB_FOR_YOU,
                overDarkBackdrop = overDarkBackdrop,
                onClick = {
                    if (selectedTab != HOME_TAB_FOR_YOU) {
                        if (HapticsSettings.enabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSelectTab(HOME_TAB_FOR_YOU)
                    }
                },
            )
            HomeTopTabPill(
                label = exploreLabel,
                selected = selectedTab == HOME_TAB_EXPLORE,
                overDarkBackdrop = overDarkBackdrop,
                onClick = {
                    if (selectedTab != HOME_TAB_EXPLORE) {
                        if (HapticsSettings.enabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSelectTab(HOME_TAB_EXPLORE)
                    }
                },
            )
        }
        if (replayYear != null) {
            Spacer(Modifier.width(2.dp))
            ReplayYearButton(replayYear, height = 26.dp)
        }
    }
}

@Composable
private fun HomeTopTabPill(
    label: String,
    selected: Boolean,
    overDarkBackdrop: Boolean,
    onClick: () -> Unit,
) {
    val activeBg = if (overDarkBackdrop) Color.White else MaterialTheme.colorScheme.onSurface
    val activeFg = if (overDarkBackdrop) Color(0xFF141414) else MaterialTheme.colorScheme.surface
    val inactiveFg = if (overDarkBackdrop) {
        Color.White.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    }
    val bgColor by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        label = "homeTabBg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) activeFg else inactiveFg,
        label = "homeTabFg",
    )
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp,
            ),
            color = fgColor,
            maxLines = 1,
        )
    }
}

/**
 * Full-screen vertical swipeable Player-style discovery view for the Jelajahi tab.
 * Reuses the real Player components: [MeshGradientBackground], [SyncedLyricsPanel],
 * [ThinSlider], and [TransportRow], and auto-swipes to the next song when finished.
 */
@Composable
private fun ExploreVerticalFeed(
    state: UiState<List<HomeShelf>>,
    contentPadding: PaddingValues,
    currentSong: Song?,
    isPlaying: Boolean,
    playbackPosition: PlaybackPosition?,
    playbackPositionMs: Long,
    playbackDurationMs: Long,
    lyrics: List<LyricLine>?,
    lyricsChecked: Boolean,
    isCurrentLiked: Boolean,
    onToggleLike: ((ShelfItem) -> Unit)?,
    onItemClick: (ShelfItem, String) -> Unit,
    onPlayPauseToggle: (() -> Unit)?,
    onSeekTo: ((Long) -> Unit)?,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    onRetry: () -> Unit,
    onLoadMore: (() -> Unit)?,
    loadingMore: Boolean,
    initialPage: Int = 0,
    onPageChanged: (Int) -> Unit = {},
    savedSongId: String? = null,
    savedPositionMs: Long = 0L,
    savedDurationMs: Long = 0L,
    savedLyrics: List<LyricLine>? = null,
    onSavePlayback: (videoId: String, positionMs: Long, durationMs: Long) -> Unit = { _, _, _ -> },
) {
    var showFullLyrics by rememberSaveable { mutableStateOf(false) }
    var currentCanvas by remember(currentSong?.videoId) { mutableStateOf<CanvasArtwork?>(null) }
    LaunchedEffect(currentSong?.videoId) {
        currentCanvas = currentSong?.let { song ->
            runCatching { PlayerPlatform.host.canvasFor(song) }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E10)),
    ) {
        when (state) {
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color.White.copy(alpha = 0.85f))
            }
            is UiState.Error -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentPadding.calculateTopPadding(), bottom = contentPadding.calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) {
                MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
            }
            is UiState.Success -> {
                val trackEntries = remember(state.data) {
                    buildList {
                        val seen = HashSet<String>()
                        state.data.forEach { shelf ->
                            shelf.items.forEach { item ->
                                val videoId = item.videoId
                                if (videoId != null && seen.add(videoId)) {
                                    add(item to shelf.title)
                                }
                            }
                        }
                    }
                }
                if (trackEntries.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        MessageState(stringResource(Res.string.recommendations_empty))
                    }
                } else {
                    val restoredPage = remember(savedSongId, initialPage, trackEntries.size) {
                        val bySaved = savedSongId?.let { id -> trackEntries.indexOfFirst { it.first.videoId == id } } ?: -1
                        when {
                            bySaved >= 0 -> bySaved
                            else -> initialPage.coerceIn(0, trackEntries.lastIndex)
                        }
                    }
                    val pagerState = rememberPagerState(initialPage = restoredPage, pageCount = { trackEntries.size })
                    val scope = rememberCoroutineScope()
                    val latestEntries by rememberUpdatedState(trackEntries)
                    val latestOnItemClick by rememberUpdatedState(onItemClick)
                    val latestOnLoadMore by rememberUpdatedState(onLoadMore)
                    val latestOnPageChanged by rememberUpdatedState(onPageChanged)
                    val latestOnSavePlayback by rememberUpdatedState(onSavePlayback)
                    val isCurrentTrack = trackEntries.map { it.first }.playingItemMatcher(currentSong)

                    // Trigger pagination when swiping near the bottom of loaded tracks.
                    LaunchedEffect(pagerState, loadingMore, trackEntries.size) {
                        snapshotFlow { pagerState.currentPage }.collect { page ->
                            if (!loadingMore && page >= trackEntries.size - 3) {
                                latestOnLoadMore?.invoke()
                            }
                        }
                    }

                    // Auto-play ONLY when the user manually swipes to a different page.
                    var lastSettledPage by remember { mutableIntStateOf(restoredPage) }
                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.settledPage }.collect { settled ->
                            if (settled != lastSettledPage && !pagerState.isScrollInProgress) {
                                lastSettledPage = settled
                                latestOnPageChanged(settled)
                                val entry = latestEntries.getOrNull(settled) ?: return@collect
                                latestOnItemClick(entry.first, entry.second)
                            }
                        }
                    }

                    // Save the active song and its playback timestamp in session memory.
                    LaunchedEffect(pagerState.settledPage, currentSong?.videoId, playbackPositionMs, playbackDurationMs) {
                        val page = pagerState.settledPage
                        val entry = trackEntries.getOrNull(page) ?: return@LaunchedEffect
                        val videoId = entry.first.videoId ?: return@LaunchedEffect
                        if (isCurrentTrack(entry.first)) {
                            latestOnSavePlayback(videoId, playbackPositionMs, playbackDurationMs)
                        }
                    }

                    // Auto-swipe to the next song when the current song reaches its end.
                    var lastAutoAdvancedKey by remember { mutableStateOf("") }
                    LaunchedEffect(pagerState.settledPage, currentSong?.videoId, playbackPositionMs, playbackDurationMs, trackEntries.size) {
                        val page = pagerState.settledPage
                        val entry = trackEntries.getOrNull(page) ?: return@LaunchedEffect
                        val videoId = entry.first.videoId ?: return@LaunchedEffect
                        if (!isCurrentTrack(entry.first)) return@LaunchedEffect
                        if (playbackDurationMs > 3_000L && playbackPositionMs >= playbackDurationMs - 1_000L) {
                            val key = "$page:$videoId"
                            if (lastAutoAdvancedKey != key && page < trackEntries.lastIndex) {
                                lastAutoAdvancedKey = key
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    }

                    val swipeHint = stringResource(Res.string.explore_swipe_hint)

                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val (item, shelfTitle) = trackEntries[page]
                        val isCurrent = isCurrentTrack(item)
                        val isSavedMatch = !isCurrent && item.videoId != null && item.videoId == savedSongId
                        ExploreSongPage(
                            item = item,
                            isCurrent = isCurrent,
                            hasTrackState = isCurrent || isSavedMatch,
                            isPlaying = isCurrent && isPlaying,
                            isLiked = isCurrent && isCurrentLiked,
                            canvas = if (isCurrent) currentCanvas else null,
                            playbackPosition = playbackPosition,
                            positionMs = when {
                                isCurrent -> playbackPositionMs
                                isSavedMatch -> savedPositionMs
                                else -> 0L
                            },
                            durationMs = when {
                                isCurrent -> playbackDurationMs
                                isSavedMatch -> savedDurationMs
                                else -> 0L
                            },
                            lyrics = when {
                                isCurrent -> lyrics
                                isSavedMatch -> savedLyrics
                                else -> null
                            },
                            lyricsChecked = if (isCurrent) lyricsChecked else true,
                            canPrev = page > 0,
                            canNext = page < trackEntries.lastIndex,
                            showSwipeHint = page == 0 && trackEntries.size > 1,
                            swipeHintText = swipeHint,
                            topPadding = contentPadding.calculateTopPadding(),
                            bottomPadding = contentPadding.calculateBottomPadding(),
                            onToggleLike = onToggleLike?.let { handler -> { handler(item) } },
                            onOpenFullLyrics = { showFullLyrics = true },
                            onPlayPause = {
                                if (isCurrent && onPlayPauseToggle != null) {
                                    onPlayPauseToggle()
                                } else {
                                    onItemClick(item, shelfTitle)
                                }
                            },
                            onPrev = {
                                if (page > 0) {
                                    scope.launch { pagerState.animateScrollToPage(page - 1) }
                                }
                            },
                            onNext = {
                                if (page < trackEntries.lastIndex) {
                                    scope.launch { pagerState.animateScrollToPage(page + 1) }
                                }
                            },
                            onSeekTo = onSeekTo,
                            onMoreClick = onItemLongPress?.let { handler -> { handler(item) } },
                        )
                    }

                    // Back button closes full lyrics overlay first instead of closing the app.
                    PlayerBackHandler(enabled = showFullLyrics) {
                        showFullLyrics = false
                    }

                    // Full-screen synced lyrics overlay opened when tapping the 2-line preview.
                    val activeEntry = trackEntries.getOrNull(pagerState.settledPage)
                    if (showFullLyrics && activeEntry != null && playbackPosition != null) {
                        val activeItem = activeEntry.first
                        val activeKey = activeItem.videoId ?: activeItem.title
                        val activePalette = rememberArtworkColors(activeItem.thumbnailUrl.artworkAt(1080))
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0E0E10)),
                        ) {
                            MeshGradientBackground(
                                palette = activePalette,
                                trackKey = activeKey,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.42f)),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        top = contentPadding.calculateTopPadding() + 4.dp,
                                        bottom = contentPadding.calculateBottomPadding() + 12.dp,
                                        start = 20.dp,
                                        end = 20.dp,
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = activeItem.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = activeItem.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.7f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isCurrentTrack(activeItem) && onPlayPauseToggle != null) {
                                                onPlayPauseToggle()
                                            } else {
                                                onItemClick(activeItem, activeEntry.second)
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrentTrack(activeItem) && isPlaying) {
                                                Icons.Rounded.Pause
                                            } else {
                                                Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                SyncedLyricsPanel(
                                    lines = lyrics.orEmpty(),
                                    trackKey = activeKey,
                                    position = playbackPosition,
                                    looking = !lyricsChecked && lyrics == null,
                                    isPlaying = isPlaying,
                                    onSeekToLine = { targetMs -> onSeekTo?.invoke(targetMs) },
                                    centerFocus = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .clickable { showFullLyrics = false }
                                        .padding(horizontal = 20.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Sembunyikan Lirik",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                        ),
                                        color = Color.White,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreSongPage(
    item: ShelfItem,
    isCurrent: Boolean,
    hasTrackState: Boolean = isCurrent,
    isPlaying: Boolean,
    isLiked: Boolean,
    canvas: CanvasArtwork?,
    playbackPosition: PlaybackPosition?,
    positionMs: Long,
    durationMs: Long,
    lyrics: List<LyricLine>?,
    lyricsChecked: Boolean,
    canPrev: Boolean,
    canNext: Boolean,
    showSwipeHint: Boolean,
    swipeHintText: String,
    topPadding: Dp,
    bottomPadding: Dp,
    onToggleLike: (() -> Unit)?,
    onOpenFullLyrics: () -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: ((Long) -> Unit)?,
    onMoreClick: (() -> Unit)?,
) {
    val artModel = item.thumbnailUrl.artworkAt(1080)
    val trackKey = item.videoId ?: item.title
    val palette = rememberArtworkColors(artModel)
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val reportedPositionMs = playbackPosition?.takeIf { isCurrent }?.let { rememberLyricPlayhead(it).positionMs } ?: positionMs
    var smoothPositionMs by remember(trackKey) { mutableLongStateOf(reportedPositionMs) }
    LaunchedEffect(trackKey, isCurrent, isPlaying, reportedPositionMs) {
        if (!isCurrent || !isPlaying) {
            smoothPositionMs = reportedPositionMs
            return@LaunchedEffect
        }
        if (kotlin.math.abs(smoothPositionMs - reportedPositionMs) > 600L) {
            smoothPositionMs = reportedPositionMs
        }
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaMs = ((frameNanos - lastNanos) / 1_000_000L).coerceIn(0L, 100L)
                    smoothPositionMs += deltaMs
                }
                lastNanos = frameNanos
            }
        }
    }
    val livePositionMs = if (isCurrent && isPlaying) smoothPositionMs else reportedPositionMs
    val shownPositionMs = if (dragging && durationMs > 0L) (dragFraction * durationMs).toLong() else livePositionMs
    val progress = if (dragging) {
        dragFraction
    } else if (durationMs > 0L) {
        (livePositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Intro dots before the first synced lyric line begins (mirrors full lyrics overlay).
    val firstLyricLine = if (hasTrackState && !lyrics.isNullOrEmpty()) lyrics.first() else null
    val inIntroGap = firstLyricLine != null && firstLyricLine.timeMs > 200L && livePositionMs < firstLyricLine.timeMs
    val introProgress = if (inIntroGap && firstLyricLine != null) {
        (livePositionMs.toFloat() / firstLyricLine.timeMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Current + next synced lyric lines and smooth running sweep progress.
    val activeLyricState: Triple<String, String, Float>? = if (!hasTrackState || lyrics.isNullOrEmpty() || inIntroGap) {
        null
    } else {
        val activeIndex = lyrics.indexOfLast { it.timeMs <= livePositionMs }.coerceAtLeast(0)
        val activeLine = lyrics.getOrNull(activeIndex)
        val nextLine = lyrics.getOrNull(activeIndex + 1)
        val current = activeLine?.text.orEmpty()
        val next = nextLine?.text.orEmpty()
        val startMs = activeLine?.timeMs ?: 0L
        val endMs = activeLine?.sungUntilMs ?: nextLine?.timeMs ?: (startMs + 3_500L)
        val span = (endMs - startMs).coerceAtLeast(400L).toFloat()
        val sweep = ((livePositionMs - startMs).toFloat() / span).coerceIn(0f, 1f)
        if (current.isBlank() && next.isBlank()) null else Triple(current, next, sweep)
    }

    val mediaModifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.64f)
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Black,
                    0.58f to Color.Black,
                    0.84f to Color.Black.copy(alpha = 0.35f),
                    1.0f to Color.Transparent,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
        .clickable(onClick = onPlayPause)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Exact real Player animated mesh gradient backdrop.
        MeshGradientBackground(
            palette = palette,
            trackKey = trackKey,
            modifier = Modifier.fillMaxSize(),
        )

        // 2. Looping Canvas video (when available) or full-bleed artwork seamlessly fading into mesh gradient.
        if (isCurrent && canvas != null) {
            CanvasArtworkPlayer(
                canvas = canvas,
                isPlaying = isPlaying,
                modifier = mediaModifier.align(Alignment.TopCenter),
            )
        } else {
            AsyncImage(
                model = artModel,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = mediaModifier.align(Alignment.TopCenter),
            )
        }

        // Centered Play icon shown ONLY when paused, with NO background circle.
        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.64f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onPlayPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(64.dp),
                )
            }
        }

        // Subtle dark lower tint for crisp white text over bright palettes.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.50f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.38f to Color.Black.copy(alpha = 0.28f),
                        1.0f to Color.Black.copy(alpha = 0.56f),
                    ),
                ),
        )

        // 3. Bottom controls layout: enlarged 2-line lyrics above title/artist.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = bottomPadding + 8.dp,
                ),
        ) {
            // Always-visible enlarged 2-line running synced lyric preview (with intro dots) ABOVE the title.
            val loadingText = stringResource(Res.string.lyrics_loading_short)
            val unavailableText = stringResource(Res.string.lyrics_unavailable_short)
            val canOpenLyrics = hasTrackState && (activeLyricState != null || inIntroGap)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = canOpenLyrics, onClick = onOpenFullLyrics)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    inIntroGap && firstLyricLine != null -> {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 6.dp),
                            ) {
                                repeat(3) { idx ->
                                    val dotStart = idx / 3f
                                    val dotEnd = (idx + 1) / 3f
                                    val dotFill = ((introProgress - dotStart) / (dotEnd - dotStart)).coerceIn(0f, 1f)
                                    val dotAlpha = 0.28f + 0.72f * dotFill
                                    val dotScale = 0.84f + 0.24f * dotFill
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .graphicsLayer {
                                                scaleX = dotScale
                                                scaleY = dotScale
                                            }
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = dotAlpha)),
                                    )
                                }
                            }
                            Text(
                                text = firstLyricLine.text.ifBlank { " " },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = Color.White.copy(alpha = 0.56f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    hasTrackState && activeLyricState != null -> {
                        val (currentLine, nextLine, sweep) = activeLyricState
                        val softStart = (sweep - 0.04f).coerceIn(0.0f, 0.96f)
                        val softEnd = (sweep + 0.14f).coerceIn(softStart + 0.02f, 1.0f)
                        val runningBrush = Brush.horizontalGradient(
                            0.0f to Color.White,
                            softStart to Color.White,
                            softEnd to Color.White.copy(alpha = 0.42f),
                            1.0f to Color.White.copy(alpha = 0.42f),
                        )
                        AnimatedContent(
                            targetState = currentLine to nextLine,
                            transitionSpec = {
                                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                    (slideOutVertically { -it / 2 } + fadeOut())
                            },
                            label = "exploreLyricPair",
                            modifier = Modifier.weight(1f),
                        ) { (line1, line2) ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = line1,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 24.sp,
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        brush = runningBrush,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = line2.ifBlank { " " },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 24.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color.White.copy(alpha = 0.56f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = if (isCurrent && !lyricsChecked) loadingText else unavailableText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = Color.White.copy(alpha = 0.56f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = " ",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = if (canOpenLyrics) 0.75f else 0.30f),
                    modifier = Modifier.size(24.dp),
                )
            }

            // Song Title + Artist on left, Star + Horizontal 3-dot menu on right.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 27.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.sp,
                        ),
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (onToggleLike != null) {
                    IconButton(onClick = onToggleLike) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (isLiked) Color.White else Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                if (onMoreClick != null) {
                    IconButton(onClick = onMoreClick) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // Exact real Player ThinSlider scrubber + elapsed / remaining timestamps.
            ThinSlider(
                value = progress,
                onValueChange = { value ->
                    if (isCurrent && durationMs > 0L && onSeekTo != null) {
                        dragging = true
                        dragFraction = value
                    }
                },
                onValueChangeFinished = {
                    if (isCurrent && durationMs > 0L && onSeekTo != null) {
                        onSeekTo((dragFraction * durationMs).toLong())
                    }
                    dragging = false
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatExploreTime(shownPositionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Text(
                    text = if (durationMs > 0L) {
                        "-" + formatExploreTime((durationMs - shownPositionMs).coerceAtLeast(0L))
                    } else {
                        "--:--"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }

            if (showSwipeHint) {
                var hintVisible by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(3_500L)
                    hintVisible = false
                }
                val bounce = rememberInfiniteTransition(label = "swipeHintBounce")
                val offsetY by bounce.animateFloat(
                    initialValue = 2f,
                    targetValue = -6f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 700),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "swipeHintOffset",
                )
                AnimatedVisibility(
                    visible = hintVisible,
                    enter = fadeIn(),
                    exit = fadeOut(animationSpec = tween(500)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .graphicsLayer { translationY = offsetY * density },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = swipeHintText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                }
            }
        }
    }
}

private fun formatExploreTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}

/**
 * Home's chips: separate pills, matching Library's filter chips, in a
 * faint fill that scroll sideways, the selected one solid. There is no "All":
 * tapping the selected chip again clears it, back to the whole feed.
 */
@Composable
private fun HomeChipRow(
    chips: List<HomeChip>,
    selected: HomeChip?,
    onSelect: (HomeChip?) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
        horizontalArrangement = Arrangement.spacedBy(CHIP_SPACING),
    ) {
        items(chips) { chip ->
            HomeChipItem(
                title = chip.title,
                selected = chip == selected,
                onClick = {
                    if (HapticsSettings.enabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onSelect(if (chip == selected) null else chip)
                },
            )
        }
    }
}

@Composable
private fun HomeChipItem(title: String, selected: Boolean, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    val fill by animateColorAsState(if (selected) ink else ink.copy(alpha = CHIP_FILL_ALPHA), label = "chipFill")
    val label by animateColorAsState(if (selected) MaterialTheme.colorScheme.surface else ink, label = "chipLabel")
    Box(
        modifier = Modifier
            .height(CHIP_HEIGHT)
            .clip(CircleShape)
            .background(fill)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = label,
            maxLines = 1,
        )
    }
}

/** Same pill as Library's Playlists / Albums / Artists chips. */
private val CHIP_HEIGHT = 34.dp
private val CHIP_SPACING = 8.dp
/** The unselected chip's fill: the page's ink, faint enough to sit on the backdrop. */
private const val CHIP_FILL_ALPHA = 0.1f

/**
 * Home's rows in the listener's order.
 *
 * [shelves] is the feed as it arrived; the layout is an arrangement of keys,
 * so this builds the feed's own order first (Top Picks, the lead shelf, Find
 * Your Mood, the rest) and lets [HomeLayout.arrange] reorder and hide it. A
 * row the layout has never seen stays at the end, in feed order, which is how
 * a shelf YouTube has just added, or a built-in added in a later version,
 * appears without the listener having to opt in.
 */
private fun androidx.compose.foundation.lazy.LazyListScope.homeRows(
    shelves: List<HomeShelf>,
    layout: HomeLayout,
    topPicks: List<TopPick>?,
    topPicksLoading: Boolean,
    listenerName: String?,
    onTopPickClick: ((TopPick, String) -> Unit)?,
    onTopPickLongPress: ((TopPick) -> Unit)?,
    onMoodClick: ((TopPickMood, String) -> Unit)?,
    onMoodsShowAll: () -> Unit,
    moodSeed: Int,
    onItemClick: (ShelfItem, String) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    currentSong: Song?,
    isPlaying: Boolean,
    speedDialGrid: Boolean,
) {
    val speedDialKey = if (speedDialGrid) {
        shelves.firstOrNull { isSpeedDialSource(it.title) && it.items.isNotEmpty() }
            ?.let { HomeLayout.keyForShelf(it.title, RECENTS_TITLE) }
    } else {
        null
    }
    val natural = buildList {
        if (onTopPickClick != null) {
            add(HomeSectionPref(HomeLayout.TOP_PICKS, "Top Picks"))
        }
        shelves.forEachIndexed { index, shelf ->
            add(HomeSectionPref(HomeLayout.keyForShelf(shelf.title, RECENTS_TITLE), shelf.title))
            // Find Your Mood follows the lead shelf, as on Apple Music's Home.
            if (index == 0 && onMoodClick != null) {
                add(HomeSectionPref(HomeLayout.FIND_YOUR_MOOD, "Find Your Mood"))
            }
        }
        if (shelves.isEmpty() && onMoodClick != null) {
            add(HomeSectionPref(HomeLayout.FIND_YOUR_MOOD, "Find Your Mood"))
        }
    }.distinctBy { it.key }
    // The feed already avoids repeat titles, but a duplicate key must never
    // reach the lazy list: two items with one key would crash on scroll.
    val shelfByKey = shelves.distinctBy { HomeLayout.keyForShelf(it.title, RECENTS_TITLE) }
        .associateBy { HomeLayout.keyForShelf(it.title, RECENTS_TITLE) }
    layout.arrange(natural).withSpeedDialLeading(speedDialKey, layout).forEach { section ->
        when (section.key) {
            HomeLayout.TOP_PICKS -> when {
                !topPicks.isNullOrEmpty() -> item(key = "top-picks") {
                    TopPicksShelf(
                        picks = topPicks,
                        listenerName = listenerName,
                        onClick = onTopPickClick!!,
                        onLongPress = onTopPickLongPress,
                    )
                }
                topPicks == null && topPicksLoading -> topPicksSkeleton()
            }
            HomeLayout.FIND_YOUR_MOOD -> item(key = "find-your-mood") {
                FindYourMoodShelf(onMoodClick!!, onMoodsShowAll, moodSeed)
            }
            else -> shelfByKey[section.key]?.let { shelf ->
                item(key = section.key) {
                    val openItem: (ShelfItem) -> Unit = { item -> onItemClick(item, shelf.title) }
                    if (section.key == speedDialKey) {
                        val title = stringResource(Res.string.speed_dial)
                        SpeedDialShelf(
                            shelf = shelf,
                            title = title,
                            onItemClick = { item -> onItemClick(item, title) },
                            onItemLongPress = onItemLongPress,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                        )
                    // Listen again and Quick picks are lists on the web player,
                    // as Recents is here: one pager for all three.
                    } else if (shelf.layout == ShelfLayout.LIST ||
                        shelf.title.equals(RECENTS_TITLE, ignoreCase = true)
                    ) {
                        RecentShelf(
                            shelf = shelf,
                            onItemClick = openItem,
                            onItemLongPress = onItemLongPress,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                        )
                    } else {
                        Shelf(
                            shelf = shelf,
                            onItemClick = openItem,
                            onItemLongPress = onItemLongPress,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            largeHeader = true,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Speed dial at the head of Home, unless the listener has placed its shelf.
 *
 * Switched on, it is the row meant to be at hand, so it leads. A listener who
 * has moved that shelf in the Home editor has said where they want it, and
 * that place stands.
 */
private fun List<HomeSectionPref>.withSpeedDialLeading(key: String?, layout: HomeLayout): List<HomeSectionPref> {
    if (key == null || layout.sections.any { it.key == key }) return this
    val at = indexOfFirst { it.key == key }
    if (at <= 0) return this
    return toMutableList().also { it.add(0, it.removeAt(at)) }
}

/** The same four-rows-per-page treatment used by an artist's Top songs. */
@Composable
private fun RecentShelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    currentSong: Song?,
    isPlaying: Boolean,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        RecentSectionHeader(title = localizeShelfTitle(shelf.title), subtitle = localizeShelfSubtitle(shelf.subtitle))
        val isCurrentItem = shelf.items.playingItemMatcher(currentSong)
        BoxWithConstraints {
            val columnWidth = trackColumnWidth(maxWidth)
            ShelfRow(
                contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(shelf.items.chunked(RECENT_TRACKS_PER_COLUMN)) { column ->
                    Column(Modifier.width(columnWidth)) {
                        column.forEach { item ->
                            RecentTrackRow(
                                item = item,
                                onClick = { onItemClick(item) },
                                onLongPress = onItemLongPress?.let { { it(item) } },
                                isCurrent = isCurrentItem(item),
                                isPlaying = isCurrentItem(item) && isPlaying,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSectionHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .padding(horizontal = PAGE_GUTTER, vertical = 10.dp)
            .fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = largeSectionTitleStyle(),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (SHOW_HOME_SECTION_SUBTITLES && subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecentTrackRow(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    isCurrent: Boolean,
    isPlaying: Boolean,
) {
    CompactTrackRow(
        title = item.title,
        subtitle = item.subtitle,
        thumbnailUrl = item.thumbnailUrl,
        onClick = onClick,
        onLongPress = onLongPress,
        isCurrent = isCurrent,
        isPlaying = isPlaying,
        isVideo = item.isVideo,
    )
}

/**
 * One row of Recents' four-to-a-column pager. Public so the desktop artist page
 * can list its top songs the same way.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CompactTrackRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    /** A music video: its thumbnail at 16:9 rather than squared off. */
    isVideo: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.trackArtSize(48.dp, isVideo)) {
            AsyncImage(
                model = thumbnailUrl.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(7.dp))
                    .thumbnailBorder(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onLongPress != null) {
            RowMoreButton(onClick = onLongPress)
        }
    }
}

/**
 * Listen now's large heading, with the wordmark stacked above it.
 *
 * Only the home tab carries it — the top bar no longer shows the logo, so this
 * is where the app's mark lives. Its height is taken from the heading's own
 * font size rather than a fixed dp, so the two keep their proportion under the
 * system font scale.
 */
@Composable
private fun HomeTitle(
    title: String,
    replayYear: ReplayYearBadge? = null,
    /** The Santa cap is worn, and this is its tap. Null for no cap. */
    onSantaCapTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val style = MaterialTheme.typography.displayLarge
    val logoHeight = with(LocalDensity.current) { (style.fontSize * LOGO_TO_FONT).toDp() }
    // The cap's brim rests along the wordmark's whole top stroke; the rest of
    // it rises above the mark, so the heading makes room for it.
    val capWidth = logoHeight * LOGO_ASPECT * (CAP_BRIM_TO_LOGO / CAP_BRIM_WIDTH)
    val capHeight = capWidth * (CAP_UNITS_H / CAP_UNITS_W)
    val capX = logoHeight * LOGO_ASPECT * CAP_ANCHOR_X - capWidth * CAP_BRIM_X
    val capY = logoHeight * CAP_ANCHOR_Y - capHeight * CAP_BRIM_Y
    val topPadding = if (onSantaCapTap != null) maxOf(8.dp, -capY + 4.dp) else 8.dp
    Column(modifier = modifier.padding(start = PAGE_GUTTER, end = PAGE_GUTTER, top = topPadding, bottom = 8.dp)) {
        // The wordmark, and the year story's button right after it when there
        // is a year to tell. Sized off the wordmark so the two keep their
        // proportion under the system font scale.
        Row(
            modifier = Modifier.padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val scope = rememberCoroutineScope()
            val haptics = LocalHapticFeedback.current
            // A springy wobble on the cap's layer when it is tapped: only the
            // layer's rotation changes, nothing is recomposed or redrawn.
            val wobble = remember { Animatable(0f) }
            val capTap: (() -> Unit)? = onSantaCapTap?.let { tap ->
                {
                    if (HapticsSettings.enabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    tap()
                    scope.launch {
                        wobble.snapTo(0f)
                        wobble.animateTo(0f, spring(dampingRatio = 0.28f, stiffness = 260f), initialVelocity = 420f)
                    }
                }
            }
            // Sized by the wordmark alone, so the cap, which is taller than
            // the mark, overflows it without moving anything in the row.
            Box(
                modifier = Modifier
                    .height(logoHeight)
                    .aspectRatio(LOGO_ASPECT)
                    .then(
                        if (capTap != null) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = capTap,
                            )
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_logo),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxSize(),
                )
                if (capTap != null) {
                    val label = stringResource(Res.string.santa_cap_play)
                    SantaCap(
                        Modifier
                            .wrapContentSize(Alignment.TopStart, unbounded = true)
                            .offset(capX, capY)
                            .size(capWidth, capHeight)
                            .graphicsLayer {
                                rotationZ = CAP_TILT + wobble.value
                                transformOrigin = TransformOrigin(CAP_BRIM_X, CAP_BRIM_Y)
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClickLabel = label,
                                onClick = capTap,
                            ),
                    )
                }
            }
            if (replayYear != null) {
                Spacer(Modifier.width(14.dp))
                ReplayYearButton(replayYear, height = logoHeight * 0.68f)
            }
        }
        // "Listen now" is hidden for now; the wordmark above stays.
        // Text(
        //     text = title,
        //     style = style,
        //     color = MaterialTheme.colorScheme.onBackground,
        // )
    }
}

/** The wordmark's height against the heading's font size. */
private const val LOGO_TO_FONT = 0.9f

/** ic_logo's viewport, 730 x 484. */
private const val LOGO_ASPECT = 730f / 484f

/** The Santa cap's brim against the wordmark's width: about as long as its top stroke. */
private const val CAP_BRIM_TO_LOGO = 0.66f
/**
 * Where the brim's middle sits, as fractions of the mark: tipped as it is, its
 * low left corner overhangs the top stroke's left end, clear of the stroke
 * below, and its raised right end comes down onto the top stroke rather than
 * leaving a hollow under it.
 */
private const val CAP_ANCHOR_X = 0.52f
private const val CAP_ANCHOR_Y = 0.21f
/** Worn at a jaunty angle, tipped to the left. */
private const val CAP_TILT = -18f

/** Home's section headings, big and bold as on Apple Music's Home. */
@Composable
private fun largeSectionTitleStyle(): TextStyle =
    MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp)

/**
 * Whether Home's section headings show the feed's subtitle line under them.
 * Off for now; flip it back to bring the subtitles back.
 */
private const val SHOW_HOME_SECTION_SUBTITLES = false

/**
 * Shared by the home feed, Explore and Library so headings line up across tabs.
 *
 * [onShowAll] is only ever set on Library, whose rows stop at five cards
 * rather than running the shelf's whole length — see [LibraryGridShelf].
 * Home and Explore never pass it, so their heading is unchanged.
 *
 * [large] is Home's bigger heading. There, [onShowAll] is a chevron right
 * after the title rather than a "Show all" link, and the whole title opens it,
 * as on Apple Music.
 */
/**
 * The heading's chevron: its stroke about the title's cap height. The glyph
 * sits ~11dp into its box, so it is pulled back to leave ~9dp of air after the
 * title, a touch more than Apple Music's.
 */
private val HEADER_CHEVRON_SIZE = 28.dp
private val HEADER_CHEVRON_PULL = (-2).dp

@Composable
internal fun SectionHeader(
    title: String,
    subtitle: String = "",
    onShowAll: (() -> Unit)? = null,
    large: Boolean = false,
) {
    val displayTitle = localizeShelfTitle(title)
    val displaySubtitle = localizeShelfSubtitle(subtitle)
    Row(
        modifier = Modifier
            .padding(horizontal = PAGE_GUTTER, vertical = 10.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            val chevron = large && onShowAll != null
            Row(
                modifier = if (chevron) Modifier.clickable(onClick = onShowAll!!) else Modifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = displayTitle,
                    style = if (large) largeSectionTitleStyle() else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (chevron) {
                    Icon(
                        imageVector = BitChordIcons.ChevronRight,
                        contentDescription = stringResource(Res.string.show_all),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .offset(x = HEADER_CHEVRON_PULL)
                            .size(HEADER_CHEVRON_SIZE),
                    )
                }
            }
            if (displaySubtitle.isNotBlank() && (SHOW_HOME_SECTION_SUBTITLES || !large)) {
                Text(
                    text = displaySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onShowAll != null && !large) {
            Text(
                text = stringResource(Res.string.show_all),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable(onClick = onShowAll)
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            )
        }
    }
}
@Composable
internal fun localizeShelfTitle(title: String): String {
    val trimmed = title.trim()
    return when {
        trimmed.equals("Recents", ignoreCase = true) ||
            trimmed.equals("Recently played", ignoreCase = true) ||
            trimmed.equals("Gần đây", ignoreCase = true) ||
            trimmed.equals("最近", ignoreCase = true) ->
            stringResource(Res.string.shelf_recents)
        trimmed.equals("Playlists", ignoreCase = true) ||
            trimmed.equals("Danh sách phát", ignoreCase = true) ||
            trimmed.equals("再生リスト", ignoreCase = true) ->
            stringResource(Res.string.playlists)
        trimmed.equals("Albums", ignoreCase = true) ||
            trimmed.equals("Album", ignoreCase = true) ||
            trimmed.equals("アルバム", ignoreCase = true) ->
            stringResource(Res.string.albums)
        trimmed.equals("Artists", ignoreCase = true) ||
            trimmed.equals("Nghệ sĩ", ignoreCase = true) ||
            trimmed.equals("アーティスト", ignoreCase = true) ->
            stringResource(Res.string.artists)
        trimmed.equals("Subscriptions", ignoreCase = true) ||
            trimmed.equals("Đã đăng ký", ignoreCase = true) ||
            trimmed.equals("登録チャンネル", ignoreCase = true) ->
            stringResource(Res.string.subscriptions)
        trimmed.equals("Trending community playlists", ignoreCase = true) ||
            trimmed.equals("Danh sách phát cộng đồng thịnh hành", ignoreCase = true) ||
            trimmed.equals("Danh sách phát thịnh hành trong cộng đồng người dùng", ignoreCase = true) ||
            trimmed.equals("急上昇のコミュニティ再生リスト", ignoreCase = true) ->
            stringResource(Res.string.shelf_trending_community_playlists)
        trimmed.equals("Featured playlists for you", ignoreCase = true) ||
            trimmed.equals("Danh sách phát đề xuất cho bạn", ignoreCase = true) ||
            trimmed.equals("Danh sách phát nổi bật dành cho bạn", ignoreCase = true) ||
            trimmed.equals("おすすめの再生リスト", ignoreCase = true) ->
            stringResource(Res.string.shelf_featured_playlists_for_you)
        trimmed.equals("Quick picks", ignoreCase = true) ||
            trimmed.equals("Lựa chọn nhanh", ignoreCase = true) ||
            trimmed.equals("Chọn nhanh đài phát", ignoreCase = true) ||
            trimmed.equals("クイック ミックス", ignoreCase = true) ->
            stringResource(Res.string.shelf_quick_picks)
        trimmed.equals("Listen again", ignoreCase = true) ||
            trimmed.equals("Nghe lại", ignoreCase = true) ||
            trimmed.equals("もう一度聴く", ignoreCase = true) ->
            stringResource(Res.string.shelf_listen_again)
        trimmed.equals("Mixed for you", ignoreCase = true) ||
            trimmed.equals("Dành riêng cho bạn", ignoreCase = true) ||
            trimmed.equals("ミックス", ignoreCase = true) ->
            stringResource(Res.string.shelf_mixed_for_you)
        trimmed.startsWith("Similar to", ignoreCase = true) -> {
            val rest = trimmed.substring(10).trim()
            stringResource(Res.string.shelf_similar_to, rest)
        }
        trimmed.startsWith("Tương tự như", ignoreCase = true) -> {
            val rest = trimmed.substring(12).trim()
            stringResource(Res.string.shelf_similar_to, rest)
        }
        trimmed.equals("Forgotten favorites", ignoreCase = true) ||
            trimmed.equals("Giai điệu quen thuộc", ignoreCase = true) ||
            trimmed.equals("よく聴いたお気に入りの曲", ignoreCase = true) ->
            stringResource(Res.string.shelf_forgotten_favorites)
        trimmed.equals("Recommended music videos", ignoreCase = true) ||
            trimmed.equals("Video âm nhạc đề xuất", ignoreCase = true) ||
            trimmed.equals("おすすめのミュージック ビデオ", ignoreCase = true) ->
            stringResource(Res.string.shelf_recommended_music_videos)
        trimmed.equals("From your library", ignoreCase = true) ||
            trimmed.equals("Từ thư viện của bạn", ignoreCase = true) ||
            trimmed.equals("ライブラリから", ignoreCase = true) ->
            stringResource(Res.string.shelf_from_your_library)
        trimmed.equals("Charts", ignoreCase = true) ||
            trimmed.equals("Bảng xếp hạng", ignoreCase = true) ||
            trimmed.equals("チャート", ignoreCase = true) ->
            stringResource(Res.string.shelf_charts)
        trimmed.equals("New releases", ignoreCase = true) ||
            trimmed.equals("Bản phát hành mới", ignoreCase = true) ||
            trimmed.equals("最新リリース", ignoreCase = true) ->
            stringResource(Res.string.shelf_new_releases)
        trimmed.equals("Top music videos", ignoreCase = true) ||
            trimmed.equals("Video âm nhạc hàng đầu", ignoreCase = true) ||
            trimmed.equals("人気のミュージック ビデオ", ignoreCase = true) ->
            stringResource(Res.string.shelf_top_music_videos)
        trimmed.equals("For you", ignoreCase = true) ||
            trimmed.equals("Dành cho bạn", ignoreCase = true) ||
            trimmed.equals("あなたへのおすすめ", ignoreCase = true) ->
            stringResource(Res.string.shelf_for_you)
        trimmed.equals("Hits today", ignoreCase = true) ||
            trimmed.equals("Today's Hits", ignoreCase = true) ||
            trimmed.equals("Bản hit hôm nay", ignoreCase = true) ||
            trimmed.equals("今日のヒット曲", ignoreCase = true) ->
            stringResource(Res.string.shelf_hits_today)
        trimmed.equals("Artists on the rise", ignoreCase = true) ||
            trimmed.equals("Nghệ sĩ đang lên", ignoreCase = true) ->
            stringResource(Res.string.shelf_artists_on_the_rise)
        trimmed.equals("Concerts", ignoreCase = true) ||
            trimmed.equals("Buổi hòa nhạc", ignoreCase = true) ||
            trimmed.equals("コンサート", ignoreCase = true) ->
            stringResource(Res.string.shelf_concerts)
        trimmed.startsWith("Shorts", ignoreCase = true) ||
            trimmed.equals("Shorts nổi bật", ignoreCase = true) ||
            trimmed.equals("ショート", ignoreCase = true) ->
            stringResource(Res.string.shelf_shorts)
        trimmed.equals("Trending", ignoreCase = true) ||
            trimmed.equals("Thịnh hành", ignoreCase = true) ||
            trimmed.equals("急上昇", ignoreCase = true) ->
            stringResource(Res.string.shelf_trending)
        else -> title
    }
}
@Composable
internal fun localizeShelfSubtitle(subtitle: String): String {
    val trimmed = subtitle.trim()
    return when {
        trimmed.equals("TOP TUNES RIGHT NOW", ignoreCase = true) ||
            trimmed.equals("Top tunes right now", ignoreCase = true) ||
            trimmed.equals("Giai điệu hàng đầu hiện nay", ignoreCase = true) ||
            trimmed.equals("注目の曲", ignoreCase = true) ->
            stringResource(Res.string.shelf_top_tunes_right_now)
        trimmed.equals("From the community", ignoreCase = true) ||
            trimmed.equals("Từ cộng đồng", ignoreCase = true) ||
            trimmed.equals("コミュニティより", ignoreCase = true) ->
            stringResource(Res.string.shelf_from_the_community)
        trimmed.equals("YouTube Charts", ignoreCase = true) ||
            trimmed.equals("Bảng xếp hạng YouTube", ignoreCase = true) ||
            trimmed.equals("YouTube チャート", ignoreCase = true) ->
            stringResource(Res.string.shelf_youtube_charts)
        else -> subtitle
    }
}

@Composable
internal fun localizeCardSubtitle(subtitle: String): String {
    if (subtitle.isBlank()) return subtitle
    val delimiter = " • "
    val parts = subtitle.split(delimiter)
    val songLabel = stringResource(Res.string.shelf_song_item)
    val singleLabel = stringResource(Res.string.shelf_single)
    val chartLabel = stringResource(Res.string.shelf_chart)
    val playlistLabel = stringResource(Res.string.playlist)
    val localizedParts = parts.map { part ->
        val trimmed = part.trim()
        val lower = trimmed.lowercase(Locale.ROOT)
        when {
            trimmed.equals("Song", ignoreCase = true) || trimmed.equals("Titre", ignoreCase = true) ||
                trimmed.equals("Bài hát", ignoreCase = true) || trimmed.equals("曲", ignoreCase = true) -> songLabel
            trimmed.equals("Single", ignoreCase = true) || trimmed.equals("Đĩa đơn", ignoreCase = true) ||
                trimmed.equals("シングル", ignoreCase = true) -> singleLabel
            trimmed.equals("Chart", ignoreCase = true) || trimmed.equals("Bảng xếp hạng", ignoreCase = true) ||
                trimmed.equals("チャート", ignoreCase = true) -> chartLabel
            trimmed.equals("Playlist", ignoreCase = true) || trimmed.equals("Danh sách phát", ignoreCase = true) ||
                trimmed.equals("再生リスト", ignoreCase = true) -> playlistLabel
            lower.endsWith(" views") || lower.endsWith(" view") || lower.endsWith(" lượt xem") ||
                lower.endsWith(" 回視聴") || lower.endsWith("回視聴") -> {
                val count = trimmed.substringBeforeLast(' ', "").trim()
                if (count.any { it.isDigit() }) stringResource(Res.string.card_views_format, count) else part
            }
            lower.endsWith(" plays") || lower.endsWith(" play") || lower.endsWith(" lượt phát") ||
                lower.endsWith(" 回再生") || lower.endsWith("回再生") -> {
                val count = trimmed.substringBeforeLast(' ', "").trim()
                if (count.any { it.isDigit() }) stringResource(Res.string.card_plays_format, count) else part
            }
            lower.endsWith(" songs") || lower.endsWith(" song") || lower.endsWith(" bài hát") ||
                lower.endsWith(" 曲") || lower.endsWith("曲") -> {
                val count = trimmed.substringBeforeLast(' ', "").trim()
                if (count.any { it.isDigit() }) stringResource(Res.string.card_songs_format, count) else part
            }
            else -> part
        }
    }
    return localizedParts.joinToString(delimiter)
}

/**
 * [leadingCard] rides at the head of the row, ahead of the content — the
 * Library tab's "New playlist" tile, which belongs among the playlists rather
 * than in a bar somewhere above them. [onItemLongPress] opens the album /
 * playlist menu, and is null only where a card points at something with no
 * track list behind it to act on.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Shelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    leadingCard: (@Composable () -> Unit)? = null,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    /** Home's bigger heading; Explore and Mixes keep the smaller one. */
    largeHeader: Boolean = false,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        SectionHeader(shelf.title, shelf.subtitle, large = largeHeader)
        val isCurrentItem = shelf.items.playingItemMatcher(currentSong)
        ShelfRow(
            contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            leadingCard?.let { card -> item(key = "leading") { card() } }
            items(shelf.items) { item ->
                if (shelf.layout == ShelfLayout.VIDEO) {
                    VideoShelfCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongPress = onItemLongPress?.let { { it(item) } },
                        isCurrent = isCurrentItem(item),
                        isPlaying = isCurrentItem(item) && isPlaying,
                    )
                } else {
                    ShelfCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongPress = onItemLongPress?.let { { it(item) } },
                        isCurrent = isCurrentItem(item),
                        isPlaying = isCurrentItem(item) && isPlaying,
                    )
                }
            }
        }
    }
}

/**
 * A music video, as the web player lays one out: the thumbnail at its own
 * 16:9 rather than cropped into a square, the title and credit under it. About
 * as tall as the square cards, so a video shelf sits in the feed's rhythm.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoShelfCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier.width(VIDEO_CARD_WIDTH),
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    Column(
        modifier = modifier
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(VIDEO_ASPECT)
                .clip(RoundedCornerShape(12.dp))
                .thumbnailBorder(RoundedCornerShape(12.dp))
                .background(placeholderColor),
        ) {
            AsyncImage(
                // Video stills are not resizable googleusercontent art; the
                // largest the row listed is already about card size.
                model = item.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = localizeCardSubtitle(item.subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = subtitleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A music video's frame, or a square one when the listener asked for that — see [VideoThumbnails]. */
val VIDEO_ASPECT: Float get() = if (VideoThumbnails.square) 1f else 16f / 9f

/** Wide enough that a 16:9 card stands about as tall as a square [SHELF_CARD_WIDTH] one. */
val VIDEO_CARD_WIDTH: Dp get() = if (VideoThumbnails.square) SHELF_CARD_WIDTH else 248.dp

/**
 * A card that isn't a thing yet — the dashed "New playlist" tile at the head
 * of the Library's playlist row, sized to sit in line with the covers beside
 * it rather than as a button bolted above them.
 */
@Composable
internal fun NewShelfCard(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(SHELF_CARD_WIDTH),
    /** A full-colour mark drawn in place of [icon], for a card that stands for a brand. */
    logo: DrawableResource? = null,
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (logo != null) {
                // The mark is a disc with the bars cut out, so tinting it
                // leaves the bars clear: white on dark, black on light.
                Icon(
                    painter = painterResource(logo),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(44.dp),
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A device-folder card: mesh gradient in the folder's colours with its glyph
 * on top. One composable for local music, WebDAV and SMB rather than three
 * copies of the same box.
 */
@Composable
private fun ServiceCard(colors: List<Color>, trackKey: String, icon: ImageVector) {
    val palette = remember { MeshPalette(colors) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        MeshGradientBackground(
            palette = palette,
            trackKey = trackKey,
            continuous = true,
            blurRadius = 24.dp,
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(40.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ShelfCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier.width(SHELF_CARD_WIDTH),
    /** Set on a Library playlist card that's in [AppSettings.pinnedPlaylists][com.music.bitchord.data.settings.AppSettings.pinnedPlaylists]. */
    isPinned: Boolean = false,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
) {
    Column(
        modifier = modifier
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress),
    ) {
        when (item.browseId) {
            "local:downloads" -> {
                val palette = remember { MeshPalette(listOf(Color(0xFF1E3C72), Color(0xFF2A5298))) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    MeshGradientBackground(
                        palette = palette,
                        trackKey = "local:downloads",
                        continuous = true,
                        blurRadius = 24.dp,
                    )
                    Icon(
                        imageVector = BitChordIcons.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            "local:all" -> ServiceCard(
                colors = listOf(Color(0xFF134E5E), Color(0xFF71B280)),
                trackKey = "local:all",
                icon = Icons.Rounded.LibraryMusic,
            )
            "local:cache" -> ServiceCard(
                colors = listOf(Color(0xFF42275A), Color(0xFF734B6D)),
                trackKey = "local:cache",
                icon = Icons.Rounded.Cached,
            )
            "local:webdav" -> ServiceCard(
                colors = listOf(Color(0xFF3A1C71), Color(0xFFD76D77)),
                trackKey = "local:webdav",
                icon = Icons.Rounded.Folder,
            )
            "local:smb" -> ServiceCard(
                colors = listOf(Color(0xFF0F2027), Color(0xFF2C5364)),
                trackKey = "local:smb",
                icon = Icons.Rounded.Storage,
            )
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .thumbnailBorder(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    AsyncImage(
                        model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isPinned) {
                Icon(
                    imageVector = BitChordIcons.Pin,
                    contentDescription = stringResource(Res.string.pinned),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        val displaySubtitle = localizeCardSubtitle(item.subtitle)
        Text(
            text = displaySubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
