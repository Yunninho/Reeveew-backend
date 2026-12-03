# Frontend do Reeveew (JavaFX)

Interface gráfica do Reeveew. Ela usa as classes do backend.
(`Usuario`, `Pokemon`, `Review`, `Nota`, os repositórios, o `UserService`,
o `ReviewService` e o `PokeApiService`), então tudo é salvo nos mesmos JSONs da pasta `data/`.

## Telas

1. **Login:** e-mail e senha (usa o `UserService.validarCredenciais`).
   Para criar uma conta nova, preencha também o nome e clique em "Criar conta".
2. **Tela principal:**
   - à esquerda, a lista de Pokémon e um campo para buscar e adicionar um Pokémon da PokéAPI;
   - à direita, a imagem, a média das notas e as reviews do Pokémon escolhido,
     e um formulário para escrever uma review (nota + comentário).

## Como rodar
Necessário o **Java 21** instalado. Todos os comandos são rodados no terminal,
**dentro da pasta raiz do repositório** (a pasta onde fica o arquivo `gradlew`).

### Primeira vez

1. (Opcional) Crie dados de teste rodando o `Main` do backend:

   ```bash
   ./gradlew run
   ```

   Isso cria a pasta `data/` com alguns usuários e Pokémon de exemplo.
   Se pular este passo, a lista começa vazia: crie sua conta e adicione Pokémon pela busca.

2. Abra a interface:

   ```bash
   ./gradlew rodarFrontend
   ```

   Na primeira vez demora um pouco porque o Gradle baixa o JavaFX.

### Das próximas vezes

Só o passo 2: `./gradlew rodarFrontend`. Os dados ficam salvos na pasta `data/`.

> Observação: o `./gradlew run` continua rodando só o `reeveew.Main` (testes do backend).
> Ele recria os dados de teste, então não precisa rodar de novo toda vez.

## Arquivos

| Arquivo | O que faz |
|---|---|
| `build.gradle` | Adiciona o JavaFX e cria a tarefa `rodarFrontend`. |
| `src/main/java/reeveew/frontend/Launcher.java` | Ponto de entrada (só chama o `ReeveewApp`). |
| `src/main/java/reeveew/frontend/ReeveewApp.java` | Cria os objetos do backend e troca de tela. |
| `src/main/java/reeveew/frontend/TelaLogin.java` | Tela de login/cadastro. |
| `src/main/java/reeveew/frontend/TelaPrincipal.java` | Lista de Pokémon, reviews e formulário. |
| `src/main/resources/reeveew/frontend/estilo.css` | Cores do tema. |
