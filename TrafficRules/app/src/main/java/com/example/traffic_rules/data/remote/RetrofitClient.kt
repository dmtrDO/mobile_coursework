package com.example.traffic_rules.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Токен поточного користувача (зберігається лише в пам'яті, як і сам користувач). */
object AuthTokenHolder {
    @Volatile
    var token: String? = null
}

object RetrofitClient {

    //const val BASE_URL = "http://127.0.0.1:8000/"
    const val BASE_URL = "https://librwebapp.pythonanywhere.com/"

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = AuthTokenHolder.token
                val request = if (token != null) {
                    chain.request().newBuilder()
                        .header("Authorization", "Token $token")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
