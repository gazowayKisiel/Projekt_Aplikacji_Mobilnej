package com.example.co_ogladamy.model

import com.google.gson.annotations.SerializedName

val TMDB_GENRE_NAMES: Map<Int, String> = mapOf(
    28 to "Akcja",
    12 to "Przygodowy",
    16 to "Animacja",
    35 to "Komedia",
    80 to "Kryminał",
    99 to "Dokumentalny",
    18 to "Dramat",
    10751 to "Familijny",
    14 to "Fantasy",
    36 to "Historyczny",
    27 to "Horror",
    10402 to "Muzyczny",
    9648 to "Tajemnica",
    10749 to "Romans",
    878 to "Sci-Fi",
    10770 to "Film TV",
    53 to "Thriller",
    10752 to "Wojenny",
    37 to "Western"
)

data class Movie(
    val id: Int,
    val title: String,
    @SerializedName("overview")
    val description: String,
    @SerializedName("poster_path")
    val posterUrl: String?,
    @SerializedName("vote_average")
    val rating: Double = 0.0,
    @SerializedName("release_date")
    val releaseDate: String = "",
    @SerializedName("genre_ids")
    val genreIds: List<Int> = emptyList()
) {
    val releaseYear: String
        get() = releaseDate.take(4)

    val genreNames: List<String>
        get() = genreIds.mapNotNull { TMDB_GENRE_NAMES[it] }
}

data class MovieResponse(
    val results: List<Movie>
)

data class MovieGenre(val id: Int?, val name: String)

val AVAILABLE_GENRES = listOf(
    MovieGenre(null, "Wszystkie"),
    MovieGenre(28, "Akcja"),
    MovieGenre(35, "Komedia"),
    MovieGenre(53, "Thriller"),
    MovieGenre(27, "Horror"),
    MovieGenre(878, "Sci-Fi"),
    MovieGenre(18, "Dramat"),
    MovieGenre(10749, "Romans"),
    MovieGenre(16, "Animacja"),
    MovieGenre(14, "Fantasy"),
    MovieGenre(80, "Kryminał")
)

data class ReleaseEraOption(val key: String, val label: String)

val RELEASE_ERA_OPTIONS = listOf(
    ReleaseEraOption("ALL", "Wszystkie lata"),
    ReleaseEraOption("RECENT", "Od 2022"),
    ReleaseEraOption("MODERN", "2010–2021"),
    ReleaseEraOption("CLASSICS", "Klasyki (<2010)")
)

data class SortOption(val key: String, val label: String)

val SORT_OPTIONS = listOf(
    SortOption("popularity.desc", "Najpopularniejsze"),
    SortOption("vote_average.desc", "Najwyżej oceniane")
)

val RATING_OPTIONS = listOf(0f, 6.5f, 7.0f, 7.5f, 8.0f)

data class RoomFilters(
    val genreId: Int? = null,
    val inTheaters: Boolean = false,
    val minRating: Float = 0f,
    val releaseEra: String = "ALL",
    val sortBy: String = "popularity.desc"
) {
    fun toReadableSummary(): String {
        val parts = mutableListOf<String>()
        if (inTheaters) {
            parts.add("🎬 Teraz w kinach")
        }
        val genreName = AVAILABLE_GENRES.find { it.id == genreId }?.name
        if (genreId != null && genreName != null) {
            parts.add(genreName)
        }
        if (minRating > 0f) {
            parts.add("⭐ ${String.format("%.1f", minRating)}+")
        }
        if (!inTheaters && releaseEra != "ALL") {
            RELEASE_ERA_OPTIONS.find { it.key == releaseEra }?.let { parts.add(it.label) }
        }
        if (sortBy == "vote_average.desc") {
            parts.add("Top oceny")
        }
        return if (parts.isEmpty()) "Wszystkie popularne filmy" else parts.joinToString(" • ")
    }
}

data class WatchProvidersResponse(
    val id: Int = 0,
    val results: Map<String, CountryWatchProviders> = emptyMap()
)

data class CountryWatchProviders(
    val link: String? = null,
    val flatrate: List<WatchProvider> = emptyList(),
    val rent: List<WatchProvider> = emptyList(),
    val buy: List<WatchProvider> = emptyList()
)

data class WatchProvider(
    @SerializedName("provider_id")
    val providerId: Int = 0,
    @SerializedName("provider_name")
    val providerName: String = "",
    @SerializedName("logo_path")
    val logoPath: String? = null
)

data class MatchHistoryItem(
    val movieId: Int = 0,
    val title: String = "",
    val description: String = "",
    val posterUrl: String? = null,
    val rating: Double = 0.0,
    val releaseYear: String = "",
    val genreNames: List<String> = emptyList(),
    val matchedAt: Long = 0L,
    val roomCode: String = ""
)