# Visão geral do sistema

## Pergunta

Como o JavaBook funciona de ponta a ponta, e como explicamos cada parte na apresentação?

Este guia junta tudo num lugar só: as camadas do código, o caminho de uma requisição, cada parte do sistema, as rotas, os conceitos de POO e as perguntas que o professor pode fazer. Os guias específicos continuam valendo para os detalhes de cada assunto. Eles estão no [índice](README.md).

## 1. O sistema em uma página

O JavaBook é uma **API REST**: não tem telas. Quem usa o sistema é o **Postman**, que envia pedidos HTTP e recebe respostas em JSON.

```mermaid
flowchart LR
    P[Postman] -- "pedido HTTP + JSON" --> S[Aplicação Spring Boot]
    S -- "resposta JSON + código HTTP" --> P
    S -- "JPA / Hibernate" --> B[(Banco H2<br/>arquivo data/javabook)]
```

| Peça | Papel |
| --- | --- |
| **Java 21** | Linguagem do sistema e das regras da biblioteca |
| **Spring Boot** | Sobe o servidor web, recebe os pedidos HTTP e liga as classes entre si |
| **JPA e Hibernate** | Transformam objetos Java em linhas de tabela e vice-versa |
| **H2** | Banco de dados que fica num arquivo dentro do projeto (`data/javabook`). Cada aluno tem o seu, e ele não vai para o Git |
| **Maven Wrapper** (`mvnw`) | Baixa as bibliotecas, compila e roda os testes com a mesma versão do Maven para os dois alunos |
| **Postman** | Envia os pedidos e mostra as respostas. A coleção pronta fica em [`postman.json`](../../postman.json) |

O código fica em `src/main/java/javabook`, dividido em pacotes por assunto:

| Pacote | Assunto | Requisitos |
| --- | --- | --- |
| `javabook` (raiz) | Classe que inicia a aplicação e rota de status | — |
| `javabook.usuarios` | Cadastro, login, perfil e permissões | RF01, RF02, RF03 |
| `javabook.catalogo` | Livros e exemplares | RF04, RF05, RF06 |
| `javabook.circulacao` | Empréstimo, devolução, multa, reserva, renovação e histórico | RF02, RF07 a RF11 |
| `javabook.avisos` | Avisos automáticos para o leitor | RF12 |
| `javabook.relatorios` | Relatórios para o administrador | RF13 |

## 2. As camadas do código

Quase toda parte do sistema segue o mesmo desenho, com quatro tipos de classe. Cada uma tem uma responsabilidade:

| Camada | O que faz | Exemplo no JavaBook |
| --- | --- | --- |
| **Controller** | Recebe o pedido HTTP, confere o token e devolve a resposta. Não guarda regra de negócio | [`EmprestimoController`](../../src/main/java/javabook/circulacao/EmprestimoController.java) |
| **Serviço** (classe de regra) | Aplica as regras que envolvem várias entidades, como prazo, fila e bloqueio | [`Circulacao`](../../src/main/java/javabook/circulacao/Circulacao.java) |
| **Entidade** | Objeto que vira linha de tabela. Guarda os dados e as regras do próprio objeto | [`Exemplar`](../../src/main/java/javabook/catalogo/Exemplar.java), [`Emprestimo`](../../src/main/java/javabook/circulacao/Emprestimo.java) |
| **Repositório** | Busca e grava entidades no banco | [`EmprestimoRepository`](../../src/main/java/javabook/circulacao/EmprestimoRepository.java) |

Partes simples, como o catálogo, não têm serviço: o controller conversa direto com o repositório. A circulação tem um serviço porque cada operação mexe em várias entidades ao mesmo tempo.

## 3. O caminho de uma requisição: registrar um empréstimo

Seguir um pedido do começo ao fim é o melhor jeito de entender o sistema. Este é o caminho de `POST /emprestimos`, quando um operador registra que um leitor levou uma cópia.

```mermaid
sequenceDiagram
    participant P as Postman
    participant C as EmprestimoController
    participant A as AcessoUsuario
    participant S as Circulacao
    participant R as Repositórios
    participant B as Banco H2

    P->>C: POST /emprestimos<br/>Authorization: Bearer token<br/>{ usuarioId, codigoExemplar }
    C->>A: exigirEquipe(token)
    A->>R: busca o usuário pelo hash do token
    A-->>C: ok (OPERADOR ou ADMIN), ou 401 / 403
    C->>S: registrarRetirada(usuarioId, codigo)
    S->>R: busca o leitor, o livro (com bloqueio) e o exemplar
    S->>S: exemplar.emprestar()<br/>situação vira EMPRESTADO
    S->>R: save(new Emprestimo(...))
    S-->>C: empréstimo criado
    Note over S,B: fim da transação: o Hibernate grava o<br/>empréstimo e a nova situação do exemplar juntos
    C-->>P: 201 Created + JSON do empréstimo
```

