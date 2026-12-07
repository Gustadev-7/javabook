# Diagrama de classes

O diagrama mostra os objetos principais do JavaBook. O [diagrama entidade-relacionamento](entity-relationship.md) detalha os campos que serão gravados no banco. Aqui estão os atributos e métodos que ajudam a explicar o fluxo.

```mermaid
classDiagram
    direction TB

    class Livro {
        -String titulo
        -String isbn
        +contarExemplares() int
        +contarExemplaresDisponiveis() int
    }

    class Exemplar {
        -String codigo
        -SituacaoExemplar situacao
        +emprestar() void
        +emprestarReservado() void
        +devolver() void
        +reservar() void
        +tituloDoLivro() String
        +idDoLivro() Long
    }

    class Usuario {
        -String nome
        -String email
        -String senhaHash
        -PapelUsuario papel
        -String tokenHash
        -Instant tokenExpiraEm
        ~registrarToken(String tokenHash, Instant expiraEm) void
        ~atualizarPerfil(String nome, String email) void
    }

    class UsuarioController {
        +consultarPerfil(String autorizacao) DadosUsuario
        +atualizarPerfil(String autorizacao, DadosPerfil dados) DadosUsuario
    }

    class AcessoUsuario {
        +autenticar(String autorizacao) Usuario
        +exigirAdministrador(String autorizacao) void
        +exigirEquipe(String autorizacao) void
        ~calcularHashDoToken(String token) String
    }

    class LivroController {
        +cadastrar(String autorizacao, DadosLivro dados) Livro
    }

    class ExemplarController {
        +cadastrar(Long livroId, String autorizacao, DadosExemplar dados) Exemplar
    }

    class UsuarioRepository {
        <<interface>>
        +findByTokenHashAndTokenExpiraEmAfter(String tokenHash, Instant agora) Optional~Usuario~
    }

    class Emprestimo {
        -Usuario usuario
        -Exemplar exemplar
        -LocalDate dataRetirada
        -LocalDate dataPrevistaDevolucao
        -LocalDate dataDevolucao
        -BigDecimal valorMulta
        ~registrarDevolucao(LocalDate dataDevolucao) void
        ~renovar(int dias) void
    }

    class EmprestimoRepository {
        <<interface>>
        +buscarLivroId(Long id) Optional~Long~
        +buscarLivroIdDoUsuario(Long id, Long usuarioId) Optional~Long~
    }

    class Reserva {
        -Usuario usuario
        -Livro livro
        -Exemplar exemplar
        -LocalDateTime feitaEm
        -SituacaoReserva situacao
        ~separarExemplar(Exemplar exemplar) void
        ~atender() void
    }

    class Circulacao {
        +registrarRetirada(Long usuarioId, String codigoExemplar) Emprestimo
        +entrarNaFila(Long livroId, Usuario leitor) Reserva
        +renovar(Long emprestimoId, Long usuarioId) Emprestimo
        +listarHistorico(Long usuarioId) List~Emprestimo~
        +registrarDevolucao(Long emprestimoId) Emprestimo
    }

    class EmprestimoController {
        +registrarRetirada(String autorizacao, DadosRetirada dados) RetiradaRegistrada
        +registrarDevolucao(String autorizacao, Long emprestimoId) DevolucaoRegistrada
        +renovar(String autorizacao, Long emprestimoId) ResumoEmprestimo
        +consultarHistorico(String autorizacao) List~ResumoEmprestimo~
    }

    class ReservaController {
        +reservar(String autorizacao, Long livroId) ReservaRegistrada
    }

    class Aviso {
        +Tipo tipo
        +String tituloLivro
        +String codigoExemplar
        +LocalDate dataPrevistaDevolucao
        +String mensagem
    }

    class Avisos {
        +atualizar() void
        +listarPara(Long usuarioId) List~Aviso~
    }

    class AvisoController {
        +consultar(String autorizacao) List~Aviso~
    }

    class Relatorios {
        +gerar(LocalDate inicio, LocalDate fim) RelatorioGerencial
    }

    class RelatorioController {
        +consultar(String autorizacao, LocalDate inicio, LocalDate fim) RelatorioGerencial
    }

    class RelatorioGerencial {
        +LocalDate inicio
        +LocalDate fim
        +List~LivroEmprestado~ livrosMaisEmprestados
        +int usuariosAtivos
        +Inadimplencia inadimplencia
        +List~MovimentoMensal~ movimentacao
    }

    UsuarioController ..> AcessoUsuario : autentica perfil
    LivroController ..> AcessoUsuario : exige administrador
    ExemplarController ..> AcessoUsuario : exige administrador
    EmprestimoController ..> AcessoUsuario : exige operador ou administrador
    EmprestimoController ..> Circulacao : registra retirada e devolucao
    Circulacao ..> EmprestimoRepository : busca emprestimo
    ReservaController ..> Circulacao : insere na fila
    AvisoController ..> AcessoUsuario : identifica a conta
    AvisoController ..> Avisos : consulta a lista
    Avisos ..> EmprestimoRepository : consulta emprestimos abertos
    Avisos ..> Reserva : consulta copias separadas
    Avisos ..> Aviso : prepara a lista
    RelatorioController ..> AcessoUsuario : exige administrador
    RelatorioController ..> Relatorios : gera resumo
    Relatorios ..> EmprestimoRepository : consulta movimentacao e atrasos
    Relatorios ..> RelatorioGerencial : monta a resposta
    AcessoUsuario ..> UsuarioRepository : consulta token vigente
    UsuarioRepository ..> Usuario : busca conta
    Livro "1" -- "0..*" Exemplar : possui
    Usuario "1" -- "0..*" Emprestimo : realiza
    Exemplar "1" -- "0..*" Emprestimo : tem historico
    Usuario "1" -- "0..*" Reserva : solicita
    Livro "1" -- "0..*" Reserva : recebe
    Exemplar "0..1" -- "0..*" Reserva : atende
    Circulacao ..> Emprestimo : coordena
    Circulacao ..> Reserva : coordena
```

