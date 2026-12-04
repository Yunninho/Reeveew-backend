package reeveew;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reeveew.exception.CredenciaisInvalidas;
import reeveew.exception.DreamTeamCheio;
import reeveew.exception.LimiteCaractere;
import reeveew.exception.ReviewDuplicada;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Type;
import reeveew.model.Usuario;
import reeveew.repository.ComentarioRepository;
import reeveew.repository.PokemonRepository;
import reeveew.repository.ReviewRepository;
import reeveew.repository.UserRepository;
import reeveew.service.ReviewService;
import reeveew.service.UserService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReviewAndUserServiceTest {

    private static Path backup;

    private PokemonRepository pokemonRepository;
    private UserRepository userRepository;
    private ReviewRepository reviewRepository;
    private ComentarioRepository comentarioRepository;
    private UserService userService;
    private ReviewService reviewService;
    private Usuario usuario;
    private Pokemon pokemon;

    @BeforeAll
    static void backupData() throws IOException {
        backup = Files.createTempDirectory("reeveew-test-data");
        Path data = Path.of("data");
        if (Files.exists(data)) {
            try (var paths = Files.walk(data)) {
                for (Path source : paths.filter(Files::isRegularFile).toList()) {
                    Path target = backup.resolve(data.relativize(source).toString());
                    Files.createDirectories(target.getParent());
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        if (Files.exists(data)) {
            try (var paths = Files.walk(data)) {
                for (Path file : paths.filter(Files::isRegularFile).sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(file);
                }
            }
        }
    }

    @AfterAll
    static void restoreData() throws IOException {
        Path data = Path.of("data");
        if (Files.exists(data)) {
            try (var paths = Files.walk(data)) {
                for (Path file : paths.filter(Files::isRegularFile).sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(file);
                }
            }
        }
        if (Files.exists(backup)) {
            try (var paths = Files.walk(backup)) {
                for (Path source : paths.filter(Files::isRegularFile).toList()) {
                    Path target = data.resolve(backup.relativize(source).toString());
                    Files.createDirectories(target.getParent());
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            try (var paths = Files.walk(backup)) {
                for (Path file : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(file);
                }
            }
        }
    }

    @BeforeEach
    void setup() {
        limparDados();
        pokemonRepository = new PokemonRepository();
        userRepository = new UserRepository();
        reviewRepository = new ReviewRepository(pokemonRepository, userRepository);
        comentarioRepository = new ComentarioRepository(reviewRepository, userRepository);
        userService = new UserService(userRepository, pokemonRepository, reviewRepository);
        reviewService = new ReviewService(reviewRepository, comentarioRepository);

        usuario = new Usuario("Ash", "ash@poke.com", "pikachu");
        userRepository.salvar(usuario);
        pokemon = new Pokemon("Pikachu", 25, "", 4, 6, 1, List.of(Type.ELETRICO));
        pokemonRepository.salvar(pokemon);
    }

    private void limparDados() {
        Path data = Path.of("data");
        if (!Files.exists(data)) {
            return;
        }
        try (var paths = Files.walk(data)) {
            for (Path file : paths.filter(Files::isRegularFile).toList()) {
                Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void criaEImpedeReviewDuplicada() {
        Review review = userService.adicionarReview(usuario.getEmail(), pokemon.getId(), Nota.BOM, "Legal");

        assertNotNull(review.getId());
        assertThrows(ReviewDuplicada.class,
                () -> userService.adicionarReview(usuario.getEmail(), pokemon.getId(), Nota.OK, "Outra"));
    }

    @Test
    void editaSomenteReviewDoAutor() {
        Review review = userService.adicionarReview(usuario.getEmail(), pokemon.getId(), Nota.OK, "Inicial");
        userService.editarReview(review, usuario, Nota.EXCELENTE, "Editada");

        assertEquals(Nota.EXCELENTE, review.getNota());
        assertEquals("Editada", review.getAvaliacao());

        Usuario outro = new Usuario("Brock", "brock@poke.com", "123");
        assertThrows(IllegalArgumentException.class,
                () -> userService.editarReview(review, outro, Nota.RUIM, "Tentativa"));
    }

    @Test
    void excluiReviewSomentePeloAutor() {
        Review review = userService.adicionarReview(usuario.getEmail(), pokemon.getId(), Nota.BOM, "Remover");
        Usuario outro = new Usuario("Brock", "brock@poke.com", "123");

        assertThrows(IllegalArgumentException.class,
                () -> userService.deletarReview(review, outro));
        assertTrue(reviewRepository.listarTodas().contains(review));

        userService.deletarReview(review, usuario);

        assertFalse(reviewRepository.listarTodas().contains(review));
        assertFalse(pokemon.getReviews().contains(review));
    }

    @Test
    void validaCredenciais() {
        assertEquals(usuario, userService.validarCredenciais("ash@poke.com", "pikachu"));
        assertThrows(CredenciaisInvalidas.class,
                () -> userService.validarCredenciais("ash@poke.com", "errada"));
    }

    @Test
    void validaLimiteDeDescricao() {
        String textoGrande = "a".repeat(151);
        assertThrows(LimiteCaractere.class,
                () -> userService.editarDescricao(usuario.getEmail(), textoGrande));
    }

    @Test
    void adicionaRemoveEValidaDreamTeam() {
        userService.adicionarPokeDreamTeam(usuario.getEmail(), pokemon.getId());
        assertEquals(List.of(pokemon), usuario.getDreamTeam());
        assertEquals(List.of(pokemon.getId()), usuario.getDreamTeamIds());

        assertThrows(IllegalArgumentException.class,
                () -> userService.adicionarPokeDreamTeam(usuario.getEmail(), pokemon.getId()));

        for (int id = 100; id < 105; id++) {
            pokemonRepository.salvar(new Pokemon("Pokemon" + id, id, "", 1, 1, 1, List.of(reeveew.model.Type.NORMAL)));
            userService.adicionarPokeDreamTeam(usuario.getEmail(), id);
        }
        pokemonRepository.salvar(new Pokemon("Ultimo", 105, "", 1, 1, 1, List.of(reeveew.model.Type.NORMAL)));
        assertThrows(DreamTeamCheio.class,
                () -> userService.adicionarPokeDreamTeam(usuario.getEmail(), 105));

        userService.removerPokeDreamTeam(usuario.getEmail(), pokemon.getId());
        assertEquals(5, usuario.getDreamTeam().size());
        assertFalse(usuario.getDreamTeamIds().contains(pokemon.getId()));
    }

    @Test
    void criaComentarioEResposta() {
        Review review = reviewService.criarReviewCompleta(
                Nota.BOM, "Bom", pokemon, usuario, 4, 5, 3);

        var comentario = reviewService.comentarReview("Concordo", review, usuario);
        var resposta = reviewService.responderComentario("Obrigado", comentario, usuario);

        assertEquals("Concordo", comentario.getTexto());
        assertEquals(List.of(resposta), comentario.getRespostas());
    }
}
