package com.training.sample.dto;

/**
 * Location details of the caller, sent to the frontend inside error responses.
 */
public class ClientLocationDTO {

    private String ip;
    private String country;
    private String region;
    private String city;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private boolean resolved;

    public ClientLocationDTO() {
    }

    public static ClientLocationDTO unresolved(String ip) {
        ClientLocationDTO dto = new ClientLocationDTO();
        dto.ip = ip;
        dto.resolved = false;
        return dto;
    }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
}
