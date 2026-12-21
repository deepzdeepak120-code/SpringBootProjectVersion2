package com.training.sample.dto;

public class WeatherInfo {

    private final String city;
    private final String country;
    private final Double temperature;
    private final Integer humidity;
    private final Double windSpeed;

    public WeatherInfo(String city, String country, Double temperature,
                       Integer humidity, Double windSpeed) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
    }

    public String getCity() {
         return city; }
    public String getCountry() { 
        return country; }
    public Double getTemperature() {
         return temperature; }
    public Integer getHumidity() {
         return humidity; }
    public Double getWindSpeed() {
         return windSpeed; }
}
