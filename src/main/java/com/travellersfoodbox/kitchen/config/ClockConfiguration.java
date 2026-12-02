package com.travellersfoodbox.kitchen.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfiguration {

    public static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    @Bean
    public Clock applicationClock() {
        return Clock.system(INDIA_ZONE);
    }
}
