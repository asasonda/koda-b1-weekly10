package com.koda.kodaweekly9.storage.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.koda.kodaweekly9.storage.services.FileStorageService;

@Configuration(proxyBeanMethods = false)
public class FileStorageConfiguration {
    @Bean
    public ApplicationRunner storageInitial(FileStorageService storageService){
        return args -> {
            storageService.initialize();
        };
    }
}
