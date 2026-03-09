package com.ecommerce.project.service.Imp;

import com.ecommerce.project.customException.APIException;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.DTO.CartDTO;
import com.ecommerce.project.DTO.ProductDTO;
import com.ecommerce.project.DTO.ProductResponse;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.CategoryRepository;
import com.ecommerce.project.repository.ProductRepository;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.service.FileService;
import com.ecommerce.project.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImp implements ProductService {

    @Value("${project.image}")
    private String path;

    @Autowired
    private CartService cartService;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private FileService fileService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public ProductDTO saveProductToCategory(ProductDTO product, Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

        boolean ifProductExist = productRepository.existsByProductName(product.getProductName());

        if(ifProductExist){

            throw new APIException(product.getProductName() + " product already exist!!!");
        }
        Product dtoToProduct = modelMapper.map(product,Product.class);
        dtoToProduct.setCategory(category);
        dtoToProduct.setImage("default.png");
        double specialPrice = product.getPrice() - ((product.getDiscount() * 0.01) * product.getPrice());
        dtoToProduct.setSpecialPrice(specialPrice);
        Product savedProduct= productRepository.save(dtoToProduct);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortDir) {

        if(productRepository.count() == 0){

            throw new APIException("doesn't have any product to be found!!!");
        }
        Sort sortAndOrder = sortDir.equalsIgnoreCase("asc") ? Sort.by(Sort.Order.asc(sortBy))
                : Sort.by(Sort.Order.desc(sortBy));
        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortAndOrder);
        Page<Product> productPage = productRepository.findAll(pageable);
        List<Product> productList = productPage.getContent();

        List<ProductDTO> productDTOList = productList.stream()
                .map(products -> modelMapper.map(products, ProductDTO.class))
                .toList();

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContentProducts(productDTOList);
        productResponse.setPageNo(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse getProductByCategory(Long categoryId,Integer pageNumber,
                                                Integer pageSize,String sortBy,String sortDir) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

        Sort sortAndOrder = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(Sort.Order.asc(sortBy)) : Sort.by(Sort.Order.desc(sortBy));

        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortAndOrder);
        Page<Product> page = productRepository.findByCategoryOrderByPriceAsc(category,pageable);
        List<Product> products = page.getContent();

        List<ProductDTO> productList = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        if(products.isEmpty()){

            throw new APIException(category.getCategoryName() + " category doesn't have any product to be found!!!");
        }
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContentProducts(productList);
        productResponse.setPageNo(page.getNumber());
        productResponse.setPageSize(page.getSize());
        productResponse.setTotalElements(page.getTotalElements());
        productResponse.setTotalPages(page.getTotalPages());
        productResponse.setLastPage(page.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse searchProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortDirection) {

        Sort sortAndOrder = sortDirection.equalsIgnoreCase("asc") ?
                Sort.by(Sort.Order.asc(sortBy)) : Sort.by(Sort.Order.desc(sortBy));

        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortAndOrder);
        Page<Product> page = productRepository.findByProductNameContainingIgnoreCase(keyword,pageable);
        List<Product> products = page.getContent();

        List<ProductDTO> productList = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        if(products.isEmpty()){

            throw new APIException("Product not found with keyword:" + keyword);
        }
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContentProducts(productList);
        productResponse.setPageNo(page.getNumber());
        productResponse.setPageSize(page.getSize());
        productResponse.setTotalElements(page.getTotalElements());
        productResponse.setTotalPages(page.getTotalPages());
        productResponse.setLastPage(page.isLast());
        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId",productId));

        product.setDescription(productDTO.getDescription());
        product.setProductName(productDTO.getProductName());
        product.setDiscount(productDTO.getDiscount());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());
        double specialPrice = product.getPrice() - ((product.getDiscount() * 0.01) * product.getPrice());
        product.setSpecialPrice(specialPrice);
        Product savedProduct = productRepository.save(product);

        List<Cart> carts = cartRepository.findCartsByProductId(productId);

        List<CartDTO> cartDTOs = carts.stream().map(cart -> {
            CartDTO cartDTO = modelMapper.map(carts,CartDTO.class);
            List<ProductDTO> products = cart.getCartItems().stream()
                    .map(p -> modelMapper.map(p.getProduct(),ProductDTO.class))
                    .toList();
            cartDTO.setProducts(products);
            return cartDTO;
        }).toList();

        cartDTOs.forEach(cart -> cartService.updateProductInCarts(cart.getCartId(),product.getProductId()));
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId",productId));

        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        carts.forEach(cart -> cartService.deleteProductToCart(product.getProductId(),cart.getCartId()));
        productRepository.delete(product);
        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId",productId));

            String fileName = fileService.uploadImage(path,image);
            product.setImage(fileName);
            Product updatedProduct = productRepository.save(product);
            return modelMapper.map(updatedProduct, ProductDTO.class);
    }
}