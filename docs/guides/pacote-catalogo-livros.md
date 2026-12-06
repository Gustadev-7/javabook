# Pacote catálogo — livros

**Pergunta de estudo.** Como um pedido para cadastrar *Dom Casmurro* no Postman vira uma linha no banco? E como essa linha volta em uma busca?

O pacote `javabook.catalogo` reúne o código que cuida dos livros e, mais adiante, dos exemplares. Esta etapa trabalha o cadastro dos dados do livro e a busca por título. O [guia Livro e Exemplar](livro-e-exemplar.md) explica como vamos distinguir o título de cada cópia física.

> **Estado desta etapa.** O pacote tem `Livro`, `LivroRepository` e `LivroController`. O exercício no Postman ajuda a verificar o fluxo de cadastro e busca. O controle de acesso ao cadastro entra na etapa de usuários.

## 1. Onde o código fica

```text
src/main/java/javabook/
├── JavaBookApplication.java
└── catalogo/
    ├── Livro.java
    ├── LivroRepository.java
    └── LivroController.java
```

`src/main/java` é a pasta do código-fonte da aplicação. A partir dela, cada ponto em `package javabook.catalogo;` corresponde a um nível de pasta. A classe que inicia a aplicação fica em `javabook`, o pacote raiz. O Spring procura classes anotadas nesse pacote e em seus subpacotes. Assim, encontra a entidade e o repositório do catálogo. Os `import` no começo do arquivo permitem usar nomes como `Entity` e `JpaRepository` sem escrever o pacote completo toda vez.

O fluxo do cadastro segue esta ordem:

```text
Postman → LivroController → Livro → LivroRepository → Hibernate → H2
```

Na busca, o repositório obtém os livros do H2 via Hibernate. O Spring converte o resultado em JSON e envia a resposta ao Postman.

## 2. Livro como objeto Java

Uma **classe** descreve quais dados um objeto tem e quais operações ele oferece. **Um objeto** é uma instância dessa classe com valores concretos. Se cadastrarmos *Dom Casmurro* e *Memórias Póstumas de Brás Cubas*, teremos dois objetos `Livro` com títulos diferentes.

Este é um recorte de [Livro.java](../../src/main/java/javabook/catalogo/Livro.java):

```java
private String titulo;

public Livro(String titulo, String autor, String editora,
             Integer anoPublicacao, String isbn, String sinopse,
             String capaUrl, String categoria) {
    this.titulo = titulo;
    this.autor = autor;
    this.editora = editora;
    this.anoPublicacao = anoPublicacao;
    this.isbn = isbn;
    this.sinopse = sinopse;
    this.capaUrl = capaUrl;
    this.categoria = categoria;
}

public String getTitulo() {
    return titulo;
}
```

- `private` restringe o acesso direto ao campo à própria classe. Essa é uma forma de **encapsulamento**. O código de fora lê o título chamando `getTitulo()`, um **getter**. O Spring também usa os getters públicos ao montar o JSON da resposta.
- Um **construtor** tem o mesmo nome da classe e é chamado com `new Livro(...)`. Em `this.titulo = titulo`, `this.titulo` é o campo do objeto que está sendo criado. O `titulo` à direita é o parâmetro recebido pelo construtor.
- `String` guarda texto. É adequada até para um ISBN, pois o ISBN identifica um livro e pode ter zeros à esquerda. `Integer` representa um número inteiro e permite `null`, como quando o ano ainda não foi preenchido. O `Long` do ID também permite `null` antes de o banco atribuir o identificador.
- A classe também tem `protected Livro() {}`, um construtor sem argumentos. O JPA pode usá-lo para criar a instância ao ler um registro. Ter dois construtores com parâmetros diferentes na mesma classe é **sobrecarga**.

## 3. Do objeto à tabela

**JPA** é o padrão que define como descrever o mapeamento. **Hibernate** lê esse mapeamento e executa o SQL. **H2** é o banco que guarda as linhas. Veja o que cada anotação usada em `Livro.java` indica:

| Trecho | Como aparece no banco |
| --- | --- |
| `@Entity` e `@Table(name = "livro")` | `Livro` é uma entidade persistente e usa a tabela `livro`. |
| `@Id` | O campo `id` é a chave primária. Ele identifica uma linha específica. |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | O banco gera o ID ao inserir o registro. |
| `@Column(name = "ano_publicacao")` | O campo Java `anoPublicacao` usa a coluna `ano_publicacao`. O mesmo princípio vale para `capaUrl` e `capa_url`. |
| `@Column(unique = true)` | O banco rejeita dois registros com o mesmo valor de ISBN. |
| `@Lob` em `sinopse` | O texto pode ser longo. No H2, o Hibernate mapeia o campo para uma coluna `CLOB`. |

Quando você inicia a aplicação, o Hibernate descobre a entidade. Com `spring.jpa.hibernate.ddl-auto=update`, ele pode criar a tabela que falta. Isso explica a linha `create table livro` que vimos no terminal. O [arquivo de configuração](../../src/main/resources/application.properties) aponta para o H2 em arquivo. Quando a aplicação é encerrada, o objeto Java sai da memória, mas o registro permanece gravado em `data/javabook.mv.db`.

## 4. Repositório e busca

