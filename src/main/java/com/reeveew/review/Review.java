package com.reeveew.review;

import jakarta.persistence.*;

@Entity
@Table(name = "review")
public class Review {

    @Id //ID da entidade no banco de dados
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
