package reeveew.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Usuario {
    private String nome;
    private String email;
    private String senha;
    private String fotoPerfil;
    private String descricao;
    
    // Salva apenas os IDs no JSON para evitar que o Gson entre em loop
    private List<Integer> dreamTeamIds;
    
    // Listas em memória (transient = não vão para o JSON)
    private transient List<Pokemon> dreamTeam;
    private transient List<Review> reviews;

    // Construtor completo (útil para novos cadastros)
    public Usuario(String nome, String email, String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.fotoPerfil = "";
        this.descricao = "";
        this.dreamTeamIds = new ArrayList<>();
        this.dreamTeam = new ArrayList<>();
        this.reviews = new ArrayList<>();
    }

    // Construtor antigo (mantido para não quebrar códigos que já usam 2 parâmetros)
    public Usuario(String nome, String email) {
        this(nome, email, "123456"); // Define uma senha padrão provisória
    }

    // --- GETTERS E SETTERS BÁSICOS ---
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    // --- GETTERS SEGUROS PARA O GSON E PERSISTÊNCIA ---

    // Retorna a lista de IDs do Dream Team (salva no JSON)
    public List<Integer> getDreamTeamIds() {
        if (dreamTeamIds == null) {
            dreamTeamIds = new ArrayList<>();
        }
        return dreamTeamIds;
    }

    // Retorna os objetos Pokemon do Dream Team (montados na memória)
    public List<Pokemon> getDreamTeam() {
        if (dreamTeam == null) {
            dreamTeam = new ArrayList<>();
        }
        return dreamTeam;
    }

    // Retorna as reviews do usuário
    public List<Review> getReviews() {
        if (reviews == null) {
            reviews = new ArrayList<>();
        }
        return reviews;
    }

    // --- EQUALS E HASHCODE (Baseados no email) ---
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Usuario usuario = (Usuario) obj;
        return Objects.equals(email, usuario.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}