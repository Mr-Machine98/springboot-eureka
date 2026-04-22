package com.examcom.juank.springcloud.msvc.oauth.models;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class User {

	private Long id;
	
	private String username;
	
	private String password;
	
	private Boolean enabled;
	
	private boolean admin;
	
	private String email;
	
	private List<Role> roles;
	
}
