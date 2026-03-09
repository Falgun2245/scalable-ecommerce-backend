package com.ecommerce.project.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDTO {

    @Schema(example = "101",description = "Category ID")
    private String categoryId;

    @Schema(example = "iPhone16",description = "Category Name")
    private String categoryName;
}