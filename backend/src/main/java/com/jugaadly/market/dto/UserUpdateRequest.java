package com.jugaadly.market.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {

    @Size(max = 120)
    private String name;

    @Email
    @Size(max = 255)
    private String email;

    @Size(max = 25)
    private String phone;

    @Size(min = 8, max = 72)
    private String password;
}