package com.training.sample.service;

import com.training.sample.dto.ClientLocationDTO;
import com.training.sample.dto.IpApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Resolves the caller IP address to a geographic location (country, city, pincode)
 * using the ip-api.com lookup service.
 */
@Service
public class GeoLocationService {

    private static final Logger logger = LoggerFactory.getLogger(GeoLocationService.class);

    private final RestTemplate restTemplate;
    private final String geoLocationUrl;

    public GeoLocationService(RestTemplate restTemplate,
                              @Value("${geolocation.url}") String geoLocationUrl) {
        this.restTemplate = restTemplate;
        this.geoLocationUrl = geoLocationUrl;
    }

    /**
     * Extracts the client IP from the request and looks up its location.
     * Never throws: if the lookup fails the returned DTO just carries the IP
     * with resolved=false, so an error response is never turned into a 500.
     */
    public ClientLocationDTO locate(HttpServletRequest request) {
        String ip = resolveClientIp(request);
        try {
            return lookup(ip);
        } catch (Exception e) {
            logger.warn("Geolocation lookup failed for ip {}: {}", ip, e.getMessage());
            return ClientLocationDTO.unresolved(ip);
        }
    }

    private ClientLocationDTO lookup(String ip) {
        // Loopback / private IPs (localhost, 192.168.x.x, 10.x.x.x) have no public location.
        // ip-api.com geolocates the public IP of the caller when no IP is given in the path,
        // which for local testing means the developer machine itself.
        String pathIp = isPrivateOrLoopback(ip) ? "" : ip;

        String url = UriComponentsBuilder.fromHttpUrl(geoLocationUrl)
                .path(pathIp)
                .queryParam("fields", "status,message,query,country,regionName,city,zip,lat,lon")
                .toUriString();

        logger.info("Geolocation lookup URL: {}", url);

        IpApiResponse response = restTemplate.getForObject(url, IpApiResponse.class);

        if (response == null || !"success".equalsIgnoreCase(response.getStatus())) {
            String reason = response == null ? "empty response" : response.getMessage();
            logger.warn("Geolocation lookup unsuccessful for ip {}: {}", ip, reason);
            return ClientLocationDTO.unresolved(ip);
        }

        ClientLocationDTO dto = new ClientLocationDTO();
        dto.setIp(ip);
        dto.setCountry(response.getCountry());
        dto.setRegion(response.getRegionName());
        dto.setCity(response.getCity());
        dto.setPincode(response.getZip());
        dto.setLatitude(response.getLat());
        dto.setLongitude(response.getLon());
        dto.setResolved(true);
        return dto;
    }

    /**
     * Returns the IP address of the caller. Behind a proxy or load balancer the real
     * client IP is carried in X-Forwarded-For (first entry); otherwise the TCP peer address.
     */
    public String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private boolean isPrivateOrLoopback(String ip) {
        try {
            InetAddress addr = InetAddress.getByName(ip);
            return addr.isLoopbackAddress() || addr.isSiteLocalAddress()
                    || addr.isLinkLocalAddress() || addr.isAnyLocalAddress();
        } catch (UnknownHostException e) {
            return true;
        }
    }
}
