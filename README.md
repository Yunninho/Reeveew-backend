# Reeveew

O Reeveew é uma aplicação em Java para avaliar Pokémon. O projeto reúne um backend em Java com persistência local em arquivos JSON e uma interface gráfica desenvolvida com JavaFX.

## Funcionalidades

- Cadastro e autenticação de usuários.
- Busca de Pokémon na PokéAPI.
- Cadastro de Pokémon no aplicativo.
- Criação de reviews com nota e comentário.
- Edição de reviews pelo próprio autor.
- Cálculo da média de notas de cada Pokémon.
- Persistência de usuários, Pokémon, reviews e comentários em arquivos JSON.
- Dream Team e perfil de usuário.

## Tecnologias

- Java 21
- Gradle
- JavaFX 21
- Jackson
- Gson
- JUnit 5

## Como executar

Execute os comandos na pasta raiz do projeto, onde está o arquivo `gradlew`.

### Pré-requisitos

- Java 21 ou superior.
- Conexão com a internet para buscar Pokémon na PokéAPI.
- Ambiente gráfico para abrir a interface JavaFX.

### Interface gráfica

```bash
./gradlew :frontend:rodarFrontend
```

Na primeira execução, o Gradle baixa as dependências do JavaFX.

### Backend de demonstração

```bash
./gradlew run
```

O programa demonstra o uso dos serviços e cria ou atualiza os arquivos da pasta `data/`.

### Executar todos os testes

```bash
./gradlew test
```

## Primeiro acesso

Você pode entrar com uma conta já cadastrada ou criar uma nova pela tela de login:

1. Informe e-mail e senha.
2. Para criar uma conta, preencha também o nome.
3. Clique em **Criar conta**.

Na tela principal:

- Pesquise um Pokémon pelo nome na lateral esquerda.
- Selecione o Pokémon encontrado na lista.
- Escolha uma nota e escreva um comentário.
- Clique em **Publicar review**.
- Para editar, selecione uma das suas reviews e clique em **Salvar edição**.

Cada usuário só pode editar as suas próprias reviews.

## Persistência

Os dados são armazenados em arquivos dentro da pasta `data/`:

- `usuarios.json`
- `pokemons.json`
- `reviews.json`
- `comentarios.json`

Os repositórios conectam esses arquivos aos modelos da aplicação. Os dados permanecem disponíveis entre execuções.

## Estrutura do projeto

```text
src/main/java/reeveew/
├── model/
├── repository/
├── service/
├── persistence/
├── exception/
└── controller/

frontend/
└── src/main/java/reeveew/frontend/

src/test/java/reeveew/
├── ModelTest.java
├── PokemonServiceTest.java
└── ReviewAndUserServiceTest.java
```
## Mudanças

O projeto passou por algumas mudanças em relação ao planejamento inicial.

- Transformamos o Reeveew em um aplicativo ao invés de um site pois percebemos que criar um site saía um pouco do escopo de tempo e complexidade do que esperávamos do projeto; criar um aplicativo mostrou-se mais fácil e prático, e funcionalmente o resultado final foi o mesmo.

- No diagrama UML, condensamos vários métodos nas classes `Pokemon`, `Review` e `Usuario`. Percebemos que seria mais organizado delegar parte desses métodos para outras classes, mais especificamente às categorias `service` e `persistence` para suas respectivas finalidades.

## Arquitetura

- `model`: entidades `Usuario`, `Pokemon`, `Review`, `Comentario`, `Nota` e `Type`.
- `repository`: acesso e persistência dos dados em JSON.
- `service`: regras de negócio de usuários, Pokémon e reviews.
- `persistence`: leitura e escrita dos arquivos JSON.
- `frontend`: telas JavaFX de login e avaliação.
- `PokeApiService`: consulta Pokémon na PokéAPI.
