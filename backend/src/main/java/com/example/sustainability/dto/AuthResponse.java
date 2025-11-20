package com.example.sustainability.dto;

public record AuthResponse(
	String token,
	UserInfo user
) {}

