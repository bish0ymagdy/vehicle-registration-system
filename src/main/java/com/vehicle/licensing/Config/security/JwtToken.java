package com.vehicle.licensing.Config.security;

import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "token")
public class JwtToken {
    private String secret;
    private Duration time;
}
