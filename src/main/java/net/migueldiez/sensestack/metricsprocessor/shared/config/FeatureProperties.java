package net.migueldiez.sensestack.metricsprocessor.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "metricsprocessor.feature")
public record FeatureProperties(boolean experimental) {}
