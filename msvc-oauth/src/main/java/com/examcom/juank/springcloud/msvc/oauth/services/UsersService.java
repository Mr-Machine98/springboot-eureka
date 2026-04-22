package com.examcom.juank.springcloud.msvc.oauth.services;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.examcom.juank.springcloud.msvc.oauth.models.User;

import io.micrometer.tracing.Tracer;

@Service
public class UsersService implements UserDetailsService {
	
	@Autowired
	private WebClient client;
	
	private final Logger log = LoggerFactory.getLogger(UsersService.class);
	
	@Autowired
	private Tracer tracer;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		log.info("Starting login process for username: {}", username);
		try {
			User user = client
					.get()
					.uri("/username/{username}", Collections.singletonMap("username", username))
					.retrieve()
					.bodyToMono(User.class)
					.block();
			List<GrantedAuthority> roles = user
					.getRoles()
					.stream()
					.map(role -> new SimpleGrantedAuthority(role.getName()))
					.collect(Collectors.toList());
			org.springframework.security.core.userdetails.User userDetails = 
					new org.springframework.security.core.userdetails.User(
						user.getUsername(),
						user.getPassword(),
						user.getEnabled(),
						true,
						true,
						true,
						roles
					);
			log.info("Login successful for username: {}, roles: {}", username, roles);
			tracer.currentSpan().tag("[success.login.message]", "User found: " +
			username + ", Roles: " + roles);
			return userDetails;
		} catch (WebClientResponseException e) {
			log.error("Error during login for username: {}, status code: {}, response body: {}", 
					username, e.getStatusCode(), e.getResponseBodyAsString());
			tracer.currentSpan().tag("[error.login.messag]", "User not found: "
					+ username + ", Error: " + e.getMessage());
			throw new UsernameNotFoundException("User not found: " + username + ", Error: " + e.getMessage());
		}
	}

}
