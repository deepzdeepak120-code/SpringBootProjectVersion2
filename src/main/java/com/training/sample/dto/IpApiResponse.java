package com.training.sample.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Raw JSON shape returned by ip-api.com. Field names here must match the API,
 * which is why it is kept separate from the DTO we send back to the frontend.
 */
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

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLon() { return lon; }
    public void setLon(Double lon) { this.lon = lon; }
}
