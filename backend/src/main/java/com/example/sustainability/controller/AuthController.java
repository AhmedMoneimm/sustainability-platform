package com.example.sustainability.controller;

import com.example.sustainability.dto.*;
import com.example.sustainability.model.User;
import com.example.sustainability.security.JwtTokenProvider;
import com.example.sustainability.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserService userService;

	@Autowired
	private JwtTokenProvider tokenProvider;

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
		User user = userService.registerUser(request);

		String token = tokenProvider.generateTokenFromEmail(user.getEmail());
		UserInfo userInfo = new UserInfo(user.getId(), user.getEmail(), user.getName(), user.getRoles());

		return ResponseEntity.ok(new AuthResponse(token, userInfo));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email(), request.password())
		);

		SecurityContextHolder.getContext().setAuthentication(authentication);
		String token = tokenProvider.generateToken(authentication);

		UserInfo userInfo = userService.getUserInfo(request.email());

		return ResponseEntity.ok(new AuthResponse(token, userInfo));
	}

	@GetMapping("/user")
	public ResponseEntity<UserInfo> getCurrentUser(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return ResponseEntity.status(401).build();
		}

		String email = authentication.getName();
		UserInfo userInfo = userService.getUserInfo(email);

		return ResponseEntity.ok(userInfo);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout() {
		SecurityContextHolder.clearContext();
		return ResponseEntity.ok().build();
	}
}

