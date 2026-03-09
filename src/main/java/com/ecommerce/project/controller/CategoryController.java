package com.ecommerce.project.controller;

import com.ecommerce.project.configuration.AppConstants;
import com.ecommerce.project.DTO.CategoryDTO;
import com.ecommerce.project.DTO.CategoryResponse;
import com.ecommerce.project.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Tag(name = "Category",description = "Categories APIs")
    @GetMapping("/public/category")
    public ResponseEntity<CategoryResponse> getAllCategories(@RequestParam(name = "pageNo",defaultValue = AppConstants.PAGE_NUMBER,required = false) int pageNo,
                                                             @RequestParam(name = "pageSize",defaultValue = AppConstants.PAGE_SIZE,required = false)
                                                             int pageSize,
                                                             @RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_CATEGORIES_BY) String sortBy,
                                                             @RequestParam(name = "sortOrder",defaultValue = AppConstants.SORT_DIR) String sortOrder) {

        CategoryResponse categories = categoryService.getAllCategories(pageNo,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    @Tag(name = "Category",description = "Categories APIs")
    @Operation(summary = "Create a category",description = "Create a new category you wish to create")
    @ApiResponses(

            value = {
                    @ApiResponse(responseCode = "201",description = "Category created successfully"),
                    @ApiResponse(responseCode = "400",description = "Invalid input"),
                    @ApiResponse(responseCode = "401",description = "Authentication is required",content = @Content),
                    @ApiResponse(responseCode = "403",description = "Unauthorized")
            }
    )
    @PostMapping("/admin/add/category")
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO category) {

        CategoryDTO savedCategory = categoryService.createCategory(category);
        return new ResponseEntity<>(savedCategory, HttpStatus.CREATED);
    }

    @Tag(name = "Category",description = "Categories APIs")
    @DeleteMapping("/admin/delete/categories/{categoryId}")
    public ResponseEntity<CategoryDTO> deleteCategory(

            @Parameter(description = "Delete an existing category")
            @PathVariable Long categoryId
    ) {

            CategoryDTO deleteCategory = categoryService.deleteCategory(categoryId);
            return ResponseEntity.status(HttpStatus.OK).body(deleteCategory);
    }

     @Tag(name = "Category",description = "Categories APIs")
     @PutMapping("/admin/update/categories/{id}")
     public ResponseEntity<CategoryDTO> updateCategory(
             @Parameter(description = "Update an existing category")
             @PathVariable("id") Long categoryId,
             @Valid @RequestBody CategoryDTO category) {

            CategoryDTO updatedCategory = categoryService.updateCategory(categoryId, category);
            return new ResponseEntity<CategoryDTO>(updatedCategory,HttpStatus.OK);
    }
}