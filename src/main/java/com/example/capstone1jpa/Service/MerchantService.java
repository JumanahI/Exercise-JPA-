package com.example.capstone1jpa.Service;

import com.example.capstone1jpa.Model.Merchant;
import com.example.capstone1jpa.Repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;

    public List<Merchant> getMerchants() {

        return merchantRepository.findAll();
    }

    public void addMerchants(Merchant merchant) {

        merchantRepository.save(merchant);
    }

    public boolean updateMerchant(Integer id, Merchant merchant) {
        Merchant oldMerchant = merchantRepository.getById(id);
        if (oldMerchant == null) {
            return false;
        }
        oldMerchant.setName(merchant.getName());
        merchantRepository.save(oldMerchant);
        return true;
    }

    public boolean deleteMerchant(Integer id) {
        Merchant merchant = merchantRepository.getById(id);

        if (merchant == null) {
            return false;
        }
        merchantRepository.delete(merchant);
        return true;
    }


}
