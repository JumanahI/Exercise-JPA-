package com.example.capstone1jpa.Controller;

import com.example.capstone1jpa.Api.ApiResponse;
import com.example.capstone1jpa.Model.Product;
import com.example.capstone1jpa.Service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/get")
    public ResponseEntity<?> getProducts() {
        return ResponseEntity.status(200).body(productService.getProducts());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        boolean isAdded = productService.addProduct(product);
        if (isAdded) {
            return ResponseEntity.status(200).body(new ApiResponse("Product added successfully"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));

    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Integer id, @RequestBody @Valid Product product, Errors errors) {
        boolean isUpdated = productService.updateProduct(id, product);
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("Product updated successfully"));

        }
        return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Integer id) {
        boolean isDeleted = productService.deleteProduct(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Product deleted successfully"));

        }
        return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
    }

    @PutMapping("/buy/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> buy(@PathVariable Integer userId, @PathVariable Integer productId, @PathVariable Integer merchantId) {
        int isBuy = productService.buy(userId, productId, merchantId);
        switch (isBuy) {
            case 1:
                return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
            case 2:
                return ResponseEntity.status(400).body(new ApiResponse("Merchant ID not found"));
            case 3:
                return ResponseEntity.status(400).body(new ApiResponse("User ID not found"));
            case 4:
                return ResponseEntity.status(400).body(new ApiResponse("Product out of stock"));
            case 5:
                return ResponseEntity.status(200).body(new ApiResponse("User bought successfully"));
            default:
                return ResponseEntity.status(400).body(new ApiResponse("User balance not enough"));
        }
    }


    @GetMapping("recommendations/{userId}")
    public ResponseEntity<?> recommendations(@PathVariable Integer userId) {
        ArrayList<Product> recommendations = productService.recommendations(userId);
        if (recommendations.isEmpty()) {
            return ResponseEntity.status(400).body(new ApiResponse("It looks like you don’t have a purchase history. Browse our products and make your first purchase to help us build personalized recommendations for you!"));
        }
        return ResponseEntity.status(200).body(recommendations);
    }

    @GetMapping("/top-product")
    public ResponseEntity<?> getTopProduct() {
        Integer productId = productService.getMostPurchasedProduct();
        if (productId == null) {
            return ResponseEntity.status(200).body(new ApiResponse("No product purchases recorded yet"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("Most purchased product ID is: " + productId));
    }

    @PutMapping("/return-product/{productId}/{userId}")
    public ResponseEntity<?> returnProduct(@PathVariable Integer productId, @PathVariable Integer userId) {
        int returned = productService.returnProduct(productId, userId);
        switch (returned) {
            case 1:
                return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
            case 2:
                return ResponseEntity.status(400).body(new ApiResponse("User ID not found"));
            case 3:
                return ResponseEntity.status(200).body(new ApiResponse("Product returned successfully"));
            default:
                return ResponseEntity.status(400).body(new ApiResponse("Return failed: this product is not associated with the user's purchase history"));
        }
    }
}
