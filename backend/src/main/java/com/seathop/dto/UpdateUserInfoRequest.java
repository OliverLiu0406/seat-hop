package com.seathop.dto;

import jakarta.validation.constraints.Pattern;

public record UpdateUserInfoRequest(
        @Pattern(regexp = "^[A-Za-z0-9_]{3,16}$", message = "Username must be 3-16 characters: letters, digits or underscores") String newUsername,
        @Pattern(regexp = "^[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+\\.[A-Za-z0-9]{2,}$", message = "Please enter a valid email address") String newEmail) {
}
