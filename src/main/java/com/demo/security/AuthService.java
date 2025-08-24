package com.demo.security;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.demo.dto.LoginRequestDTO;
import com.demo.dto.LoginResponseDTO;
import com.demo.dto.SignUpResponseDTO;
import com.demo.entity.User;
import com.demo.model.AuthProviderType;
import com.demo.model.RoleType;
import com.demo.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final AuthUtil authUtil;
	private final UserRepository repository;
	private final PasswordEncoder passwordEncoder;

	public LoginResponseDTO login(LoginRequestDTO request) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

		User user = (User) authentication.getPrincipal();
		String token = authUtil.generateAccessToken(user);
		return new LoginResponseDTO(token, user.getId());
	}
	
	public User signupInternal(LoginRequestDTO request, AuthProviderType providerType, String providerId) {
		User user = repository.findByUsername(request.getUsername()).orElse(null);
		if (user != null)
			throw new IllegalArgumentException("User already present with the username ::" + request.getUsername());
		
		user = User.builder()
				.username(request.getUsername())
				.providerType(providerType)
				.providerId(providerId)
				.roles(request.getUsername().equals("admin") ? Set.of(RoleType.MANAGER, RoleType.ADMIN) : Set.of(RoleType.MANAGER))
				.build();
		if(providerType == AuthProviderType.EMAIL) {
			user.setPassword(passwordEncoder.encode(request.getPassword()));
		}
			
		repository.save(user);

		return user;
	}

	public SignUpResponseDTO signup(LoginRequestDTO request) {
		User user = signupInternal(request, AuthProviderType.EMAIL, null);

		return new SignUpResponseDTO(user.getId(), user.getUsername());
	}
	
	@Transactional
	public ResponseEntity<LoginResponseDTO> handleOauth2LoginRequest(OAuth2User oAuth2User, String registrationId) {
		// fetch provider type & provider id & save info with User
		//if user has an account login  other wise signup & login
		AuthProviderType providerType = authUtil.getProviderType(registrationId);
		String providerId = authUtil.determineProviderId(providerType, oAuth2User);
		User user = repository.findByProviderIdAndProviderType(providerId, providerType).orElse(null);
		String email = oAuth2User.getAttribute("email");
		User emailUser = repository.findByUsername(email).orElse(null);
		if(user == null && emailUser == null) {
			String username = authUtil.determineUsernameFromOAuth2User(oAuth2User, registrationId, providerId);
			
			user = signupInternal(new LoginRequestDTO(username, null), providerType, providerId);
			
		}else if(user!=null){
			//login
			if(email!=null && !email.isBlank() && !email.equals(user.getUsername())) {
				user.setUsername(email);
				repository.save(user);
			}
		}else {
			throw new BadCredentialsException("This emailis already registered with provider "+emailUser.getProviderType());
		}
		
		LoginResponseDTO loginResponseDTO = new LoginResponseDTO(authUtil.generateAccessToken(user), user.getId());
		return ResponseEntity.ok(loginResponseDTO);
	}

}
