package com.reeveew.pokemon;

import com.reeveew.review.Review;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pokemon")
public class Pokemon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dex_number", nullable = false)
    private Integer dexNumber;

    @Column(nullable = false, length = 100)
    private String name;

    @ElementCollection
    @CollectionTable(
            name = "pokemon_types",
            joinColumns = @JoinColumn(name = "pokemon_id")
    )

    @Column(name = "type_name", nullable = false, length = 50)
    private List<String> types = new ArrayList<>();

    @Column(name = "weight", nullable = false)
    private Integer weight;

    @Column(name = "height", nullable = false)
    private Integer height;

    @OneToMany(mappedBy = "pokemon", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    // Construtor padrão exigido pelo JPA
    protected Pokemon() {
    }

    //Construtor padrão
    public Pokemon(Integer dexNumber, String name,Integer weight, Integer height,List<String> types) {
        this.dexNumber = dexNumber;
        this.name = name;
        this.weight = weight;
        this.height = height;
        if (types != null) {
            this.types = new ArrayList<>(types);
        }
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
