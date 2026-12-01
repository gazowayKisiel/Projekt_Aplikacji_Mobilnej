package com.example.co_ogladamy.viewmodel

import androidx.lifecycle.ViewModel
import com.example.co_ogladamy.data.RoomRepository
import com.example.co_ogladamy.model.RoomFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class RoomViewModel : ViewModel() {
    private val repository = RoomRepository()

    val myUserId: String = UUID.randomUUID().toString()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    var currentRoomCode: String? = null
        private set

    private val _isHost = MutableStateFlow(false)
    val isHost: StateFlow<Boolean> = _isHost.asStateFlow()

    private val _shouldStartMovies = MutableStateFlow(false)
    val shouldStartMovies: StateFlow<Boolean> = _shouldStartMovies.asStateFlow()

    private val _participants = MutableStateFlow<List<String>>(emptyList())
    val participants: StateFlow<List<String>> = _participants.asStateFlow()

    // Konfiguracja filtrów przed utworzeniem pokoju
    private val _draftFilters = MutableStateFlow(RoomFilters())
    val draftFilters: StateFlow<RoomFilters> = _draftFilters.asStateFlow()

    // Filtry aktywnego pokoju (widoczne dla hosta i gości w poczekalni)
    private val _activeRoomFilters = MutableStateFlow(RoomFilters())
    val activeRoomFilters: StateFlow<RoomFilters> = _activeRoomFilters.asStateFlow()

    fun selectGenre(genreId: Int?) {
        _draftFilters.update { it.copy(genreId = genreId) }
    }

    fun setInTheaters(enabled: Boolean) {
        _draftFilters.update {
            it.copy(
                inTheaters = enabled,
                releaseEra = if (enabled) "ALL" else it.releaseEra
            )
        }
    }

    fun selectMinRating(rating: Float) {
        _draftFilters.update { it.copy(minRating = rating) }
    }

    fun selectReleaseEra(eraKey: String) {
        _draftFilters.update { it.copy(releaseEra = eraKey) }
    }

    fun selectSortBy(sortKey: String) {
        _draftFilters.update { it.copy(sortBy = sortKey) }
    }

    fun resetFilters() {
        _draftFilters.value = RoomFilters()
    }

    fun createNewRoom(username: String = "Host") {
        val chosenFilters = _draftFilters.value
        _statusMessage.value = "Tworzenie pokoju..."
        repository.createRoom(myUserId, username, chosenFilters) { code ->
            if (code != null) {
                currentRoomCode = code
                _isHost.value = true
                _activeRoomFilters.value = chosenFilters
                _statusMessage.value = "Pokój utworzony! Kod: $code"
                listenForStartSignal(code)
                repository.listenToParticipants(code) { names ->
                    _participants.value = names
                }
            } else {
                _statusMessage.value = "Błąd: Nie udało się utworzyć pokoju."
            }
        }
    }

    fun joinExistingRoom(code: String, username: String = "Gość") {
        if (code.isBlank()) return

        _statusMessage.value = "Dołączanie..."
        repository.joinRoom(code.trim(), myUserId, username) { success ->
            if (success) {
                val cleanCode = code.trim()
                currentRoomCode = cleanCode
                _isHost.value = false
                _statusMessage.value = "Dołączono do pokoju: $cleanCode"
                repository.getRoomFilters(cleanCode) { roomFilters ->
                    _activeRoomFilters.value = roomFilters
                }
                listenForStartSignal(cleanCode)
                repository.listenToParticipants(cleanCode) { names ->
                    _participants.value = names
                }
            } else {
                _statusMessage.value = "Błąd: Taki pokój nie istnieje."
            }
        }
    }

    fun startRoom() {
        currentRoomCode?.let { code ->
            repository.startRoom(code)
        }
    }

    private fun listenForStartSignal(code: String) {
        repository.listenToRoomStatus(code) { newStatus ->
            if (newStatus == "ready") {
                _shouldStartMovies.value = true
            }
        }
    }

    fun leaveCurrentRoom(onNavigateBack: () -> Unit) {
        currentRoomCode?.let { code ->
            repository.leaveRoom(code, myUserId, _isHost.value)
            currentRoomCode = null
            _statusMessage.value = null
            _shouldStartMovies.value = false
            _participants.value = emptyList()
        }
        onNavigateBack()
    }
}