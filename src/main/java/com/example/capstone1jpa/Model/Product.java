package com.example.capstone1jpa.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Name cannot be empty")
    @Size(min = 3, message = "Name must be at least 3 characters")
    @Column(columnDefinition = "varchar(10) not null ")
    private String name;

    @NotNull(message = "Price cannot be null")
    @Positive(message = "Price cannot be a negative number")
    @Column(columnDefinition = "double not null ")
    private Double price;

    @NotNull(message = "Category ID cannot be Null")
    @Column(columnDefinition = "int not null ")
    private Integer categoryID;

}
