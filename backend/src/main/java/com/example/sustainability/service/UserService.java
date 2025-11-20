package com.example.sustainability.service;

import com.example.sustainability.dto.RegisterRequest;
import com.example.sustainability.dto.UserInfo;
import com.example.sustainability.model.AuthProvider;
import com.example.sustainability.model.Role;
import com.example.sustainability.model.User;
import com.example.sustainability.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public User registerUser(RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new IllegalArgumentException("Email already registered");
		}

		Set<Role> roles = new HashSet<>();
		roles.add(Role.USER);

		User user = User.builder()
				.email(request.email())
				.password(passwordEncoder.encode(request.password()))
				.name(request.name())
				.provider(AuthProvider.LOCAL)
				.roles(roles)
				.build();

		return userRepository.save(user);
	}

	public UserInfo getUserInfo(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		return new UserInfo(user.getId(), user.getEmail(), user.getName(), user.getRoles());
	}

	public User findByEmail(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));
	}
}

