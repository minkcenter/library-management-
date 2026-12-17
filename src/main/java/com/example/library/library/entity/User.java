package com.example.library.library.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String userName;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long ID ;
    private int DOB;
    @OneToMany(mappedBy = "user")
    private List<Loan> loan ;

}
