package com.ecommerce.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CustomerDTO(
    Long id,
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    String firstName,
    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    String lastName,
    @NotBlank(message = "Email is required")
    @Email
    @Size(max = 255)
    String email,
    @Size(max = 20)
    String phone,
    @Size(max = 500)
    String address,
    @Size(max = 100)
    String city,
    @Size(max = 100)
    String country,
    @Size(max = 20)
    String postalCode
) implements Serializable {
}
