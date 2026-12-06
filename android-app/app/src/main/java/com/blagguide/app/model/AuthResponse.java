package com.blagguide.app.model;

public class AuthResponse {
    private String token;
    private String tokenType;
    private UserDto user;

    public String getToken() { return token; }
    public String getTokenType() { return tokenType; }
    public UserDto getUser() { return user; }
}