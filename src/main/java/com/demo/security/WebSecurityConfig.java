package com.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.demo.model.RoleType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class WebSecurityConfig {

    private final AuthenticationManager authenticationManager;
	
//	private final PasswordEncoder passwordEncoder;
	private final JWTAuthFilter authFilter;
	private final Oauth2SuccessHandler oauth2SuccessHandler;
	private final HandlerExceptionResolver handlerExceptionResolver;
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
	    httpSecurity
	    .csrf(c -> c.disable())
	    .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
	    .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	    .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/api/getEmployees", "/auth/**", "/h2-console/**").permitAll()
	            .requestMatchers("/api/addEmployee").hasRole(RoleType.ADMIN.name())
	            .requestMatchers("/api/deleteEmployee/**").hasRole(RoleType.ADMIN.name())
	            .requestMatchers("/api/updateRole").hasAnyRole(RoleType.MANAGER.name(), RoleType.ADMIN.name())
	    		.anyRequest().authenticated())
	    .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
	    .oauth2Login(oauth2 -> oauth2.failureHandler(
	    		(request, response, exception)->{
	    	log.error("OAuth2 Login failed: {}", exception.getMessage());
	    }).successHandler(oauth2SuccessHandler))
	    .exceptionHandling(exceptionConfig -> exceptionConfig.accessDeniedHandler((request, response, accessDeniedException)->{
	    	handlerExceptionResolver.resolveException(request, response, null, accessDeniedException);
	    }));
	    return httpSecurity.build();
	}
	
//	@Bean
//	public UserDetailsService userDetailManager() {
//		UserDetails user1 = User.withUsername("admin")
//				.password(passwordEncoder.encode("admin123"))
//				.roles("ADMIN")
//				.build();
//		
//		UserDetails user2 = User.withUsername("manager")
//				.password(passwordEncoder.encode("manager123"))
//				.roles("MANAGER")
//				.build();
//		
//		return new InMemoryUserDetailsManager(user1, user2);
//	}
//	
}
