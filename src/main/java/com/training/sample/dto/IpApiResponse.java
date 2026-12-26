package com.training.sample.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * Raw JSON shape returned by ip-api.com. Field names here must match the API,
 * which is why it is kept separate from the DTO we send back to the frontend.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class IpApiResponse {

    private String status;
    private String message;
    private String query;
    private String country;
    private String regionName;
    private String city;
    private String zip;
    private Double lat;
    private Double lon;
}
