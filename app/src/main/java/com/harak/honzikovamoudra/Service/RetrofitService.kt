package com.harak.honzikovamoudra.Service

import com.google.gson.JsonObject
import com.harak.honzikovamoudra.Model.Moudro
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RetrofitService {
    @GET("randomData.php")
    fun getRandomData(
        @Query("api_key") apiKey: String
    ): Call<Moudro>

    @GET("apiData.php")
    fun getListData(
        @Query("api_key") apiKey: String
    ): Call<MutableList<Moudro>>

    @GET("apiActiveData.php")
    fun getListActiveData(
        @Query("api_key") apiKey: String
    ): Call<MutableList<Moudro>>

    @Headers("Content-Type: application/json")
    @POST("apiInputData.php")
    fun postData(
        @Query("api_key")apiKey: String, @Body data: JsonObject
    ): Call<Moudro>

   // @Headers("Content-Type: application/json")
    @PUT("apiInputData.php/{detail_id}")
    fun updateData(@Path("detail_id") id: String,
                   @Query("api_key") apiKey: String, @Body data: JsonObject
    ): Call<Moudro>

}