Uma **interface** declara operações que podem ser chamadas. Em [LivroRepository.java](../../src/main/java/javabook/catalogo/LivroRepository.java), o Spring Data cria a implementação quando a aplicação inicia.

```java
public interface LivroRepository extends JpaRepository<Livro, Long> {
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    boolean existsByIsbn(String isbn);
}
```

`extends` indica que a interface também oferece as operações de `JpaRepository`, como `save` e `findById`. Os tipos entre `< >` são **genéricos**: `Livro` é a entidade que o repositório guarda e `Long` é o tipo do seu ID. `List<Livro>` indica que a busca devolve uma lista de objetos `Livro`, que pode estar vazia.

Em `findByTituloContainingIgnoreCase`, `Titulo` é o campo pesquisado, `Containing` procura um trecho do título e `IgnoreCase` ignora a diferença entre maiúsculas e minúsculas. Por isso, `casmurro` encontra *Dom Casmurro*. `existsByIsbn` devolve `true` ou `false` e ajuda o controller a informar quando o ISBN já foi cadastrado.

## 5. Como a requisição chega ao Java

Os exemplos a seguir são recortes de [LivroController.java](../../src/main/java/javabook/catalogo/LivroController.java). Um **controller** recebe chamadas HTTP e encaminha os dados para o código do JavaBook.

```java
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repositorio;

    public LivroController(LivroRepository repositorio) {
        this.repositorio = repositorio;
    }

    // Outros métodos do controller ficam aqui.
}
```

`@RestController` faz o Spring tratar os valores devolvidos pelos métodos como respostas HTTP. `@RequestMapping("/livros")` define o endereço comum às rotas. Ao criar o controller, o Spring passa o repositório para o construtor. Isso é **injeção de dependência**. A variável marcada com `final` recebe essa referência no construtor e continua apontando para o mesmo repositório.

No cadastro, o método começa assim:

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public Livro cadastrar(@RequestBody DadosLivro dados) {
    // Primeiro, validar o título e conferir se o ISBN já foi cadastrado.
    Livro livro = new Livro(
            dados.titulo(), dados.autor(), dados.editora(),
            dados.anoPublicacao(), dados.isbn(), dados.sinopse(),
            dados.capaUrl(), dados.categoria());

    return repositorio.save(livro);
}
```

`POST /livros` chama `cadastrar`. `@RequestBody` converte o JSON do Postman em `DadosLivro`. `DadosLivro` é um **record**, uma estrutura curta que agrupa os campos recebidos e fornece métodos como `dados.titulo()`. O objeto enviado tem os dados bibliográficos. O ID aparece na resposta depois de `save`, quando o banco já atribuiu o valor. A resposta de sucesso é `201 Created`.

Antes de criar o objeto, o método verifica duas condições. Em `dados.titulo() == null || dados.titulo().isBlank()`, `||` significa **ou**. Um título ausente ou em branco gera `400 Bad Request`. Em `dados.isbn() != null && repositorio.existsByIsbn(dados.isbn())`, `&&` significa **e**. O controller só consulta o ISBN se ele tiver sido informado. Quando já existe, devolve `409 Conflict`. Nos dois casos, `throw` interrompe o cadastro antes de chamar `save`.

A busca faz o caminho de leitura:

```java
@GetMapping
public List<Livro> buscarPorTitulo(@RequestParam("titulo") String titulo) {
    return repositorio.findByTituloContainingIgnoreCase(titulo);
}
```

Em `GET /livros?titulo=Casmurro`, `@RequestParam("titulo")` extrai `Casmurro` da URL. O repositório consulta o banco, o Hibernate monta os objetos e o Spring envia uma lista JSON ao Postman.

## 6. Exercício no Postman e no depurador

Inicie o JavaBook e execute os passos abaixo. Use um ISBN de exemplo que ainda esteja livre no seu H2.

1. Envie **POST** para `http://localhost:8080/livros`. Em **Body → raw → JSON**, use o exemplo abaixo. Espere `201 Created` e anote o ID da resposta.

   ```json
   {
     "titulo": "Dom Casmurro",
     "autor": "Machado de Assis",
     "editora": "Editora Exemplo",
     "anoPublicacao": 1899,
     "isbn": "9780000000019",
     "sinopse": "Bentinho conta sua história com Capitu.",
     "capaUrl": "https://example.com/dom-casmurro.jpg",
     "categoria": "Romance"
   }
   ```

2. Pare e inicie a aplicação novamente. Envie **GET** para `http://localhost:8080/livros?titulo=casmurro`. Espere `200 OK` e um resultado com o mesmo ID. Isso mostra que o registro permaneceu no arquivo.
3. Busque por `titulo=LivroInexistente`. O resultado esperado é `200 OK` com a lista vazia `[]`.
4. Inicie a aplicação em modo **Debug**, coloque um ponto de parada na linha de `new Livro(...)` e envie outro cadastro com ISBN diferente. Veja o conteúdo de `dados`, pressione **F10** e observe o objeto `livro` aparecer nas variáveis. Continue a execução e confira o ID gerado no Postman.

Para revisar com a dupla, tentem explicar **onde o JSON vira um objeto Java**, **quando o ID aparece** e **por que a busca ainda encontra o livro depois do reinício**. O fluxo local ensina a gravar e buscar. A permissão de administrador será ligada ao cadastro na etapa de acesso, conforme [RF04](../requirements.md#catálogo-e-acervo).
