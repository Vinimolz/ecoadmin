package com.vinicius.ecoadmin.service;

import com.vinicius.ecoadmin.dto.CreateProductDTO;
import com.vinicius.ecoadmin.dto.PatchProductDTO;
import com.vinicius.ecoadmin.dto.ProductDTO;
import com.vinicius.ecoadmin.dto.UpdateProductDTO;
import com.vinicius.ecoadmin.exceptions.ResourceNotFoundException;
import com.vinicius.ecoadmin.models.Product;
import com.vinicius.ecoadmin.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    // @Autowired
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> getProducts() {
        return convertListToDTO(productRepository.findAll());
    }

    public ProductDTO getProductById(Long productId) {
        return productRepository.findById(productId)
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getCurrentPrice(), p.getQuantityInStock()))
                .orElseThrow(() -> new ResourceNotFoundException("Product was not found with ID: " + productId));
    }

    public List<ProductDTO> getProductsByName(String productName) {
        return convertListToDTO(productRepository.findByNameContainingIgnoreCase(productName));
    }

    public ProductDTO createProduct(CreateProductDTO dto) {
        Product product = new Product(dto.name(), dto.currentPrice(), dto.quantityInStock());
        Product saved = productRepository.save(product);
        return new ProductDTO(saved.getId(), saved.getName(), saved.getCurrentPrice(), saved.getQuantityInStock());
    }

    public ProductDTO updateProduct(Long productId, UpdateProductDTO dto) {
        Product foundProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        foundProduct.setName(dto.name());
        foundProduct.setCurrentPrice(dto.currentPrice());
        foundProduct.setQuantityInStock(dto.quantityInStock());

        return convertToDTO(productRepository.save(foundProduct));

    }

    public ProductDTO patchProduct(Long productId, PatchProductDTO dto) {
        Product foundProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (dto.name() != null)
            foundProduct.setName(dto.name());
        if (dto.currentPrice() != null)
            foundProduct.setCurrentPrice(dto.currentPrice());
        if (dto.quantityInStock() != null)
            foundProduct.setQuantityInStock(dto.quantityInStock());

        return convertToDTO(productRepository.save(foundProduct));
    }

    public void deleteProduct(Long productId) {
        Product foundProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        productRepository.delete(foundProduct);
    }

    public List<ProductDTO> getLowStockProducts(Integer threshold) {
        return convertListToDTO(productRepository.findLowStockProducts(threshold));
    }

    private static ProductDTO convertToDTO(Product p) {
        return new ProductDTO(p.getId(), p.getName(), p.getCurrentPrice(), p.getQuantityInStock());
    }

    private List<ProductDTO> convertListToDTO(List<Product> products) {
        return products.stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getCurrentPrice(), p.getQuantityInStock()))
                .collect(Collectors.toList());
    }
}
