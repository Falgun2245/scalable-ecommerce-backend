package com.ecommerce.project.service.Imp;

import com.ecommerce.project.customException.APIException;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.DTO.CartDTO;
import com.ecommerce.project.DTO.ProductDTO;
import com.ecommerce.project.repository.CartItemRepository;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.ProductRepository;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.util.AuthUtil;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class CartServiceImp implements CartService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {

        Cart cart = createCart();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository.
                findCartItemByProductIdAndCartId(product.getProductId(), cart.getCartId());

        if (cartItem != null) {

            throw new APIException("Product " + product.getProductName() + " already exists");
        }

        if (product.getQuantity() == 0) {

            throw new APIException(product.getProductName() + " is not available");
        }

        if (product.getQuantity() <= quantity) {

            throw new APIException("Please, make and order of the " + product.getProductName() +
                    " less than or equal to the quantity " + product.getQuantity() + ".");
        }
        CartItem newCartItem = new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setCart(cart);
        newCartItem.setQuantity(quantity);
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setProductPrice(product.getSpecialPrice());

        cartItemRepository.save(newCartItem);
        cart.setTotalPrice(cart.getTotalPrice() + product.getSpecialPrice() * quantity);
        cartRepository.save(cart);

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        List<CartItem> cartItems = cart.getCartItems();

        Stream<ProductDTO> productStream = cartItems.stream()
                .map(item -> {

                    ProductDTO map = modelMapper.map(item.getProduct(), ProductDTO.class);
                    map.setQuantity(item.getQuantity());
                    return map;
                });

        cartDTO.setProducts(productStream.toList());
        return cartDTO;
    }

    @Override
    public List<CartDTO> getAllCarts() {

        List<Cart> carts = cartRepository.findAll();

        if (carts.size() == 0) {

            throw new APIException("No carts exists!!!");
        }

        List<CartDTO> cartDTOs = carts
                .stream()
                .map(cart -> {

                    CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
                    List<ProductDTO> productDTOs = cart.getCartItems().stream()
                            .map(product -> modelMapper.map(product.getProduct(), ProductDTO.class))
                            .collect(Collectors.toList());

                    cartDTO.setProducts(productDTOs);
                    return cartDTO;
                }).collect(Collectors.toList());
        return cartDTOs;
    }

    @Override
    public CartDTO getCart(String emailId, Long cartId) {

        Cart cart = cartRepository.findCartByEmailAndCartId(emailId, cartId);

        if (cart == null) {

            throw new ResourceNotFoundException("Cart", "cartId", cartId);
        }
        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        List<ProductDTO> productDTOList = cart.getCartItems().stream()
                .map(products -> {

                    ProductDTO productDTO = modelMapper.map(products.getProduct(), ProductDTO.class);
                    productDTO.setQuantity(products.getQuantity());
                    return productDTO;
                }).toList();

        cartDTO.setProducts(productDTOList);
        return cartDTO;
    }
    @Transactional
    @Override
    public CartDTO updateProductQuantityToCart(Long productId, Integer quantity) {

        Cart userCart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        Cart cart = cartRepository.findById(userCart.getCartId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart","cartId", userCart.getCartId()));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId",productId));

        if(product.getQuantity() == 0){

            throw new APIException("Product is not available!!");
        }
        if(product.getQuantity() <= quantity){

            throw new APIException("Please, make and order of the " + product.getProductName() +
                    " less than or equal to the quantity " + product.getQuantity() + ".");
        }
        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(product.getProductId(),cart.getCartId());
        if(cartItem == null){

            throw new APIException("Product " + product.getProductName()
                    + " not available in the cart!!!");
        }
        cartItem.setQuantity((cartItem.getQuantity()) + quantity);
        int newProductQuantity = cartItem.getQuantity();
        CartItem productItems = cartItemRepository.save(cartItem);

        if(newProductQuantity < 0){

            throw new APIException("quantity cannot be negative!!");
        }
        if(newProductQuantity == 0){

            cart.setTotalPrice(0.00);
            cartItemRepository.deleteCartItemByProductIdAndCartId(product.getProductId(),cart.getCartId());
        }
        else{
            cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getProduct().getSpecialPrice() * quantity));
        }
        cartRepository.save(cart);
        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        List<CartItem> cartItems = cart.getCartItems();

        Stream<ProductDTO> productStream = cartItems.stream()
                .map(prd -> {

                    ProductDTO productDTO = modelMapper.map(prd.getProduct(), ProductDTO.class);
                    productDTO.setQuantity(prd.getQuantity());
                    return productDTO;
                });
        cartDTO.setProducts(productStream.toList());
        return cartDTO;
    }

    @Override
    public String deleteProductToCart(Long productId,Long cartId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart","cartId",cartId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId",productId));

        CartItem productItems = cartItemRepository.findCartItemByProductIdAndCartId(product.getProductId(),cart.getCartId());

        if(productItems == null){

            throw new APIException("Product is not available in the cart!!!");
        }
        cart.setTotalPrice(cart.getTotalPrice() - productItems.getProductPrice() * productItems.getQuantity());
        cartRepository.save(cart);
        cartItemRepository.delete(productItems);

        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        List<CartItem> cartItems = cart.getCartItems();

        Stream<ProductDTO> productDTOStream = cartItems.stream()
                .map(pro -> {
                    ProductDTO productDTO = modelMapper.map(pro.getProduct(),ProductDTO.class);
                    productDTO.setQuantity(pro.getQuantity());
                    return productDTO;
                });
        cartDTO.setProducts(productDTOStream.toList());

        return "Product : " + product.getProductName() + " removed successfully from the cart!!!";
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart","cartId",cartId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId",productId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(productId,cartId);

        if(cartItem == null){

            throw new APIException("Product : " + product.getProductName() + " is not available in the cart");
        }
        double cartPrice = cart.getTotalPrice() - (cartItem.getProductPrice() * cartItem.getQuantity());
        cartItem.setProductPrice(product.getSpecialPrice());
        cart.setTotalPrice(cartPrice * (cartItem.getProductPrice() * cartItem.getQuantity()));
        cartRepository.save(cart);
        CartItem updatedProductPrize = cartItemRepository.save(cartItem);
    }

    private Cart createCart(){

        Cart userCart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if(userCart != null){
            return userCart;
        }
        Cart cart = new Cart();
        cart.setTotalPrice(0.00);
        cart.setUser(authUtil.loggedInUser());
        Cart newCart = cartRepository.save(cart);
        return newCart;
    }
}