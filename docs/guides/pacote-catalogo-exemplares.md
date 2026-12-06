# Pacote catálogo — exemplares

**Pergunta de estudo.** Como cadastrar duas cópias de *Dom Casmurro* e saber quantas estão disponíveis?

No JavaBook, já podemos cadastrar um título e encontrá-lo pelo Postman. Nesta etapa do catálogo, vamos relacionar esse título às cópias físicas da biblioteca. Para revisar o primeiro cadastro, veja o [guia do pacote catálogo — livros](pacote-catalogo-livros.md). Para comparar a obra com suas cópias, veja [Livro e Exemplar](livro-e-exemplar.md).

## 1. Uma ligação entre dois objetos

Um `Livro` tem uma lista de exemplares. Um `Exemplar` tem uma referência ao livro a que pertence. Em Java, **referência** é o valor que permite acessar outro objeto. Quando o código passa um exemplar como parâmetro, recebe uma cópia dessa referência e pode agir sobre o mesmo objeto.

No código desta etapa, o vínculo é feito em um lugar:

```java
public void adicionarExemplar(Exemplar exemplar) {
    exemplar.vincularAoLivro(this);
    exemplares.add(exemplar);
}
```

`this` é o livro que recebeu a chamada. Se chamamos `domCasmurro.adicionarExemplar(copia)`, a primeira linha faz `copia` apontar para `domCasmurro`. A segunda coloca essa mesma cópia na lista do livro. O método `vincularAoLivro` rejeita um exemplar que já tem livro. A associação continua consistente mesmo que alguém tente adicionar o mesmo objeto de novo.

## 2. Como isso vira uma chave estrangeira

Em `Exemplar`, o campo `livro` liga muitas cópias a um único livro:

```java
@ManyToOne(optional = false)
@JoinColumn(name = "livro_id", nullable = false)
private Livro livro;
```

`@ManyToOne` quer dizer **muitos exemplares para um livro**. `@JoinColumn` indica a coluna onde a ligação fica gravada. No H2, uma linha da tabela `exemplar` guarda o ID do livro em `livro_id`. Esse ID é uma **chave estrangeira**, porque aponta para uma linha em outra tabela.

O outro lado da associação fica em [Livro.java](../../src/main/java/javabook/catalogo/Livro.java):

```java
@OneToMany(mappedBy = "livro")
private List<Exemplar> exemplares = new ArrayList<>();
```

`List<Exemplar>` define o tipo de lista que vamos usar no Java. `ArrayList` cria a lista vazia para um livro novo. `mappedBy = "livro"` aponta para o **campo Java** chamado `livro` em `Exemplar`. O Hibernate usa a mesma coluna `livro_id` para recuperar a lista. O [DER](../diagrams/entity-relationship.md#catálogo-rf04-rf05-e-rf06) mostra essa relação no banco.

## 3. Código da cópia, situação e quantidade

O ISBN identifica o registro bibliográfico. O código `JB-0001` identifica uma cópia. Se *Dom Casmurro* tiver duas cópias, elas compartilham o ISBN do livro e têm códigos diferentes.

O `enum SituacaoExemplar` define os valores reconhecidos pelo sistema. Um exemplar novo começa em `DISPONIVEL`. `@Enumerated(EnumType.STRING)` faz o Hibernate guardar o nome do estado no banco. `EMPRESTADO` e `RESERVADO` vão ser usados quando a circulação estiver implementada.

```java
public int contarExemplaresDisponiveis() {
    int quantidade = 0;
    for (Exemplar exemplar : exemplares) {
        if (exemplar.estaDisponivel()) {
            quantidade++;
        }
    }
    return quantidade;
}
```

O `for` percorre a lista, uma cópia por vez. O `if` verifica a condição e `quantidade++` acrescenta um ao contador. Para saber o total de cópias, `contarExemplares()` usa `exemplares.size()`. Os dois números vêm da mesma lista. Assim, a quantidade acompanha as cópias cadastradas.

## 4. O caminho da requisição

| Parte | O que faz |
| --- | --- |
| `ExemplarController` | Lê o ID do livro na URL e o código da cópia no JSON. No cadastro, confere os dados, liga a cópia ao livro e pede para gravá-la. Na consulta, devolve a lista e as duas contagens. |
| `LivroRepository` | Busca pelo ID o livro a que a cópia pertence. |
| `ExemplarRepository` | Confere se o código está em uso e grava a cópia. |
| `Livro` e `Exemplar` | Mantêm a associação entre os objetos e a regra da disponibilidade. |

Em `/livros/1/exemplares`, o `1` é o ID do livro. `@PathVariable` copia esse valor da URL para um parâmetro Java. `@Transactional` mantém as operações com o banco dentro da mesma unidade de trabalho. Na consulta, `readOnly = true` indica que ela só vai ler dados.

O resultado da listagem tem três partes: quantidade total, quantidade disponível e a lista de cópias. Cada item mostra seu próprio ID, código e situação. O ID na URL já indica de qual livro é a lista.

## 5. Exercício com o Postman

Use o ID de um livro que exista no seu banco e dois códigos livres. Por exemplo, para o livro de ID `1`:

1. Envie `POST /livros/1/exemplares` com JSON `{"codigo":"JB-0001"}`. Confira `201 Created` e a situação `DISPONIVEL`.
2. Repita com `{"codigo":"JB-0002"}`. Envie `GET /livros/1/exemplares`. Num livro que começou sem cópias, o esperado é `200 OK`, `quantidade: 2`, `disponiveis: 2` e uma lista com os dois códigos.
3. Envie de novo o primeiro código. Espere `409 Conflict`. Faça a consulta novamente e confira que a quantidade ainda é dois.
4. Repita o cadastro com um ID de livro que não exista. Espere `404 Not Found`.

No depurador, coloque um ponto de parada em `exemplar.vincularAoLivro(this)`. Antes da linha, veja que a cópia recém-criada ainda não aponta para um livro. Pressione **F10** e confira a referência. Avance mais uma linha para ver a cópia entrar na lista. Esse é o momento em que os dois objetos Java ficam ligados. O `save` no controller grava o vínculo no banco.
