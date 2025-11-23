package com.example.capstone1jpa.Controller;

import com.example.capstone1jpa.Api.ApiResponse;
import com.example.capstone1jpa.Model.MerchantStock;
import com.example.capstone1jpa.Service.MerchantStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchant-stock")
@RequiredArgsConstructor
public class MerchantStockController {

    private final MerchantStockService merchantStockService;


    @GetMapping("/get")
    public ResponseEntity<?> getMerchantStocks() {
        return ResponseEntity.status(200).body(merchantStockService.getMerchantStocks());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        int isAdded = merchantStockService.addMerchantStock(merchantStock);
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (merchantStock.getStock() < 10) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant Stock must be at least 10"));
        }
        if (isAdded == 3) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant Stock added successfully"));
        } else if (isAdded == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant ID not found"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));

    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateMerchantStock(@PathVariable Integer id, @RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        int isUpdated = merchantStockService.updateMerchantStock(id, merchantStock);
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        if (isUpdated == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant Stock ID not found"));
        } else if (isUpdated == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant ID not found"));
        } else if (isUpdated == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("Merchant Stock updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchantStock(@PathVariable Integer id) {
        boolean isDeleted = merchantStockService.deleteMerchantStock(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant Stock deleted successfully"));

        }
        return ResponseEntity.status(400).body(new ApiResponse("Merchant Stock ID not found"));
    }


    @PutMapping("/add-to-stock/{merchantId}/{productId}/{amount}")
    public ResponseEntity<?> addToStock(@PathVariable Integer merchantId, @PathVariable Integer productId, @PathVariable int amount) {
        int isAdded = merchantStockService.addToStock(merchantId, productId, amount);
        if (isAdded == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
        }
        if (isAdded == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant ID not found"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("Merchant stock updated successfully"));
    }


    @GetMapping("/track-stock/{merchantId}/{productId}")
    public ResponseEntity<?> trackStock(@PathVariable Integer merchantId, @PathVariable Integer productId) {
        int trackStock = merchantStockService.trackStock(merchantId, productId);
        switch (trackStock) {
            case 1:
                return ResponseEntity.status(400).body(new ApiResponse("Product ID not found"));
            case 2:
                return ResponseEntity.status(400).body(new ApiResponse("Merchant ID not found"));
            case 3:
                return ResponseEntity.status(400).body(new ApiResponse("Product out of stock"));
            case 4:
                return ResponseEntity.status(200).body(new ApiResponse("Catch the product it near of out of stock"));
            default:
                return ResponseEntity.status(200).body(new ApiResponse("There is enough Stock"));
        }
    }
}
