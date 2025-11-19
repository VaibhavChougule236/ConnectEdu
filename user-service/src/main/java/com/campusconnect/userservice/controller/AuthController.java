package com.campusconnect.userservice.controller;

import com.campusconnect.userservice.dto.*;
import com.campusconnect.userservice.repository.UserRepository;
import com.campusconnect.userservice.security.CustomUserDetails;
import com.campusconnect.userservice.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserService authService;
    private final UserRepository userRepository;


    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserRequestDto req) {
        return ResponseEntity.ok(authService.createUser(req));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword());
        Authentication auth = authManager.authenticate(token); // will throw if bad
        SecurityContextHolder.getContext().setAuthentication(auth);

        // create session and store security context
        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        // return user basic info if desired
        CustomUserDetails ud = (CustomUserDetails) auth.getPrincipal();
        LoginResponse resp = new LoginResponse();
        resp.setUserId(ud.getId());
        resp.setEmail(ud.getUsername());
        resp.setName(ud.getName());
        
        
        
        return ResponseEntity.ok(resp);
    }

    
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest request) {
//
//        Authentication auth = authManager.authenticate(
//                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
//        );
//
//        CustomUserDetails ud = (CustomUserDetails) auth.getPrincipal();
//
//        String token = jwtUtil.generateToken(ud.getUsername());
//
//        LoginResponse resp = new LoginResponse();
//        resp.setUserId(ud.getId());
//        resp.setEmail(ud.getUsername());
//        resp.setName(ud.getName());
//        resp.setToken(token);
//
//        return ResponseEntity.ok(resp);
//    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Logged out");
    }

    // optional: endpoint to get current logged-in user
    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        CustomUserDetails ud = (CustomUserDetails) auth.getPrincipal();
        LoginResponse resp = new LoginResponse();
        resp.setUserId(ud.getId());
        resp.setEmail(ud.getUsername());
        resp.setName(ud.getName());
        return ResponseEntity.ok(resp);
    }
}
