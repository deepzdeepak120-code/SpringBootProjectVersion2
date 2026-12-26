package com.training.sample.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Read-only response object: final fields, all-args constructor, getters only.
@Getter
@AllArgsConstructor
public class WeatherInfo {

    private final String city;
    private final String country;
    private final Double temperature;
    private final Integer humidity;
    private final Double windSpeed;
}
