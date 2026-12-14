package com.example.co_ogladamy.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.co_ogladamy.model.CountryWatchProviders
import com.example.co_ogladamy.model.Movie
import com.example.co_ogladamy.model.WatchProvider
import com.example.co_ogladamy.ui.theme.*
import com.example.co_ogladamy.viewmodel.MovieViewModel
import com.example.co_ogladamy.viewmodel.RoomViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val SwipeLikeColor = Color(0xFF10B981)
private val SwipePassColor = Color(0xFFFF3B5C)

@Composable
fun MainScreen(
    viewModel: MovieViewModel,
    roomViewModel: RoomViewModel,
    onLeaveRoom: () -> Unit
) {
    val movies by viewModel.movies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val matchedMovie by viewModel.matchedMovie.collectAsState()
    val allMatches by viewModel.allMatches.collectAsState()
    val watchProviders by viewModel.watchProviders.collectAsState()

    var showMatchesDialog by remember { mutableStateOf(false) }

    val roomCode = roomViewModel.currentRoomCode
    LaunchedEffect(roomCode) {
        if (roomCode != null) {
            viewModel.initRoom(roomCode, roomViewModel.myUserId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { roomViewModel.leaveCurrentRoom(onLeaveRoom) },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CinemaBorder),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Wyjdź",
                    fontWeight = FontWeight.Medium,
                    color = CinemaTextSecondary
                )
            }

            if (roomCode != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CinemaSurfaceElevated,
                    border = BorderStroke(1.dp, CinemaBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pokój ",
                            style = MaterialTheme.typography.labelMedium,
                            color = CinemaTextSecondary
                        )
                        Text(
                            text = roomCode,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CinemaGold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Button(
                onClick = { showMatchesDialog = true },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Matche (${allMatches.size})",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CinemaPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Ładowanie repertuaru...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaTextSecondary
                        )
                    }
                }
                movies.isEmpty() -> {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                        border = BorderStroke(1.dp, CinemaBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🎬", fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Brak kolejnych filmów",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinemaTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Sprawdź swoje matche w prawym górnym rogu!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextSecondary
                            )
                        }
                    }
                }
                else -> {
                    SwipeableMovieDeck(
                        movies = movies,
                        watchProviders = watchProviders,
                        onLoadProviders = { viewModel.loadWatchProviders(it) },
                        onSwipeLeft = { movie -> viewModel.onSwipeLeft(movie) },
                        onSwipeRight = { movie -> viewModel.onSwipeRight(movie) }
                    )
                }
            }
        }
    }

    matchedMovie?.let { movie ->
        LaunchedEffect(movie.id) {
            viewModel.loadWatchProviders(movie.id)
        }

        AlertDialog(
            onDismissRequest = { viewModel.dismissMatch() },
            containerColor = CinemaSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = "🎉 Mamy Match!",
                    fontWeight = FontWeight.ExtraBold,
                    color = CinemaGold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!movie.posterUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${movie.posterUrl}",
                            contentDescription = movie.title,
                            modifier = Modifier
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, CinemaGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = CinemaTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CinemaGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "⭐ ${String.format("%.1f", movie.rating)}  •  ${movie.releaseYear}",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CinemaGold
                        )
                    }
                    if (movie.genreNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = movie.genreNames.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    WatchProvidersSection(
                        providers = watchProviders[movie.id],
                        isLoaded = watchProviders.containsKey(movie.id),
                        compact = false
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = CinemaSurfaceElevated,
                        border = BorderStroke(1.dp, CinemaBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Opis filmu",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinemaGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = movie.description.ifBlank { "Brak opisu filmu." },
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextPrimary.copy(alpha = 0.9f),
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissMatch() },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Gramy dalej!", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showMatchesDialog) {
        MatchesListDialog(
            matches = allMatches,
            watchProviders = watchProviders,
            onLoadProviders = { viewModel.loadWatchProviders(it) },
            onDismiss = { showMatchesDialog = false }
        )
    }
}

