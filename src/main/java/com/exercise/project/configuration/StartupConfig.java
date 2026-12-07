package com.exercise.project.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class StartupConfig {

    @Value("${spring.application.name}")
    private String projectName;

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.address:127.0.0.1}")
    private String serverAddress;

    @Value("${server.ssl.enabled:false}")
    private Boolean sslEnabled;

    @Bean
    CommandLineRunner startupRunner() {
        return args -> {
            log.info("Project Running on: "+ (sslEnabled ? "https" : "http") +"://"+ serverAddress +":"+ serverPort);
        };
    }
}
