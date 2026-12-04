package reeveew.frontend;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.service.PokeApiService.PokemonDTO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.List;
import java.util.UUID;

public class TelaPerfil {

    private final ReeveewApp app;
    private final Usuario usuario;
    private final BorderPane raiz = new BorderPane();
    private final ListView<Review> listaReviews = new ListView<>();
    private final HBox imagensDreamTeam = new HBox(18);
    private final Label timeVazio = new Label("Seu Dream Team está vazio.");
    private final TextField buscaPokemon = new TextField();
    private final ComboBox<Pokemon> seletorPokemon = new ComboBox<>();
    private final ImageView imagemPerfil = new ImageView();
    private final Label semFoto = new Label("Sem foto");
    private final StackPane avatar = new StackPane();
    private Pokemon pokemonSelecionadoTime;

    public TelaPerfil(ReeveewApp app, Usuario usuario) {
        this.app = app;
        this.usuario = usuario;

        raiz.setTop(criarTopo());
        raiz.setCenter(criarConteudo());
        atualizarReviews();
        atualizarDreamTeam();
        carregarFotoPerfil();
    }

    private HBox criarTopo() {
        Label titulo = new Label("Meu perfil");
        titulo.getStyleClass().add("titulo");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        ImageView logo = new ImageView(new Image(
                getClass().getResource("reeveew.png").toExternalForm()));
        logo.setFitWidth(42);
        logo.setFitHeight(42);
        logo.setPreserveRatio(true);

        Button tela_inicial = new Button("Tela Inicial");
        tela_inicial.setOnAction(evento -> app.mostrarTelaPrincipal(usuario));

        Button sair = new Button("Sair");
        sair.setOnAction(evento -> app.mostrarLogin());

        HBox topo = new HBox(16, titulo, espaco, tela_inicial, sair, logo);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.getStyleClass().add("topo");
        return topo;
    }

