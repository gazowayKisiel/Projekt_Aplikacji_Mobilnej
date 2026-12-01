package com.example.co_ogladamy.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.co_ogladamy.model.*
import com.example.co_ogladamy.viewmodel.AuthViewModel
import com.example.co_ogladamy.viewmodel.RoomViewModel

@Composable
fun WelcomeScreen(
    onNavigateToMain: () -> Unit,
    roomViewModel: RoomViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    var inputCode by remember { mutableStateOf("") }
    var showFriendsDialog by remember { mutableStateOf(false) }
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

    if (incomingInvite != null && roomViewModel.currentRoomCode == null) {
        val (inviteCode, fromEmail) = incomingInvite!!
        AlertDialog(
            onDismissRequest = { authViewModel.clearInvite() },
            title = { Text("Zaproszenie do wspólnej sesji!") },
            text = { Text("Znajomy ($fromEmail) zaprasza Cię do pokoju: $inviteCode") },
            confirmButton = {
                Button(onClick = {
                    authViewModel.clearInvite()
                    roomViewModel.joinExistingRoom(inviteCode, displayName)
                }) {
                    Text("Dołącz teraz")
                }
            },
            dismissButton = {
                TextButton(onClick = { authViewModel.clearInvite() }) {
                    Text("Odrzuć")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Górny pasek użytkownika i znajomych
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Zalogowany jako:", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { showFriendsDialog = true }) {
                    Text("Znajomi (${friendsList.size})")
                }
                OutlinedButton(onClick = { authViewModel.logout() }) {
                    Text("Wyloguj")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Co Oglądamy?",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (statusMessage != null) {
            Text(
                text = statusMessage!!,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (roomViewModel.currentRoomCode != null) {
            // POCZEKALNIA POKOJU
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ustawienia pokoju:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeRoomFilters.toReadableSummary(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (participants.isNotEmpty()) {
                LobbyParticipantsCard(participants = participants)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isHost) {
                Button(
                    onClick = { roomViewModel.startRoom() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("Rozpocznij losowanie!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showFriendsDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Zaproś znajomego z listy do tego pokoju")
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Oczekiwanie na rozpoczęcie przez hosta...")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { roomViewModel.leaveCurrentRoom(onNavigateBack = {}) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Opuść pokój")
            }
        } else {
            // KARTA TWORZENIA NOWEGO POKOJU Z FILTRAMI
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Nowy pokój",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Wybór źródła: Wszystkie filmy vs Najnowsze w kinach
                    Text(
                        text = "Tryb repertuaru",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !draftFilters.inTheaters,
                            onClick = { roomViewModel.setInTheaters(false) },
                            label = { Text("Wszystkie filmy") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = draftFilters.inTheaters,
                            onClick = { roomViewModel.setInTheaters(true) },
                            label = { Text("🎬 Teraz w kinach") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Gatunek filmu
                    Text(
                        text = "Gatunek",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    GenreSelector(
                        selectedGenreId = draftFilters.genreId,
                        onGenreSelected = { roomViewModel.selectGenre(it) }
                    )

                    // 3. Przycisk rozwijania dodatkowych filtrów
                    TextButton(
                        onClick = { showAdvancedFilters = !showAdvancedFilters },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (showAdvancedFilters) "Ukryj dodatkowe filtry" else "Więcej filtrów (ocena, lata, sortowanie)",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (showAdvancedFilters) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedFilters) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(8.dp))

                            // Minimalna ocena
                            Text(
                                text = "Minimalna ocena TMDB",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                items(RATING_OPTIONS) { rating ->
                                    FilterChip(
                                        selected = draftFilters.minRating == rating,
                                        onClick = { roomViewModel.selectMinRating(rating) },
                                        label = {
                                            Text(
                                                if (rating == 0f) "Dowolna"
                                                else "⭐ ${String.format("%.1f", rating)}+"
                                            )
                                        }
                                    )
                                }
                            }

                            // Lata produkcji (ukrywane w trybie "Teraz w kinach")
                            if (!draftFilters.inTheaters) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Okres produkcji",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                ) {
                                    items(RELEASE_ERA_OPTIONS) { era ->
                                        FilterChip(
                                            selected = draftFilters.releaseEra == era.key,
                                            onClick = { roomViewModel.selectReleaseEra(era.key) },
                                            label = { Text(era.label) }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Kolejność wyświetlania
                            Text(
                                text = "Sortowanie",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                SORT_OPTIONS.forEach { option ->
                                    FilterChip(
                                        selected = draftFilters.sortBy == option.key,
                                        onClick = { roomViewModel.selectSortBy(option.key) },
                                        label = { Text(option.label) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { roomViewModel.createNewRoom(displayName) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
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
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = "  LUB DOŁĄCZ KODEM  ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            // DOŁĄCZANIE DO ISTNIEJĄCEGO POKOJU
            OutlinedTextField(
                value = inputCode,
                onValueChange = { inputCode = it },
                label = { Text("Wpisz 5-cyfrowy kod pokoju") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { roomViewModel.joinExistingRoom(inputCode, displayName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = inputCode.isNotBlank()
            ) {
                Text("Dołącz do pokoju", fontWeight = FontWeight.SemiBold)
            }
        }
    }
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
            FilterChip(
                selected = selectedGenreId == genre.id,
                onClick = { onGenreSelected(genre.id) },
                label = { Text(genre.name) }
            )
        }
    }
}

@Composable
fun LobbyParticipantsCard(participants: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Uczestnicy w pokoju (${participants.size}):",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            participants.forEach { name ->
                Text(text = "• $name", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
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
        title = { Text("Twoi Znajomi") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (authMessage != null) {
                    Text(
                        text = authMessage,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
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
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onAddFriend(friendEmailInput)
                        friendEmailInput = ""
                    }) {
                        Text("Dodaj")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                if (friends.isEmpty()) {
                    Text("Brak znajomych na liście. Dodaj kogoś wpisując jego e-mail powyżej!")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 250.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(friends) { friend ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = friend.email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (currentRoomCode != null) {
                                    Button(
                                        onClick = { onInviteFriend(friend.uid, currentRoomCode) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("Zaproś")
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
                Text("Zamknij")
            }
        }
    )
}