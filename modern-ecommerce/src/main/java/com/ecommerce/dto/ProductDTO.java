package com.ecommerce.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductDTO(
    Long id,
    @NotBlank(message = "Product name is required")
    @Size(max = 255)
    String name,
    @Size(max = 2000)
    String description,
    @NotBlank(message = "SKU is required")
    @Size(max = 50)
    String sku,
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0", inclusive = false)
    BigDecimal price,
    @Size(max = 100)
    String category,
    Integer stockQuantity,
    @Size(max = 500)
    String imageUrl,
    Boolean active
) implements Serializable {
}