@Composable
private fun SwipeableMovieDeck(
    movies: List<Movie>,
    watchProviders: Map<Int, CountryWatchProviders?>,
    onLoadProviders: (Int) -> Unit,
    onSwipeLeft: (Movie) -> Unit,
    onSwipeRight: (Movie) -> Unit
) {
    val topMovie = movies.first()
    val nextMovie = movies.getOrNull(1)

    LaunchedEffect(topMovie.id, nextMovie?.id) {
        onLoadProviders(topMovie.id)
        nextMovie?.id?.let { onLoadProviders(it) }
    }

    var buttonSwipeDirection by remember(topMovie.id) { mutableStateOf<Boolean?>(null) }
    var dragProgress by remember(topMovie.id) { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (nextMovie != null) {
                key(nextMovie.id) {
                    val scale = 0.93f + (0.07f * dragProgress)
                    val alpha = 0.65f + (0.35f * dragProgress)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                    ) {
                        MovieCardContent(
                            movie = nextMovie,
                            providers = watchProviders[nextMovie.id],
                            isProvidersLoaded = watchProviders.containsKey(nextMovie.id),
                            likeAlpha = 0f,
                            passAlpha = 0f
                        )
                    }
                }
            }

            key(topMovie.id) {
                SwipeableTopCard(
                    movie = topMovie,
                    providers = watchProviders[topMovie.id],
                    isProvidersLoaded = watchProviders.containsKey(topMovie.id),
                    buttonSwipeDirection = buttonSwipeDirection,
                    onDragProgressChanged = { progress -> dragProgress = progress },
                    onSwipedLeft = { onSwipeLeft(topMovie) },
                    onSwipedRight = { onSwipeRight(topMovie) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    if (buttonSwipeDirection == null) {
                        buttonSwipeDirection = false
                    }
                },
                modifier = Modifier.size(66.dp),
                shape = CircleShape,
                color = CinemaSurfaceElevated,
                border = BorderStroke(2.dp, SwipePassColor.copy(alpha = 0.65f)),
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Nie",
                        tint = SwipePassColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Surface(
                onClick = {
                    if (buttonSwipeDirection == null) {
                        buttonSwipeDirection = true
                    }
                },
                modifier = Modifier.size(66.dp),
                shape = CircleShape,
                color = SwipeLikeColor,
                shadowElevation = 10.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Tak",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeableTopCard(
    movie: Movie,
    providers: CountryWatchProviders?,
    isProvidersLoaded: Boolean,
    buttonSwipeDirection: Boolean?,
    onDragProgressChanged: (Float) -> Unit,
    onSwipedLeft: () -> Unit,
    onSwipedRight: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val swipeThreshold = screenWidthPx * 0.30f

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var isDismissing by remember { mutableStateOf(false) }

    LaunchedEffect(offsetX.value) {
        onDragProgressChanged((abs(offsetX.value) / swipeThreshold).coerceIn(0f, 1f))
    }

    LaunchedEffect(buttonSwipeDirection) {
        if (buttonSwipeDirection != null && !isDismissing) {
            isDismissing = true
            val targetX = if (buttonSwipeDirection) screenWidthPx * 1.45f else -screenWidthPx * 1.45f
            launch { offsetY.animateTo(80f, tween(280)) }
            offsetX.animateTo(targetX, tween(280))
            if (buttonSwipeDirection) onSwipedRight() else onSwipedLeft()
        }
    }

    val likeAlpha = (offsetX.value / swipeThreshold).coerceIn(0f, 1f)
    val passAlpha = (-offsetX.value / swipeThreshold).coerceIn(0f, 1f)
    val rotationAngle = (offsetX.value / 24f).coerceIn(-18f, 18f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset {
                IntOffset(
                    x = offsetX.value.roundToInt(),
                    y = offsetY.value.roundToInt()
                )
            }
            .graphicsLayer {
                rotationZ = rotationAngle
            }
            .pointerInput(movie.id) {
                detectDragGestures(
                    onDragEnd = {
                        if (isDismissing) return@detectDragGestures
                        scope.launch {
                            when {
                                offsetX.value > swipeThreshold -> {
                                    isDismissing = true
                                    launch { offsetY.animateTo(offsetY.value + 100f, tween(240)) }
                                    offsetX.animateTo(screenWidthPx * 1.45f, tween(240))
                                    onSwipedRight()
                                }
                                offsetX.value < -swipeThreshold -> {
                                    isDismissing = true
                                    launch { offsetY.animateTo(offsetY.value + 100f, tween(240)) }
                                    offsetX.animateTo(-screenWidthPx * 1.45f, tween(240))
                                    onSwipedLeft()
                                }
                                else -> {
                                    launch {
                                        offsetY.animateTo(
                                            0f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessLow
                                            )
                                        )
                                    }
                                    offsetX.animateTo(
                                        0f,
                                        spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow
                                        )
                                    )
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        if (isDismissing) return@detectDragGestures
                        scope.launch {
                            launch { offsetY.animateTo(0f, spring()) }
                            offsetX.animateTo(0f, spring())
                        }
                    },
                    onDrag = { change, dragAmount ->
                        if (isDismissing) return@detectDragGestures
                        change.consume()
                        scope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                            offsetY.snapTo(offsetY.value + dragAmount.y * 0.35f)
                        }
                    }
                )
            }
    ) {
        MovieCardContent(
            movie = movie,
            providers = providers,
            isProvidersLoaded = isProvidersLoaded,
            likeAlpha = likeAlpha,
            passAlpha = passAlpha
        )
    }
}

@Composable
private fun MovieCardContent(
    movie: Movie,
    providers: CountryWatchProviders?,
    isProvidersLoaded: Boolean,
    likeAlpha: Float,
    passAlpha: Float
) {
    var isDescriptionExpanded by remember(movie.id) { mutableStateOf(false) }
    var isDescriptionOverflowing by remember(movie.id) { mutableStateOf(false) }
    val descriptionScrollState = rememberScrollState()

    LaunchedEffect(isDescriptionExpanded) {
        if (!isDescriptionExpanded) {
            descriptionScrollState.scrollTo(0)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .shadow(14.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, CinemaBorder),
        colors = CardDefaults.cardColors(containerColor = CinemaSurface)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!movie.posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w500${movie.posterUrl}",
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Brak plakatu",
                        style = MaterialTheme.typography.titleMedium,
                        color = CinemaTextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDescriptionExpanded) {
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.60f),
                                    CinemaBackground.copy(alpha = 0.94f),
                                    CinemaBackground.copy(alpha = 0.99f)
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    CinemaBackground.copy(alpha = 0.80f),
                                    CinemaBackground.copy(alpha = 0.98f)
                                )
                            },
                            startY = 0f
                        )
                    )
            )

            if (likeAlpha > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(24.dp)
                        .rotate(-14f)
                        .alpha(likeAlpha)
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .border(3.dp, SwipeLikeColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "OGLĄDAMY",
                        color = SwipeLikeColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            if (passAlpha > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .rotate(14f)
                        .alpha(passAlpha)
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .border(3.dp, SwipePassColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "POMIŃ",
                        color = SwipePassColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .alpha(1f - passAlpha),
                shape = RoundedCornerShape(50),
                color = CinemaBackground.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", movie.rating),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(20.dp)
                    .animateContentSize()
            ) {
                Text(
                    text = movie.title,
                    color = CinemaTextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (movie.releaseYear.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CinemaPrimary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Rok produkcji",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = movie.releaseYear,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    movie.genreNames.forEach { genreName ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CinemaSurfaceElevated.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CinemaBorder)
                        ) {
                            Text(
                                text = genreName,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                color = CinemaTextPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                WatchProvidersSection(
                    providers = providers,
                    isLoaded = isProvidersLoaded,
                    compact = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                val descriptionText = movie.description.ifBlank { "Brak opisu filmu." }

                if (isDescriptionExpanded) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = CinemaSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, CinemaBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 190.dp)
                                    .verticalScroll(descriptionScrollState)
                            ) {
                                Text(
                                    text = descriptionText,
                                    color = CinemaTextPrimary.copy(alpha = 0.92f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 20.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { isDescriptionExpanded = false }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Zwiń opis",
                                    color = CinemaGold,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Zwiń opis",
                                    tint = CinemaGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isDescriptionOverflowing) {
                                isDescriptionExpanded = true
                            }
                    ) {
                        Text(
                            text = descriptionText,
                            color = CinemaTextPrimary.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { textLayoutResult ->
                                isDescriptionOverflowing = textLayoutResult.hasVisualOverflow
                            }
                        )

                        if (isDescriptionOverflowing) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Rozwiń opis",
                                    color = CinemaGold,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Rozwiń opis",
                                    tint = CinemaGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WatchProvidersSection(
    providers: CountryWatchProviders?,
    isLoaded: Boolean,
    compact: Boolean = false
) {
    if (!isLoaded) return

    val flatrate = providers?.flatrate.orEmpty()
    val rentOrBuy = (providers?.rent.orEmpty() + providers?.buy.orEmpty())
        .distinctBy { it.providerId }

    if (flatrate.isEmpty() && rentOrBuy.isEmpty()) {
        if (!compact) {
            Text(
                text = "Brak informacji o dostępności VOD w Polsce",
                style = MaterialTheme.typography.labelSmall,
                color = CinemaTextSecondary
            )
        }
        return
    }

    var selectedProvider by remember(providers) { mutableStateOf<WatchProvider?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (flatrate.isNotEmpty()) {
            ProviderIconsRow(
                label = if (compact) "VOD:" else "W abonamencie:",
                providers = flatrate.take(6),
                iconSize = if (compact) 24.dp else 30.dp,
                selectedProviderId = selectedProvider?.providerId,
                onProviderClick = { clicked ->
                    selectedProvider = if (selectedProvider?.providerId == clicked.providerId) null else clicked
                }
            )
        }
        if (rentOrBuy.isNotEmpty() && (!compact || flatrate.isEmpty())) {
            ProviderIconsRow(
                label = if (compact) "Wypożycz:" else "Wypożycz / Kup:",
                providers = rentOrBuy.take(6),
                iconSize = if (compact) 24.dp else 30.dp,
                selectedProviderId = selectedProvider?.providerId,
                onProviderClick = { clicked ->
                    selectedProvider = if (selectedProvider?.providerId == clicked.providerId) null else clicked
                }
            )
        }

        selectedProvider?.let { provider ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CinemaSurfaceElevated.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = provider.providerName,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CinemaGold
                )
            }
        }
    }
}

@Composable
private fun ProviderIconsRow(
    label: String,
    providers: List<WatchProvider>,
    iconSize: Dp,
    selectedProviderId: Int?,
    onProviderClick: (WatchProvider) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = CinemaTextSecondary
        )
        providers.forEach { provider ->
            if (!provider.logoPath.isNullOrBlank()) {
                val isSelected = provider.providerId == selectedProviderId
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w92${provider.logoPath}",
                    contentDescription = provider.providerName,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(6.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) CinemaGold else CinemaBorder,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onProviderClick(provider) },
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
fun MatchesListDialog(
    matches: List<Movie>,
    watchProviders: Map<Int, CountryWatchProviders?>,
    onLoadProviders: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CinemaSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Wspólne dopasowania (${matches.size})",
                fontWeight = FontWeight.Bold,
                color = CinemaTextPrimary
            )
        },
        text = {
            if (matches.isEmpty()) {
                Text(
                    text = "Jeszcze brak wspólnych filmów. Swipujcie dalej!",
                    color = CinemaTextSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(matches, key = { it.id }) { movie ->
                        var isExpanded by remember(movie.id) { mutableStateOf(false) }

                        LaunchedEffect(movie.id) {
                            onLoadProviders(movie.id)
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CinemaSurfaceElevated,
                            border = BorderStroke(1.dp, CinemaBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .animateContentSize()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    if (!movie.posterUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = "https://image.tmdb.org/t/p/w200${movie.posterUrl}",
                                            contentDescription = movie.title,
                                            modifier = Modifier
                                                .size(width = 46.dp, height = 68.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = movie.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CinemaTextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${movie.releaseYear}  •  ⭐ ${String.format("%.1f", movie.rating)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CinemaGold
                                        )
                                        if (movie.genreNames.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = movie.genreNames.joinToString(", "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinemaTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        WatchProvidersSection(
                                            providers = watchProviders[movie.id],
                                            isLoaded = watchProviders.containsKey(movie.id),
                                            compact = true
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { isExpanded = !isExpanded }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isExpanded) "Zwiń opis" else "Zobacz opis",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CinemaGold
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = CinemaGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = movie.description.ifBlank { "Brak opisu filmu." },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinemaTextPrimary.copy(alpha = 0.88f),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Zamknij",
                    fontWeight = FontWeight.Bold,
                    color = CinemaPrimary
                )
            }
        }
    )
}