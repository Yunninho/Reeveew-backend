package reeveew.frontend;

import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import reeveew.model.Usuario;
import reeveew.repository.ComentarioRepository;
import reeveew.repository.PokemonRepository;
import reeveew.repository.ReviewRepository;
import reeveew.repository.UserRepository;
import reeveew.service.PokeApiService;
import reeveew.service.PokemonService;
import reeveew.service.ReviewService;
import reeveew.service.UserService;

import java.io.IOException;
import java.io.InputStream;

/**
 * Classe principal da interface.
 *
 * Cria os objetos do backend (os mesmos do reeveew.Main).
 * Abre a tela de login.
 * Depois do login, abre a tela principal.
 */

public class ReeveewApp extends Application {

    private Stage janela;

    // itens do backend, usados pelas telas
    private UserRepository userRepository;
    private PokemonRepository pokemonRepository;
    private ReviewService reviewService;
    private UserService userService;
    private PokeApiService pokeApiService;
    private PokemonService pokemonService;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        carregarFonte("/Inter/Inter-VariableFont_opsz,wght.ttf");
        carregarFonte("/Plus_Jakarta_Sans/static/PlusJakartaSans-Bold.ttf");
        janela = stage;

        userRepository = new UserRepository();
        pokemonRepository = new PokemonRepository();
        ReviewRepository reviewRepository = new ReviewRepository(pokemonRepository, userRepository);
        ComentarioRepository comentarioRepository = new ComentarioRepository(reviewRepository, userRepository);
        reviewService = new ReviewService(reviewRepository, comentarioRepository);
        userService = new UserService(userRepository, pokemonRepository, reviewRepository);
        pokeApiService = new PokeApiService();
        pokemonService = new PokemonService(pokemonRepository, pokeApiService);

        janela.setTitle("Reeveew");
        mostrarLogin();
        janela.show();
    }

    private void carregarFonte(String caminho) {
        try (InputStream fonte = getClass().getResourceAsStream(caminho)) {
            if (fonte == null || Font.loadFont(fonte, 14) == null) {
                throw new IllegalStateException("Não foi possível carregar a fonte: " + caminho);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao carregar a fonte: " + caminho, e);
        }
    }

    public void mostrarLogin() {
        mostrarTela(new TelaLogin(this).getRaiz());
    }

    public void mostrarRegistro() {
        mostrarTela(new TelaRegistro(this).getRaiz());
    }

    public void mostrarTelaPrincipal(Usuario usuario) {
        mostrarTela(new TelaPrincipal(this, usuario).getRaiz());
    }

    public void mostrarPerfil(Usuario usuario) {
        mostrarTela(new TelaPerfil(this, usuario).getRaiz());
    }

    // Troca o conteúdo da janela e aplica o arquivo de estilo (CSS)
    private void mostrarTela(Parent raiz) {
        Scene cena = new Scene(raiz, 1000, 680);
        cena.getStylesheets().add(getClass().getResource("estilo.css").toExternalForm());
        janela.setScene(cena);
    }

    public UserRepository getUserRepository() { return userRepository; }
    public PokemonRepository getPokemonRepository() { return pokemonRepository; }
    public ReviewService getReviewService() { return reviewService; }
    public UserService getUserService() { return userService; }
    public PokeApiService getPokeApiService() { return pokeApiService; }
    public PokemonService getPokemonService() { return pokemonService; }
}
