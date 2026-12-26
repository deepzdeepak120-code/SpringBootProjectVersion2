package com.training.sample.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Simple DTO. Field names must match the JSON the other service sends/expects.
// Constraints apply only when this DTO arrives as a request body (@Valid);
// they have no effect when it is deserialized from the target service's response.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    // Optional on create: the database generates the id when this is omitted.
    @Positive(message = "Product id must be a positive number")
    private Long id;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Price must have at most 10 integer digits and 2 decimal places")
    private Double price;
}
