package com.ecommerce.project.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO {

    private Long productId;

    @NotBlank(message = "Product name is required!!!")
    @Size(min = 3,message = "product name contains at least min 3 characters!!!")
    private String productName;

    @NotBlank(message = "Product description is required!!!")
    @Size(min = 6,message = "product description contains at least min 6 characters!!!")
    private String description;

    private String image;

    @NotNull(message = "Product quantity is required!!!")
    private Integer quantity;

    @NotNull(message = "Product price is required!!!")
    private double price;

    @NotNull(message = "Product discount is required!!!")
    private double discount;

    private double specialPrice;
}