package com.example.diarioviagens.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://api.open-meteo.com/"; //url da api
    private static Retrofit retrofit; //cria a conexão com a api
    public static Retrofit getRetrofit() { // retorna a api conf

        if(retrofit == null){ //verifica se já naõ foi criada
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(
                            GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}