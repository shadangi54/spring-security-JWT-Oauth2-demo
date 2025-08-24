package com.demo.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import com.demo.entity.User;
import com.demo.model.AuthProviderType;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class AuthUtil {

	@Value("${jwt.secret.key}")
	private String jwtSecret;

	private SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}

	public String generateAccessToken(User user) {
		return Jwts.builder().subject(user.getUsername()).claim("userId", user.getId().toString()).issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 10)).signWith(getSecretKey()).compact();
	}

	public String getUsername(String token) {
		Claims claims = Jwts.parser().verifyWith(getSecretKey()).build().parseClaimsJws(token).getPayload();

		return claims.getSubject();
	}

	public AuthProviderType getProviderType(String registrationId) {
		if (registrationId.equalsIgnoreCase("google")) {
			return AuthProviderType.GOOGLE;
		} else if (registrationId.equalsIgnoreCase("github")) {
			return AuthProviderType.GITHUB;
		} else {
			throw new IllegalArgumentException("Unsupported registrationId ::" + registrationId);
		}

	}

	public String determineProviderId(AuthProviderType providerType, OAuth2User user) {
		if (providerType == AuthProviderType.GOOGLE) {
			return user.getAttribute("sub");
		} else if (providerType == AuthProviderType.GITHUB) {
			return String.valueOf(user.getAttribute("id"));
		} else {
			throw new IllegalArgumentException("Unsupported Provider Type ::" + providerType);
		}
	}

	public String determineUsernameFromOAuth2User(OAuth2User oAuth2User, String registrationId, String providerId) {
		String email = oAuth2User.getAttribute("email");
		if(email!=null && !email.isBlank()) {
			return email;
		}
		
		return switch(registrationId.toLowerCase()) {
			case "google" -> oAuth2User.getAttribute("sub");
			case "github" -> oAuth2User.getAttribute("login")+providerId.substring(0,5);
			default -> throw new IllegalArgumentException("Unsupported registrationId ::"+registrationId);
		};	
	}
}
