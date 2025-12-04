package com.work.collect.client.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClientConfig {

    @Value("${api_id}")
    private String apiId;

    @Value("${api_hash}")
    private String apiHash;

//    @Bean
//    public TGClientContainer clientContainer() {
//        TGClientContainer container = new TGClientContainer(apiId, apiHash);
//        container.start();
//        return container;
//    }
}
