package reeveew.frontend;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import reeveew.model.Usuario;

public class TelaRegistro {

    private final ReeveewApp app;
    private final VBox raiz = new VBox(12);
    private final TextField campoNome = new TextField();
    private final TextField campoEmail = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final Label mensagem = new Label();

    public TelaRegistro(ReeveewApp app) {
        this.app = app;

        ImageView logo = new ImageView(new Image(
                getClass().getResource("reeveew.png").toExternalForm()));
        logo.setFitWidth(300);
        logo.setFitHeight(300);
        logo.setPreserveRatio(true);

        Label titulo = new Label("Criar conta");
        titulo.getStyleClass().add("titulo");

        campoNome.setPromptText("Nome");
        campoEmail.setPromptText("E-mail");
        campoSenha.setPromptText("Senha");
        campoNome.setMaxWidth(300);
        campoEmail.setMaxWidth(300);
        campoSenha.setMaxWidth(300);

        Button botaoCriar = new Button("Criar conta");
        botaoCriar.setDefaultButton(true);
        botaoCriar.setPrefWidth(300);
        botaoCriar.setOnAction(evento -> criarConta());

        Button botaoVoltar = new Button("Voltar para login");
        botaoVoltar.setPrefWidth(300);
        botaoVoltar.setOnAction(evento -> app.mostrarLogin());

        mensagem.getStyleClass().add("erro");

        raiz.getChildren().addAll(
                logo, titulo, campoNome, campoEmail, campoSenha,
                botaoCriar, botaoVoltar, mensagem);
        raiz.setAlignment(Pos.CENTER);
    }

    private void criarConta() {
        String nome = campoNome.getText().trim();
        String email = campoEmail.getText().trim();
        String senha = campoSenha.getText();

        if (!email.contains("@") || senha.isEmpty() || nome.isEmpty()) {
            mensagem.setText("Preencha nome, e-mail e senha para criar a conta.");
            return;
        }
        if (app.getUserRepository().buscarPorEmail(email).isPresent()) {
            mensagem.setText("Já existe uma conta com esse e-mail.");
            return;
        }

        Usuario novo = app.getUserRepository().salvar(new Usuario(nome, email, senha));
        app.mostrarTelaPrincipal(novo);
    }

    public Parent getRaiz() {
        return raiz;
    }
}
