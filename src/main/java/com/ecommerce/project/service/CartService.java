package com.ecommerce.project.service;

import com.ecommerce.project.DTO.CartDTO;

import java.util.List;

public interface CartService {

    CartDTO addProductToCart(Long productId, Integer quantity);

    List<CartDTO> getAllCarts();

    CartDTO getCart(String emailId, Long cartId);

    CartDTO updateProductQuantityToCart(Long productId, Integer quantity);

    String deleteProductToCart(Long productId,Long cartId);

    void updateProductInCarts(Long cartId, Long productId);
}