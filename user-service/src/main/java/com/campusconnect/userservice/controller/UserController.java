package com.campusconnect.userservice.controller;

import com.campusconnect.userservice.dto.UserRequestDto;
import com.campusconnect.userservice.dto.UserResponseDto;
import com.campusconnect.userservice.service.UserService;
import com.campusconnect.userservice.client.NotificationClient;
import com.campusconnect.userservice.dto.UserDto;
import com.campusconnect.userservice.dto.UserRegisteredRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@RestController
//@RequestMapping("/api/users")
//@RequiredArgsConstructor
//@Slf4j
//public class UserController {
//    
//    private final UserService userService;
//    private final NotificationClient notificationClient;
//    
//    @GetMapping("/internal/users/{id}")
//    public UserDto getUserInternal(@PathVariable Long id) {
//        return userService.getUserDtoById(id);
//    }
//
//    @GetMapping
//    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
//        List<UserResponseDto> users = userService.getAllUsers();
//        return ResponseEntity.ok(users);
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
//        UserResponseDto user = userService.getUserById(id);
//        return ResponseEntity.ok(user);
//    }
//
//    @GetMapping("/email/{email}")
//    public ResponseEntity<UserResponseDto> getUserByEmail(@PathVariable String email) {
//        UserResponseDto user = userService.getUserByEmail(email);
//        return ResponseEntity.ok(user);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, 
//                                                     @Valid @RequestBody UserRequestDto userRequestDto) {
//        UserResponseDto updatedUser = userService.updateUser(id, userRequestDto);
//        return ResponseEntity.ok(updatedUser);
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
//        userService.deleteUser(id);
//        return ResponseEntity.noContent().build();
//    }
//
//    @GetMapping("/{id}/name")
//    public ResponseEntity<String> getUserName(@PathVariable Long id) {
//        String userName = userService.getUserName(id);
//        return ResponseEntity.ok(userName);
//    }
//}


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final NotificationClient notificationClient;

    // Internal endpoint (no auth required) - used by other microservices
    @GetMapping("/internal/users/{id}")
    public UserDto getUserInternal(@PathVariable Long id) {
        return userService.getUserDtoById(id);
    }

    // Public endpoints (still under /api)
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users/email/{email}")
    public ResponseEntity<UserResponseDto> getUserByEmail(@PathVariable String email) {
        UserResponseDto user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id,
                                                     @Valid @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto updatedUser = userService.updateUser(id, userRequestDto);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{id}/name")
    public ResponseEntity<String> getUserName(@PathVariable Long id) {
        String userName = userService.getUserName(id);
        return ResponseEntity.ok(userName);
    }
}
