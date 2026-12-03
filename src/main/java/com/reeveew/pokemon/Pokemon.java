package com.reeveew.pokemon;

import com.reeveew.review.Review;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pokemon")
public class Pokemon {

    //Atributos que serão usados
    @Id //ID da entidade no banco de dados
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dex_number", nullable = false, unique = true)
    private Integer dexNumber; //Número da pokedex

    @Column(nullable = false, length = 100)
    private String name; //Nome do pokémon

    @ElementCollection //Fala que a variável types é uma lista de coisas
    @CollectionTable( //Configura uma tabela auxiliar
            name = "pokemon_types", //Nome da tabela
            joinColumns = @JoinColumn(name = "pokemon_id") //Junta colunas Pokemon_ID
    )

    //Dentro da tabela auxliar, esse é um dos campos
    @Column(name = "type_name", nullable = false, length = 50) //
    private List<String> types = new ArrayList<>();

    @Column(name = "weight", nullable = false)
    private Integer weight;

    @Column(name = "height", nullable = false)
    private Integer height;

    @OneToMany(mappedBy = "pokemon", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    //Quando é um elemento simples, usa Column, quando é uma lista usa o truque da tabela auxiliar e quando é uma lista de outra classe
    // usa OneToMany, quando é uma classe sozinha usa ManyToOne
    //@OneToMany(mappedBy = "pokemon", cascade = CascadeType.ALL, orphanRemoval = true)
    //private List<Review> reviews = new ArrayList<>();

    // Construtor padrão exigido pelo JPA
    protected Pokemon() {
    }

    //Construtor padrão
    public Pokemon(Integer dexNumber, String name,Integer weight, Integer height,List<String> types) {
        if (dexNumber == null || dexNumber <= 0) {
            throw new IllegalArgumentException("O número da Pokédex deve ser maior que zero.");
        }
        if (weight == null || weight <= 0) {
            throw new IllegalArgumentException("O peso do Pokémon deve ser maior que zero.");
        }
        if (height == null || height <= 0) {
            throw new IllegalArgumentException("A altura do Pokémon deve ser maior que zero.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do Pokémon é obrigatório.");
        }
        if (types == null || types.isEmpty()) {
            throw new IllegalArgumentException("O Pokémon deve ter ao menos um tipo.");
        }
        this.dexNumber = dexNumber;
        this.name = name;
        this.weight = weight;
        this.height = height;
        this.types = new ArrayList<>(types);
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Integer getDexNumber() {
        return dexNumber;
    }

    public String getName() {
        return name;
    }

    public List<String> getTypes() {
        return types;
    }

    public List<Review> getReviews() {
        return reviews;
    }
}
