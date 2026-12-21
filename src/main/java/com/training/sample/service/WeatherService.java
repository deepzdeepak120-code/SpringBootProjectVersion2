package com.training.sample.service;

import com.training.sample.dto.GeoResponse;
import com.training.sample.dto.WeatherInfo;
import com.training.sample.dto.WeatherResponse;



import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;
    private final String geoUrl;
    private final String forecastUrl; 

    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);


    public WeatherService(RestTemplate restTemplate,
            @Value("${weather.geo.url}") String geoUrl,
            @Value("${weather.forecast.url}") String forecastUrl) {
        this.restTemplate = restTemplate;
        this.geoUrl = geoUrl;
        this.forecastUrl = forecastUrl;

    }

    public WeatherInfo getWeather(String city) {

        String url = UriComponentsBuilder.fromHttpUrl(geoUrl)
                .queryParam("name", city)
                .queryParam("count", 1)
                .toUriString();  


        System.out.println("The URL"+url); 

        logger.info("The URL : {}", url);

        GeoResponse geoResponse = restTemplate.getForObject(url, GeoResponse.class);  


       

        logger.info("The GeoResponse Body: {}", geoResponse);


        if (geoResponse == null || geoResponse.getResults() == null || geoResponse.getResults().isEmpty()) {

            throw new IllegalArgumentException("City not found: " + city);

        } 

        String  geo = geoResponse.toString();
        

        GeoResponse.Result place = geoResponse.getResults().get(0);

        String forecastRequest = UriComponentsBuilder.fromHttpUrl(forecastUrl)
                .queryParam("latitude", place.getLatitude())
                .queryParam("longitude", place.getLongitude())
                .queryParam("current", "temperature_2m,relative_humidity_2m,wind_speed_10m")
                .toUriString();

        WeatherResponse weather = restTemplate.getForObject(forecastRequest, WeatherResponse.class);
        WeatherResponse.Current current = weather.getCurrent();

        return new WeatherInfo(
                place.getName(),
                place.getCountry(),
                current.getTemperature(),
                current.getHumidity(),
                current.getWindSpeed());
                

    }

}
