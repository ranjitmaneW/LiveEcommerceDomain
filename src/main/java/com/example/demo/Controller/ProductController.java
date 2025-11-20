package com.example.demo.Controller;
import org.springframework.http.HttpStatus;

import com.example.demo.Configration.FileStorageProperties;
import com.example.demo.Entity.Product;
import com.example.demo.Repostiory.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private FileStorageProperties fileStorageProperties;

    @PostMapping(value = "/produc", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> addProduct(
            @RequestPart("vendor") String vendor,
            @RequestPart("name") String name,
            @RequestPart("description") String description,
            @RequestPart("category") String category,
            @RequestPart("price") double price,
            @RequestPart("originalPrice") double originalPrice,
            @RequestPart("stockQuantity") int stockQuantity,
            @RequestPart(value = "image", required = false) MultipartFile imageFile
    ) {
        Product product = new Product();
        product.setVendor(vendor);
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setOriginalPrice(originalPrice);
        product.setStockQuantity(stockQuantity);

        // Save image to configured directory
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            String uploadDir = fileStorageProperties.getUploadDir();

            File uploadPath = new File(uploadDir);
            if (!uploadPath.exists()) {
                uploadPath.mkdirs();
            }

            try {
                File destFile = new File(uploadPath, fileName);
                imageFile.transferTo(destFile);
                product.setImageUrl("/upload/" + fileName); // adjust this path based on frontend needs
            } catch (IOException e) {
                throw new RuntimeException("Failed to save image", e);
            }
        }

        // Save the product (assuming productRepository exists)
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.ok(savedProduct);
    }



    // List all products (optional, public or restricted)
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    
    @PutMapping("/updateproducts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> updateProduct(
            @PathVariable("id") Long id,
            @RequestBody Product updatedProduct) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));

        product.setVendor(updatedProduct.getVendor());
        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setCategory(updatedProduct.getCategory());
        product.setPrice(updatedProduct.getPrice());
        product.setOriginalPrice(updatedProduct.getOriginalPrice());
        product.setStockQuantity(updatedProduct.getStockQuantity());
        product.setImageUrl(updatedProduct.getImageUrl());

        Product saved = productRepository.save(product);
        return ResponseEntity.ok(saved);
    }

    
    
    @DeleteMapping("/deleleproduct/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable("id") Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        productRepository.delete(product);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"+id));
    }
    
    
    
}
