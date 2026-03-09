package com.ecommerce.project.security.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    @NotBlank(message = "username must not be blank!!!")
    @Size(min = 4,message = "username must be contains min 4 characters!!!")
    private String userName;

    @NotBlank(message = "password must not be blank!!!")
    @Size(min = 4,message = "password must be contains min 4 characters!!!")
    private String password;
}