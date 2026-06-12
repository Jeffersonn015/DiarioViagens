package com.example.diarioviagens.model;

public class Visita {
//onde qguardo as info da visita
    private String titulo;
    private String descricao;
    private String data;
    private String categoria;
    private boolean memoravel;
    private boolean favorito;

    private double latitude;
    private double longitude;
    private double temperatura;
    private String clima;
    private String id;

    public Visita() {
    }

    public Visita(String titulo, String descricao, String data,
                  String categoria, boolean memoravel, boolean favorito,
                  double latitude, double longitude,
                  double temperatura, String clima) {

        this.titulo = titulo;
        this.descricao = descricao;
        this.data = data;
        this.categoria = categoria;
        this.memoravel = memoravel;
        this.favorito = favorito;
        this.latitude = latitude;
        this.longitude = longitude;
        this.temperatura = temperatura;
        this.clima = clima;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public boolean isMemoravel() {
        return memoravel;
    }

    public void setMemoravel(boolean memoravel) {
        this.memoravel = memoravel;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public String getClima() {
        return clima;
    }

    public void setClima(String clima) {
        this.clima = clima;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
}