package com.hieu.order_tracking_system.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper createModelMapperBean(){
        return new ModelMapper();
    }
}
