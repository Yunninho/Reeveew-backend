<div align="center">
  <img src="frontend/src/main/resources/reeveew/frontend/reeveew.png" alt="Logo do Reeveew" width="180">
  <h1>Reeveew</h1>
</div>

O Reeveew é uma aplicação em Java para avaliar Pokémon. O projeto reúne um backend em Java com persistência local em arquivos JSON e uma interface gráfica desenvolvida com JavaFX.

## Funcionalidades

- Cadastro e autenticação de usuários.
- Busca de Pokémon na PokéAPI.
- Cadastro de Pokémon no aplicativo.
- Ordenação da lista por número da Pokédex ou nome.
- Criação de reviews com nota e comentário.
- Edição de reviews pelo próprio autor.
- Cálculo da média de notas de cada Pokémon.
- Persistência de usuários, Pokémon, reviews e comentários em arquivos JSON.
- Dream Team e perfil de usuário.

## Tecnologias

- Java 25 (o Gradle baixa o JDK automaticamente na primeira execução, se necessário)
- Gradle
- JavaFX 25
- Jackson
- Gson
- JUnit 5

## Como executar

Execute os comandos na pasta raiz do projeto, onde está o arquivo `gradlew`.

### Pré-requisitos

- Gradle Wrapper incluído no repositório; ele provisiona o JDK 25 necessário para compilar e executar.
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

Na tela de login, informe e-mail e senha para entrar. Para criar uma conta, escolha **Criar conta** e preencha nome, e-mail e senha na tela de registro.

Na tela principal:

- Pesquise um Pokémon pelo nome na lateral esquerda.
- Ordene a lista por número da Pokédex crescente/decrescente ou por nome de A–Z/Z–A.
- Selecione o Pokémon encontrado na lista.
- Escolha uma nota e escreva um comentário.
- Clique em **Publicar review**.
- Para editar, selecione uma das suas reviews e clique em **Salvar edição**.

Cada usuário só pode editar as suas próprias reviews.

### Ordenação da Pokédex

A lista da tela principal oferece quatro critérios:

- **Nº da Pokédex (crescente)** — do menor para o maior ID.
- **Nº da Pokédex (decrescente)** — do maior para o menor ID.
- **Nome (A–Z)** — ordem alfabética crescente.
- **Nome (Z–A)** — ordem alfabética decrescente.

As opções são representadas pelo enum `OrdenacaoPokemon` e aplicadas por `PokemonService.ordenar`. A ordenação atua sobre uma cópia da lista, sem alterar a ordem persistida no arquivo JSON.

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

- No diagrama UML, condensamos vários métodos nas classes `Pokemon`, `Review` e `Usuario`. Percebemos que seria mais organizado delegar parte desses métodos para outras classes, mais especificamente às categorias `service` e `persistence` para suas respectivas finalidades. Além disso criamos um Enum adicional que é o OrdenacaoPokemon, para facilitar filtros e organizações na parte visual do código.

## Arquitetura

- `model`: entidades `Usuario`, `Pokemon`, `Review`, `Comentario`, `Nota` e `Type`.
- `repository`: acesso e persistência dos dados em JSON.
- `service`: regras de negócio de usuários, Pokémon e reviews.
- `OrdenacaoPokemon`: critérios disponíveis para ordenar a lista de Pokémon.
- `persistence`: leitura e escrita dos arquivos JSON.
- `frontend`: telas JavaFX de login e avaliação.
- `PokeApiService`: consulta Pokémon na PokéAPI.
