package com.example.co_ogladamy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.co_ogladamy.api.RetrofitInstance
import com.example.co_ogladamy.data.AuthAndFriendsRepository
import com.example.co_ogladamy.data.RoomRepository
import com.example.co_ogladamy.model.CountryWatchProviders
import com.example.co_ogladamy.model.Movie
import com.example.co_ogladamy.model.RoomFilters
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MovieViewModel : ViewModel() {
    private val repository = RoomRepository()
    private val authRepository = AuthAndFriendsRepository()

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private var allMoviesBackup = emptyList<Movie>()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var roomCode: String? = null
    private var userId: String = ""

    private var votesListener: ValueEventListener? = null
    private var matchesListener: ValueEventListener? = null

    private val _matchedMovie = MutableStateFlow<Movie?>(null)
    val matchedMovie: StateFlow<Movie?> = _matchedMovie.asStateFlow()

    private val _allMatches = MutableStateFlow<List<Movie>>(emptyList())
    val allMatches: StateFlow<List<Movie>> = _allMatches.asStateFlow()

    private val _watchProviders = MutableStateFlow(emptyMap<Int, CountryWatchProviders?>())
    val watchProviders = _watchProviders.asStateFlow()

    private val loadingProviderIds = mutableSetOf<Int>()
    private val savedHistoryIds = mutableSetOf<Int>()

    private val shownMatchIds = mutableSetOf<String>()
    private var currentMatchIdsFromDb = emptyList<String>()

    private var currentPage = 1
    private var currentFilters = RoomFilters()
    private var isFetchingMore = false

    fun loadWatchProviders(movieId: Int) {
        if (_watchProviders.value.containsKey(movieId) || loadingProviderIds.contains(movieId)) return

        viewModelScope.launch {
            loadingProviderIds.add(movieId)
            try {
                val response = RetrofitInstance.api.getWatchProviders(movieId)
                val plProviders = response.results["PL"]
                _watchProviders.value = _watchProviders.value + (movieId to plProviders)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                loadingProviderIds.remove(movieId)
            }
        }
    }

    private fun fetchMovies(page: Int = 1, filters: RoomFilters = currentFilters) {
        if (isFetchingMore) return
        viewModelScope.launch {
            try {
                isFetchingMore = true
                if (page == 1) _isLoading.value = true

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val todayCal = Calendar.getInstance()
                val todayStr = dateFormat.format(todayCal.time)

                var theatricalGte: String? = null
                var theatricalLte: String? = null
                var region: String? = null
                var releaseType: String? = null
                var primaryGte: String? = null
                var primaryLte: String? = null

                if (filters.inTheaters) {
                    val pastCal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -60)
                    }
                    theatricalGte = dateFormat.format(pastCal.time)
                    theatricalLte = todayStr
                    region = "PL"
                    releaseType = "3"
                } else {
                    when (filters.releaseEra) {
                        "RECENT" -> primaryGte = "2022-01-01"
                        "MODERN" -> {
                            primaryGte = "2010-01-01"
                            primaryLte = "2021-12-31"
                        }
                        "CLASSICS" -> primaryLte = "2009-12-31"
                    }
                }

                val minVoteCount = when {
                    filters.inTheaters -> 15
                    filters.minRating > 0f || filters.sortBy == "vote_average.desc" -> 120
                    else -> 25
                }

                val response = RetrofitInstance.api.getMovies(
                    genreId = filters.genreId,
                    page = page,
                    sortBy = filters.sortBy,
                    minRating = if (filters.minRating > 0f) filters.minRating else null,
                    minVoteCount = minVoteCount,
                    primaryReleaseDateGte = primaryGte,
                    primaryReleaseDateLte = primaryLte,
                    region = region,
                    releaseType = releaseType,
                    theatricalDateGte = theatricalGte,
                    theatricalDateLte = theatricalLte
                )

                val newUniqueMovies = response.results.filter { newMovie ->
                    allMoviesBackup.none { existing -> existing.id == newMovie.id }
                }
                allMoviesBackup = allMoviesBackup + newUniqueMovies
                _movies.value = _movies.value + newUniqueMovies

                if (currentMatchIdsFromDb.isNotEmpty()) {
                    processIncomingMatches(currentMatchIdsFromDb)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
                isFetchingMore = false
            }
        }
    }

    fun initRoom(code: String, uId: String) {
        if (this.roomCode == code && matchesListener != null) return

        clearCurrentListeners()

        this.roomCode = code
        this.userId = uId
        shownMatchIds.clear()
        savedHistoryIds.clear()
        currentMatchIdsFromDb = emptyList()
        _matchedMovie.value = null
        _allMatches.value = emptyList()

        repository.getRoomFilters(code) { filters ->
            currentFilters = filters
            currentPage = 1
            allMoviesBackup = emptyList()
            _movies.value = emptyList()
            fetchMovies(page = 1, filters = filters)
        }

        votesListener = repository.listenToVotes(code)
        matchesListener = repository.listenToMatches(code) { matchIds ->
            processIncomingMatches(matchIds)
        }
    }

    private fun processIncomingMatches(matchIds: List<String>) {
        currentMatchIdsFromDb = matchIds
        if (allMoviesBackup.isEmpty()) return

        val matchedMoviesList = matchIds.mapNotNull { id ->
            allMoviesBackup.find { it.id.toString() == id }
        }
        _allMatches.value = matchedMoviesList

        val code = roomCode ?: ""
        matchedMoviesList.forEach { movie ->
            if (savedHistoryIds.add(movie.id)) {
                authRepository.saveMatchToHistory(movie, code)
            }
        }

        if (_matchedMovie.value == null) {
            showNextUnshownMatch(matchIds)
        }
    }

    private fun showNextUnshownMatch(matchIds: List<String>) {
        val newMatchId = matchIds.firstOrNull { id -> !shownMatchIds.contains(id) }
        if (newMatchId != null) {
            val match = allMoviesBackup.find { it.id.toString() == newMatchId }
            if (match != null) {
                _matchedMovie.value = match
            }
        }
    }

    fun onSwipeRight(movie: Movie) {
        roomCode?.let { code ->
            repository.saveVote(code, movie.id.toString(), userId, true)
        }
        _movies.value = _movies.value.filter { it.id != movie.id }
        checkAndLoadMoreMovies()
    }

    fun onSwipeLeft(movie: Movie) {
        roomCode?.let { code ->
            repository.saveVote(code, movie.id.toString(), userId, false)
        }
        _movies.value = _movies.value.filter { it.id != movie.id }
        checkAndLoadMoreMovies()
    }

    private fun checkAndLoadMoreMovies() {
        if (_movies.value.size <= 3 && !isFetchingMore) {
            currentPage++
            fetchMovies(page = currentPage, filters = currentFilters)
        }
    }

    fun dismissMatch() {
        _matchedMovie.value?.let { movie ->
            shownMatchIds.add(movie.id.toString())
        }
        _matchedMovie.value = null
        showNextUnshownMatch(currentMatchIdsFromDb)
    }

    private fun clearCurrentListeners() {
        roomCode?.let { oldCode ->
            repository.removeListeners(oldCode, votesListener, matchesListener)
        }
        votesListener = null
        matchesListener = null
    }

    override fun onCleared() {
        super.onCleared()
        clearCurrentListeners()
    }
}