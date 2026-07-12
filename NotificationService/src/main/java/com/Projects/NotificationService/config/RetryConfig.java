package com.Projects.NotificationService.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(prefix = "email.retry")
@Getter
@Setter
public class RetryConfig {

    private List<Integer> delays;
    private int maxAttempts;
}
