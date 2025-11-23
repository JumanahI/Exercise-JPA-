package com.example.capstone1jpa.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class MerchantStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "Product ID cannot be Null")
    @Column(columnDefinition = "int not null ")
    private Integer productId;

    @NotNull(message = "Merchant ID cannot be Null")
    @Column(columnDefinition = "int not null ")
    private Integer merchantId;

    @NotNull(message = "Stock cannot be null")
    @Column(columnDefinition = "int not null ")
    private Integer stock;
}
