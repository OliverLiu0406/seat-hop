package com.seathop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginOrRegisterRequest(
        @Size(max = 255) @NotBlank @Pattern(regexp = "^[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+\\.[A-Za-z0-9]{2,}$", message = "Please enter a valid email address") String email,
        @NotBlank @Pattern(regexp = "^[\\x21-\\x7E]{8,16}$", message = "Password must be 8-16 characters: English letters, digits or symbols, no spaces") String password) {

}