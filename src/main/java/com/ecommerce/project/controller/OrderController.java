package com.ecommerce.project.controller;

import com.ecommerce.project.DTO.OrderRequestDTO;
import com.ecommerce.project.DTO.OrderResponseDTO;
import com.ecommerce.project.service.OrderService;
import com.ecommerce.project.util.AuthUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderservice;
    private final AuthUtil authUtil;

    @PostMapping("/user/product/order/{paymentMethod}")
    public ResponseEntity<OrderResponseDTO> productOrder(@PathVariable String paymentMethod,
                                                         @RequestBody OrderRequestDTO orderRequestDTO){

        String emailId = authUtil.loggedInEmail();
        OrderResponseDTO order = orderservice.placeOrder(
                emailId,
                orderRequestDTO.getAddressId(),
                orderRequestDTO.getPgPaymentId(),
                paymentMethod,
                orderRequestDTO.getPgName(),
                orderRequestDTO.getPgStatus(),
                orderRequestDTO.getPgResponseMessage()
        );
        return new ResponseEntity<OrderResponseDTO>(order, HttpStatus.CREATED);
    }
}