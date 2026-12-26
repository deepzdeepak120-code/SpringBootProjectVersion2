package com.training.sample.controller;

import com.training.sample.dto.WeatherInfo;
import com.training.sample.service.WeatherService;

import com.training.sample.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// @Validated enables constraint checks on @RequestParam arguments.
@Validated
@RestController
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }


    @Operation(tags = OpenApiConfig.TAG_WEATHER, summary = "Current weather for a city",
            description = "Geocodes the city with Open-Meteo, then fetches its current forecast.")
    @ApiResponse(responseCode = "200", description = "Weather for the city")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @GetMapping("/weather")
    public WeatherInfo getWeather(
            @Parameter(description = "City name", example = "Bangalore")
            @RequestParam
            @NotBlank(message = "City is required")
            @Size(min = 2, max = 85, message = "City must be between 2 and 85 characters")
            @Pattern(regexp = "^\\p{L}[\\p{L} .'-]*$",
                     message = "City may contain only letters, spaces, dots, apostrophes and hyphens")
            String city) {
        return weatherService.getWeather(city);
    }
}
