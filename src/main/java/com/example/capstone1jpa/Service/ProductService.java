package com.example.capstone1jpa.Service;

import com.example.capstone1jpa.Model.*;
import com.example.capstone1jpa.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final MerchantRepository merchantRepository;
    private final MerchantStockRepository merchantStockRepository;
    private final UserRepository userRepository;

    //<String,ArrayList<String>> => <userId,ArrayList of productId>
    HashMap<Integer, ArrayList<Integer>> sales = new HashMap<>();
    HashMap<Integer, Integer> productPurchaseCount = new HashMap<>();


    public List<Product> getProducts() {

        return productRepository.findAll();
    }

    public boolean addProduct(Product product) {
        for (Category category : categoryRepository.findAll()) {
            if (product.getCategoryID().equals(category.getId())) {
                productRepository.save(product);
                return true;
            }
        }
        return false;

    }

    public boolean updateProduct(Integer id, Product product) {
        Product oldProduct = productRepository.getById(id);
        if (oldProduct == null) {
            return false;
        }
        oldProduct.setName(product.getName());
        oldProduct.setPrice(product.getPrice());
        oldProduct.setCategoryID(product.getCategoryID());
        productRepository.save(oldProduct);
        return true;
    }

    public boolean deleteProduct(Integer id) {
        Product product = productRepository.getById(id);

        if (product == null) {
            return false;
        }
        productRepository.delete(product);
        return true;
    }

    //-------------------------------Buy-----------------------------------
    public int buy(Integer userId, Integer productId, Integer merchantId) {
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
        boolean userIdExists = false;
        for (User user : userRepository.findAll()) {
            if (user.getId().equals(userId)) {
                userIdExists = true;
                break;
            }
        }
        if (!userIdExists) {
            // user id not exists
            return 3;
        }
        boolean inStock = false;
        for (MerchantStock merchantStock : merchantStockRepository.findAll()) {
            if (merchantStock.getProductId().equals(productId) && merchantStock.getMerchantId().equals(merchantId)) {
                if (merchantStock.getStock() > 0) {
                    inStock = true;
                    MerchantStock oldMerchantStock = merchantStock;
                    oldMerchantStock.setStock(merchantStock.getStock() - 1);
                    merchantStockRepository.save(oldMerchantStock);
                    break;
                }
            }
        }
        if (!inStock) {
            //product out of stock
            return 4;
        }
        for (User user : userRepository.findAll()) {
            if (user.getId().equals(userId)) {
                for (Product product : productRepository.findAll()) {
                    if (product.getId().equals(productId)) {
                        if (product.getPrice() <= user.getBalance()) {
                            User oldUser = user;
                            oldUser.setBalance(user.getBalance() - product.getPrice());
                            userRepository.save(oldUser);
                            // purchas history
                            ArrayList<Integer> userSales = sales.getOrDefault(userId, new ArrayList<>());
                            userSales.add(productId);
                            sales.put(userId, userSales);
                            // count how many times product is bought
                            int currentCount = productPurchaseCount.getOrDefault(productId, 0);
                            productPurchaseCount.put(productId, currentCount + 1);
                            //user bought the product successfully
                            return 5;

                        }
                    }
                }
            }
        }

        return 6;
    }


    //----------------------------recommendations---------------------------
    public ArrayList<Product> recommendations(Integer userId) {

        ArrayList<Integer> userSales = getUserSales(userId);
        ArrayList<Product> recommendations = new ArrayList<>();

        if (userSales.isEmpty()) {
            return recommendations;
        }
        ArrayList<Integer> purchasedCategories = new ArrayList<>();
        for (Integer productId : userSales) {
            for (Product product : productRepository.findAll()) {
                if (product.getId().equals(productId)) {
                    if (!purchasedCategories.contains(product.getCategoryID())) {
                        purchasedCategories.add(product.getCategoryID());
                    }
                }
            }
        }
        for (Product product : productRepository.findAll()) {
            if (userSales.contains(product.getId())) {
                continue;
            }
            if (purchasedCategories.contains(product.getCategoryID())) {
                recommendations.add(product);
            }
        }
        return recommendations;
    }

    //-----------------------getMostPurchasedProduct---------------------
    public Integer getMostPurchasedProduct() {
        Integer mostPurchasedId = null;
        int maxCount = 0;

        for (Integer productId : productPurchaseCount.keySet()) {
            int count = productPurchaseCount.get(productId);
            if (count > maxCount) {
                maxCount = count;
                mostPurchasedId = productId;
            }
        }

        return mostPurchasedId;
    }


    //----------------------randomDiscount--------------------------
    public double randomDiscount(Integer productId) {
        Random random = new Random();
        int randomDiscount = random.nextInt(100);
        boolean productIdExists = false;
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(productId)) {
                productIdExists = true;
                break;
            }
        }
        if (!productIdExists) {
            return 0;
        }
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(productId)) {
                double discountFactor = randomDiscount / 100.0;
                Product oldProduct = product;
                oldProduct.setPrice(product.getPrice() * (1 - discountFactor));
                productRepository.save(oldProduct);
                return product.getPrice();
            }
        }
        return 1;
    }

/* I understand that returnProduct should not logically be placed in the ProductService,
but I am unable to move it to the UserService due to the current Dependency Injection structure.
*/

    //------------------------returnProduct-------------------------------
    public int returnProduct(Integer productId, Integer userId) {
        //	chack Product
        Product targetProduct = null;
        for (Product product : productRepository.findAll()) {
            if (product.getId().equals(productId)) {
                targetProduct = product;
                break;
            }
        }
        if (targetProduct == null)
            return 1; // product does not exist

        //	check User
        User targetUser = null;
        for (User user : userRepository.findAll()) {
            if (user.getId().equals(userId)) {
                targetUser = user;
                break;
            }
        }

        if (targetUser == null)
            return 2;

        // 	check that user has purchased the product
        if (!sales.containsKey(userId) || !sales.get(userId).contains(productId)) {
            return 4;
        }
        // refund the money
        User oldUser = targetUser;
        oldUser.setBalance(targetUser.getBalance() + targetProduct.getPrice());
        userRepository.save(oldUser);
        sales.get(userId).remove(productId);

        // update stock
        for (MerchantStock stock : merchantStockRepository.findAll()) {
            if (stock.getProductId().equals(productId)) {
                MerchantStock oldMerchantStock = stock;
                oldMerchantStock.setStock(stock.getStock() + 1);
                merchantStockRepository.save(oldMerchantStock);
                break;
            }
        }

        // update productPurchaseCount
        int currentCount = productPurchaseCount.getOrDefault(productId, 0);
        if (currentCount > 0)
            productPurchaseCount.put(productId, currentCount - 1);

        return 3;  // return success


    }


    //----------------------------------helper----------------------------------------
    public ArrayList<Integer> getUserSales(Integer userId) {
        return sales.getOrDefault(userId, new ArrayList<>());
    }

}
