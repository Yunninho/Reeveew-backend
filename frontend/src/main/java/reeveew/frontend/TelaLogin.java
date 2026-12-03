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
import reeveew.exception.CredenciaisInvalidas;
import reeveew.model.Usuario;

/**
 * Tela de login.
 *  - "Entrar": confere e-mail e senha com o UserService.
 *  - "Criar conta": cria um usuário novo com nome, e-mail e senha.
 */
public class TelaLogin {

    private final ReeveewApp app;
    private final VBox raiz = new VBox(12);

    private final TextField campoEmail = new TextField();
    private final PasswordField campoSenha = new PasswordField(); // esconde o que é digitado
    private final TextField campoNome = new TextField();
    private final Label mensagem = new Label();

    public TelaLogin(ReeveewApp app) {
        this.app = app;

        ImageView logo = new ImageView(new Image(
                getClass().getResource("reeveew.png").toExternalForm()));
        logo.setFitWidth(300);
        logo.setFitHeight(300);
        logo.setPreserveRatio(true);

        Label titulo = new Label("Reeveew");
        titulo.getStyleClass().add("titulo");

        campoEmail.setPromptText("E-mail");
        campoSenha.setPromptText("Senha");
        campoNome.setPromptText("Nome (só para criar conta)");
        campoEmail.setMaxWidth(300);
        campoSenha.setMaxWidth(300);
        campoNome.setMaxWidth(300);

        Button botaoEntrar = new Button("Entrar");
        botaoEntrar.setDefaultButton(true); // apertar Enter também clica
        botaoEntrar.setOnAction(evento -> entrar());

        Button botaoCriar = new Button("Criar conta");
        botaoCriar.setOnAction(evento -> criarConta());
        botaoEntrar.setPrefWidth(300);
        botaoCriar.setPrefWidth(300);

        mensagem.getStyleClass().add("erro");

        raiz.getChildren().addAll(
                logo, titulo, campoEmail, campoSenha, campoNome,
                botaoEntrar, botaoCriar, mensagem);
        raiz.setAlignment(Pos.CENTER);
    }

    private void entrar() {
        try {
            // Lança CredenciaisInvalidas se o e-mail não existir ou a senha estiver errada
            Usuario usuario = app.getUserService()
                    .validarCredenciais(campoEmail.getText().trim(), campoSenha.getText());
            app.mostrarTelaPrincipal(usuario);
        } catch (CredenciaisInvalidas e) {
            mensagem.setText(e.getMessage());
        }
    }

    private void criarConta() {
        String email = campoEmail.getText().trim();
        String senha = campoSenha.getText();
        String nome = campoNome.getText().trim();

        if (!email.contains("@") || senha.isEmpty() || nome.isEmpty()) {
            mensagem.setText("Para criar conta, preencha e-mail, senha e nome.");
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
