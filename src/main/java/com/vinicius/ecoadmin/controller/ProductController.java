package com.vinicius.ecoadmin.controller;

import com.vinicius.ecoadmin.dto.CreateProductDTO;
import com.vinicius.ecoadmin.dto.PatchProductDTO;
import com.vinicius.ecoadmin.dto.ProductDTO;
import com.vinicius.ecoadmin.dto.UpdateProductDTO;
import com.vinicius.ecoadmin.models.Product;
import com.vinicius.ecoadmin.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping()
    public List<ProductDTO> getProducts(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return service.getProductsByName(name);
        }
        return service.getProducts();
    }

    @GetMapping("/{id}")
    public ProductDTO getProductById(@PathVariable("id") Long productId) {
        return service.getProductById(productId);
    }

    @PostMapping()
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody CreateProductDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createProduct(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable("id") Long productId,
            @Valid @RequestBody UpdateProductDTO dto) {

        return ResponseEntity.ok(service.updateProduct(productId, dto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductDTO> patchProduct(@PathVariable("id") Long productId,
            @Valid @RequestBody PatchProductDTO dto) {

        return ResponseEntity.ok(service.patchProduct(productId, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long productId) {
        service.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/lower")
    public ResponseEntity<List<ProductDTO>> getLowStockProducts(@RequestParam Integer threshold) {
        return ResponseEntity.ok(service.getLowStockProducts(threshold));
    }
}
