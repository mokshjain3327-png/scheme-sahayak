package com.sahayak.backend.config;

import com.sahayak.backend.applications.ApplicationRepository;
import com.sahayak.backend.applications.InMemoryApplicationRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ApplicationRepository applicationRepository() {
        return new InMemoryApplicationRepository();
    }
}