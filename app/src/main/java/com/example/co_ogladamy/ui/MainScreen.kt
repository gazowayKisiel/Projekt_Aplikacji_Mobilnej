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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.co_ogladamy.model.Movie
import com.example.co_ogladamy.viewmodel.MovieViewModel
import com.example.co_ogladamy.viewmodel.RoomViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val SwipeLikeColor = Color(0xFF22C55E)
private val SwipePassColor = Color(0xFFEF4444)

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
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Górny pasek nawigacji pokoju
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { roomViewModel.leaveCurrentRoom(onLeaveRoom) },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Wyjdź", fontWeight = FontWeight.Medium)
            }

            if (roomCode != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Pokój: $roomCode",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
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
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Główny obszar ze stosem kart do swipowania
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Szukanie filmów...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                movies.isEmpty() -> {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎬",
                                fontSize = 42.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Brak kolejnych filmów",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Sprawdź swoje matche w prawym górnym rogu!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                    SwipeableMovieDeck(
                        movies = movies,
                        onSwipeLeft = { movie -> viewModel.onSwipeLeft(movie) },
                        onSwipeRight = { movie -> viewModel.onSwipeRight(movie) }
                    )
                }
            }
        }
    }

    // Popup z nowym wspólnym matchem
    matchedMovie?.let { movie ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissMatch() },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "🎉 Mamy Match!",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!movie.posterUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${movie.posterUrl}",
                            contentDescription = movie.title,
                            modifier = Modifier
                                .height(240.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "⭐ ${String.format("%.1f", movie.rating)}  •  ${movie.releaseYear}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (movie.genreNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = movie.genreNames.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissMatch() },
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Gramy dalej!")
                }
            }
        )
    }

    // Lista wszystkich dotychczasowych dopasowań
    if (showMatchesDialog) {
        MatchesListDialog(
            matches = allMatches,
            onDismiss = { showMatchesDialog = false }
        )
    }
}

@Composable
private fun SwipeableMovieDeck(
    movies: List<Movie>,
    onSwipeLeft: (Movie) -> Unit,
    onSwipeRight: (Movie) -> Unit
) {
    val topMovie = movies.first()
    val nextMovie = movies.getOrNull(1)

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
            // Karta w tle (kolejny film w kolejce)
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
                            likeAlpha = 0f,
                            passAlpha = 0f
                        )
                    }
                }
            }

            // Aktywna, wierzchnia karta z obsługą przeciągania
            key(topMovie.id) {
                SwipeableTopCard(
                    movie = topMovie,
                    buttonSwipeDirection = buttonSwipeDirection,
                    onDragProgressChanged = { progress -> dragProgress = progress },
                    onSwipedLeft = { onSwipeLeft(topMovie) },
                    onSwipedRight = { onSwipeRight(topMovie) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Dolne przyciski akcji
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
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, SwipePassColor.copy(alpha = 0.6f)),
                shadowElevation = 6.dp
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
                shadowElevation = 8.dp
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
            likeAlpha = likeAlpha,
            passAlpha = passAlpha
        )
    }
}

@Composable
private fun MovieCardContent(
    movie: Movie,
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
            .shadow(10.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141418))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Plakat na pełną wysokość karty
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
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Brak plakatu",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Gradient poprawiający czytelność tekstu na dole plakatu (ciemniejszy po rozwinięciu opisu)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDescriptionExpanded) {
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Black.copy(alpha = 0.90f),
                                    Color.Black.copy(alpha = 0.98f)
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.75f),
                                    Color.Black.copy(alpha = 0.96f)
                                )
                            },
                            startY = 0f
                        )
                    )
            )

            // 3. Stempel "OGLĄDAMY" (swipe w prawo)
            if (likeAlpha > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(24.dp)
                        .rotate(-14f)
                        .alpha(likeAlpha)
                        .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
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

            // 4. Stempel "POMIŃ" (swipe w lewo)
            if (passAlpha > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .rotate(14f)
                        .alpha(passAlpha)
                        .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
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

            // 5. Pływająca plakietka z oceną TMDB w prawym górnym rogu
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .alpha(1f - passAlpha),
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.68f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFACC15),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", movie.rating),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 6. Dolna sekcja: Tytuł, Rok produkcji, Gatunki oraz rozwijany i scrollowalny opis
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(20.dp)
                    .animateContentSize()
            ) {
                Text(
                    text = movie.title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Rok produkcji + plakietki gatunków filmu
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
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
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
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = genreName,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val descriptionText = movie.description.ifBlank { "Brak opisu filmu." }

                if (isDescriptionExpanded) {
                    // Rozwinięty, scrollowalny kontener opisu
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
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
                                    color = Color.White.copy(alpha = 0.92f),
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
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Zwiń opis",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Skrócony podgląd opisu z przyciskiem rozwinięcia
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isDescriptionOverflowing) {
                                isDescriptionExpanded = true
                            }
                    ) {
                        Text(
                            text = descriptionText,
                            color = Color.White.copy(alpha = 0.85f),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rozwiń opis",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Rozwiń opis",
                                    tint = MaterialTheme.colorScheme.primary,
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
fun MatchesListDialog(
    matches: List<Movie>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Wspólne dopasowania (${matches.size})",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (matches.isEmpty()) {
                Text("Jeszcze brak wspólnych filmów. Swipujcie dalej!")
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(matches) { movie ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!movie.posterUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = "https://image.tmdb.org/t/p/w200${movie.posterUrl}",
                                    contentDescription = movie.title,
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 64.dp)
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
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${movie.releaseYear}  •  ⭐ ${String.format("%.1f", movie.rating)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (movie.genreNames.isNotEmpty()) {
                                    Text(
                                        text = movie.genreNames.joinToString(", "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                Text("Zamknij", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}