    private VBox criarConteudo() {
        Label nome = new Label(usuario.getNome());
        nome.getStyleClass().add("titulo");
        Label email = new Label(usuario.getEmail());
        Label tituloReviews = new Label("Minhas reviews");
        tituloReviews.getStyleClass().add("subtitulo");
        Label tituloDreamTeam = new Label("Meu Dream Team");
        tituloDreamTeam.getStyleClass().add("subtitulo");

        listaReviews.setCellFactory(lista -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Review review, boolean vazio) {
                super.updateItem(review, vazio);
                if (vazio || review == null) {
                    setText(null);
                } else {
                    String comentario = review.temComentario()
                            ? " — " + review.getAvaliacao()
                            : "";
                    setText(review.getPokemon().getNome()
                            + "  " + estrelas(review.getNota().getValor())
                            + comentario);
                }
            }
        });
        listaReviews.setPlaceholder(new Label("Você ainda não escreveu reviews."));

        prepararListaDreamTeam();
        prepararSeletorPokemon();

        Button escolherFoto = new Button("Alterar foto de perfil");
        escolherFoto.setOnAction(evento -> escolherFotoPerfil());
        Circle fundoAvatar = new Circle(64);
        fundoAvatar.getStyleClass().add("profile-avatar-background");
        imagemPerfil.setFitWidth(128);
        imagemPerfil.setFitHeight(128);
        imagemPerfil.setPreserveRatio(false);
        imagemPerfil.setClip(new Circle(64, 64, 64));
        avatar.getChildren().addAll(fundoAvatar, imagemPerfil, semFoto);
        avatar.setMinSize(128, 128);
        avatar.setPrefSize(128, 128);
        avatar.setMaxSize(128, 128);
        avatar.getStyleClass().add("profile-avatar");
        VBox perfil = new VBox(8, avatar, escolherFoto);
        perfil.setAlignment(Pos.CENTER);

        VBox dadosPerfil = new VBox(6, nome, email);
        HBox cabecalhoPerfil = new HBox(24, perfil, dadosPerfil);
        cabecalhoPerfil.setAlignment(Pos.CENTER_LEFT);

        Button adicionarPokemon = new Button("Adicionar ao Dream Team");
        adicionarPokemon.setOnAction(evento -> adicionarPokemonDreamTeam());
        Button buscarPokemonApi = new Button("Buscar Pokémon");
        buscarPokemonApi.setOnAction(evento -> buscarPokemonNaApi());
        buscaPokemon.setPromptText("Pesquisar Pokémon por nome ou ID");
        buscaPokemon.setPrefWidth(280);
        buscaPokemon.textProperty().addListener((obs, anterior, busca) -> filtrarPokemons(busca));
        HBox controlesDreamTeam = new HBox(10, buscaPokemon, buscarPokemonApi, seletorPokemon, adicionarPokemon);
        controlesDreamTeam.setAlignment(Pos.CENTER_LEFT);

        Button removerPokemon = new Button("Remover Pokémon selecionado");
        removerPokemon.setOnAction(evento -> removerPokemonDreamTeam());

        Button excluir = new Button("Excluir review selecionada");
        excluir.setOnAction(evento -> excluirReviewSelecionada());

        VBox conteudo = new VBox(12,
                cabecalhoPerfil,
                tituloDreamTeam,
                controlesDreamTeam,
                timeVazio,
                imagensDreamTeam,
                removerPokemon,
                tituloReviews,
                listaReviews,
                excluir);
        conteudo.setPadding(new Insets(24));
        imagensDreamTeam.setAlignment(Pos.CENTER_LEFT);
        imagensDreamTeam.setPadding(new Insets(8));
        imagensDreamTeam.setMinHeight(124);
        imagensDreamTeam.setPrefHeight(124);
        imagensDreamTeam.setMaxHeight(124);
        imagensDreamTeam.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(listaReviews, Priority.ALWAYS);
        return conteudo;
    }

    private void prepararListaDreamTeam() {
        imagensDreamTeam.getStyleClass().add("dream-team-row");
    }

    private void prepararSeletorPokemon() {
        seletorPokemon.getItems().setAll(app.getPokemonRepository().listarTodos());
        seletorPokemon.setPromptText("Resultados");
        seletorPokemon.setPrefWidth(220);
        seletorPokemon.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Pokemon pokemon, boolean vazio) {
                super.updateItem(pokemon, vazio);
                setText(vazio || pokemon == null ? null : "#" + pokemon.getId() + "  " + pokemon.getNome());
            }
        });
        seletorPokemon.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Pokemon pokemon, boolean vazio) {
                super.updateItem(pokemon, vazio);
                setText(vazio || pokemon == null ? null : "#" + pokemon.getId() + "  " + pokemon.getNome());
            }
        });
    }

    private void atualizarDreamTeam() {
        imagensDreamTeam.getChildren().clear();
        pokemonSelecionadoTime = null;
        timeVazio.setVisible(usuario.getDreamTeam().isEmpty());
        timeVazio.setManaged(usuario.getDreamTeam().isEmpty());
        for (Pokemon pokemon : usuario.getDreamTeam()) {
            String spriteUrl = pokemon.getFotos().isEmpty()
                    ? app.getPokeApiService().getSpriteUrl(pokemon.getId())
                    : pokemon.getFotos().get(0);
            ImageView sprite = new ImageView(new Image(spriteUrl, 96, 96, true, true, true));
            sprite.setFitWidth(96);
            sprite.setFitHeight(96);
            sprite.setPreserveRatio(true);

            StackPane slot = new StackPane(sprite);
            slot.getStyleClass().add("dream-team-slot");
            slot.setPrefSize(96, 96);
            slot.setMinSize(96, 96);
            slot.setMaxSize(96, 96);
            Tooltip.install(slot, new Tooltip("#" + pokemon.getId() + " " + pokemon.getNome()));
            slot.setOnMouseClicked(evento -> selecionarPokemonTime(pokemon, slot));
            imagensDreamTeam.getChildren().add(slot);
        }
    }

    private void selecionarPokemonTime(Pokemon pokemon, StackPane slot) {
        imagensDreamTeam.getChildren().forEach(no -> no.getStyleClass().remove("dream-team-slot-selecionado"));
        slot.getStyleClass().add("dream-team-slot-selecionado");
        pokemonSelecionadoTime = pokemon;
    }

    private void filtrarPokemons(String busca) {
        String termo = busca == null ? "" : busca.trim().toLowerCase(Locale.ROOT);
        seletorPokemon.getItems().setAll(app.getPokemonRepository().listarTodos().stream()
                .filter(pokemon -> termo.isEmpty()
                        || pokemon.getNome().toLowerCase(Locale.ROOT).contains(termo)
                        || String.valueOf(pokemon.getId()).contains(termo))
                .toList());
        if (seletorPokemon.getValue() != null
                && !seletorPokemon.getItems().contains(seletorPokemon.getValue())) {
            seletorPokemon.setValue(null);
        }
    }

    private void buscarPokemonNaApi() {
        String termo = buscaPokemon.getText().trim();
        if (termo.isEmpty()) {
            avisar("Digite o nome ou ID de um Pokémon para pesquisar.");
            return;
        }

        try {
            PokemonDTO dto = app.getPokeApiService().buscarPokemon(termo);
            Pokemon pokemon = app.getPokemonRepository().buscarPorId(dto.id()).orElseGet(() -> {
                Pokemon novo = new Pokemon(dto.nome(), dto.id(), "", 0, 0, 0, dto.tipos());
                novo.adicionarFoto(dto.spriteUrl());
                return app.getPokemonRepository().salvar(novo);
            });
            if (pokemon.getTipagem().isEmpty() && !dto.tipos().isEmpty()) {
                pokemon.getTipagem().addAll(dto.tipos());
                app.getPokemonRepository().atualizar(pokemon);
            }
            if (pokemon.getFotos().isEmpty()) {
                pokemon.adicionarFoto(dto.spriteUrl());
                app.getPokemonRepository().atualizar(pokemon);
            }
            seletorPokemon.getItems().setAll(app.getPokemonRepository().listarTodos());
            seletorPokemon.setValue(pokemon);
        } catch (RuntimeException e) {
            avisar(e.getMessage() == null ? "Não foi possível buscar esse Pokémon." : e.getMessage());
        }
    }

    private void atualizarReviews() {
        listaReviews.getItems().setAll(
                app.getReviewService().filtrarPorAutor(usuario.getEmail()));
    }

    private void adicionarPokemonDreamTeam() {
        Pokemon pokemon = seletorPokemon.getValue();
        if (pokemon == null) {
            avisar("Escolha um Pokémon para adicionar.");
            return;
        }
        try {
            app.getUserService().adicionarPokeDreamTeam(usuario.getEmail(), pokemon.getId());
            atualizarDreamTeam();
            seletorPokemon.setValue(null);
            buscaPokemon.clear();
        } catch (RuntimeException e) {
            avisar(e.getMessage());
        }
    }

    private void removerPokemonDreamTeam() {
        Pokemon pokemon = pokemonSelecionadoTime;
        if (pokemon == null) {
            avisar("Selecione a imagem do Pokémon que deseja remover.");
            return;
        }
        app.getUserService().removerPokeDreamTeam(usuario.getEmail(), pokemon.getId());
        atualizarDreamTeam();
    }

    private void escolherFotoPerfil() {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher foto de perfil");
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        java.io.File arquivo = seletor.showOpenDialog(raiz.getScene().getWindow());
        if (arquivo == null) {
            return;
        }

        try {
            Path origem = arquivo.toPath();
            if (Files.size(origem) > 5 * 1024 * 1024) {
                avisar("A imagem deve ter no máximo 5 MB.");
                return;
            }
            String nome = origem.getFileName().toString();
            int separador = nome.lastIndexOf('.');
            String extensao = separador < 0 ? "" : nome.substring(separador).toLowerCase(Locale.ROOT);
            if (!List.of(".png", ".jpg", ".jpeg", ".gif", ".bmp").contains(extensao)) {
                avisar("Escolha uma imagem PNG, JPG, GIF ou BMP.");
                return;
            }
            Path destino = Path.of("data", "profile-images",
                    UUID.randomUUID() + extensao);
            Files.createDirectories(destino.getParent());
            Files.copy(origem, destino, StandardCopyOption.REPLACE_EXISTING);

            Image imagem;
            try {
                imagem = new Image(destino.toUri().toString());
            } catch (IllegalArgumentException e) {
                Files.deleteIfExists(destino);
                avisar("O arquivo selecionado não é uma imagem válida.");
                return;
            }
            if (imagem.isError()) {
                Files.deleteIfExists(destino);
                avisar("O arquivo selecionado não é uma imagem válida.");
                return;
            }

            String fotoAnterior = usuario.getFotoPerfil();
            app.getUserService().mudarFotoPerfil(usuario.getEmail(), destino.toString());
            imagemPerfil.setImage(imagem);
            semFoto.setVisible(false);
            semFoto.setManaged(false);
            try {
                excluirFotoAnterior(fotoAnterior, destino);
            } catch (IOException e) {
                avisar("A foto foi atualizada, mas não foi possível excluir o arquivo anterior.");
            }
        } catch (IOException e) {
            avisar("Não foi possível salvar a foto de perfil.");
        } catch (RuntimeException e) {
            avisar(e.getMessage());
        }
    }

    private void excluirFotoAnterior(String caminhoAnterior, Path novaFoto) throws IOException {
        if (caminhoAnterior == null || caminhoAnterior.isBlank()) {
            return;
        }

        Path pastaFotos = Path.of("data", "profile-images").toAbsolutePath().normalize();
        Path fotoAnterior = Path.of(caminhoAnterior).toAbsolutePath().normalize();
        if (fotoAnterior.equals(novaFoto.toAbsolutePath().normalize())
                || !pastaFotos.equals(fotoAnterior.getParent())
                || !Files.isRegularFile(fotoAnterior)) {
            return;
        }

        Path pastaReal = pastaFotos.toRealPath();
        if (!fotoAnterior.getParent().toRealPath().equals(pastaReal)) {
            return;
        }
        Files.deleteIfExists(fotoAnterior);
    }

    private void carregarFotoPerfil() {
        String caminho = usuario.getFotoPerfil();
        if (caminho == null || caminho.isBlank()) {
            return;
        }
        try {
            Path arquivo = Path.of(caminho);
            if (Files.isRegularFile(arquivo)) {
                imagemPerfil.setImage(new Image(arquivo.toUri().toString()));
                semFoto.setVisible(false);
                semFoto.setManaged(false);
            }
        } catch (RuntimeException e) {
            avisar("Não foi possível carregar a foto de perfil salva.");
        }
    }

    private void excluirReviewSelecionada() {
        Review review = listaReviews.getSelectionModel().getSelectedItem();
        if (review == null) {
            avisar("Selecione uma review para excluir.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Excluir review");
        confirmacao.setHeaderText("Excluir a review de " + review.getPokemon().getNome() + "?");
        confirmacao.setContentText("Esta ação não pode ser desfeita.");
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                try {
                    app.getUserService().deletarReview(review, usuario);
                    atualizarReviews();
                } catch (IllegalArgumentException e) {
                    avisar(e.getMessage());
                }
            }
        });
    }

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
