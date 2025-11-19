package com.campusconnect.userservice.service;

import com.campusconnect.userservice.client.NotificationClient;
import com.campusconnect.userservice.dto.UserDto;
import com.campusconnect.userservice.dto.UserRegisteredRequest;
import com.campusconnect.userservice.dto.UserRequestDto;
import com.campusconnect.userservice.dto.UserResponseDto;
import com.campusconnect.userservice.entity.User;
import com.campusconnect.userservice.exception.EmailAlreadyExistsException;
import com.campusconnect.userservice.exception.UserNotFoundException;
import com.campusconnect.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final NotificationClient notificationClient;

	public UserResponseDto createUser(UserRequestDto userRequestDto) {
		if (userRepository.existsByEmail(userRequestDto.getEmail())) {
			throw new EmailAlreadyExistsException("Email already exists: " + userRequestDto.getEmail());
		}

		User user = new User();
		user.setName(userRequestDto.getName());
		user.setEmail(userRequestDto.getEmail());
		user.setPassword(passwordEncoder.encode(userRequestDto.getPassword()));
		user.setDepartment(userRequestDto.getDepartment());

		User savedUser = userRepository.save(user);

		log.info("User created with ID: {}", savedUser.getId());

		UserRegisteredRequest notificationRequest = new UserRegisteredRequest();
		notificationRequest.setUserId(savedUser.getId());
		notificationRequest.setRequestId("user-registered-" + savedUser.getId());

		log.info("Calling notification-service for user: {}", savedUser.getId());
		notificationClient.notifyUserRegistered(notificationRequest);
		log.info("Notification-service call completed for user: {}", savedUser.getId());
		return mapToResponseDto(savedUser);
	}
	
	public UserDto getUserDtoById(Long id) {
	    User user = userRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // Convert entity → DTO
	    UserDto dto = new UserDto();
	    dto.setId(user.getId());
	    dto.setName(user.getName());
	    dto.setEmail(user.getEmail());
//	    dto.setRole(user.getRole());
	    dto.setCreatedAt(user.getCreatedAt());

	    return dto;
	}


	public List<UserResponseDto> getAllUsers() {
		return userRepository.findAll().stream().map(this::mapToResponseDto).collect(Collectors.toList());
	}

	public UserResponseDto getUserById(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
		return mapToResponseDto(user);
	}

	public UserResponseDto getUserByEmail(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
		return mapToResponseDto(user);
	}

	public UserResponseDto updateUser(Long id, UserRequestDto userRequestDto) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

		if (!user.getEmail().equals(userRequestDto.getEmail())
				&& userRepository.existsByEmail(userRequestDto.getEmail())) {
			throw new EmailAlreadyExistsException("Email already exists: " + userRequestDto.getEmail());
		}

		user.setName(userRequestDto.getName());
		user.setEmail(userRequestDto.getEmail());
		user.setPassword(userRequestDto.getPassword());
		user.setDepartment(userRequestDto.getDepartment());

		User updatedUser = userRepository.save(user);
		return mapToResponseDto(updatedUser);
	}

	public void deleteUser(Long id) {
		if (!userRepository.existsById(id)) {
			throw new UserNotFoundException("User not found with id: " + id);
		}
		userRepository.deleteById(id);
	}

	public String getUserName(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
		return user.getName();
	}

	private UserResponseDto mapToResponseDto(User user) {
		UserResponseDto dto = new UserResponseDto();
		dto.setId(user.getId());
		dto.setName(user.getName());
		dto.setEmail(user.getEmail());
		dto.setDepartment(user.getDepartment());
		dto.setCreatedAt(user.getCreatedAt());
		dto.setUpdatedAt(user.getUpdatedAt());
		return dto;
	}
}