## O que cada classe faz

| Classe | Responsabilidade |
| --- | --- |
| `Livro` | Guarda os dados do catálogo e conta suas cópias. Uma cópia é vinculada a um único livro no cadastro, com um código único. |
| `Exemplar` | Representa uma cópia física. Sua situação muda conforme a circulação. Os estados são disponível, emprestado e reservado para retirada. |
| `Usuario` | Representa a conta, o perfil e o papel. A própria conta guarda o hash do token ativo e o vencimento. Um novo login substitui esses valores. |
| `UsuarioController` | Usa o token para identificar a conta que pode consultar ou alterar seu próprio nome e e-mail. |
| `AcessoUsuario` | Identifica a conta pelo token e confere o papel exigido por cada operação. |
| `UsuarioRepository` | Busca a conta cujo hash do token corresponde ao recebido e cujo vencimento ainda está no futuro. |
| `Emprestimo` | Registra quem retirou qual cópia e em que datas. Começa na retirada e termina na devolução. |
| `EmprestimoController` | Recebe pedidos de retirada e devolução da equipe e usa o token do leitor para o histórico e a renovação. |
| `Reserva` | Registra quem está esperando pelo livro. Passa a apontar para uma cópia específica quando ela é separada. |
| `ReservaController` | Identifica o leitor e registra a entrada na fila do livro indicado na rota. |
| `Avisos` | Prepara periodicamente os avisos de cada conta a partir dos empréstimos e reservas. |
| `AvisoController` | Identifica a conta pelo token e devolve os avisos preparados. |
| `Relatorios` | Calcula ranking, leitores ativos, inadimplência e movimentação com base nas datas dos empréstimos. |
| `Circulacao` | Coordena as regras que envolvem vários objetos. Por exemplo, registra uma devolução e separa a cópia para o próximo leitor da fila na mesma operação. |

