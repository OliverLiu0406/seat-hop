package com.seathop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginOrRegisterRequest(
        @NotBlank @Email(message = "Not a valid email address") String email,
        @NotBlank @Size(min = 8, max = 16, message = "Password muts be within 8 to 16") String password) {

}