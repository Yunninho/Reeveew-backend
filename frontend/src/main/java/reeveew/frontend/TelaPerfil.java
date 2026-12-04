package reeveew.frontend;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import reeveew.model.Review;
import reeveew.model.Usuario;

public class TelaPerfil {

    private final ReeveewApp app;
    private final Usuario usuario;
    private final BorderPane raiz = new BorderPane();
    private final ListView<Review> listaReviews = new ListView<>();

    public TelaPerfil(ReeveewApp app, Usuario usuario) {
        this.app = app;
        this.usuario = usuario;

        raiz.setTop(criarTopo());
        raiz.setCenter(criarConteudo());
        atualizarReviews();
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

        Button voltar = new Button("Voltar");
        voltar.setOnAction(evento -> app.mostrarTelaPrincipal(usuario));

        Button sair = new Button("Sair");
        sair.setOnAction(evento -> app.mostrarLogin());

        HBox topo = new HBox(16, titulo, espaco, voltar, sair, logo);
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

        Button excluir = new Button("Excluir review selecionada");
        excluir.setOnAction(evento -> excluirReviewSelecionada());

        VBox conteudo = new VBox(12,
                nome,
                email,
                tituloReviews,
                listaReviews,
                excluir);
        conteudo.setPadding(new Insets(24));
        VBox.setVgrow(listaReviews, Priority.ALWAYS);
        return conteudo;
    }

    private void atualizarReviews() {
        listaReviews.getItems().setAll(
                app.getReviewService().filtrarPorAutor(usuario.getEmail()));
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
            if (resposta == javafx.scene.control.ButtonType.OK) {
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
