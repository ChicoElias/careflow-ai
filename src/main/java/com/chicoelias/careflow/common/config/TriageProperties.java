package com.chicoelias.careflow.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.triage")
public record TriageProperties(String provider) {
}
