package com.example.capstone1jpa.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Username cannot be empty")
    @Size(min = 5, message = "Username must be at least 5 characters")
    @Column(columnDefinition = "varchar(10) not null ")
    public String username;

    @NotEmpty(message = "Password cannot be empty")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$",
            message = "Must contain at least one letter, one digit, and be at least 6 characters long"
    )
    @Column(columnDefinition = "varchar(10) not null ")
    private String password;

    @NotEmpty(message = "Email cannot be empty")
    @Email
    @Column(columnDefinition = "varchar(30) not null ")
    private String email;

    @NotEmpty(message = "Role cannot be empty")
    @Pattern(regexp = "^(Admin|Customer|admin|customer)$", message = "Role must either Admin or Customer")
    @Column(columnDefinition = "varchar(10) not null ")
    private String role;

    @NotNull(message = "Balance cannot be null")
    @Positive
    @Column(columnDefinition = "double not null ")
    private Double balance;

}
