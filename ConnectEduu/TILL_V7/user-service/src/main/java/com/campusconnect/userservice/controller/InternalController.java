package com.campusconnect.userservice.controller;

import com.campusconnect.userservice.dto.UserResponseDto;
import com.campusconnect.userservice.exception.UserNotFoundException;
import com.campusconnect.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users") // A dedicated path for internal calls
@RequiredArgsConstructor
public class InternalController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }



    @GetMapping("/by-email/{email}")
    public ResponseEntity<UserResponseDto> getUserByEmailInternal(@PathVariable String email) {
        try {
            UserResponseDto user = userService.getUserByEmail(email);
            return ResponseEntity.ok(user);
        } catch (UserNotFoundException e) {
            // Return 404 if user not found by email
            return ResponseEntity.notFound().build();
        }
    }
}