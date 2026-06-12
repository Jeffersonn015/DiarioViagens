package com.example.diarioviagens.api;

public class WeatherResponse { //clase onde recebe os dados da API
    public Current current; // guarda o currente do json
    public static class Current {
        public double temperature_2m; //dados do clima
        public int weather_code; //guarda o código do clima recebido da api
    }

}