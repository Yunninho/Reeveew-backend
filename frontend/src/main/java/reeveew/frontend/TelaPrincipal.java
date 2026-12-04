package reeveew.frontend;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import reeveew.model.Type;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.service.PokeApiService.PokemonDTO;
import reeveew.service.OrdenacaoPokemon;

import java.util.EnumMap;
import java.util.Map;

/**
 * Tela principal, dividida em duas partes:
 *  lista de Pokémon e busca na PokéAPI
 *  dados do Pokémon escolhido, reviews e formulário de nova review
 */
public class TelaPrincipal {

    private final ReeveewApp app;
    private final Usuario usuario;
    private final BorderPane raiz = new BorderPane();

    // Esquerda
    private final ListView<Pokemon> listaPokemons = new ListView<>();
    private final TextField pesquisaListaPokemons = new TextField();
    private final TextField campoBusca = new TextField();
    private final ComboBox<OrdenacaoPokemon> ordenacaoPokemons = new ComboBox<>();

    // Direita
    private final ImageView imagem = new ImageView();
    private final Label nomePokemon = new Label("Escolha um Pokémon na lista");
    private final Label mediaPokemon = new Label();
    private final HBox tiposPokemon = new HBox(6);
    private final ListView<Review> listaReviews = new ListView<>();
    private final ComboBox<Nota> campoNota = new ComboBox<>();
    private final TextArea campoComentario = new TextArea();
    private final Button botaoPublicar = new Button("Publicar review");
    private final Button botaoCancelarEdicao = new Button("Cancelar edição");
    private final Map<Type, Image> iconesTipos = new EnumMap<>(Type.class);

    private Pokemon pokemonSelecionado; // Pokémon clicado na lista
    private Review reviewEmEdicao;

    public TelaPrincipal(ReeveewApp app, Usuario usuario) {
        this.app = app;
        this.usuario = usuario;

        raiz.setTop(criarTopo());
        raiz.setLeft(criarLadoEsquerdo());
        raiz.setCenter(criarLadoDireito());

        atualizarListaPokemons();
    }

    //Tela

    private HBox criarTopo() {
        Label titulo = new Label("Reeveew");
        titulo.getStyleClass().add("titulo");

        Label ola = new Label("Olá, " + usuario.getNome() + "!");

        Button perfil = new Button("Meu perfil");
        perfil.setOnAction(evento -> app.mostrarPerfil(usuario));

        Button sair = new Button("Sair");
        sair.setOnAction(evento -> app.mostrarLogin());

        ImageView logo = new ImageView(new Image(
                getClass().getResource("reeveew.png").toExternalForm()));
        logo.setFitWidth(42);
        logo.setFitHeight(42);
        logo.setPreserveRatio(true);

        javafx.scene.layout.Region espaco = new javafx.scene.layout.Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(16, titulo, ola, espaco, perfil, sair, logo);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.getStyleClass().add("topo");
        return topo;
    }

    private VBox criarLadoEsquerdo() {
        // Mostra "#25 Pikachu" em cada linha da lista
        listaPokemons.setCellFactory(lista -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Pokemon p, boolean vazio) {
                super.updateItem(p, vazio);
                if (vazio || p == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                setText("#" + p.getId() + "  " + p.getNome());
                setGraphic(null);
            }
        });

        // Quando clica em um Pokémon, mostra os dados dele
        listaPokemons.getSelectionModel().selectedItemProperty()
                .addListener((obs, antigo, novo) -> mostrarPokemon(novo));
        ordenacaoPokemons.getItems().setAll(OrdenacaoPokemon.values());
        ordenacaoPokemons.setValue(OrdenacaoPokemon.NUMERO_CRESCENTE);
        ordenacaoPokemons.setMaxWidth(Double.MAX_VALUE);
        ordenacaoPokemons.setOnAction(evento -> atualizarListaPokemons());
        pesquisaListaPokemons.setPromptText("Pesquisar por nome ou número");
        pesquisaListaPokemons.textProperty()
                .addListener((obs, anterior, busca) -> atualizarListaPokemons());

        campoBusca.setPromptText("Nome do Pokémon ou ID");
        Button botaoBuscar = new Button("Adicionar");
        botaoBuscar.setOnAction(evento -> buscarNaPokeApi());

