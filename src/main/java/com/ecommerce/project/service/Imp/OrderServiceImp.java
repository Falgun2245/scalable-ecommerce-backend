package com.ecommerce.project.service.Imp;

import com.ecommerce.project.DTO.OrderItemDTO;
import com.ecommerce.project.DTO.OrderResponseDTO;
import com.ecommerce.project.customException.APIException;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.model.*;
import com.ecommerce.project.repository.*;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImp implements OrderService {

    private final ModelMapper modelMapper;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(String emailId, Long addressId, String pgPaymentId, String paymentMethod,
                                       String pgName, String pgStatus, String pgResponseMessage) {

        Cart cart = cartRepository.findCartByEmail(emailId);

        if(cart == null){

            throw new ResourceNotFoundException("Cart","email",emailId);
        }
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address","addressId",addressId));

        Order order = new Order();
        order.setEmail(emailId);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus("Order Accepted!!");
        order.setAddress(address);
        order.setTotalAmount(cart.getTotalPrice());

        Payment payment = new Payment();
        payment.setPgPaymentId(pgPaymentId);
        payment.setPaymentMethod(paymentMethod);
        payment.setPgName(pgName);
        payment.setPgStatus(pgStatus);
        payment.setPgResponseMessage(pgResponseMessage);
        payment.setOrder(order);
        Payment savedPayment = paymentRepository.save(payment);
        order.setPayment(savedPayment);
        Order savedOrder = orderRepository.save(order);

        List<CartItem> cartItems = cart.getCartItems();
        if(cartItems.isEmpty()){

            throw new APIException("Cart is empty!!");
        }
        List<OrderItem> orderItems = cartItems.stream()
                .map(items -> {

                    OrderItem orderItem = modelMapper.map(items, OrderItem.class);
                    orderItem.setOrderProductPrice(items.getProductPrice());
                    orderItem.setOrder(savedOrder);
                    OrderItem savedOrderItem = orderItemRepository.save(orderItem);
                    return orderItem;
                }).toList();
        orderItems = orderItemRepository.saveAll(orderItems);

        cart.getCartItems().forEach(item -> {

            int quantity = item.getQuantity();
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() - quantity);
            productRepository.save(product);
            cartService.deleteProductToCart(product.getProductId(),cart.getCartId());
        });
        OrderResponseDTO orderDTO = modelMapper.map(savedOrder,OrderResponseDTO.class);
        List<OrderItemDTO> orderItemDTOs = orderItems.stream().map(items -> {

            OrderItemDTO orderItemDTO = modelMapper.map(items, OrderItemDTO.class);
            return orderItemDTO;
        }).toList();
        orderDTO.setOrderItems(orderItemDTOs);
        orderDTO.setAddressId(addressId);
        return orderDTO;
    }
}