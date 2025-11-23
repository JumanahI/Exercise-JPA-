package com.example.capstone1jpa.Repository;

import com.example.capstone1jpa.Model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product,Integer> {
}