Passo a passo:

1. **O Spring recebe o pedido** e procura o método marcado com `@PostMapping` dentro do controller com `@RequestMapping("/emprestimos")`. Ele converte o JSON do corpo no record `DadosRetirada` sozinho ([EmprestimoController.java:37](../../src/main/java/javabook/circulacao/EmprestimoController.java#L37)).
2. **O controller confere quem está pedindo** com `acesso.exigirEquipe(autorizacao)`. Sem token válido, responde 401. Com token de leitor, responde 403 ([AcessoUsuario.java:62](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L62)).
3. **O serviço aplica as regras** em `registrarRetirada` ([Circulacao.java:82](../../src/main/java/javabook/circulacao/Circulacao.java#L82)): confere se o usuário existe e é leitor, bloqueia o livro, encontra o exemplar e chama `exemplar.emprestar()`.
4. **A entidade protege a própria regra.** `emprestar()` só funciona se a cópia estiver disponível. Se não estiver, lança `ExemplarIndisponivelException` ([Exemplar.java:67](../../src/main/java/javabook/catalogo/Exemplar.java#L67)). O serviço captura essa exceção e a transforma num 409 (conflito).
5. **O repositório grava** o novo `Emprestimo`, com prazo de 7 dias.
6. **A transação termina.** Por causa do `@Transactional`, o empréstimo novo e a mudança na situação do exemplar são gravados **juntos**: ou os dois, ou nenhum.
7. **O controller monta a resposta** com o record `RetiradaRegistrada`, e o Spring o converte em JSON com o código 201.

As outras rotas seguem o mesmo roteiro, com menos ou mais passos.

## 4. Spring Boot e JPA sem mistério

### Anotações que aparecem no código

| Anotação | Onde aparece | O que faz |
| --- | --- | --- |
| `@SpringBootApplication` | `JavaBookApplication` | Marca a classe que inicia tudo. O Spring procura as outras classes a partir do pacote dela |
| `@EnableScheduling` | `JavaBookApplication` | Liga as tarefas agendadas, usadas nos avisos |
| `@RestController` | Controllers | Diz que a classe recebe pedidos HTTP e devolve JSON |
| `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping` | Controllers | Ligam um endereço e um método HTTP a um método Java |
| `@RequestBody` | Parâmetros dos controllers | Converte o JSON do corpo do pedido num objeto Java |
| `@RequestHeader` | Parâmetros dos controllers | Lê um cabeçalho, como o `Authorization` com o token |
| `@PathVariable`, `@RequestParam` | Parâmetros dos controllers | Leem partes do endereço, como o `{id}` em `/emprestimos/{id}` e o `?titulo=` da busca |
| `@ResponseStatus` | Controllers | Define o código de sucesso, como 201 Created |
| `@Service` | `AcessoUsuario`, `Circulacao`, `Avisos`, `Relatorios` | Marca uma classe de regra que o Spring cria e entrega para quem precisar |
| `@Entity`, `@Table` | Entidades | Dizem que a classe vira uma tabela no banco |
| `@Id`, `@GeneratedValue` | Entidades | Marcam a chave primária, gerada pelo banco |
| `@Column` | Entidades | Ajusta a coluna: nome, se pode ser vazia, se o valor não pode repetir |
| `@Enumerated(EnumType.STRING)` | Entidades | Grava o nome do valor do enum, como `DISPONIVEL`, em vez de um número |
| `@ManyToOne`, `@OneToMany`, `@JoinColumn` | Entidades | Mapeiam as associações entre objetos como chaves estrangeiras |
| `@Transactional` | Serviços e alguns controllers | Agrupa tudo o que o método faz no banco numa transação só |
| `@Lock` | `LivroRepository` | Bloqueia a linha do livro enquanto uma operação de circulação está em andamento |
| `@Scheduled` | `Avisos` | Faz o Spring rodar o método sozinho, de tempos em tempos |

### Injeção de dependência

Nenhuma classe do sistema faz `new EmprestimoRepository()` ou `new Circulacao()`. Em vez disso, cada classe **pede o que precisa no construtor**, e o Spring entrega pronto:

```java
public EmprestimoController(AcessoUsuario acesso, Circulacao circulacao) {
    this.acesso = acesso;
    this.circulacao = circulacao;
}
```

Quando a aplicação sobe, o Spring cria um objeto de cada classe marcada (`@Service`, `@RestController`, repositórios) e passa esses objetos para os construtores que pedem. Isso se chama **injeção de dependência**. A vantagem: as classes não precisam saber como as outras são criadas.

### Repositórios: consultas pelo nome do método

Os repositórios são **interfaces sem implementação**. Elas estendem `JpaRepository`, que já traz `save`, `findById`, `findAll` e outros. Para consultas específicas, basta escrever o nome do método seguindo um padrão, e o Spring Data monta a consulta sozinho:

| Método | Consulta que o Spring gera |
| --- | --- |
| `findByTituloContainingIgnoreCase(titulo)` | Livros cujo título contém o texto, sem diferenciar maiúsculas |
| `existsByIsbn(isbn)` | Existe algum livro com esse ISBN? |
| `findByEmail(email)` | O usuário com esse e-mail, se existir |
| `findFirstByLivroIdAndSituacaoOrderByFeitaEmAscIdAsc(...)` | A reserva mais antiga em espera para um livro |

Quando o nome ficaria grande demais, o código usa `@Query` com a consulta escrita em JPQL, como em [EmprestimoRepository.java:37](../../src/main/java/javabook/circulacao/EmprestimoRepository.java#L37).

### Dirty checking: por que não existe `save()` na atualização

Em `PUT /usuarios/me`, o método chama `usuario.atualizarPerfil(nome, email)` e não chama nenhum `save()`. Mesmo assim, os dados vão para o banco.

O motivo é o `@Transactional`. Durante a transação, o Hibernate **acompanha** os objetos que ele mesmo buscou no banco. No fim do método, compara cada objeto com o que estava no banco. Se algo mudou, ele gera o `UPDATE` sozinho. O objeto "sujo", diferente do banco, é salvo automaticamente. Isso se chama **dirty checking**.

O mesmo acontece na devolução e na renovação: `Circulacao.registrarDevolucao()` muda o empréstimo, o exemplar e a reserva sem chamar `save()`.

O `save()` só é necessário para objetos **novos**, criados com `new`, que o Hibernate ainda não conhece.

### Transação

Uma transação agrupa várias mudanças no banco como se fossem uma só: ou todas são gravadas, ou nenhuma. Na devolução, por exemplo, três coisas mudam: o empréstimo ganha a data de devolução e a multa, o exemplar volta a ficar disponível (ou reservado), e a primeira reserva da fila recebe a cópia. Se der erro no meio, nada fica pela metade.

## 5. Cada parte do sistema

### 5.1 Usuários, login e permissões (RF01, RF02, RF03)

**Arquivos:** [`Usuario`](../../src/main/java/javabook/usuarios/Usuario.java), [`PapelUsuario`](../../src/main/java/javabook/usuarios/PapelUsuario.java), [`AcessoUsuario`](../../src/main/java/javabook/usuarios/AcessoUsuario.java), [`UsuarioController`](../../src/main/java/javabook/usuarios/UsuarioController.java), [`UsuarioRepository`](../../src/main/java/javabook/usuarios/UsuarioRepository.java).

**Cadastro.** `POST /usuarios` recebe nome, e-mail e senha. A senha precisa ter pelo menos 8 caracteres. O e-mail é guardado em minúsculas e não pode repetir. Todo cadastro público cria uma conta **LEITOR**.

**Senha guardada como hash.** A senha passa pelo **BCrypt**, que a embaralha de um jeito que não dá para desfazer. No login, o BCrypt embaralha a senha digitada e compara com o hash guardado. Assim, nem quem tem acesso ao banco descobre as senhas.

**Login e token.** `POST /usuarios/login` confere a senha e sorteia um **token** aleatório, válido por **24 horas**. O Postman recebe o token, e o banco guarda só o hash dele (SHA-256), pelo mesmo motivo da senha. Um login novo substitui o token anterior.

**Usando o token.** Nas rotas protegidas, o Postman envia `Authorization: Bearer <token>`. O método `autenticar()` calcula o hash do token recebido e procura o usuário com esse hash e vencimento no futuro ([AcessoUsuario.java:30](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L30)).

**Papéis (RF03).** O enum `PapelUsuario` tem três valores:

| Papel | Pode |
| --- | --- |
| `LEITOR` | Consultar e atualizar o próprio perfil, reservar, renovar, ver histórico e avisos |
| `OPERADOR` | Registrar retiradas e devoluções |
| `ADMIN` | Tudo do operador, mais cadastrar livros e exemplares e ver relatórios |

Não existe rota para promover uma conta. Para a demonstração, a dupla promove uma conta direto no banco, pelo console do H2. O passo a passo está no [guia de autenticação](autenticacao-e-permissoes.md).

**401 e 403.** São duas checagens diferentes:

| Código | Nome | Quando acontece |
| --- | --- | --- |
| **401** | Falha de **autenticação** | O sistema não sabe quem você é: token ausente, errado ou vencido |
| **403** | Falha de **autorização** | O sistema sabe quem você é, mas o seu papel não permite a operação |

**Perfil (RF02).** `GET /usuarios/me` mostra os dados da conta do token, nunca a senha. `PUT /usuarios/me` troca nome e e-mail, com as mesmas validações do cadastro. O endereço do RF02 ficou de fora porque, por enquanto, não há entrega.

### 5.2 Catálogo (RF04, RF05, RF06)

**Arquivos:** [`Livro`](../../src/main/java/javabook/catalogo/Livro.java), [`Exemplar`](../../src/main/java/javabook/catalogo/Exemplar.java), [`SituacaoExemplar`](../../src/main/java/javabook/catalogo/SituacaoExemplar.java), as duas exceções, [`LivroController`](../../src/main/java/javabook/catalogo/LivroController.java), [`ExemplarController`](../../src/main/java/javabook/catalogo/ExemplarController.java) e os repositórios.

**Livro e Exemplar.** O **livro** é a obra: título, autor, editora, ano, ISBN, sinopse, capa e categoria. O **exemplar** é a cópia física, com código próprio (como `JB-0001`) e situação própria. Um livro tem zero ou mais exemplares. A explicação completa está no guia [Livro e Exemplar](livro-e-exemplar.md).

**Associação nos dois sentidos.** `Livro` tem uma `List<Exemplar>` (`@OneToMany`), e `Exemplar` aponta para o seu `Livro` (`@ManyToOne`). No banco, isso vira a coluna `livro_id` na tabela `exemplar`. O método `adicionarExemplar()` liga os dois lados de uma vez ([Livro.java:114](../../src/main/java/javabook/catalogo/Livro.java#L114)).

**Quantidade calculada.** A quantidade de exemplares do RF04 não é guardada. `contarExemplares()` e `contarExemplaresDisponiveis()` percorrem a lista e contam.

**Situação do exemplar (RF05).** Não existe `setSituacao()`. A situação só muda por métodos que conferem a regra antes:

```mermaid
stateDiagram-v2
    [*] --> DISPONIVEL: cadastro
    DISPONIVEL --> EMPRESTADO: emprestar()
    EMPRESTADO --> DISPONIVEL: devolver(), sem fila
    EMPRESTADO --> RESERVADO: devolver(), com fila,<br/>e depois reservar()
    RESERVADO --> EMPRESTADO: emprestarReservado(),<br/>só para o leitor da vez
```

Se alguém tentar uma mudança proibida, a entidade lança uma exceção: `ExemplarIndisponivelException` ao emprestar uma cópia que não está disponível, e `ExemplarNaoEmprestadoException` ao devolver uma cópia que não estava emprestada.

**Busca (RF06).** `GET /livros?titulo=casmurro` encontra livros cujo título **contém** o texto, sem diferenciar maiúsculas de minúsculas. A busca é pública.

**Permissões.** Cadastrar livro ou exemplar exige `ADMIN`. Consultar é livre.

### 5.3 Circulação: empréstimo, devolução e multa (RF07, RF10, RF11)

**Arquivos:** [`Circulacao`](../../src/main/java/javabook/circulacao/Circulacao.java), [`Emprestimo`](../../src/main/java/javabook/circulacao/Emprestimo.java), [`EmprestimoController`](../../src/main/java/javabook/circulacao/EmprestimoController.java), [`EmprestimoRepository`](../../src/main/java/javabook/circulacao/EmprestimoRepository.java).

**Empréstimo (RF07).** Um operador ou administrador registra a retirada presencial, informando o ID do leitor e o código da cópia. O prazo é de **7 dias corridos**. O caminho completo está na seção 3.

**Empréstimo é sempre de uma cópia.** `Emprestimo` aponta para um `Exemplar`, não para um `Livro`, porque a biblioteca entrega uma cópia específica e precisa saber qual voltou.

**Devolução (RF10).** `POST /emprestimos/{id}/devolucao`, também feita pela equipe:
1. Bloqueia o livro.
2. Confere se o empréstimo ainda não foi devolvido.
3. Chama `exemplar.devolver()`, e a cópia volta a ficar disponível.
4. Se houver alguém na fila de reservas, a cópia é separada para a primeira pessoa (seção 5.4).
5. Registra a data de devolução e calcula a multa.

**Multa (RF11).** O empréstimo é gratuito. Depois do vencimento, a multa é de **R$ 1,00 por dia corrido de atraso**, calculada em `registrarDevolucao()` ([Emprestimo.java:76](../../src/main/java/javabook/circulacao/Emprestimo.java#L76)). Se a devolução for no prazo, a multa é zero. O valor usa `BigDecimal`, o tipo certo para dinheiro em Java, porque `double` tem erros de arredondamento.

**Bloqueio do livro.** Toda operação de circulação começa com `bloquearLivro()`, que busca o livro com `@Lock(PESSIMISTIC_WRITE)` ([LivroRepository.java:27](../../src/main/java/javabook/catalogo/LivroRepository.java#L27)). Enquanto uma operação estiver em andamento, outra operação sobre o mesmo livro espera a primeira terminar. Isso evita, por exemplo, que dois operadores emprestem a mesma cópia ao mesmo tempo.

### 5.4 Reservas, renovação e histórico (RF08, RF09, RF02)

**Arquivos:** [`Reserva`](../../src/main/java/javabook/circulacao/Reserva.java), [`SituacaoReserva`](../../src/main/java/javabook/circulacao/SituacaoReserva.java), [`ReservaController`](../../src/main/java/javabook/circulacao/ReservaController.java), [`ReservaRepository`](../../src/main/java/javabook/circulacao/ReservaRepository.java) e os métodos de `Circulacao`.

**Entrar na fila (RF08).** `POST /livros/{livroId}/reservas`, feito pelo próprio leitor. Regras ([Circulacao.java:57](../../src/main/java/javabook/circulacao/Circulacao.java#L57)):
- só contas `LEITOR` entram na fila;
- o livro precisa ter cópias, e **nenhuma** disponível. Se houver cópia livre, basta emprestar;
- cada leitor pode ter só **uma** reserva pendente por livro.

**Reserva é sempre de um livro.** `Reserva` aponta para o `Livro`, porque quem reserva aceita qualquer cópia. A cópia só é escolhida quando uma fica livre.

**A fila (FIFO).** A ordem é de chegada: quem reservou primeiro recebe primeiro. Na devolução, o sistema busca a reserva **mais antiga** em espera para aquele livro (`findFirstBy...OrderByFeitaEmAsc...`) e separa a cópia para ela.

```mermaid
stateDiagram-v2
    [*] --> AGUARDANDO: leitor entra na fila
    AGUARDANDO --> AGUARDANDO_RETIRADA: uma cópia é devolvida<br/>e separada para ele
    AGUARDANDO_RETIRADA --> ATENDIDA: a equipe registra<br/>a retirada
```

Quando a cópia está separada (situação `RESERVADO`), só o leitor da vez consegue retirá-la. Para qualquer outro, o sistema responde 409, "A cópia foi reservada para outro leitor."

**Renovação (RF09).** `POST /emprestimos/{id}/renovacao`, feita pelo próprio leitor. O empréstimo precisa ser dele e estar em andamento, e o livro **não pode ter reservas pendentes**: se alguém está esperando, o livro precisa voltar. Cada renovação soma 7 dias à data prevista atual.

**Histórico (RF02).** `GET /emprestimos/me` lista os empréstimos do leitor **do mais recente para o mais antigo**. O código usa uma **pilha** para inverter a ordem: o banco devolve do mais antigo para o mais recente, e cada `push` coloca o próximo no topo ([Circulacao.java:177](../../src/main/java/javabook/circulacao/Circulacao.java#L177)).

### 5.5 Avisos (RF12)

**Arquivos:** [`Avisos`](../../src/main/java/javabook/avisos/Avisos.java), [`Aviso`](../../src/main/java/javabook/avisos/Aviso.java), [`AvisoController`](../../src/main/java/javabook/avisos/AvisoController.java).

Os avisos aparecem num **painel**, consultado em `GET /avisos/me`. O enunciado permite "e-mail ou painel".

**Como são gerados.** O método `atualizar()` tem `@Scheduled` e roda sozinho **a cada minuto**, numa thread do agendador do Spring, separada das que atendem o Postman ([Avisos.java:47](../../src/main/java/javabook/avisos/Avisos.java#L47)). A cada execução, ele monta do zero um mapa com os avisos de cada leitor:

| Tipo | Quando aparece |
| --- | --- |
| `EMPRESTIMO_CONFIRMADO` | Para todo empréstimo em andamento |
| `VENCIMENTO_PROXIMO` | Quando faltam 2 dias ou menos para o vencimento |
| `EMPRESTIMO_EM_ATRASO` | A partir do dia seguinte ao vencimento |
| `RESERVA_DISPONIVEL` | Quando uma cópia foi separada para a reserva do leitor |

**Cuidado com threads.** Duas threads usam o mesmo mapa: a do agendador escreve e as dos pedidos leem. Para isso funcionar sem erro, o código monta um mapa **novo** e só no fim o publica no atributo `porUsuario`, que é `volatile`. O `volatile` garante que todas as threads vejam a versão mais recente. As listas publicadas são cópias que não podem ser alteradas (`List.copyOf` e `Map.copyOf`), então ninguém consegue mudá-las enquanto outra thread lê.

### 5.6 Relatórios (RF13)

**Arquivos:** [`Relatorios`](../../src/main/java/javabook/relatorios/Relatorios.java), [`RelatorioGerencial`](../../src/main/java/javabook/relatorios/RelatorioGerencial.java), [`RelatorioController`](../../src/main/java/javabook/relatorios/RelatorioController.java).

`GET /relatorios` é só para `ADMIN`. Sem datas, usa o mês atual. Com `?inicio=2026-12-01&fim=2026-12-31`, usa o período informado. A resposta traz os quatro relatórios pedidos no RF13:

| Relatório | Como é calculado |
| --- | --- |
| **Livros mais alugados** | Um `HashMap` conta as retiradas de cada livro no período. Depois, a lista é ordenada da maior quantidade para a menor |
| **Usuários ativos** | Um `HashSet` guarda o ID de cada leitor que retirou algum livro no período. Como um conjunto não aceita repetição, o tamanho dele é o número de leitores diferentes |
| **Inadimplência** | Lista os empréstimos atrasados hoje, com os dias de atraso, e soma as multas registradas nas devoluções do período |
| **Movimentação do acervo** | Uma **matriz** `long[12][2]` por ano: uma linha por mês e duas colunas, retiradas e devoluções ([Relatorios.java:103](../../src/main/java/javabook/relatorios/Relatorios.java#L103)) |

## 6. Todas as rotas

| Método | Endereço | Quem pode | O que faz | Sucesso |
| --- | --- | --- | --- | --- |
| GET | `/status` | Qualquer um | Confere se a aplicação está no ar | 200 |
| POST | `/usuarios` | Qualquer um | Cadastra uma conta de leitor | 201 |
| POST | `/usuarios/login` | Qualquer um | Confere e-mail e senha e devolve um token | 200 |
| GET | `/usuarios/me` | Logado | Mostra o próprio perfil | 200 |
| PUT | `/usuarios/me` | Logado | Altera o próprio nome e e-mail | 200 |
| POST | `/livros` | ADMIN | Cadastra um livro | 201 |
| GET | `/livros?titulo=...` | Qualquer um | Busca livros pelo título | 200 |
| POST | `/livros/{livroId}/exemplares` | ADMIN | Cadastra uma cópia do livro | 201 |
| GET | `/livros/{livroId}/exemplares` | Qualquer um | Lista as cópias e conta total e disponíveis | 200 |
| POST | `/livros/{livroId}/reservas` | LEITOR | Entra na fila de espera do livro | 201 |
| POST | `/emprestimos` | OPERADOR ou ADMIN | Registra a retirada de uma cópia para um leitor | 201 |
| POST | `/emprestimos/{id}/devolucao` | OPERADOR ou ADMIN | Registra a devolução e calcula a multa | 200 |
| POST | `/emprestimos/{id}/renovacao` | Dono do empréstimo | Adia o vencimento em 7 dias | 200 |
| GET | `/emprestimos/me` | Logado | Histórico de empréstimos, do mais recente ao mais antigo | 200 |
| GET | `/avisos/me` | Logado | Avisos da própria conta | 200 |
| GET | `/relatorios?inicio=...&fim=...` | ADMIN | Os quatro relatórios gerenciais | 200 |

**Códigos de erro usados no sistema:**

| Código | Significado | Exemplo |
| --- | --- | --- |
| 400 | Dados inválidos | Nome vazio, senha curta, datas do relatório invertidas |
| 401 | Não autenticado | Token ausente, errado ou vencido; senha incorreta no login |
| 403 | Sem permissão | Leitor tentando cadastrar livro |
| 404 | Não encontrado | Livro, exemplar ou empréstimo com ID inexistente |
| 409 | Conflito com uma regra | E-mail ou ISBN repetido, cópia já emprestada, reserva duplicada, renovação com fila |

Todas as respostas de erro trazem o campo `message` com o motivo, como "Já existe uma reserva pendente para este livro."

## 7. Conceitos de POO no código

A tabela segue os [conceitos exigidos](../requirements.md#conceitos-de-poo-exigidos). ✅ quer dizer que o conceito está no código. ⚠️ quer dizer que aparece de forma indireta e convém reforçar. ❌ quer dizer que ainda falta.

| Unidade | Conceito | Onde aparece | Situação |
| --- | --- | --- | --- |
| 01 e 02 | Classes, objetos, atributos e métodos | Todas as entidades: `Livro`, `Exemplar`, `Usuario`, `Emprestimo`, `Reserva` | ✅ |
| 01 e 02 | Abstração | Cada classe representa só o que importa para a biblioteca. `Exemplar`, por exemplo, guarda código e situação, e não cor da capa ou número de páginas | ✅ |
| 01 e 02 | Encapsulamento | Atributos `private`. Não há setters livres: a situação do exemplar só muda por `emprestar()`, `devolver()` e `reservar()`, e o perfil só por `atualizarPerfil()`. Métodos internos, como `registrarToken()`, só são visíveis dentro do pacote | ✅ |
| 01 e 02 | Construtores | Cada entidade tem um construtor público para criar objetos novos e um `protected` sem parâmetros, que o JPA usa ao carregar do banco | ✅ |
| 03 | Fundamentos e `String` | Métodos de `String` no tratamento dos dados: `strip()`, `toLowerCase()` e `isBlank()` ([UsuarioController.java:163](../../src/main/java/javabook/usuarios/UsuarioController.java#L163)) e `regionMatches()`, que confere o prefixo `Bearer` do token ([AcessoUsuario.java:33](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L33)) | ✅ |
| 03 | `StringBuilder` e `StringBuffer` | Não são usados | ❌ |
| 04 | Semântica de referência | `adicionarExemplar(exemplar)` recebe a referência ao objeto e o altera: quem chamou vê a mudança. O dirty checking também depende disso: o Hibernate acompanha o próprio objeto que entregou | ✅ |
| 04 | Vetores | `byte[]` com os 32 bytes sorteados do token ([UsuarioController.java:153](../../src/main/java/javabook/usuarios/UsuarioController.java#L153)) | ✅ |
| 04 | Matrizes | `long[12][2]` da movimentação mensal nos relatórios | ✅ |
| 05 | Passagem de parâmetros | Por referência: `adicionarExemplar(Exemplar exemplar)`. Por valor: `renovar(int dias)`, em que alterar `dias` dentro do método não afetaria quem chamou | ✅ |
| 06 | Associação de objetos | `Livro` ↔ `Exemplar` (bidirecional), `Emprestimo` → `Usuario` e `Exemplar`, `Reserva` → `Usuario`, `Livro` e `Exemplar` | ✅ |
| 07 | Herança | As exceções do domínio herdam de `IllegalStateException`. Não existe nenhuma hierarquia entre classes do próprio sistema | ⚠️ |
| 07 | Interfaces | Os repositórios são interfaces que herdam de `JpaRepository`, mas são exigência do Spring. Não existe nenhuma interface do próprio domínio, implementada por classes do sistema | ❌ |
| 08 | `List` e `ArrayList` | A lista de exemplares em `Livro`, e as listas de avisos e de relatórios | ✅ |
| 08 | Pilha | `Deque` com `ArrayDeque` no histórico: `push` coloca o mais recente no topo | ✅ |
| 08 | `HashMap` | Avisos por leitor (`Avisos`) e ranking de livros (`Relatorios`) | ✅ |
| 08 | Conjuntos | `HashSet` com os leitores ativos (`Relatorios`) | ✅ |
| 08 | Fila (`Queue`) | A fila de reservas existe, mas a ordem vem pronta do banco. Nenhuma `Queue` Java é usada | ❌ |
| 09 | Polimorfismo | Não aparece: nenhum método é sobrescrito com comportamentos diferentes em classes do sistema | ❌ |
| 10 | Tratamento de exceções | Exceções próprias (`ExemplarIndisponivelException`, `ExemplarNaoEmprestadoException`), `try/catch` que transforma uma exceção do domínio num erro HTTP ([Circulacao.java:106](../../src/main/java/javabook/circulacao/Circulacao.java#L106)) e `ResponseStatusException` em todos os erros da API | ✅ |
| 11 | Threads | O agendador roda os avisos numa thread separada, com `volatile` e listas que não podem ser alteradas. O bloqueio do livro protege pedidos simultâneos. Não há criação explícita de thread no código | ⚠️ |

**O que ainda falta** (herança e interface próprias, polimorfismo, `Queue` e `StringBuilder`) precisa entrar antes da entrega, num lugar natural do domínio, conforme o [registro de decisões](../decisions.md). Uma ideia que cobriria três conceitos de uma vez: uma interface de aviso com mais de uma implementação (por exemplo, painel e e-mail), usada de forma polimórfica pelos avisos (RF12).

## 8. Perguntas prováveis do professor

**Por que Livro e Exemplar são classes separadas?**
O livro é a obra, com dados iguais para todas as cópias. O exemplar é a cópia física, com código e situação próprios. Se fosse uma classe só, os dados da obra se repetiriam em cada cópia e não daria para saber *qual* cópia está emprestada.

**Por que a quantidade de exemplares não é uma coluna?**
Porque é calculada contando as cópias. Um número guardado à parte poderia ficar diferente das cópias realmente cadastradas.

**Por que a chave estrangeira `livro_id` fica em `exemplar`?**
Uma coluna guarda um valor só. Um exemplar tem um único livro, então cabe numa coluna. Um livro tem vários exemplares, então não caberia. A chave estrangeira fica no lado "muitos".

**Por que a senha e o token são guardados como hash?**
O hash não pode ser desfeito. No login, o sistema embaralha a senha digitada e compara os dois hashes. Se alguém copiar o banco, não descobre as senhas nem consegue usar os tokens.

**Qual a diferença entre 401 e 403?**
401 é falha de autenticação: o sistema não sabe quem você é. 403 é falha de autorização: sabe quem você é, mas o seu papel não permite a operação.

**Como os dados chegam ao banco se o método não chama `save()`?**
Por causa do `@Transactional` e do dirty checking. O Hibernate acompanha os objetos que buscou e, no fim da transação, grava sozinho o que mudou.

**Por que a situação do exemplar não tem setter?**
Encapsulamento. Com um setter, qualquer parte do código poderia emprestar uma cópia já emprestada. Sem ele, a situação só muda por métodos que conferem a regra antes e lançam uma exceção se a mudança for proibida.

**Por que as exceções do exemplar estendem `RuntimeException` (via `IllegalStateException`)?**
Por serem *unchecked*, o Java não obriga quem chama a usar `try/catch`. O serviço captura só onde precisa transformar o erro numa resposta HTTP. Uma exceção *checked* obrigaria todos os métodos do caminho a declarar ou tratar o erro.

**Por que a reserva aponta para o livro e o empréstimo aponta para o exemplar?**
Quem reserva quer a obra e aceita qualquer cópia. Quem retira leva uma cópia específica, e a biblioteca precisa saber qual voltou.

**Como funciona a fila de reservas?**
É FIFO, por ordem de chegada. Na devolução, o sistema busca a reserva mais antiga em espera e separa a cópia para ela. Só esse leitor consegue retirá-la.

**O que acontece se dois operadores emprestarem a mesma cópia ao mesmo tempo?**
As operações de circulação bloqueiam o livro no banco. A segunda espera a primeira terminar e, quando continua, a cópia já está emprestada, então recebe 409.

**Onde o sistema usa threads?**
Os avisos são gerados por uma tarefa agendada, numa thread separada das que atendem o Postman. O mapa de avisos é publicado num atributo `volatile`, e as listas não podem ser alteradas, para que as duas threads não se atrapalhem.

**Por que a multa usa `BigDecimal` e não `double`?**
`double` tem erros de arredondamento (0,1 + 0,2 não dá exatamente 0,3). Para dinheiro, `BigDecimal` guarda o valor exato.

## 9. Como rodar e testar

**Subir a aplicação.** No IntelliJ, abra [`JavaBookApplication`](../../src/main/java/javabook/JavaBookApplication.java) e clique no ▶ verde. Ou, no terminal, na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Quando aparecer `Started JavaBookApplication`, a API está em `http://localhost:8080`.

**Criar o administrador.** Siga o [guia de autenticação e permissões](autenticacao-e-permissoes.md). Ele explica como promover uma conta pelo console do H2.

**Usar a coleção pronta.** Importe [`postman.json`](../../postman.json) no Postman e rode as pastas na ordem. O guia de autenticação explica as variáveis `emailAdmin` e `senhaAdmin`.

**Rodar o teste automatizado.**

```powershell
.\mvnw.cmd test
```

Hoje existe um teste só, que confere se a aplicação sobe. As regras foram verificadas pela coleção do Postman.

## 10. Pontos em aberto

Estes pontos ainda precisam de decisão da dupla, e estão registrados em [decisões em aberto](../decisions.md#decisões-em-aberto):

- **RF07:** só existe a retirada presencial, registrada pela equipe. O enunciado também fala em o próprio usuário pedir online.
- **RF04:** exemplares digitais ficaram de fora.
- **Prazo de retirada da reserva:** uma cópia separada fica esperando o leitor sem limite de tempo.
- **RF11:** o sistema calcula a multa, mas não registra se ela foi paga.
- **Conceitos de POO:** os itens ❌ e ⚠️ da seção 7.

## Verificação

Conseguimos explicar com nossas palavras:

1. O caminho de `POST /emprestimos`, do Postman até o banco e de volta, citando cada classe pelo nome.
2. Para que servem o controller, o serviço, a entidade e o repositório.
3. O que é injeção de dependência e por que nenhuma classe faz `new` dos repositórios.
4. Por que a devolução não chama `save()` e mesmo assim grava os dados.
5. Todas as respostas da seção 8, sem olhar o texto.
6. Onde cada conceito de POO da seção 7 aparece no código, abrindo o arquivo no IntelliJ.
