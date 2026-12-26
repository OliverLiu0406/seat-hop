package com.seathop.dto;

public record LoginOrRegisterResponse(String token, String role, String username, Long expiration) {

}
