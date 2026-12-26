package com.training.sample.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Location details of the caller, sent to the frontend inside error responses.
 */
@Getter
@Setter
@NoArgsConstructor
public class ClientLocationDTO {

    private String ip;
    private String country;
    private String region;
    private String city;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private boolean resolved;

    public static ClientLocationDTO unresolved(String ip) {
        ClientLocationDTO dto = new ClientLocationDTO();
        dto.ip = ip;
        dto.resolved = false;
        return dto;
    }
}
