package com.lavage.app.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateRequest {
    @NotBlank
    private String fullName;
    private String phone;
    private String avatarUrl;
}
