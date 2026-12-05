# Diagrama de classes

Este diagrama mostra como o JavaBook representa o domínio em Java. Cada parte do sistema acrescenta suas classes aqui depois de modelada. O [diagrama de entidade-relacionamento](entity-relationship.md) mostra como os mesmos dados ficam no banco.

## Catálogo (RF04, RF05 e RF06)

```mermaid
classDiagram
    direction LR

    class Livro {
        -Long id
        -String titulo
        -String autor
        -String editora
        -int anoPublicacao
        -String isbn
        -String sinopse
        -String capaUrl
        -String categoria
        -List~Exemplar~ exemplares
        +adicionarExemplar(Exemplar exemplar) void
        +contarExemplares() int
        +contarExemplaresDisponiveis() int
    }

    class Exemplar {
        -Long id
        -String codigo
        -SituacaoExemplar situacao
        -Livro livro
        +emprestar() void
        +devolver() void
        +estaDisponivel() boolean
    }

    class SituacaoExemplar {
        <<enumeration>>
        DISPONIVEL
        EMPRESTADO
    }

    class ExemplarIndisponivelException
    class ExemplarJaDisponivelException

    Livro "1" -- "0..*" Exemplar : possui
    Exemplar --> SituacaoExemplar : situacao
    Exemplar ..> ExemplarIndisponivelException : emprestar() lança
    Exemplar ..> ExemplarJaDisponivelException : devolver() lança
    RuntimeException <|-- ExemplarIndisponivelException
    RuntimeException <|-- ExemplarJaDisponivelException
```

Os getters e os construtores foram omitidos para deixar o diagrama legível.

### Como ler

- **`Livro`** representa a obra. A lista `exemplares` guarda as cópias físicas desse livro. Ela pode estar vazia, porque o livro pode ser cadastrado antes das cópias (multiplicidade `0..*`).
- **`Exemplar`** representa uma cópia física. O atributo `livro` aponta para a obra da cópia, então a associação é bidirecional: do livro chegamos aos exemplares e do exemplar chegamos ao livro.
- **`adicionarExemplar(Exemplar exemplar)`** coloca o exemplar na lista e também faz o exemplar apontar para este livro. Assim, os dois lados da associação nunca ficam diferentes.
- **`contarExemplares()`** e **`contarExemplaresDisponiveis()`** calculam a quantidade pedida no RF04 percorrendo a lista. Por isso, a quantidade não é um atributo. Com a lista vazia, os dois devolvem 0.
- **`emprestar()`** muda a situação para `EMPRESTADO`. Se o exemplar já estiver emprestado, lança `ExemplarIndisponivelException`.
- **`devolver()`** muda a situação para `DISPONIVEL`. Se o exemplar já estiver disponível, lança `ExemplarJaDisponivelException`.
- **`situacao` não tem setter.** A situação só muda pelos métodos `emprestar()` e `devolver()`, que aplicam a regra do RF05.
- **As duas exceções** estendem `RuntimeException` e não obrigam quem chama o método a usar `try/catch`. A camada que recebe a requisição do Postman vai tratá-las e devolver uma mensagem de erro.

### Por que duas exceções

Cada exceção diz pelo nome qual regra foi quebrada:

- `ExemplarIndisponivelException`: tentaram emprestar um exemplar que já está emprestado.
- `ExemplarJaDisponivelException`: tentaram devolver um exemplar que não estava emprestado.

Avaliamos três alternativas:

- **Reaproveitar `ExemplarIndisponivelException` em `devolver()`.** O nome ficaria errado, porque na devolução o problema é o exemplar já estar disponível.
- **Trocar as duas por uma exceção genérica**, como `SituacaoExemplarInvalidaException`. Haveria uma classe a menos, mas o nome deixaria de dizer qual regra falhou, e seria preciso renomear uma classe já aprovada.
- **Usar `IllegalStateException`, do próprio Java.** Funcionaria, mas não mostraria a criação de exceções do domínio, que é parte do conceito da unidade 10.

O custo da escolha é uma classe a mais, pequena e sem lógica.

## Conceitos de POO

A tabela segue os [conceitos de POO exigidos](../requirements.md#conceitos-de-poo-exigidos).

### Cobertos pelo catálogo

| Unidade | Conceito | Onde aparece |
| --- | --- | --- |
| 01 e 02 | Classes, objetos, atributos, métodos, abstração e encapsulamento | `Livro` e `Exemplar` têm atributos privados. A situação do exemplar só muda por `emprestar()` e `devolver()`, nunca por um setter livre |
| 05 | Passagem de parâmetros | `adicionarExemplar(Exemplar exemplar)` recebe uma referência ao objeto e altera esse mesmo exemplar, ligando-o ao livro |
| 06 | Associação de objetos | Associação bidirecional entre `Livro` e `Exemplar` |
| 08 | Collections | `List<Exemplar>` em `Livro`, implementada com `ArrayList` |
| 10 | Tratamento de exceções | `ExemplarIndisponivelException`, lançada por `emprestar()`, e `ExemplarJaDisponivelException`, lançada por `devolver()` |

### Previstos para outras partes

| Unidade | Conceito | Onde deve entrar |
| --- | --- | --- |
| 03 | `StringBuilder` e `StringBuffer` | Montagem dos relatórios (RF13) |
| 04 | Vetores e matrizes | Relatórios (RF13), como contagens por mês ou por categoria |
| 07 e 09 | Herança, interfaces e polimorfismo | `Usuario` com `Leitor` e `Administrador` (RF03), ou uma interface `Notificacao` com envio por e-mail e por painel (RF12) |
| 08 | Fila (`Queue` com `LinkedList`) | Fila de reservas (RF08). Ela precisa ser FIFO: quem reservou primeiro recebe o exemplar primeiro |
| 08 | Pilha | Histórico de locações (RF02), mostrando as mais recentes primeiro |
| 08 | Conjuntos | Impedir que o mesmo usuário reserve o mesmo livro duas vezes (RF08) |
| 08 | `HashMap` | Relatórios (RF13), como a contagem de locações por livro |
| 11 | Threads | Envio de notificações (RF12) sem travar a requisição |

Uma alternativa já cobriria herança no catálogo: tornar `Exemplar` abstrato, com `ExemplarFisico` e `ExemplarDigital`. Ela fica de fora por enquanto porque os exemplares digitais ainda são uma questão em aberto e o RF05 fala só de cópias físicas.
