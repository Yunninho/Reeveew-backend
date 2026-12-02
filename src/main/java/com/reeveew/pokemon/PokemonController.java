package com.reeveew.pokemon;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//Ser rest controller é dizer que vc recebe requisições http e devolve respostas, seja em json ou outras formas
@RestController
@RequestMapping("/api/pokemons") //Prefixo do que vai ser trabalhado aqui
public class PokemonController {

    //Instancia o "gerenciador"
    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping("/{dexNumber}") //Complementa o Request Mapping
    //O @Path Variable é falando para pegar a variável dexNumber que está no path, e no caso estamos convertendo para Int
    public ResponseEntity<Pokemon> getPokemonByDexNumber(@PathVariable Integer dexNumber) {
        Pokemon pokemon = pokemonService.getOrCreatePokemon(dexNumber);
        //Devolve um ok para dizer que deu certo a operação, e a resposta em json
        return ResponseEntity.ok(pokemon);
    }
}