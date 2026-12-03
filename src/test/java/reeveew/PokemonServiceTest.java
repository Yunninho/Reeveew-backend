package reeveew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Type;
import reeveew.model.Usuario;
import reeveew.repository.PokemonRepository;
import reeveew.service.PokeApiService;
import reeveew.service.PokemonService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PokemonServiceTest {

    private PokemonRepository pokemonRepository;
    private PokemonService pokemonService;
    private Pokemon pikachu;
    private Pokemon eevee;

    @BeforeEach
    void setup() {
        pokemonRepository = new PokemonRepository();
        pokemonService = new PokemonService(pokemonRepository, new PokeApiService());
        pikachu = new Pokemon("Pikachu", 25, "", 4, 6, 1, List.of(Type.ELETRICO));
        eevee = new Pokemon("Eevee", 133, "", 3, 6, 1, List.of(Type.NORMAL));
    }

    @Test
    void filtraPorTipoENome() {
        List<Pokemon> pokemons = List.of(pikachu, eevee);

        assertEquals(List.of(pikachu), pokemonService.filtrarPorTipo(pokemons, Type.ELETRICO));
        assertEquals(List.of(eevee), pokemonService.buscarPorNome(pokemons, "eve"));
    }

    @Test
    void ordenaPorNomeIdEMedia() {
        List<Pokemon> pokemons = new java.util.ArrayList<>(List.of(pikachu, eevee));
        pokemonService.ordenarPorId(pokemons);
        assertEquals(List.of(pikachu, eevee), pokemons);

        pokemonService.ordenarPorNome(pokemons, true);
        assertEquals(List.of(eevee, pikachu), pokemons);
    }

    @Test
    void validaPokemonNovo() {
        Pokemon valido = new Pokemon("Charmander", 1024, "", 6, 8, 1, List.of(Type.FOGO));
        assertDoesNotThrow(() -> pokemonService.validarNovoPokemon(valido));

        Pokemon semTipo = new Pokemon("Sem tipo", 5, "", 5, 5, 1, List.of());
        assertThrows(reeveew.exception.PokemonInvalido.class,
                () -> pokemonService.validarNovoPokemon(semTipo));
    }

    @Test
    void calculaMediasDeAspecto() {
        Usuario usuario = new Usuario("Ash", "ash@poke.com", "123");
        Review review = new Review(Nota.BOM, "", pikachu, usuario);
        review.setNotaForca(5);
        review.setNotaDesign(3);
        review.setNotaCompetitivo(4);
        pikachu.adicionarReview(review);

        assertEquals(5.0, pokemonService.calcularMediaForca(pikachu));
        assertEquals(3.0, pokemonService.calcularMediaDesign(pikachu));
        assertEquals(4.0, pokemonService.calcularMediaCompetitivo(pikachu));
    }
}
