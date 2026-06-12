package com.example.diarioviagens.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherApi {
    @GET("v1/forecast") //informa q vai pegar uma info
    Call<WeatherResponse> getWeather( //pega os dados
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("current") String current // informa quais dados quero
    );

}