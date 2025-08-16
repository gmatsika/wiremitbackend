package com.gmatsika.auth.controller;


import com.gmatsika.auth.model.User;
import com.gmatsika.auth.request.LoginRequest;
import com.gmatsika.auth.request.UserDto;
import com.gmatsika.auth.response.AuthResponse;
import com.gmatsika.auth.response.UserValidationResponse;
import com.gmatsika.auth.service.JwtService;
import com.gmatsika.auth.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@Slf4j
@Validated
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/signup")
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserDto signUpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(signUpRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        var authToken = new UsernamePasswordAuthenticationToken(
                loginRequest.email(),
                loginRequest.password()
        );
        var authentication = authenticationManager.authenticate(authToken);
        var user = (User) authentication.getPrincipal();
        var token = jwtService.generateToken(user);
        var expiresAt = jwtService.getExpirationTime();
        var response = AuthResponse.from(user, token, expiresAt);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal User user) {
        var userDto = UserDto.from(user);
        return ResponseEntity.ok(userDto);
    }

    @GetMapping("/validate")
    public ResponseEntity<UserValidationResponse> validateToken(@RequestHeader("Authorization") String authorizationHeader) {
        return userService.validateToken(authorizationHeader);
    }
}
