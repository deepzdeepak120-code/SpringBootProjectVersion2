package com.training.sample.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoResponse {

    private List<Result> results;

    public List<Result> getResults() {
         return results; 
        }
        
    public void setResults(List<Result> results) {
         this.results = results; 
        }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Result {

        private String name;
        private String country;
        private Double latitude;
        private Double longitude;

        public String getName() { 
            return name; }
        public void setName(String name) {
             this.name = name; }

        public String getCountry() {
             return country; }
        public void setCountry(String country) {
             this.country = country; }

        public Double getLatitude() {
             return latitude; }
        public void setLatitude(Double latitude) {
             this.latitude = latitude; }

        public Double getLongitude() {
             return longitude;
             }
        public void setLongitude(Double longitude) {
             this.longitude = longitude; }


    }
}
