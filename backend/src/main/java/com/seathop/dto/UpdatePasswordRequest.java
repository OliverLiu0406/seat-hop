package com.seathop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdatePasswordRequest(
                @NotBlank String oldPassword,
                @NotBlank @Pattern(regexp = "^[\\x21-\\x7E]{8,16}$", message = "Password must be 8-16 characters: English letters, digits or symbols, no spaces") String newPassword) {

}
