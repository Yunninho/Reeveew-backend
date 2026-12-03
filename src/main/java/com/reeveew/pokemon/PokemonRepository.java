package com.reeveew.pokemon;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

//O próprio JPARepository já vem com um bilhão de coisas, então a gente cria apenas métodos mais específicos
//Isso aqui é para conversar com os dados que foram salvos
public interface PokemonRepository extends JpaRepository<Pokemon, Long> {

    Optional<Pokemon> findByDexNumber(Integer dexNumber);

    boolean existsByDexNumber(Integer dexNumber);

    List<Pokemon> findByTypesContainingIgnoreCase(String type);
}