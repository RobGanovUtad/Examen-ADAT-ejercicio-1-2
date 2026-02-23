package com.example.controller;

import com.example.model.Product;
import com.example.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public record ProductResponse(
            Long id,
            String name,
            String category,
            String price,
            Integer stock
    ) {
        static ProductResponse from(Product p) {
            // category puede ser lazy: accedemos solo al name, normalmente OK dentro de la request
            String cat = (p.getCategory() != null) ? p.getCategory().getName() : null;
            return new ProductResponse(
                    p.getId(),
                    p.getName(),
                    cat,
                    p.getPrice() != null ? p.getPrice().toPlainString() : null,
                    p.getStock()
            );
        }
    }


    @GetMapping
    public List<ProductResponse> all() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }


    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> byId(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/categoria/{categoria}")
    public List<ProductResponse> byCategory(@PathVariable String categoria) {
        return productRepository.findByCategory_NameIgnoreCase(categoria)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }


    @GetMapping("/filtrar")
    public List<ProductResponse> filterByStock(@RequestParam Integer stockMin) {
        return productRepository.findByStockLessThan(stockMin)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }
}
