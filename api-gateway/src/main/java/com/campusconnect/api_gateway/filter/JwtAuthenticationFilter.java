//package com.campusconnect.api_gateway.filter;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cloud.gateway.filter.*;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.*;
//
//import com.campusconnect.api_gateway.util.JwtUtil;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import reactor.core.publisher.Mono;
//
//@Component
//public class JwtAuthenticationFilter implements GlobalFilter {
//
//	@Value("${jwt.secret}")
//    private String secret;
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
//
//        String path = exchange.getRequest().getURI().getPath();
//
//        // Allow login/register without token
//        if (path.contains("/api/auth/login") || path.contains("/api/auth/register")) {
//            return chain.filter(exchange);
//        }
//
//        HttpHeaders headers = exchange.getRequest().getHeaders();
//
//        if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
//            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//            return exchange.getResponse().setComplete();
//        }
//
//        String token = headers.getFirst(HttpHeaders.AUTHORIZATION).replace("Bearer ", "");
//
//        try {
//            Claims claims = Jwts.parser()
//                    .setSigningKey(secret.getBytes())
//                    .parseClaimsJws(token)
//                    .getBody();
//
//            String email = claims.getSubject();
//            String roles = claims.get("roles", String.class);
//
//            ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
//                    .header("X-User-Email", email)
//                    .header("X-User-Roles", roles)
//                    .build();
//
//            return chain.filter(exchange.mutate().request(modifiedRequest).build());
//
//        } catch (Exception e) {
//            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//            return exchange.getResponse().setComplete();
//        }
//    }
//}
