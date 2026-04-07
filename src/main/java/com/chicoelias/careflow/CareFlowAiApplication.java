package com.chicoelias.careflow;

import com.chicoelias.careflow.common.config.CorsProperties;
import com.chicoelias.careflow.common.config.JwtProperties;
import com.chicoelias.careflow.common.config.TriageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, CorsProperties.class, TriageProperties.class})
public class CareFlowAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareFlowAiApplication.class, args);
    }
}
