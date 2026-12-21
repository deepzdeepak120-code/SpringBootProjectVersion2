package com.training.sample.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    // One shared RestTemplate bean that any class can inject.
    // (If you later use Eureka, add @LoadBalanced here and call http://SERVICE-NAME/... instead.)
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
