//package com.campusconnect.api_gateway.util;
//
//import io.jsonwebtoken.*;
//import org.springframework.stereotype.Component;
//import java.util.Date;
//
//@Component
//public class JwtUtil {
//
//    private final String SECRET = "SUPER_SECRET_CHANGE_THIS";
//
//    public String extractEmail(String token) {
//        return Jwts.parser()
//                .setSigningKey(SECRET)
//                .parseClaimsJws(token)
//                .getBody()
//                .getSubject();
//    }
//}
