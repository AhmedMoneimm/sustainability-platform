package com.example.sustainability.dto;

import com.example.sustainability.model.Role;

import java.util.Set;

public record UserInfo(
	Long id,
	String email,
	String name,
	Set<Role> roles
) {}

