package com.reeveew.pokemon;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository; //Instancia banco de dados
    private final PokeApiClient pokeApiClient; //Instancia Client que conversa com a API

    public PokemonService(PokemonRepository pokemonRepository, PokeApiClient pokeApiClient) {
        this.pokemonRepository = pokemonRepository;
        this.pokeApiClient = pokeApiClient;
    }
    @Transactional //Meio que um "Tudo ou nada", ou vc executa essas coisas e salva no banco de dados ou vc deleta tudo q vc fez
                    //Evita ficar dados quebrados no banco
    public Pokemon getOrCreatePokemon(Integer dexNumber) {
        return pokemonRepository.findByDexNumber(dexNumber)
                .orElseGet(() -> fetchAndSaveFromPokeApi(dexNumber)); // orElseGet é para evitar if else
    }

    private Pokemon fetchAndSaveFromPokeApi(Integer dexNumber) {
        PokeApiPokemonResponse response = pokeApiClient.fetchPokemonByDexNumber(dexNumber);

        if (response == null || response.id() == null || response.name() == null) {
            throw new IllegalStateException(
                    "Resposta inválida recebida da PokéAPI para o dexNumber: " + dexNumber
            );
        }

        List<String> types = response.extractTypeNames();
        Pokemon newPokemon = new Pokemon(response.id(), response.name(), response.weight(),response.height(),types);

        return pokemonRepository.save(newPokemon);
    }
}