package com.reliaquest.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    // injected for the EmployeeApiClient
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
