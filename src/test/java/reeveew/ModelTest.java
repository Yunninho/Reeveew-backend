package reeveew;

import org.junit.jupiter.api.Test;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Type;
import reeveew.model.Usuario;
import reeveew.service.PokeApiService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void pokemonCalculaMediaERemoveReview() {
        Usuario usuario = new Usuario("Ash", "ash@poke.com", "123");
        Pokemon pokemon = new Pokemon("Pikachu", 25, "Eletrico", 4, 6, 1, List.of(Type.ELETRICO));
        pokemon.adicionarReview(new Review(Nota.BOM, "Legal", pokemon, usuario));
        pokemon.adicionarReview(new Review(Nota.EXCELENTE, "Muito bom", pokemon, usuario));

        assertEquals(4.5, pokemon.calcularMediaNotas());
        assertEquals(2, pokemon.getTotalReviews());

        pokemon.removerReview(pokemon.getReviews().get(0));
        assertEquals(1, pokemon.getTotalReviews());
    }

    @Test
    void pokemonRetornaNomeCapitalizado() {
        Pokemon normal = new Pokemon("pikachu", 25, "", 4, 6, 1, List.of(Type.ELETRICO));
        Pokemon hifen = new Pokemon("mr-mime", 122, "", 13, 54, 1, List.of(Type.PSIQUICO));

        assertEquals("Pikachu", normal.getNome());
        assertEquals("Mr-Mime", hifen.getNome());
    }

    @Test
    void converteTiposPokeApiEFormaUrlDosIcones() {
        assertEquals(Type.ELETRICO, Type.fromPokeApiName("electric").orElseThrow());
        assertEquals(Type.LUTADOR, Type.fromPokeApiName("fighting").orElseThrow());
        assertTrue(Type.fromPokeApiName("unknown").isEmpty());
        assertEquals(10, Type.FOGO.getPokeApiId());
        assertEquals(11, Type.AGUA.getPokeApiId());

        assertTrue(new PokeApiService().getTypeIconUrl(Type.FOGO)
                .contains("/generation-v/black-white/10.png"));
        assertTrue(new PokeApiService().getTypeIconUrl(Type.FADA)
                .contains("/generation-vi/x-y/18.png"));
    }

    @Test
    void reviewReconheceAutorEAvaliacao() {
        Usuario usuario = new Usuario("Misty", "misty@poke.com", "123");
        Usuario outro = new Usuario("Brock", "brock@poke.com", "123");
        Pokemon pokemon = new Pokemon("Staryu", 120, "", 8, 34, 1, List.of(Type.AGUA));
        Review review = new Review(Nota.RUIM, "Não gostei", pokemon, usuario);

        assertTrue(review.pertenceAoAutor(usuario));
        assertFalse(review.pertenceAoAutor(outro));
        assertTrue(review.temComentario());
        assertNotNull(review.getId());
        assertNotNull(review.getDataCriacao());
    }

    @Test
    void editarReviewAtualizaNotaAvaliacaoETimestamp() {
        Usuario usuario = new Usuario("Ash", "ash@poke.com", "123");
        Pokemon pokemon = new Pokemon("Eevee", 133, "", 3, 6, 1, List.of(Type.NORMAL));
        Review review = new Review(Nota.OK, "Inicial", pokemon, usuario);

        review.editarConteudo(Nota.EXCELENTE, "Final");

        assertEquals(Nota.EXCELENTE, review.getNota());
        assertEquals("Final", review.getAvaliacao());
        assertNotNull(review.getDataUltimaEdicao());
    }
}
