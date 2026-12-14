package com.example.co_ogladamy.api

import com.example.co_ogladamy.model.MovieResponse
import com.example.co_ogladamy.model.WatchProvidersResponse
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApi {
    @GET("discover/movie")
    suspend fun getMovies(
        @Query("with_genres") genreId: Int? = null,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "pl-PL",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_average.gte") minRating: Float? = null,
        @Query("vote_count.gte") minVoteCount: Int? = null,
        @Query("primary_release_date.gte") primaryReleaseDateGte: String? = null,
        @Query("primary_release_date.lte") primaryReleaseDateLte: String? = null,
        @Query("region") region: String? = null,
        @Query("with_release_type") releaseType: String? = null,
        @Query("release_date.gte") theatricalDateGte: String? = null,
        @Query("release_date.lte") theatricalDateLte: String? = null
    ): MovieResponse

    @GET("movie/{movie_id}/watch/providers")
    suspend fun getWatchProviders(
        @Path("movie_id") movieId: Int
    ): WatchProvidersResponse
}

object RetrofitInstance {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    private const val API_KEY = "21735d847a6453e818b2f4b0e4752c53"

    private val requestInterceptor = Interceptor { chain ->
        val url = chain.request()
            .url
            .newBuilder()
            .addQueryParameter("api_key", API_KEY)
            .build()

        val request = chain.request()
            .newBuilder()
            .url(url)
            .build()

        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(requestInterceptor)
        .build()

    val api: MovieApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovieApi::class.java)
    }
}