Quando a cópia está separada, só o leitor indicado pela reserva pode retirá-la. Uma renovação exige um empréstimo em andamento e um livro sem reservas pendentes. A fila segue a ordem dos pedidos, com o identificador da reserva como desempate.

## Exemplo de circulação

1. Ana retira a última cópia de *Dom Casmurro*. O sistema cria um `Emprestimo`.
2. Bruno e Carla pedem o livro, nessa ordem. O sistema cria uma `Reserva` para cada um.
3. Ana tenta renovar. A `Circulacao` encontra reservas pendentes e recusa a renovação.
4. Ana devolve. A `Circulacao` registra a devolução e separa a cópia para Bruno. A reserva da Carla continua na fila.
5. Bruno retira a cópia. O sistema atende a reserva dele e abre um novo empréstimo.

## Multas, avisos e relatórios

- **Multa.** O empréstimo guarda o valor calculado na devolução. A multa é de R$ 1,00 por dia de atraso.
- **Avisos.** O Spring agenda a geração de avisos em segundo plano. O Postman consulta o resultado como painel, usando o token do leitor.
- **Relatórios.** O administrador consulta o ranking de livros, leitores ativos, empréstimos em atraso, multas registradas e movimentação mensal.

As [questões em aberto](../requirements.md#questões-para-discutir) incluem prazos, envio e acervo digital. O [guia de Livro e Exemplar](../guides/livro-e-exemplar.md) detalha o primeiro recorte do catálogo.

## Conceitos de POO

A tabela segue os [conceitos de POO exigidos](../requirements.md#conceitos-de-poo-exigidos).

### Previstos no catálogo

| Unidade | Conceito | Onde aparece |
| --- | --- | --- |
| 01 e 02 | Classes, objetos, atributos, métodos, abstração e encapsulamento | `Livro` e `Exemplar` têm atributos privados. A situação do exemplar muda pelos métodos de circulação |
| 05 | Passagem de parâmetros | `adicionarExemplar(Exemplar exemplar)` recebe uma referência ao objeto e altera esse mesmo exemplar, ligando-o ao livro |
| 06 | Associação de objetos | Associação bidirecional entre `Livro` e `Exemplar` |
| 08 | Collections | `List<Exemplar>` em `Livro`, implementada com `ArrayList` |
| 10 | Tratamento de exceções | `ExemplarIndisponivelException`, lançada por `emprestar()`, e `ExemplarNaoEmprestadoException`, lançada por `devolver()` |

### Previstos para outras partes

| Unidade | Conceito | Onde deve entrar |
| --- | --- | --- |
| 03 | `StringBuilder` e `StringBuffer` | Montagem dos relatórios (RF13) |
| 04 | Vetores e matrizes | `Relatorios` usa uma matriz por ano com uma linha por mês e duas colunas, retiradas e devoluções |
| 07 e 09 | Herança, interfaces e polimorfismo | As exceções do catálogo já propõem herança. Interfaces e polimorfismo ainda precisam de um exemplo no código |
| 08 | Fila (`Queue` com `LinkedList`) | A ordem das reservas vem do banco e pode ser representada em uma fila Java durante o processamento (RF08) |
| 08 | Pilha | `Circulacao.listarHistorico()` usa `ArrayDeque` para colocar o empréstimo mais recente no topo |
| 08 | Conjuntos | Impedir que o mesmo usuário reserve o mesmo livro duas vezes (RF08) |
| 08 | `HashMap` | `Relatorios` agrupa o número de retiradas pelo ID do livro |
| 11 | Threads | O agendador do Spring executa `Avisos.atualizar()` fora da thread que responde ao Postman (RF12) |

Uma alternativa já cobriria herança no catálogo: tornar `Exemplar` abstrato, com `ExemplarFisico` e `ExemplarDigital`. Ela fica de fora por enquanto porque os exemplares digitais ainda são uma questão em aberto e o RF05 fala só de cópias físicas.
