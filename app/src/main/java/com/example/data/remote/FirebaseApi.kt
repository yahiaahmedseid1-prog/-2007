package com.example.data.remote

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface FirebaseApi {
    @GET("anime.json")
    suspend fun getAnimeMap(): Response<Map<String, AnimeRemote>?>

    @GET("anime.json")
    suspend fun getAnimeList(): Response<List<AnimeRemote?>?>

    @GET("notifications.json")
    suspend fun getNotificationsMap(): Response<Map<String, NotificationRemote>?>

    @GET("notifications.json")
    suspend fun getNotificationsList(): Response<List<NotificationRemote?>?>

    companion object {
        private const val BASE_URL = "https://studio-1737295542-906cd-default-rtdb.firebaseio.com/"

        fun create(): FirebaseApi {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
            return retrofit.create(FirebaseApi::class.java)
        }
    }
}
