package com.example.sustainability.security;

import com.example.sustainability.model.AuthProvider;
import com.example.sustainability.model.Role;
import com.example.sustainability.model.User;
import com.example.sustainability.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuth2User = super.loadUser(userRequest);
		
		processOAuth2User(userRequest, oAuth2User);
		
		return oAuth2User;
	}

	private void processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oAuth2User) {
		String providerId = oAuth2User.getAttribute("sub");
		String email = oAuth2User.getAttribute("email");
		String name = oAuth2User.getAttribute("name");

		User user = userRepository.findByEmail(email).orElse(null);

		if (user == null) {
			// Create new user
			Set<Role> roles = new HashSet<>();
			roles.add(Role.USER);
			
			user = User.builder()
					.email(email)
					.name(name)
					.provider(AuthProvider.GOOGLE)
					.providerId(providerId)
					.roles(roles)
					.build();
			userRepository.save(user);
		} else {
			// Update existing user if needed
			if (user.getProvider() == AuthProvider.LOCAL) {
				user.setProvider(AuthProvider.GOOGLE);
				user.setProviderId(providerId);
				userRepository.save(user);
			}
		}
	}
}

