package com.reeveew.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review,Long> {

    List<Review> findByPokemonDexNumber(Integer dexNumber);

    List<Review> findByPokemonDexNumberOrderByDataCriacaoDesc(Integer dexNumber);

    Page<Review> findByPokemonDexNumber(Integer dexNumber, Pageable pageable);

    List<Review> findByPokemonDexNumberAndNota(Integer dexNumber, Nota rating);

    long countByPokemonDexNumber(Integer dexNumber);
}
