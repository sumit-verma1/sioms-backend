package com.sioms.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerRegisterRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^\\+[1-9][0-9]{7,14}$",
            message = "Please provide a valid international phone number"
    )
    private String phoneNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 15, message = "Password must contain at least 15 characters")
    private String password;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;


}