package com.gmatsika.auth.service;


import com.gmatsika.auth.exception.UserAlreadyExistsException;
import com.gmatsika.auth.model.User;
import com.gmatsika.auth.repository.UserRepository;
import com.gmatsika.auth.request.LoginRequest;
import com.gmatsika.auth.request.UserDto;
import com.gmatsika.auth.response.AuthResponse;
import com.gmatsika.auth.response.UserValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmailAndIsActiveTrue(email)
                .orElseThrow(() -> {
                    return new UsernameNotFoundException("User not found with email: " + email);
                });
    }

    public User createUser(UserDto userDto) throws UserAlreadyExistsException {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + userDto.getEmail() + " already exists");
        }

        var encodedPassword = passwordEncoder.encode(userDto.getPassword());

        var user = User.builder()
                .name(userDto.getName())
                .email(userDto.getEmail())
                .password(encodedPassword)
                .isActive(true)
                .build();

        var savedUser = userRepository.save(user);
        return savedUser;
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailAndIsActiveTrue(email);
    }

    public void deactivateUser(String email) {
        var user = findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setIsActive(false);
        userRepository.save(user);
    }

    public ResponseEntity<UserValidationResponse> validateToken(String authorizationHeader) {
        try {
            if (!isValidAuthorizationHeader(authorizationHeader)) {
                return ResponseEntity.badRequest().build();
            }

            String token = extractToken(authorizationHeader);
            String username = jwtService.extractUsername(token);
            User userDetails = (User) loadUserByUsername(username);

            if (!jwtService.isTokenValid(token, userDetails)) {
                log.warn("Invalid token for user: {}", username);
                return ResponseEntity.status(401).build();
            }

            return ResponseEntity.ok(buildValidationResponse(userDetails));

        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return ResponseEntity.status(401).build();
        }
    }

    private boolean isValidAuthorizationHeader(String header) {
        return header != null && header.startsWith("Bearer ");
    }

    private String extractToken(String authorizationHeader) {
        return authorizationHeader.substring(7);
    }

    private UserValidationResponse buildValidationResponse(User user) {
        return UserValidationResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .active(user.getIsActive())
                .build();
    }
}
