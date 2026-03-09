package com.ecommerce.project.service;

import com.ecommerce.project.DTO.OrderResponseDTO;

public interface OrderService {
    OrderResponseDTO placeOrder(String emailId, Long addressId, String pgPaymentId, String paymentMethod,
                                       String pgName, String pgStatus, String pgResponseMessage);
}