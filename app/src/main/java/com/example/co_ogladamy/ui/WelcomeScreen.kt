package com.example.co_ogladamy.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.co_ogladamy.model.*
import com.example.co_ogladamy.ui.theme.*
import com.example.co_ogladamy.viewmodel.AuthViewModel
import com.example.co_ogladamy.viewmodel.MovieViewModel
import com.example.co_ogladamy.viewmodel.RoomViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WelcomeScreen(
    onNavigateToMain: () -> Unit,
    roomViewModel: RoomViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    movieViewModel: MovieViewModel = viewModel()
) {
    var inputCode by remember { mutableStateOf("") }
    var showFriendsDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    val statusMessage by roomViewModel.statusMessage.collectAsState()
    val isHost by roomViewModel.isHost.collectAsState()
    val shouldStart by roomViewModel.shouldStartMovies.collectAsState()
    val participants by roomViewModel.participants.collectAsState()
    val draftFilters by roomViewModel.draftFilters.collectAsState()
    val activeRoomFilters by roomViewModel.activeRoomFilters.collectAsState()

    val userEmail by authViewModel.currentUserEmail.collectAsState()
    val friendsList by authViewModel.friendsList.collectAsState()
    val incomingInvite by authViewModel.incomingInvite.collectAsState()
    val authMessage by authViewModel.authMessage.collectAsState()
    val matchHistory by authViewModel.matchHistory.collectAsState()
    val watchProviders by movieViewModel.watchProviders.collectAsState()

    val displayName = remember(userEmail) {
        userEmail.substringBefore("@").ifBlank { "Gracz" }
    }

    LaunchedEffect(shouldStart) {
        if (shouldStart) {
            onNavigateToMain()
        }
    }

    if (showFriendsDialog) {
        FriendsDialog(
            friends = friendsList,
            currentRoomCode = roomViewModel.currentRoomCode,
            authMessage = authMessage,
            onAddFriend = { email -> authViewModel.addFriend(email) },
            onInviteFriend = { friendUid, code -> authViewModel.inviteFriendToRoom(friendUid, code) },
            onDismiss = {
                showFriendsDialog = false
                authViewModel.clearMessage()
            }
        )
    }

    if (showHistoryDialog) {
        MatchHistoryDialog(
            history = matchHistory,
            watchProviders = watchProviders,
            onLoadProviders = { movieViewModel.loadWatchProviders(it) },
            onRemoveItem = { authViewModel.removeMatchFromHistory(it) },
            onDismiss = { showHistoryDialog = false }
        )
    }

    if (incomingInvite != null && roomViewModel.currentRoomCode == null) {
        val (inviteCode, fromEmail) = incomingInvite!!
        AlertDialog(
            onDismissRequest = { authViewModel.clearInvite() },
            containerColor = CinemaSurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "🎬 Zaproszenie do pokoju!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Znajomy ($fromEmail) zaprasza Cię do wspólnego wyboru filmu w pokoju $inviteCode.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.clearInvite()
                        roomViewModel.joinExistingRoom(inviteCode, displayName)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Dołącz teraz", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { authViewModel.clearInvite() }) {
                    Text("Odrzuć", color = CinemaTextSecondary)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CinemaPrimary.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    endY = 600f
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CinemaSurface,
                border = BorderStroke(1.dp, CinemaBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = CinemaPrimary.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, CinemaPrimary.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = displayName.take(1).uppercase(),
                                    color = CinemaPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CinemaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { showFriendsDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CinemaSurfaceElevated,
                                contentColor = CinemaTextPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${friendsList.size}",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { authViewModel.logout() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CinemaBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Wyloguj",
                                style = MaterialTheme.typography.labelMedium,
                                color = CinemaTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                onClick = { showHistoryDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = CinemaSurface,
                border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = CinemaPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Historia Twoich matchów",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinemaTextPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CinemaGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${matchHistory.size}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = CinemaGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Co Oglądamy?",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CinemaTextPrimary,
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            val roomCode = roomViewModel.currentRoomCode
            if (roomCode != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                    border = BorderStroke(1.dp, CinemaPrimary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CinemaPrimary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "KOD POKOJU",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CinemaPrimary,
                                letterSpacing = 1.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = roomCode,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CinemaGold,
                            letterSpacing = 6.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = CinemaBorder)
                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Aktywny repertuar",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeRoomFilters.toReadableSummary(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinemaTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (participants.isNotEmpty()) {
                    LobbyParticipantsCard(participants = participants)
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (isHost) {
                    Button(
                        onClick = { roomViewModel.startRoom() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaTertiary,
                            contentColor = CinemaOnTertiary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Rozpocznij losowanie!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showFriendsDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Zaproś znajomego do pokoju",
                            color = CinemaGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CinemaSurfaceElevated,
                        border = BorderStroke(1.dp, CinemaBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = CinemaPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Oczekiwanie na start przez hosta...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                TextButton(
                    onClick = { roomViewModel.leaveCurrentRoom(onNavigateBack = {}) }
                ) {
                    Text(
                        text = "Opuść pokój",
                        color = CinemaError,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                if (statusMessage != null) {
                    Text(
                        text = statusMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CinemaPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                    border = BorderStroke(1.dp, CinemaBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Stwórz nową sesję",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = CinemaTextPrimary
                        )
                        Text(
                            text = "Skonfiguruj repertuar dla całej grupy",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaTextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Tryb repertuaru",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = CinemaTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CinemaFilterChip(
                                selected = !draftFilters.inTheaters,
                                onClick = { roomViewModel.setInTheaters(false) },
                                label = "Wszystkie filmy",
                                modifier = Modifier.weight(1f)
                            )
                            CinemaFilterChip(
                                selected = draftFilters.inTheaters,
                                onClick = { roomViewModel.setInTheaters(true) },
                                label = "🎬 Teraz w kinach",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Gatunek",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = CinemaTextPrimary
                        )
                        GenreSelector(
                            selectedGenreId = draftFilters.genreId,
                            onGenreSelected = { roomViewModel.selectGenre(it) }
                        )

                        TextButton(
                            onClick = { showAdvancedFilters = !showAdvancedFilters },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (showAdvancedFilters) "Ukryj dodatkowe filtry"
                                else "Więcej filtrów (ocena, lata, sortowanie)",
                                color = CinemaGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showAdvancedFilters) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = CinemaGold
                            )
                        }

                        AnimatedVisibility(visible = showAdvancedFilters) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Minimalna ocena TMDB",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CinemaTextPrimary
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                ) {
                                    items(RATING_OPTIONS) { rating ->
                                        CinemaFilterChip(
                                            selected = draftFilters.minRating == rating,
                                            onClick = { roomViewModel.selectMinRating(rating) },
                                            label = if (rating == 0f) "Dowolna"
                                            else "⭐ ${String.format("%.1f", rating)}+"
                                        )
                                    }
                                }

                                if (!draftFilters.inTheaters) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Okres produkcji",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CinemaTextPrimary
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        items(RELEASE_ERA_OPTIONS) { era ->
                                            CinemaFilterChip(
                                                selected = draftFilters.releaseEra == era.key,
                                                onClick = { roomViewModel.selectReleaseEra(era.key) },
                                                label = era.label
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Sortowanie",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CinemaTextPrimary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                ) {
                                    SORT_OPTIONS.forEach { option ->
                                        CinemaFilterChip(
                                            selected = draftFilters.sortBy == option.key,
                                            onClick = { roomViewModel.selectSortBy(option.key) },
                                            label = option.label
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { roomViewModel.createNewRoom(displayName) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Stwórz pokój",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CinemaBorder)
                    Text(
                        text = "  LUB DOŁĄCZ KODEM  ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CinemaTextSecondary,
                        letterSpacing = 1.sp
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CinemaBorder)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                    border = BorderStroke(1.dp, CinemaBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        OutlinedTextField(
                            value = inputCode,
                            onValueChange = { inputCode = it },
                            label = { Text("5-cyfrowy kod pokoju") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        FilledTonalButton(
                            onClick = { roomViewModel.joinExistingRoom(inputCode, displayName) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = inputCode.isNotBlank(),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CinemaSurfaceElevated,
                                contentColor = CinemaTextPrimary
                            )
                        ) {
                            Text("Dołącz do pokoju", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CinemaFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CinemaSurfaceElevated,
            labelColor = CinemaTextSecondary,
            selectedContainerColor = CinemaPrimary.copy(alpha = 0.22f),
            selectedLabelColor = CinemaPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = CinemaBorder,
            selectedBorderColor = CinemaPrimary.copy(alpha = 0.7f)
        )
    )
}

@Composable
fun GenreSelector(
    selectedGenreId: Int?,
    onGenreSelected: (Int?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        items(AVAILABLE_GENRES) { genre ->
            CinemaFilterChip(
                selected = selectedGenreId == genre.id,
                onClick = { onGenreSelected(genre.id) },
                label = genre.name
            )
        }
    }
}

@Composable
fun LobbyParticipantsCard(participants: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CinemaSurface),
        border = BorderStroke(1.dp, CinemaBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Uczestnicy w lobby (${participants.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CinemaTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            participants.forEach { name ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape,
                        color = CinemaTertiary.copy(alpha = 0.18f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = name.take(1).uppercase(),
                                color = CinemaTertiary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun MatchHistoryDialog(
    history: List<MatchHistoryItem>,
    watchProviders: Map<Int, CountryWatchProviders?>,
    onLoadProviders: (Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CinemaSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Historia matchów (${history.size})",
                fontWeight = FontWeight.Bold,
                color = CinemaTextPrimary
            )
        },
        text = {
            if (history.isEmpty()) {
                Text(
                    text = "Nie masz jeszcze żadnych zapisanych matchów. Zagraj ze znajomymi, a wybrane filmy pojawią się tutaj!",
                    color = CinemaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(history, key = { it.movieId }) { item ->
                        var isExpanded by remember(item.movieId) { mutableStateOf(false) }

                        LaunchedEffect(item.movieId) {
                            onLoadProviders(item.movieId)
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
                                    if (!item.posterUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = "https://image.tmdb.org/t/p/w200${item.posterUrl}",
                                            contentDescription = item.title,
                                            modifier = Modifier
                                                .size(width = 50.dp, height = 74.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CinemaTextPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { onRemoveItem(item.movieId) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Usuń z historii",
                                                    tint = CinemaTextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "${item.releaseYear} • ⭐ ${String.format("%.1f", item.rating)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CinemaGold
                                        )

                                        if (item.matchedAt > 0L) {
                                            Text(
                                                text = "Match: ${dateFormat.format(Date(item.matchedAt))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinemaTextSecondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        WatchProvidersSection(
                                            providers = watchProviders[item.movieId],
                                            isLoaded = watchProviders.containsKey(item.movieId),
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
                                        text = item.description.ifBlank { "Brak opisu filmu." },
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

@Composable
fun FriendsDialog(
    friends: List<UserProfile>,
    currentRoomCode: String?,
    authMessage: String?,
    onAddFriend: (String) -> Unit,
    onInviteFriend: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var friendEmailInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CinemaSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Twoi Znajomi",
                fontWeight = FontWeight.Bold,
                color = CinemaTextPrimary
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (authMessage != null) {
                    Text(
                        text = authMessage,
                        color = CinemaGold,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = friendEmailInput,
                        onValueChange = { friendEmailInput = it },
                        label = { Text("E-mail znajomego") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onAddFriend(friendEmailInput)
                            friendEmailInput = ""
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Dodaj")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CinemaBorder)
                Spacer(modifier = Modifier.height(8.dp))

                if (friends.isEmpty()) {
                    Text(
                        text = "Brak znajomych na liście. Dodaj kogoś wpisując jego e-mail powyżej!",
                        color = CinemaTextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 250.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(friends) { friend ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CinemaSurfaceElevated,
                                border = BorderStroke(1.dp, CinemaBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = friend.email,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CinemaTextPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (currentRoomCode != null) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = { onInviteFriend(friend.uid, currentRoomCode) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Zaproś", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Zamknij", color = CinemaTextSecondary)
            }
        }
    )
}