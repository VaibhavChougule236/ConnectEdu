//package com.campusconnect.api_gateway.config;
//
//import org.springframework.cloud.gateway.filter.GlobalFilter;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import com.campusconnect.api_gateway.filter.JwtAuthenticationFilter;
//
//@Configuration
//public class GatewayConfig {
//
//    @Bean
//    public GlobalFilter globalAuthFilter(JwtAuthenticationFilter filter) {
//        return filter;
//    }
//}