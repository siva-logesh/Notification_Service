package com.Projects.NotificationService.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "email.retry.scheduler")
@Data
public class RetrySchedulerProperties {
	    private int batchSize = 100;
	    private long fixedDelayMs = 60000;
}
