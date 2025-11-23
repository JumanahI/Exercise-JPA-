package com.example.capstone1jpa.Service;

import com.example.capstone1jpa.Model.Merchant;
import com.example.capstone1jpa.Model.MerchantStock;
import com.example.capstone1jpa.Model.Product;
import com.example.capstone1jpa.Repository.MerchantRepository;
import com.example.capstone1jpa.Repository.MerchantStockRepository;
import com.example.capstone1jpa.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantStockService {

    private final MerchantStockRepository merchantStockRepository;
    private final MerchantRepository merchantRepository;
    private final ProductRepository productRepository;


    public List<MerchantStock> getMerchantStocks() {

        return merchantStockRepository.findAll();
    }

    public int addMerchantStock(MerchantStock merchantStock) {
        boolean productIdExists = false;
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(merchantStock.getProductId())) {
                productIdExists = true;
                break;
            }
        }
        if (!productIdExists) {
            return 1;
        }

        boolean merchantIdExists = false;
        for (Merchant merchant : merchantRepository.findAll()) {
            if (merchant.getId().equals(merchantStock.getMerchantId())) {
                merchantIdExists = true;
                break;
            }
        }
        if (!merchantIdExists) {
            return 2;
        }
        merchantStockRepository.save(merchantStock);
        return 3;
    }

    public int updateMerchantStock(Integer id, MerchantStock merchantStock) {
        MerchantStock oldMerchantStock = merchantStockRepository.getById(id);
        boolean productIdExists = false;
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(merchantStock.getProductId())) {
                productIdExists = true;
                break;
            }
        }
        if (!productIdExists) {
            return 1;
        }
        boolean merchantIdExists = false;
        for (Merchant merchant : merchantRepository.findAll()) {
            if (merchant.getId().equals(merchantStock.getMerchantId())) {
                merchantIdExists = true;
                break;
            }
        }
        if (!merchantIdExists) {
            return 2;
        }
        if (oldMerchantStock == null) {
            return 3;
        }
        oldMerchantStock.setProductId(merchantStock.getProductId());
        oldMerchantStock.setMerchantId(merchantStock.getMerchantId());
        oldMerchantStock.setStock(merchantStock.getStock());
        merchantStockRepository.save(oldMerchantStock);
        return 4;
    }

    public boolean deleteMerchantStock(Integer id) {
        MerchantStock merchantStock = merchantStockRepository.getById(id);

        if (merchantStock == null) {
            return false;
        }
        merchantStockRepository.delete(merchantStock);
        return true;
    }

    public int addToStock(Integer merchantId, Integer productId, int amount) {
        boolean productIdExists = false;
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(productId)) {
                productIdExists = true;
                break;
            }
        }
        if (!productIdExists) {
            return 1;
        }

        boolean merchantIdExists = false;
        for (Merchant merchant : merchantRepository.findAll()) {
            if (merchant.getId().equals(merchantId)) {
                merchantIdExists = true;
                break;
            }
        }
        if (!merchantIdExists) {
            return 2;
        }

        for (MerchantStock merchantStock : merchantStockRepository.findAll()) {
            if (merchantStock.getProductId().equals(productId) && merchantStock.getMerchantId().equals(merchantId)) {
                MerchantStock oldMerchantStock = merchantStock;
                oldMerchantStock.setStock(merchantStock.getStock() + amount);
                merchantStockRepository.save(oldMerchantStock);
                return 3;
            }
        }

        return 4;
    }

    //------------------------trackStock-----------------------------------
    public int trackStock(Integer merchantId, Integer productId) {
        boolean productIdExists = false;
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(productId)) {
                productIdExists = true;
                break;
            }
        }
        if (!productIdExists) {
            // product not exists
            return 1;
        }
        boolean merchantIdExists = false;
        for (Merchant merchant : merchantRepository.findAll()) {
            if (merchant.getId().equals(merchantId)) {
                merchantIdExists = true;
                break;
            }
        }
        if (!merchantIdExists) {
            // merchant id not exists
            return 2;
        }
        for (MerchantStock merchantStock : merchantStockRepository.findAll()) {
            if (merchantStock.getProductId().equals(productId) && merchantStock.getMerchantId().equals(merchantId)) {
                if (merchantStock.getStock() == 0) {
                    //meaning product out of stock
                    return 3;
                } else if (merchantStock.getStock() <= 5) {
                    //catch the product it near of out of stock
                    return 4;
                }
            }
        }
        //There is enough Stock
        return 5;
    }
}