        Label tituloPokemons = new Label("Pokémon");
        tituloPokemons.getStyleClass().add("subtitulo");
        Label tituloPesquisa = new Label("Pesquisar na lista:");
        tituloPesquisa.getStyleClass().add("subtitulo");
        Label tituloOrdenacao = new Label("Ordenar por:");
        tituloOrdenacao.getStyleClass().add("subtitulo");
        Label tituloBusca = new Label("Buscar na PokéAPI:");
        tituloBusca.getStyleClass().add("subtitulo");
        VBox esquerda = new VBox(10,
                tituloPokemons, tituloPesquisa, pesquisaListaPokemons,
                tituloOrdenacao, ordenacaoPokemons, listaPokemons,
                tituloBusca, campoBusca, botaoBuscar);
        esquerda.setPadding(new Insets(16));
        esquerda.setPrefWidth(260);
        return esquerda;
    }

    private VBox criarLadoDireito() {
        imagem.setFitWidth(150);
        imagem.setFitHeight(150);
        imagem.setPreserveRatio(true);
        nomePokemon.getStyleClass().add("Titulo");
        mediaPokemon.getStyleClass().add("Estrelas");
        tiposPokemon.setAlignment(Pos.CENTER_LEFT);

        // Mostra cada review como "★★★★☆  Elise: muito fofo!"
        listaReviews.setCellFactory(lista -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Review r, boolean vazio) {
                super.updateItem(r, vazio);
                if (vazio || r == null) {
                    setText(null);
                } else {
                    String comentario = r.temComentario() ? ": " + r.getAvaliacao() : "";
                    setText(estrelas(r.getNota().getValor()) + "  " + r.getAutor().getNome() + comentario);
                }
            }
        });
        listaReviews.setPlaceholder(new Label("Nenhuma review ainda."));
        Label tituloReviews = new Label("Reviews");
        tituloReviews.getStyleClass().add("subtitulo");
        Label tituloEscreverReview = new Label("Escrever review");
        tituloEscreverReview.getStyleClass().add("subtitulo");

        campoNota.getItems().addAll(Nota.values()); // PESSIMO, RUIM, OK, BOM, EXCELENTE
        campoNota.setPromptText("Nota");
        campoComentario.setPromptText("Comentário (opcional, até 500 caracteres)");
        campoComentario.setPrefRowCount(3);
        campoComentario.setWrapText(true);

        botaoPublicar.setOnAction(evento -> publicarReview());
        botaoCancelarEdicao.setOnAction(evento -> cancelarEdicao());
        botaoCancelarEdicao.setVisible(false);
        botaoCancelarEdicao.setManaged(false);
        listaReviews.getSelectionModel().selectedItemProperty()
                .addListener((obs, antiga, selecionada) -> selecionarReview(selecionada));

        VBox direita = new VBox(10,
                new HBox(20, imagem, new VBox(8, nomePokemon, mediaPokemon, tiposPokemon)),
                tituloReviews, listaReviews,
                tituloEscreverReview, campoNota, campoComentario,
                new HBox(10, botaoPublicar, botaoCancelarEdicao));
        direita.setPadding(new Insets(16));
        return direita;
    }

    // Ações

    private void atualizarListaPokemons() {
        Pokemon selecionado = listaPokemons.getSelectionModel().getSelectedItem();
        List<Pokemon> pokemonsOrdenados = app.getPokemonService().ordenar(
                app.getPokemonRepository().listarTodos(), ordenacaoPokemons.getValue());
        List<Pokemon> pokemons = app.getPokemonService()
                .buscarPorNomeOuId(pokemonsOrdenados, pesquisaListaPokemons.getText());
        listaPokemons.getItems().setAll(pokemons);
        if (selecionado != null && pokemons.contains(selecionado)) {
            listaPokemons.getSelectionModel().select(selecionado);
        } else if (selecionado != null) {
            listaPokemons.getSelectionModel().clearSelection();
        }
    }

    //Mostra imagem, nome, média e reviews do Pokémon escolhido
    private void mostrarPokemon(Pokemon pokemon) {
        pokemonSelecionado = pokemon;
        cancelarEdicao();
        if (pokemon == null) {
            nomePokemon.setText("Escolha um Pokémon na lista");
            imagem.setImage(null);
            mediaPokemon.setText("");
            tiposPokemon.getChildren().clear();
            listaReviews.getItems().clear();
            return;
        }

        nomePokemon.setText(pokemon.getNome() + "  #" + pokemon.getId());
        mostrarTipos(pokemon);

        if (pokemon.getFotos().isEmpty()) {
            imagem.setImage(null);
        } else {
            imagem.setImage(new Image(pokemon.getFotos().get(0), true)); // true = carrega sem travar a tela
        }

        // Reviews deste Pokémon, da maior para a menor nota
        List<Review> reviews = app.getReviewService().filtrarPorMaiorNota().stream()
                .filter(r -> r.getPokemon().getId() == pokemon.getId())
                .toList();
        listaReviews.getSelectionModel().clearSelection();
        listaReviews.getItems().setAll(reviews);
        cancelarEdicao();

        if (reviews.isEmpty()) {
            mediaPokemon.setText("Sem notas ainda");
        } else {
            double soma = 0;
            for (Review r : reviews) {
                soma += r.getNota().getValor();
            }
            double media = soma / reviews.size();
            mediaPokemon.setText(estrelas((int) Math.round(media))
                    + String.format("  %.1f (%d reviews)", media, reviews.size()));
        }
    }

    private void mostrarTipos(Pokemon pokemon) {
        tiposPokemon.getChildren().clear();
        for (Type tipo : pokemon.getTipagem()) {
            Image iconeTipo = iconesTipos.computeIfAbsent(tipo, tipoPokemon ->
                    new Image(app.getPokeApiService().getTypeIconUrl(tipoPokemon),
                            72, 26, true, true, true));
            ImageView icone = new ImageView(iconeTipo);
            icone.setFitWidth(72);
            icone.setFitHeight(26);
            icone.setPreserveRatio(true);
            Tooltip.install(icone, new Tooltip(tipo.name()));
            tiposPokemon.getChildren().add(icone);
        }
    }

    //busca na PokéAPI pelo nome digitado e adiciona o Pokémon na lista
    private void buscarNaPokeApi() {
        String nome = campoBusca.getText().trim();
        if (nome.isEmpty()) {
            return;
        }
        try {
            PokemonDTO dto = app.getPokeApiService().buscarPokemon(nome);

            Pokemon pokemon = new Pokemon(dto.nome(), dto.id(), "", 0, 0, 0, dto.tipos());
            pokemon.adicionarFoto(dto.spriteUrl());
            app.getPokemonRepository().salvar(pokemon);

            campoBusca.clear();
            atualizarListaPokemons();
        } catch (Exception e) {
            avisar("Não encontrei o Pokémon \"" + nome + "\".");
        }
    }

    //Cria a review usando o ReviewService
    private void publicarReview() {
        if (pokemonSelecionado == null) {
            avisar("Escolha um Pokémon na lista primeiro.");
            return;
        }
        String comentario = campoComentario.getText();
        if (comentario.length() > 500) {
            avisar("O comentário pode ter no máximo 500 caracteres.");
            return;
        }
        try {
            Nota nota = campoNota.getValue();
            if (reviewEmEdicao != null) {
                app.getUserService().editarReview(reviewEmEdicao, usuario, nota, comentario);
            } else {
                app.getReviewService().criarReviewCompleta(
                        nota, comentario, pokemonSelecionado, usuario, null, null, null);
            }

            cancelarEdicao();
            mostrarPokemon(pokemonSelecionado); // atualiza a lista e a média
        } catch (IllegalArgumentException e) {
            avisar(e.getMessage());
        } catch (RuntimeException e) {
            // ReviewDuplicada (este usuário já avaliou este Pokémon)
            avisar(e.getMessage());
        }
    }

    private void selecionarReview(Review review) {
        if (review == null || !review.pertenceAoAutor(usuario)) {
            return;
        }

        reviewEmEdicao = review;
        campoNota.setValue(review.getNota());
        campoComentario.setText(review.getAvaliacao() == null ? "" : review.getAvaliacao());
        botaoPublicar.setText("Salvar edição");
        botaoCancelarEdicao.setVisible(true);
        botaoCancelarEdicao.setManaged(true);
    }

    private void cancelarEdicao() {
        reviewEmEdicao = null;
        campoNota.setValue(null);
        campoComentario.clear();
        botaoPublicar.setText("Publicar review");
        botaoCancelarEdicao.setVisible(false);
        botaoCancelarEdicao.setManaged(false);
    }

    //Ajudantes

    private String estrelas(int quantidade) {
        return "★".repeat(quantidade) + "☆".repeat(5 - quantidade);
    }

    private void avisar(String texto) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, texto);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    public Parent getRaiz() {
        return raiz;
    }
}
