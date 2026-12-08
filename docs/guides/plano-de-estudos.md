# Plano de estudos do código

Este guia é um roteiro para estudar o código do JavaBook antes da apresentação. Ele divide o sistema em seis etapas, da parte mais simples à mais complexa. Cada etapa diz quais arquivos ler e traz perguntas para conferir se você entendeu.

## Como usar

1. Leia os arquivos da etapa na ordem indicada. Os comentários no código explicam cada método.
2. Responda às perguntas **sem olhar a resposta**, de preferência em voz alta ou por escrito.
3. Só então clique em **Ver resposta** e compare. A resposta traz um link para a linha do código que a comprova.
4. Se errou, volte ao código e releia o trecho antes de seguir.

Os níveis indicam o tipo de pergunta:

- 🟢 **Fácil:** o que o código faz.
- 🟡 **Médio:** por que foi feito desse jeito.
- 🔴 **Difícil:** o que aconteceria em um cenário diferente, ou como mudar o código.

> Dica: estudem em dupla. Um faz a pergunta e o outro responde, como se fosse o professor perguntando.

Se precisar de uma visão geral antes de começar, leia a [Visão geral do sistema](visao-geral-do-sistema.md).

---

## Etapa 1 — Como o Spring Boot liga tudo

**Arquivos, nesta ordem:**

1. [JavaBookApplication.java](../../src/main/java/javabook/JavaBookApplication.java)
2. [StatusController.java](../../src/main/java/javabook/StatusController.java)
3. [application.properties](../../src/main/resources/application.properties)

### 🟢 1.1 Qual método é executado quando você aperta o ▶ no IntelliJ?

<details>
<summary>Ver resposta</summary>

O método `main` de `JavaBookApplication`. Ele chama `SpringApplication.run`, que sobe o servidor web na porta 8080, conecta ao banco H2 e cria os objetos das classes marcadas com anotações do Spring.

Código: [JavaBookApplication.java:17](../../src/main/java/javabook/JavaBookApplication.java#L17)
</details>

### 🟢 1.2 O que a rota `GET /status` responde, e para que ela serve?

<details>
<summary>Ver resposta</summary>

Responde `{"status": "ok"}`. Serve só para conferir se a aplicação está no ar. O `Map.of` cria um mapa com um par chave-valor, e o Spring o converte em JSON.

Código: [StatusController.java:14](../../src/main/java/javabook/StatusController.java#L14)
</details>

### 🟢 1.3 Onde ficam gravados os dados do sistema?

<details>
<summary>Ver resposta</summary>

Num banco H2 salvo em arquivo, na pasta `./data/javabook` do projeto. Isso está na propriedade `spring.datasource.url`. Como é um arquivo, os dados continuam lá depois de reiniciar a aplicação.

Código: [application.properties:3](../../src/main/resources/application.properties#L3)
</details>

### 🟡 1.4 Para que serve a anotação `@EnableScheduling`? O que pararia de funcionar sem ela?

<details>
<summary>Ver resposta</summary>

Ela liga as tarefas agendadas do Spring. Sem ela, o método `atualizar()` de `Avisos`, marcado com `@Scheduled`, nunca seria chamado, e o painel de avisos (RF12) ficaria sempre vazio.

Código: [JavaBookApplication.java:12](../../src/main/java/javabook/JavaBookApplication.java#L12)
</details>

### 🟡 1.5 Ninguém escreve `new UsuarioController(...)` no código. Então quem cria esse objeto?

<details>
<summary>Ver resposta</summary>

O Spring. Ao subir, ele procura as classes marcadas com `@RestController`, `@Service` e as interfaces de repositório, a partir do pacote `javabook` (por causa do `@SpringBootApplication`). Ele cria um objeto de cada uma e entrega as dependências pelo construtor. Isso se chama **injeção de dependência**.

Código: [UsuarioController.java:43](../../src/main/java/javabook/usuarios/UsuarioController.java#L43)
</details>

### 🟡 1.6 O que faz `spring.jpa.hibernate.ddl-auto=update`?

<details>
<summary>Ver resposta</summary>

Faz o Hibernate criar ou ajustar as tabelas do banco a partir das classes `@Entity` sempre que a aplicação sobe. Por isso não escrevemos nenhum `CREATE TABLE` à mão. O `update` não apaga dados que já existem.

Código: [application.properties:6](../../src/main/resources/application.properties#L6)
</details>

### 🔴 1.7 Por que as mensagens de erro, como "E-mail ou senha inválidos.", só apareceram no Postman depois de uma mudança no `application.properties`?

<details>
<summary>Ver resposta</summary>

Por segurança, o Spring Boot esconde por padrão a mensagem das exceções na resposta de erro. A propriedade `spring.web.error.include-message=always` manda mostrar. No Spring Boot 4 o nome antigo (`server.error.include-message`) não funciona mais, e foi esse o problema que corrigimos.

Código: [application.properties:9](../../src/main/resources/application.properties#L9)
</details>

---

## Etapa 2 — Usuários, login e permissões

**Arquivos, nesta ordem:**

1. [PapelUsuario.java](../../src/main/java/javabook/usuarios/PapelUsuario.java)
2. [Usuario.java](../../src/main/java/javabook/usuarios/Usuario.java)
3. [UsuarioRepository.java](../../src/main/java/javabook/usuarios/UsuarioRepository.java)
4. [UsuarioController.java](../../src/main/java/javabook/usuarios/UsuarioController.java)
5. [AcessoUsuario.java](../../src/main/java/javabook/usuarios/AcessoUsuario.java)

Guia de apoio: [Autenticação e permissões](autenticacao-e-permissoes.md).

### 🟢 2.1 Quais são os três papéis de usuário, e qual papel recebe quem se cadastra pelo `POST /usuarios`?

<details>
<summary>Ver resposta</summary>

`LEITOR`, `OPERADOR` e `ADMIN`. Todo cadastro público cria um `LEITOR`, porque o construtor de `Usuario` define o papel sozinho.

Código: [PapelUsuario.java:5](../../src/main/java/javabook/usuarios/PapelUsuario.java#L5) e [Usuario.java:66](../../src/main/java/javabook/usuarios/Usuario.java#L66)
</details>

### 🟢 2.2 Qual a diferença entre o erro 401 e o erro 403?

<details>
<summary>Ver resposta</summary>

- **401 (Unauthorized):** o sistema não sabe quem você é. O token está ausente, errado ou vencido.
- **403 (Forbidden):** o sistema sabe quem você é, mas o seu papel não permite a operação.

Em `exigirAdministrador`, primeiro `autenticar` pode dar 401, depois a checagem do papel pode dar 403.

Código: [AcessoUsuario.java:51](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L51)
</details>

### 🟢 2.3 O que é um `record`, e onde ele aparece no `UsuarioController`?

<details>
<summary>Ver resposta</summary>

É uma classe curta, só para carregar dados. O Java cria sozinho o construtor e os métodos de leitura, como `dados.nome()`. No controller, `DadosCadastro`, `DadosLogin` e `DadosPerfil` representam o JSON que chega, e `DadosUsuario` e `LoginResposta` o JSON que sai.

Código: [UsuarioController.java:207](../../src/main/java/javabook/usuarios/UsuarioController.java#L207)
</details>

### 🟢 2.4 Quanto tempo o token vale, e onde isso está definido?

<details>
<summary>Ver resposta</summary>

24 horas. Está na constante `VALIDADE_TOKEN`, que é `static final`: um valor fixo, igual para todos os objetos da classe.

Código: [UsuarioController.java:33](../../src/main/java/javabook/usuarios/UsuarioController.java#L33)
</details>

### 🟡 2.5 Por que a senha e o token são guardados como hash, e não como o texto original?

<details>
<summary>Ver resposta</summary>

Por segurança e privacidade. Se o banco vazasse, ninguém conseguiria entrar nas contas, porque um hash não pode ser desfeito para recuperar o texto original.

- A senha usa **BCrypt**, que é lento de propósito para dificultar quem tenta adivinhar.
- O token usa **SHA-256**. Ele já é um valor aleatório e longo, então um hash rápido basta.

Código: [UsuarioController.java:71](../../src/main/java/javabook/usuarios/UsuarioController.java#L71) e [AcessoUsuario.java:73](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L73)
</details>

### 🟡 2.6 Por que o login responde a mesma mensagem quando o e-mail não existe e quando a senha está errada?

<details>
<summary>Ver resposta</summary>

Para quem está tentando invadir não descobrir quais e-mails estão cadastrados. Se as mensagens fossem diferentes, bastaria testar e-mails até receber "senha errada".

Código: [UsuarioController.java:90](../../src/main/java/javabook/usuarios/UsuarioController.java#L90)
</details>

### 🟡 2.7 `Usuario` não tem `setNome` nem `setEmail`, e o método `senhaHash()` não é `public`. Qual conceito de POO é esse, e o que ele protege?

<details>
<summary>Ver resposta</summary>

**Encapsulamento.** Os atributos são `private`, e as mudanças só acontecem por métodos com significado, como `atualizarPerfil`. O hash da senha fica visível só dentro do pacote `usuarios`. Como o Spring monta o JSON a partir dos getters públicos, a senha e o token nunca aparecem numa resposta.

Código: [Usuario.java:71](../../src/main/java/javabook/usuarios/Usuario.java#L71) e [Usuario.java:85](../../src/main/java/javabook/usuarios/Usuario.java#L85)
</details>

### 🟡 2.8 No `PUT /usuarios/me`, o código altera o usuário mas não chama `save()`. Como a mudança chega ao banco?

<details>
<summary>Ver resposta</summary>

Pelo **dirty checking** do Hibernate. O método tem `@Transactional`. O usuário carregado dentro da transação fica "vigiado". No fim do método, o Hibernate compara o objeto com o que leu do banco e grava sozinho o que mudou. O `@DynamicUpdate` faz ele atualizar só as colunas alteradas.

Código: [UsuarioController.java:120](../../src/main/java/javabook/usuarios/UsuarioController.java#L120) e [Usuario.java:20](../../src/main/java/javabook/usuarios/Usuario.java#L20)
</details>

### 🔴 2.9 O `PUT /usuarios/me` já confere com `existsByEmail` se o e-mail está em uso. Por que ainda precisa do `flush()` dentro de um `try/catch`?

<details>
<summary>Ver resposta</summary>

Porque dois pedidos podem chegar ao mesmo tempo. Os dois fazem o `existsByEmail`, os dois recebem "não existe", e os dois tentam gravar o mesmo e-mail. Quem impede o segundo é o `unique = true` da coluna no banco.

O `flush()` manda a mudança ao banco naquele instante, dentro do `try`. Assim a violação vira um erro 409 com a nossa mensagem, em vez de um erro 500 no fim da transação.

Código: [UsuarioController.java:136](../../src/main/java/javabook/usuarios/UsuarioController.java#L136) e [Usuario.java:33](../../src/main/java/javabook/usuarios/Usuario.java#L33)
</details>

### 🔴 2.10 Você faz login, guarda o token, e depois faz login de novo. O primeiro token ainda funciona? Por quê?

<details>
<summary>Ver resposta</summary>

Não. Cada usuário tem um único campo `tokenHash`. O novo login chama `registrarToken`, que substitui o hash antigo pelo novo. Quando o token antigo chega, `findByTokenHashAndTokenExpiraEmAfter` não encontra ninguém com aquele hash e responde 401.

Código: [Usuario.java:76](../../src/main/java/javabook/usuarios/Usuario.java#L76) e [AcessoUsuario.java:46](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L46)
</details>

### 🔴 2.11 O método `findByTokenHashAndTokenExpiraEmAfter` não tem corpo nem `@Query`. Como o Spring sabe qual consulta fazer?

<details>
<summary>Ver resposta</summary>

Pelo **nome do método** (derived query). O Spring Data lê o nome em partes:

- `findBy`: buscar
- `TokenHash`: onde o atributo `tokenHash` é igual ao 1º parâmetro
- `And TokenExpiraEm After`: e o atributo `tokenExpiraEm` é depois do 2º parâmetro

Quando a aplicação sobe, ele cria a implementação da interface com essa consulta.

Código: [UsuarioRepository.java:24](../../src/main/java/javabook/usuarios/UsuarioRepository.java#L24)
</details>

---

## Etapa 3 — Catálogo: livros e exemplares

**Arquivos, nesta ordem:**

1. [Livro.java](../../src/main/java/javabook/catalogo/Livro.java)
2. [SituacaoExemplar.java](../../src/main/java/javabook/catalogo/SituacaoExemplar.java)
3. [Exemplar.java](../../src/main/java/javabook/catalogo/Exemplar.java)
4. [ExemplarIndisponivelException.java](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java) e [ExemplarNaoEmprestadoException.java](../../src/main/java/javabook/catalogo/ExemplarNaoEmprestadoException.java)
5. [LivroRepository.java](../../src/main/java/javabook/catalogo/LivroRepository.java) e [ExemplarRepository.java](../../src/main/java/javabook/catalogo/ExemplarRepository.java)
6. [LivroController.java](../../src/main/java/javabook/catalogo/LivroController.java) e [ExemplarController.java](../../src/main/java/javabook/catalogo/ExemplarController.java)

Guias de apoio: [Livro e Exemplar](livro-e-exemplar.md), [Pacote catálogo — livros](pacote-catalogo-livros.md) e [Pacote catálogo — exemplares](pacote-catalogo-exemplares.md).

### 🟢 3.1 Qual a diferença entre `Livro` e `Exemplar`?

<details>
<summary>Ver resposta</summary>

`Livro` é a **obra**: título, autor, editora, ISBN. Esses dados são iguais para todas as cópias. `Exemplar` é uma **cópia física**, com o próprio código (como "JB-0001") e a própria situação. Um livro pode ter várias cópias, cada uma emprestada para uma pessoa diferente.

Código: [Livro.java:20](../../src/main/java/javabook/catalogo/Livro.java#L20) e [Exemplar.java:18](../../src/main/java/javabook/catalogo/Exemplar.java#L18)
</details>

### 🟢 3.2 Quais são as situações possíveis de um exemplar? Em qual situação ele começa?

<details>
<summary>Ver resposta</summary>

`DISPONIVEL`, `EMPRESTADO` e `RESERVADO`. Toda cópia nova começa `DISPONIVEL`, definido no construtor.

Código: [SituacaoExemplar.java:4](../../src/main/java/javabook/catalogo/SituacaoExemplar.java#L4) e [Exemplar.java:46](../../src/main/java/javabook/catalogo/Exemplar.java#L46)
</details>

### 🟢 3.3 A busca `GET /livros?titulo=harry` encontra o livro "Harry Potter"? Por quê?

<details>
<summary>Ver resposta</summary>

Sim. O método `findByTituloContainingIgnoreCase` busca títulos que **contêm** o texto (`Containing`), sem diferenciar maiúsculas de minúsculas (`IgnoreCase`).

Código: [LivroRepository.java:18](../../src/main/java/javabook/catalogo/LivroRepository.java#L18)
</details>

### 🟢 3.4 Quem pode cadastrar livros e exemplares? E quem pode consultar?

<details>
<summary>Ver resposta</summary>

Só `ADMIN` cadastra: a primeira linha dos métodos `cadastrar` chama `acesso.exigirAdministrador`. As consultas (`GET /livros` e `GET /livros/{id}/exemplares`) são públicas, sem token.

Código: [LivroController.java:42](../../src/main/java/javabook/catalogo/LivroController.java#L42) e [ExemplarController.java:46](../../src/main/java/javabook/catalogo/ExemplarController.java#L46)
</details>

### 🟡 3.5 Por que a quantidade de exemplares é calculada contando a lista, e não guardada numa coluna `quantidade`?

<details>
<summary>Ver resposta</summary>

Porque um número guardado à parte poderia ficar diferente das cópias realmente cadastradas. Por exemplo, alguém cadastra uma cópia e esquece de somar 1. Contando a lista, o número está sempre certo.

Código: [Livro.java:123](../../src/main/java/javabook/catalogo/Livro.java#L123)
</details>

### 🟡 3.6 O atributo `situacao` do `Exemplar` não tem setter. Como ele muda, e qual a vantagem disso?

<details>
<summary>Ver resposta</summary>

Muda só pelos métodos `emprestar()`, `reservar()`, `emprestarReservado()` e `devolver()`. Cada um confere a situação atual antes de mudar, e lança uma exceção se a mudança não faz sentido, como devolver uma cópia que está na estante. É **encapsulamento**: o próprio objeto protege as suas regras.

Código: [Exemplar.java:67](../../src/main/java/javabook/catalogo/Exemplar.java#L67) e [Exemplar.java:92](../../src/main/java/javabook/catalogo/Exemplar.java#L92)
</details>

### 🟡 3.7 `ExemplarIndisponivelException` usa qual conceito de POO? Por que quem chama `emprestar()` não é obrigado a usar `try/catch`?

<details>
<summary>Ver resposta</summary>

**Herança.** Ela estende `IllegalStateException`, que estende `RuntimeException`. O construtor chama `super(...)` para definir a mensagem na classe mãe. Como herda de `RuntimeException`, ela é **unchecked**: o compilador não obriga a tratar. Já a `NoSuchAlgorithmException` do `AcessoUsuario` é **checked**, por isso lá o `try/catch` é obrigatório.

Código: [ExemplarIndisponivelException.java:7](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L7) e [AcessoUsuario.java:80](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L80)
</details>

### 🟡 3.8 Por que `Livro` não tem um `getExemplares()` e `Exemplar` não tem um `getLivro()`?

<details>
<summary>Ver resposta</summary>

Para evitar um **laço infinito** no JSON. O Spring monta o JSON pelos getters. Se o livro mostrasse as cópias e cada cópia mostrasse o livro, a resposta seria livro → cópias → livro → cópias… sem fim. Em vez disso, `Exemplar` oferece só o que as outras partes precisam: `tituloDoLivro()` e `idDoLivro()`.

Código: [Livro.java:53](../../src/main/java/javabook/catalogo/Livro.java#L53) e [Exemplar.java:115](../../src/main/java/javabook/catalogo/Exemplar.java#L115)
</details>

### 🔴 3.9 `listarExemplares()` devolve `List.copyOf(exemplares)`. O que aconteceria se devolvesse a própria lista `exemplares`?

<details>
<summary>Ver resposta</summary>

Quem recebesse a lista poderia fazer `lista.add(...)` e colocar uma cópia no livro sem passar por `adicionarExemplar()`. Essa cópia ficaria sem o vínculo `vincularAoLivro` e quebraria a regra de que toda cópia aponta para o seu livro. O `List.copyOf` devolve uma cópia que **não pode ser alterada**: tentar `add` lança um erro.

Código: [Livro.java:140](../../src/main/java/javabook/catalogo/Livro.java#L140)
</details>

### 🔴 3.10 Na relação entre `Livro` e `Exemplar`, qual tabela guarda a ligação? O que significa o `mappedBy = "livro"`?

<details>
<summary>Ver resposta</summary>

A tabela `exemplar`, na coluna `livro_id` (o `@JoinColumn` do lado `@ManyToOne`). A lista `exemplares` do `Livro` **não vira coluna**. O `mappedBy = "livro"` diz ao Hibernate: "esta lista é o outro lado da associação já mapeada no atributo `livro` da classe `Exemplar`". É uma associação 1 para N (um livro, vários exemplares).

Código: [Livro.java:53](../../src/main/java/javabook/catalogo/Livro.java#L53) e [Exemplar.java:37](../../src/main/java/javabook/catalogo/Exemplar.java#L37)
</details>

---

## Etapa 4 — Circulação: empréstimo, devolução, fila e multa

Esta é a parte mais importante e a mais provável de cair na apresentação.

**Arquivos, nesta ordem:**

1. [SituacaoReserva.java](../../src/main/java/javabook/circulacao/SituacaoReserva.java)
2. [Emprestimo.java](../../src/main/java/javabook/circulacao/Emprestimo.java)
3. [Reserva.java](../../src/main/java/javabook/circulacao/Reserva.java)
4. [EmprestimoRepository.java](../../src/main/java/javabook/circulacao/EmprestimoRepository.java) e [ReservaRepository.java](../../src/main/java/javabook/circulacao/ReservaRepository.java)
5. [EmprestimoController.java](../../src/main/java/javabook/circulacao/EmprestimoController.java) e [ReservaController.java](../../src/main/java/javabook/circulacao/ReservaController.java)
6. [Circulacao.java](../../src/main/java/javabook/circulacao/Circulacao.java), com calma, método por método

### 🟢 4.1 Qual é o prazo de um empréstimo, e quanto custa a multa por dia de atraso?

<details>
<summary>Ver resposta</summary>

7 dias corridos, na constante `PRAZO_EMPRESTIMO_DIAS`. A multa é R$ 1,00 por dia, na constante `MULTA_POR_DIA`.

Código: [Circulacao.java:32](../../src/main/java/javabook/circulacao/Circulacao.java#L32) e [Emprestimo.java:28](../../src/main/java/javabook/circulacao/Emprestimo.java#L28)
</details>

### 🟢 4.2 Como o sistema sabe se um empréstimo já foi devolvido?

<details>
<summary>Ver resposta</summary>

Pelo campo `dataDevolucao`. Ele fica `null` enquanto o empréstimo está em andamento e é preenchido na devolução.

Código: [Emprestimo.java:56](../../src/main/java/javabook/circulacao/Emprestimo.java#L56)
</details>

### 🟢 4.3 Quem pode registrar uma retirada (`POST /emprestimos`)? E quem pode renovar?

<details>
<summary>Ver resposta</summary>

- **Retirada e devolução:** só `OPERADOR` ou `ADMIN` (`exigirEquipe`). É a equipe no balcão.
- **Renovação:** qualquer usuário logado, mas o sistema só encontra o empréstimo se ele for do dono do token.

Código: [EmprestimoController.java:42](../../src/main/java/javabook/circulacao/EmprestimoController.java#L42) e [EmprestimoController.java:74](../../src/main/java/javabook/circulacao/EmprestimoController.java#L74)
</details>

### 🟢 4.4 Quais são as situações de uma reserva, na ordem em que acontecem?

<details>
<summary>Ver resposta</summary>

1. `AGUARDANDO`: o leitor está na fila.
2. `AGUARDANDO_RETIRADA`: uma cópia foi devolvida e separada para ele.
3. `ATENDIDA`: ele retirou a cópia.

Código: [SituacaoReserva.java:4](../../src/main/java/javabook/circulacao/SituacaoReserva.java#L4)
</details>

### 🟡 4.5 Por que o `Emprestimo` aponta para o `Exemplar`, mas a `Reserva` aponta para o `Livro`?

<details>
<summary>Ver resposta</summary>

- No **empréstimo**, a biblioteca entrega uma cópia específica e precisa saber qual cópia voltou.
- Na **reserva**, o leitor aceita qualquer cópia do livro. A cópia só é escolhida quando alguma é devolvida, e aí o campo `exemplar` da reserva é preenchido.

Código: [Emprestimo.java:43](../../src/main/java/javabook/circulacao/Emprestimo.java#L43) e [Reserva.java:39](../../src/main/java/javabook/circulacao/Reserva.java#L39)
</details>

### 🟡 4.6 Por que a multa usa `BigDecimal` e não `double`?

<details>
<summary>Ver resposta</summary>

O `double` guarda números em base 2 e erra centavos em contas simples (por exemplo, `0.1 + 0.2` dá `0.30000000000000004`). O `BigDecimal` faz contas exatas em base 10, como dinheiro exige. O valor é criado a partir do texto `"1.00"` para já nascer exato.

Código: [Emprestimo.java:28](../../src/main/java/javabook/circulacao/Emprestimo.java#L28)
</details>

### 🟡 4.7 Um empréstimo vencia no dia 10 e foi devolvido no dia 8. Qual a multa? Explique a linha que garante isso.

<details>
<summary>Ver resposta</summary>

Zero. `ChronoUnit.DAYS.between(dia 10, dia 8)` dá **-2**. O `Math.max(0, -2)` escolhe o maior valor, que é 0. Então `1,00 × 0 = 0,00`.

Código: [Emprestimo.java:80](../../src/main/java/javabook/circulacao/Emprestimo.java#L80)
</details>

### 🟡 4.8 Onde está a fila FIFO das reservas? Existe algum `Queue` do Java no código?

<details>
<summary>Ver resposta</summary>

Não existe `Queue`. A fila está numa consulta ao banco: `findFirstByLivroIdAndSituacaoOrderByFeitaEmAscIdAsc`. Ela ordena as reservas `AGUARDANDO` pela data e hora (`feitaEm`) em ordem crescente e pega a primeira (`First`). Quem chegou primeiro é atendido primeiro: **FIFO**. O `IdAsc` desempata reservas feitas no mesmo instante.

Código: [ReservaRepository.java:24](../../src/main/java/javabook/circulacao/ReservaRepository.java#L24)
</details>

### 🟡 4.9 Por que as regras da circulação ficam no serviço `Circulacao`, e não nos controllers como no catálogo?

<details>
<summary>Ver resposta</summary>

Porque cada operação mexe em várias entidades ao mesmo tempo (livro, cópia, empréstimo e reserva) e precisa de uma transação e de uma trava. O controller só confere o acesso e monta a resposta. Separar assim deixa cada classe com uma responsabilidade. No catálogo as regras são simples, então ficaram no controller mesmo.

Código: [Circulacao.java:28](../../src/main/java/javabook/circulacao/Circulacao.java#L28) e [EmprestimoController.java:37](../../src/main/java/javabook/circulacao/EmprestimoController.java#L37)
</details>

### 🟡 4.10 Como o histórico (`GET /emprestimos/me`) mostra o empréstimo mais recente primeiro? Qual estrutura de dados é usada?

<details>
<summary>Ver resposta</summary>

Uma **pilha** (`Deque` implementado por `ArrayDeque`). A consulta traz os empréstimos do mais antigo ao mais recente. Cada `push` coloca um no topo, então o último a entrar (o mais recente) fica no topo. Ao copiar a pilha para uma lista, a ordem vai do topo para a base: **LIFO**.

Código: [Circulacao.java:177](../../src/main/java/javabook/circulacao/Circulacao.java#L177)
</details>

### 🔴 4.11 Dois operadores tentam emprestar a última cópia de um livro ao mesmo tempo. O que impede que os dois consigam?

<details>
<summary>Ver resposta</summary>

A trava do banco. Toda operação que muda a disponibilidade começa por `bloquearLivro`, que usa `findParaCirculacaoById` com `@Lock(PESSIMISTIC_WRITE)`. O primeiro pedido trava a linha do livro. O segundo **espera** até a transação do primeiro terminar. Quando o segundo lê a cópia, ela já está `EMPRESTADO`, então `emprestar()` lança `ExemplarIndisponivelException` e ele recebe 409.

Repare também que a cópia só é lida **depois** da trava, para a situação lida já ser a mais recente.

Código: [Circulacao.java:101](../../src/main/java/javabook/circulacao/Circulacao.java#L101), [Circulacao.java:214](../../src/main/java/javabook/circulacao/Circulacao.java#L214) e [LivroRepository.java:27](../../src/main/java/javabook/catalogo/LivroRepository.java#L27)
</details>

### 🔴 4.12 Conte o que acontece, passo a passo, quando uma cópia é devolvida e há dois leitores na fila.

<details>
<summary>Ver resposta</summary>

1. O livro é travado.
2. O empréstimo é carregado. Se já foi devolvido, o pedido termina com 409.
3. `exemplar.devolver()`: a cópia vai de `EMPRESTADO` para `DISPONIVEL`.
4. A consulta FIFO encontra o **primeiro** leitor `AGUARDANDO`. `separarExemplar` muda a cópia para `RESERVADO` e a reserva para `AGUARDANDO_RETIRADA`.
5. `registrarDevolucao` grava a data e calcula a multa.
6. No fim, o dirty checking grava tudo de uma vez.

O segundo leitor continua `AGUARDANDO`, esperando a próxima devolução. Se um leitor que não é o da vez tentar retirar essa cópia, recebe 409 ("A cópia foi reservada para outro leitor.").

Código: [Circulacao.java:122](../../src/main/java/javabook/circulacao/Circulacao.java#L122) e [Circulacao.java:203](../../src/main/java/javabook/circulacao/Circulacao.java#L203)
</details>

### 🔴 4.13 Por que a renovação é recusada quando há alguém na fila? E por que o empréstimo de outra pessoa responde 404, e não 403?

<details>
<summary>Ver resposta</summary>

- **Fila:** se o leitor pudesse renovar sem limite, quem está esperando nunca receberia o livro. Por isso `existsByLivroIdAndSituacaoIn` bloqueia a renovação com 409.
- **404:** a consulta `buscarLivroIdDoUsuario` só encontra o empréstimo se ele for do usuário do token. Para os outros, o empréstimo "não existe". Assim ninguém descobre quais IDs de empréstimo existem.

Código: [Circulacao.java:168](../../src/main/java/javabook/circulacao/Circulacao.java#L168) e [EmprestimoRepository.java:22](../../src/main/java/javabook/circulacao/EmprestimoRepository.java#L22)
</details>

### 🔴 4.14 O que aconteceria se, no meio da `registrarDevolucao`, a busca da reserva lançasse um erro? A cópia ficaria `DISPONIVEL` no banco?

<details>
<summary>Ver resposta</summary>

Não. O método tem `@Transactional`: tudo o que ele muda no banco acontece junto ou nada acontece. Se uma exceção sair do método, o Spring desfaz a transação (**rollback**). A cópia continua `EMPRESTADO` e o empréstimo continua aberto, como se o pedido nunca tivesse chegado.

Código: [Circulacao.java:121](../../src/main/java/javabook/circulacao/Circulacao.java#L121)
</details>

---

## Etapa 5 — Avisos e relatórios

**Arquivos, nesta ordem:**

1. [Aviso.java](../../src/main/java/javabook/avisos/Aviso.java)
2. [Avisos.java](../../src/main/java/javabook/avisos/Avisos.java)
3. [AvisoController.java](../../src/main/java/javabook/avisos/AvisoController.java)
4. [RelatorioGerencial.java](../../src/main/java/javabook/relatorios/RelatorioGerencial.java)
5. [Relatorios.java](../../src/main/java/javabook/relatorios/Relatorios.java)
6. [RelatorioController.java](../../src/main/java/javabook/relatorios/RelatorioController.java)

### 🟢 5.1 Quais são os quatro tipos de aviso? Os avisos ficam gravados numa tabela do banco?

<details>
<summary>Ver resposta</summary>

`EMPRESTIMO_CONFIRMADO`, `VENCIMENTO_PROXIMO`, `EMPRESTIMO_EM_ATRASO` e `RESERVA_DISPONIVEL`. Não ficam no banco: `Aviso` é um `record`, não uma `@Entity`. Os avisos são montados em memória a partir dos empréstimos e das reservas.

Código: [Aviso.java:8](../../src/main/java/javabook/avisos/Aviso.java#L8)
</details>

### 🟢 5.2 De quanto em quanto tempo os avisos são atualizados?

<details>
<summary>Ver resposta</summary>

A cada 60 000 milissegundos (1 minuto), contados depois do fim de cada execução (`fixedDelay`). O valor pode ser trocado pela propriedade `javabook.avisos.intervalo-ms`.

Código: [Avisos.java:47](../../src/main/java/javabook/avisos/Avisos.java#L47)
</details>

### 🟢 5.3 Quais são as quatro partes do relatório gerencial?

<details>
<summary>Ver resposta</summary>

1. Livros mais emprestados (ranking).
2. Quantidade de usuários ativos.
3. Inadimplência: empréstimos atrasados hoje e total de multas.
4. Movimentação mensal: retiradas e devoluções por mês.

Código: [RelatorioGerencial.java:9](../../src/main/java/javabook/relatorios/RelatorioGerencial.java#L9)
</details>

### 🟢 5.4 Se eu chamar `GET /relatorios` sem datas, qual período o relatório usa?

<details>
<summary>Ver resposta</summary>

O mês atual inteiro, do dia 1 ao último dia. Se vier só uma das datas, ou o início depois do fim, a resposta é 400.

Código: [RelatorioController.java:44](../../src/main/java/javabook/relatorios/RelatorioController.java#L44)
</details>

### 🟡 5.5 O enum `Aviso.Tipo` tem um construtor e um atributo. Como isso funciona?

<details>
<summary>Ver resposta</summary>

Cada valor da lista chama o construtor uma vez, com a mensagem entre parênteses. Assim, `EMPRESTIMO_CONFIRMADO` já nasce com a mensagem "Seu empréstimo foi confirmado." e ninguém precisa de um `if` ou `switch` para descobrir o texto de cada tipo.

Código: [Aviso.java:22](../../src/main/java/javabook/avisos/Aviso.java#L22)
</details>

### 🟡 5.6 Por que o relatório usa `HashSet` para contar os usuários ativos, em vez de uma `List`?

<details>
<summary>Ver resposta</summary>

Porque um conjunto não aceita repetição. Se o mesmo leitor retirou 3 livros, o ID dele entra uma vez só. Então `leitoresAtivos.size()` já é o número de **leitores diferentes**. Com uma `List`, o mesmo leitor seria contado 3 vezes.

Código: [Relatorios.java:50](../../src/main/java/javabook/relatorios/Relatorios.java#L50)
</details>

### 🟡 5.7 A movimentação usa uma matriz `long[12][2]`. O que significam as linhas e as colunas? Por que existe um `- 1` no índice?

<details>
<summary>Ver resposta</summary>

- **Linhas:** os 12 meses do ano.
- **Colunas:** `0` = retiradas (`RETIRADAS`) e `1` = devoluções (`DEVOLUCOES`).

Os meses vão de 1 a 12, mas os índices da matriz vão de 0 a 11. Por isso dezembro (12) fica na linha `12 - 1 = 11`.

Código: [Relatorios.java:106](../../src/main/java/javabook/relatorios/Relatorios.java#L106)
</details>

### 🟡 5.8 Por que o mapa por ano é um `TreeMap`, e o ranking é um `HashMap`?

<details>
<summary>Ver resposta</summary>

- O `TreeMap` mantém as chaves **em ordem**. Assim os anos saem do mais antigo ao mais novo na movimentação, sem precisar ordenar depois.
- No ranking a ordem do mapa não importa, porque ele é ordenado no fim por número de retiradas. O `HashMap` é mais simples e rápido para isso.

Código: [Relatorios.java:47](../../src/main/java/javabook/relatorios/Relatorios.java#L47) e [Relatorios.java:53](../../src/main/java/javabook/relatorios/Relatorios.java#L53)
</details>

### 🔴 5.9 O método `atualizar()` roda numa thread e os pedidos HTTP leem os avisos em outras. Como o código evita que alguém leia um mapa pela metade?

<details>
<summary>Ver resposta</summary>

Com três cuidados:

1. O agendador monta um mapa **novo** (`novosAvisos`) sem mexer no mapa que está sendo lido.
2. Ele publica tudo com **uma única troca de referência**: `porUsuario = Map.copyOf(novosAvisos)`. Quem lê vê o mapa antigo inteiro ou o novo inteiro.
3. O campo é `volatile`, então todas as threads passam a ver o mapa novo assim que ele é trocado.

As listas e o mapa são cópias que não podem ser alteradas, então várias threads podem ler ao mesmo tempo sem problema.

Código: [Avisos.java:36](../../src/main/java/javabook/avisos/Avisos.java#L36) e [Avisos.java:85](../../src/main/java/javabook/avisos/Avisos.java#L85)
</details>

### 🔴 5.10 Em `somarRetirada`, por que o código cria um `new LivroEmprestado(...)` a cada retirada, em vez de somar 1 no objeto que já está no mapa?

<details>
<summary>Ver resposta</summary>

Porque `LivroEmprestado` é um `record`, e os campos de um record são `final`: não podem mudar depois de criados. Então o `compute` substitui o registro antigo por um novo com `total + 1`. É a mesma ideia do `BigDecimal.add()`, que também devolve um valor novo em vez de mudar o antigo (**objetos imutáveis**).

Código: [Relatorios.java:97](../../src/main/java/javabook/relatorios/Relatorios.java#L97) e [Relatorios.java:72](../../src/main/java/javabook/relatorios/Relatorios.java#L72)
</details>

---

## Etapa 6 — Conceitos de POO com os termos das aulas

O professor vai perguntar usando os termos dos slides, principalmente das Unidades 07 (Herança e Interface) e 09 (Polimorfismo). Esta etapa usa as mesmas palavras dos slides. Cada resposta diz onde o conceito aparece no JavaBook ou, quando ele ainda não aparece, admite isso e explica como seria.

Antes de começar, releia os slides das Unidades 07 e 09 e a seção de conceitos de POO da [Visão geral do sistema](visao-geral-do-sistema.md).

> Coleções (Unidade 08), exceções (Unidade 10) e threads (Unidade 11) já foram vistas nas Etapas 3, 4 e 5. Esta etapa se concentra nos outros conceitos.

### Classes, objetos e passagem de parâmetros (Unidades 01 a 05)

#### 🟢 6.1 Dê um exemplo de classe, objeto, atributo e método no JavaBook.

<details>
<summary>Ver resposta</summary>

- **Classe:** `Livro`, o molde.
- **Objeto:** cada livro cadastrado, como o criado por `new Livro("Dom Casmurro", ...)`.
- **Atributo:** `titulo`, `autor`, `isbn`.
- **Método:** `contarExemplares()`.

Código: [Livro.java:20](../../src/main/java/javabook/catalogo/Livro.java#L20)
</details>

#### 🟢 6.2 Onde o projeto usa `enum`? Cite três.

<details>
<summary>Ver resposta</summary>

`PapelUsuario`, `SituacaoExemplar`, `SituacaoReserva` e `Aviso.Tipo`. Os enums limitam um campo aos valores que o sistema conhece e impedem erros como `"admim"`.

Código: [PapelUsuario.java:5](../../src/main/java/javabook/usuarios/PapelUsuario.java#L5)
</details>

#### 🟡 6.3 Qual a diferença entre passar um `int` e passar um objeto para um método? Mostre um exemplo de cada no código.

<details>
<summary>Ver resposta</summary>

- **`int` (passagem por valor):** o método recebe uma cópia do número. Em `Emprestimo.renovar(int dias)`, mudar `dias` lá dentro não muda nada fora.
- **Objeto (cópia da referência):** o método recebe o endereço do mesmo objeto. Em `Livro.adicionarExemplar(Exemplar exemplar)`, o método chama `vincularAoLivro`, e quem chamou vê o exemplar já ligado ao livro, porque é o mesmo objeto na memória.

Código: [Emprestimo.java:86](../../src/main/java/javabook/circulacao/Emprestimo.java#L86) e [Livro.java:114](../../src/main/java/javabook/catalogo/Livro.java#L114)
</details>

#### 🟡 6.4 Por que o código compara IDs com `.equals()` e não com `==`?

<details>
<summary>Ver resposta</summary>

É a **semântica de referência** da Unidade 04. `Long` é um objeto, não um número primitivo. O `==` compara se as duas variáveis apontam para **o mesmo objeto na memória**, e dois `Long` com o mesmo valor podem ser objetos diferentes. O `.equals()` compara o **valor**.

Código: [Circulacao.java:203](../../src/main/java/javabook/circulacao/Circulacao.java#L203)
</details>

#### 🟡 6.5 O código usa `String`, mas nunca `StringBuilder`. Qual a diferença entre eles, e por que o `strip()` devolve um valor novo?

<details>
<summary>Ver resposta</summary>

`String` é **imutável**: depois de criada, não muda. Por isso `nome.strip()` não altera `nome`. Ele cria e devolve outra `String` sem os espaços das pontas. `StringBuilder` é mutável: serve para montar um texto aos poucos, com vários `append`, sem criar uma `String` nova a cada passo. `StringBuffer` faz o mesmo, mas é seguro para várias threads, e por isso é um pouco mais lento.

O JavaBook não monta textos em partes, então ainda não precisou de `StringBuilder`.

Código: [UsuarioController.java:164](../../src/main/java/javabook/usuarios/UsuarioController.java#L164)
</details>

### Herança (Unidade 07 A)

#### 🟢 6.6 O que é herança? Onde o JavaBook usa `extends` entre classes? Diga qual é a superclasse e qual é a subclasse.

<details>
<summary>Ver resposta</summary>

Herança é criar uma classe nova a partir de uma que já existe. A nova herda os atributos e os métodos da antiga e representa uma relação **"é um"**.

No JavaBook, a herança entre classes aparece nas exceções do catálogo:

- `ExemplarIndisponivelException extends IllegalStateException`
- `ExemplarNaoEmprestadoException extends IllegalStateException`

`IllegalStateException` é a **superclasse** (a classe mãe). As duas exceções são **subclasses** (classes filhas). `RuntimeException` também é superclasse delas, só que mais acima na hierarquia: é a mãe de `IllegalStateException`. "Exemplar indisponível **é um** estado inválido".

Código: [ExemplarIndisponivelException.java:7](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L7) e [ExemplarNaoEmprestadoException.java:6](../../src/main/java/javabook/catalogo/ExemplarNaoEmprestadoException.java#L6)
</details>

#### 🟢 6.7 O que faz a linha `super("Exemplar indisponível para empréstimo.")`?

<details>
<summary>Ver resposta</summary>

Chama o **construtor da superclasse** (`IllegalStateException`) e passa a mensagem para ela. Quem guarda a mensagem é a classe mãe, e a filha não precisa repetir esse código: é o **reuso** dos slides.

Código: [ExemplarIndisponivelException.java:11](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L11)
</details>

#### 🟡 6.8 A classe `ExemplarIndisponivelException` não tem nenhum método `getMessage()`. Então como a `Circulacao` consegue chamar `erro.getMessage()`?

<details>
<summary>Ver resposta</summary>

Porque o método foi **herdado**. `getMessage()` está declarado em `Throwable`, que fica lá no alto da hierarquia: `Throwable` → `Exception` → `RuntimeException` → `IllegalStateException` → `ExemplarIndisponivelException`. Toda subclasse ganha os métodos públicos das superclasses.

Código: [Circulacao.java:110](../../src/main/java/javabook/circulacao/Circulacao.java#L110)
</details>

#### 🟡 6.9 A classe `Usuario` não tem `extends`. Ela herda de alguém?

<details>
<summary>Ver resposta</summary>

Sim, de `Object`. Em Java, toda classe sem `extends` é subclasse de `Object` automaticamente. Por isso todo objeto já tem `equals()`, `toString()` e `getClass()`, mesmo sem escrevê-los.

Os `record`s vão além: o Java **redefine sozinho** o `equals()`, o `hashCode()` e o `toString()` de cada record, para compararem e mostrarem os campos.

Código: [Usuario.java:21](../../src/main/java/javabook/usuarios/Usuario.java#L21)
</details>

#### 🟡 6.10 Os slides dizem que `protected` deixa algo visível nas subclasses. Por que o construtor vazio das entidades é `protected`, e não `private` ou `public`?

<details>
<summary>Ver resposta</summary>

- **Não é `public`** para o resto do código não criar, por engano, um usuário ou livro vazio.
- **Não é `private`** porque o JPA precisa usá-lo para montar o objeto ao carregar uma linha do banco. Além disso, o Hibernate pode criar **subclasses** das entidades (chamadas *proxies*), e o construtor de uma subclasse sempre chama o da superclasse com `super()`. Com `private`, a subclasse não conseguiria.

`protected` é o meio-termo: fechado para o resto do código e aberto para as subclasses e para o próprio pacote.

Código: [Usuario.java:56](../../src/main/java/javabook/usuarios/Usuario.java#L56) e [Livro.java:57](../../src/main/java/javabook/catalogo/Livro.java#L57)
</details>

#### 🔴 6.11 O que é **redefinição** de método (sobrescrita)? O JavaBook tem algum método redefinido escrito pela dupla? Como seria um?

<details>
<summary>Ver resposta</summary>

Redefinir é escrever na subclasse um método com a **mesma assinatura** de um método da superclasse. Para um objeto da subclasse, roda a versão da subclasse.

O JavaBook **ainda não tem** nenhum método redefinido escrito pela dupla: não há nenhum `@Override` no código. As únicas redefinições são as que o Java faz sozinho nos `record`s (veja a 6.9).

Um exemplo possível, numa das exceções:

```java
@Override
public String getMessage() {
    return "Atenção: " + super.getMessage();
}
```

O `@Override` pede ao compilador para conferir se o método realmente existe na superclasse, e `super.getMessage()` chama a versão da classe mãe.
</details>

### Interface (Unidade 07 B)

#### 🟢 6.12 Os slides dizem que os métodos de uma interface são implicitamente `public` e `abstract`. Onde isso aparece no `UsuarioRepository`?

<details>
<summary>Ver resposta</summary>

Os métodos `existsByEmail`, `findByEmail` e `findByTokenHashAndTokenExpiraEmAfter` não têm a palavra `public` nem corpo `{ }`, e mesmo assim compilam. Numa interface, eles já são `public` e `abstract` sem precisar escrever: a interface só diz **o que** fazer, não **como**.

Código: [UsuarioRepository.java:16](../../src/main/java/javabook/usuarios/UsuarioRepository.java#L16)
</details>

#### 🟡 6.13 Os repositórios são interfaces. Quem escreve a classe que implementa os métodos deles? Por que aqui aparece `extends`, e não `implements`?

<details>
<summary>Ver resposta</summary>

O **Spring Data** cria a classe que implementa a interface quando a aplicação sobe. A dupla só declara os métodos.

Aparece `extends` porque é uma **interface herdando de outra interface**: `UsuarioRepository extends JpaRepository<Usuario, Long>`. Assim ela ganha `save`, `findById` e outros métodos prontos. Uma **classe** usaria `implements` para implementar uma interface.

O `<Usuario, Long>` são **generics**: dizem que a entidade é `Usuario` e o tipo do ID é `Long`.

Código: [UsuarioRepository.java:12](../../src/main/java/javabook/usuarios/UsuarioRepository.java#L12)
</details>

#### 🟡 6.14 `List`, `Map`, `Set` e `Deque` são interfaces do Java. Por que o código escreve `Map<Long, LivroEmprestado> ranking = new HashMap<>()`, e não `HashMap<...> ranking = new HashMap<>()`?

<details>
<summary>Ver resposta</summary>

A variável tem o tipo da **interface** (`Map`), e o objeto é de uma **classe que implementa a interface** (`HashMap`). O resto do método só usa o que a interface promete (`compute`, `values`...). Se um dia trocarmos `HashMap` por `TreeMap`, só a linha do `new` muda.

O mesmo padrão aparece em outros lugares:

| Interface | Classe que implementa | Onde |
|---|---|---|
| `Map` | `HashMap` e `TreeMap` | [Relatorios.java:47](../../src/main/java/javabook/relatorios/Relatorios.java#L47) e [Relatorios.java:53](../../src/main/java/javabook/relatorios/Relatorios.java#L53) |
| `Set` | `HashSet` | [Relatorios.java:50](../../src/main/java/javabook/relatorios/Relatorios.java#L50) |
| `List` | `ArrayList` | [Livro.java:54](../../src/main/java/javabook/catalogo/Livro.java#L54) |
| `Deque` | `ArrayDeque` | [Circulacao.java:179](../../src/main/java/javabook/circulacao/Circulacao.java#L179) |

Isso já é o começo do polimorfismo (veja a 6.18).
</details>

#### 🔴 6.15 Qual a diferença entre uma interface e uma classe abstrata? O JavaBook tem alguma interface ou classe abstrata **criada pela dupla**?

<details>
<summary>Ver resposta</summary>

| | Interface | Classe abstrata |
|---|---|---|
| Palavra-chave | `interface`, usada com `implements` | `abstract class`, usada com `extends` |
| Atributos | Só constantes (`public static final`) | Pode ter atributos normais, inclusive `protected` |
| Métodos | Diz o que fazer, sem o como | Pode misturar métodos prontos e métodos `abstract` |
| Quantas por classe | Uma classe pode implementar várias | Uma classe só pode estender uma |
| Pode dar `new`? | Não | Não |

Nos slides, o exemplo do banco usa as duas juntas: a interface `InterfaceConta` define as operações, a classe abstrata `Conta` implementa a parte comum, e `ContaCorrente`, `Poupanca` e `Ouro` completam o resto.

O JavaBook **ainda não tem** nenhuma interface criada pela dupla com `implements`, nem classe abstrata. Os repositórios são interfaces, mas quem as implementa é o Spring. Veja na 6.21 uma ideia de como incluir as duas coisas.
</details>

### Polimorfismo (Unidade 09)

#### 🟢 6.16 O que é **sobrecarga**? Mostre dois exemplos no JavaBook.

<details>
<summary>Ver resposta</summary>

Sobrecarga é usar o **mesmo nome** para operações diferentes, que se distinguem pelos parâmetros.

1. **Construtores de `Usuario`:** um sem parâmetros (para o JPA) e outro com nome, e-mail e hash da senha (para o cadastro).
2. **Construtores de `ResponseStatusException`:** o `AcessoUsuario` usa a versão com 2 parâmetros (status e mensagem). A `Circulacao` usa a versão com 3 (status, mensagem e a exceção original).

O Java escolhe qual versão chamar olhando a quantidade e os tipos dos argumentos.

Código: [Usuario.java:56](../../src/main/java/javabook/usuarios/Usuario.java#L56), [Usuario.java:60](../../src/main/java/javabook/usuarios/Usuario.java#L60), [AcessoUsuario.java:56](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L56) e [Circulacao.java:110](../../src/main/java/javabook/circulacao/Circulacao.java#L110)
</details>

#### 🟡 6.17 O que é **coerção**? Encontre um exemplo no cálculo da multa.

<details>
<summary>Ver resposta</summary>

Coerção é a **conversão automática de tipo**, sem typecast. Em `Math.max(0, ChronoUnit.DAYS.between(...))`, o `between` devolve um `long`, e o `0` é um `int`. O Java converte o `0` para `long` sozinho, e então usa a versão de `Math.max` para dois `long`.

Outro exemplo: em `total.retiradas() + 1`, o `1` (`int`) vira `long` para somar com `retiradas()`.

Código: [Emprestimo.java:80](../../src/main/java/javabook/circulacao/Emprestimo.java#L80) e [Relatorios.java:100](../../src/main/java/javabook/relatorios/Relatorios.java#L100)
</details>

#### 🟡 6.18 O que é polimorfismo de **inclusão**? Onde ele já acontece no JavaBook, mesmo sem uma interface da dupla?

<details>
<summary>Ver resposta</summary>

É quando um lugar que espera um tipo `T` aceita um objeto de um subtipo de `T`. "Onde se espera um valor do tipo X, pode-se receber um valor do tipo Y."

Exemplos no JavaBook:

- **Coleções:** a variável `Map` recebe um `HashMap` num lugar e um `TreeMap` em outro. O código chama `computeIfAbsent` do mesmo jeito, e cada classe faz do seu jeito (o `TreeMap` mantém a ordem, o `HashMap` não).
- **Exceções:** um método que lança `ExemplarIndisponivelException` está lançando também um `IllegalStateException`, porque a filha **é uma** mãe. Um `catch (IllegalStateException erro)` pegaria as duas exceções do catálogo.

Código: [Relatorios.java:47](../../src/main/java/javabook/relatorios/Relatorios.java#L47), [Relatorios.java:53](../../src/main/java/javabook/relatorios/Relatorios.java#L53) e [Circulacao.java:108](../../src/main/java/javabook/circulacao/Circulacao.java#L108)
</details>

#### 🔴 6.19 O campo `usuarios` do `AcessoUsuario` tem o tipo `UsuarioRepository`. Se você escrevesse `System.out.println(usuarios.getClass().getSimpleName())`, apareceria `UsuarioRepository`? Por quê?

<details>
<summary>Ver resposta</summary>

Não. `UsuarioRepository` é uma interface, e não existe objeto de interface. O objeto é de uma classe que o Spring gerou para implementá-la, e o `getClass()` mostra a **classe real do objeto**, não o tipo da variável. Apareceria um nome gerado, parecido com `$Proxy123`.

Isso é polimorfismo de inclusão: a variável é do tipo da interface, e o objeto é de uma classe que a implementa.

Código: [AcessoUsuario.java:22](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L22)
</details>

#### 🔴 6.20 O que fazem `instanceof` e o downcast? O JavaBook usa algum deles? Escreva um exemplo com as exceções do catálogo.

<details>
<summary>Ver resposta</summary>

- **`instanceof`** pergunta se um objeto é de uma classe (ou de uma subclasse dela) e devolve `true` ou `false`.
- **Downcast** é converter o objeto explicitamente com `(Classe) objeto`. Se o objeto não for daquele tipo, acontece uma `ClassCastException` durante a execução.

O JavaBook **não usa** nenhum dos dois. Quem faz esse papel são os blocos `catch`, que já escolhem a exceção pelo tipo. Um exemplo de como seria:

```java
IllegalStateException erro = new ExemplarIndisponivelException();
if (erro instanceof ExemplarIndisponivelException) {
    ExemplarIndisponivelException indisponivel = (ExemplarIndisponivelException) erro;
    System.out.println(indisponivel.getMessage());
}
```

O `instanceof` vem antes para o cast nunca falhar.

Atenção ao nome: nos slides, "downcast" aparece como a conversão para a própria classe ou para uma superclasse. Em muitos livros, converter para a superclasse se chama *upcast*, e converter para a subclasse (como no exemplo acima) se chama *downcast*. Use o termo do professor, mas saiba que essa diferença existe.
</details>

#### 🔴 6.21 Como você usaria interface, classe abstrata, herança e polimorfismo juntos para melhorar os avisos (RF12)? Descreva as classes, sem escrever o código completo.

<details>
<summary>Ver resposta</summary>

Uma ideia, no mesmo formato do exemplo `ArrayList<Figura>` dos slides:

1. **Interface `RegraDeAviso`** com o método `gerar(...)`, que devolve os avisos de um empréstimo.
2. **Classe abstrata `RegraDeEmprestimo implements RegraDeAviso`**, com um atributo `protected` (por exemplo, o tipo do aviso) e um construtor.
3. **Três subclasses:** `AvisoConfirmacao`, `AvisoVencimentoProximo` e `AvisoAtraso`. Cada uma chama `super(...)` no construtor e **redefine** `gerar` com `@Override`, com a sua própria regra.
4. **O serviço `Avisos`** guarda uma `List<RegraDeAviso>` e, para cada empréstimo, chama `regra.gerar(...)` **sem saber qual classe está por trás**.

O mesmo comando `gerar` faz coisas diferentes conforme o objeto: isso é polimorfismo. Para criar uma regra nova, bastaria uma subclasse nova, sem mexer no `Avisos`.

Hoje esse trecho usa `if`/`else` dentro do `Avisos`. Antes de mudar o código, combinem com o Eric e registrem a decisão em `docs/decisions.md`.

Código atual: [Avisos.java:56](../../src/main/java/javabook/avisos/Avisos.java#L56)
</details>

#### 🔴 6.22 Explique as lambdas e referências de método do código: `reserva -> reserva.separarExemplar(exemplar)`, `pilha::push` e `ExemplarIndisponivelException::new`.

<details>
<summary>Ver resposta</summary>

São formas curtas de passar uma função como parâmetro:

- **Lambda** `reserva -> reserva.separarExemplar(exemplar)`: "dada uma reserva, separe o exemplar para ela". O `ifPresent` só a executa se a busca encontrou uma reserva.
- **`pilha::push`**: referência a um método de um objeto. Equivale a `e -> pilha.push(e)`.
- **`ExemplarIndisponivelException::new`**: referência a um construtor. Equivale a `() -> new ExemplarIndisponivelException()`. O `orElseThrow` só cria e lança a exceção se a busca voltar vazia.

Código: [Circulacao.java:147](../../src/main/java/javabook/circulacao/Circulacao.java#L147), [Circulacao.java:182](../../src/main/java/javabook/circulacao/Circulacao.java#L182) e [Circulacao.java:200](../../src/main/java/javabook/circulacao/Circulacao.java#L200)
</details>

### Se o professor perguntar por um conceito que ainda falta

Hoje faltam no código da dupla: **redefinição com `@Override`**, **classe abstrata**, **interface com `implements`**, **polimorfismo com classes próprias**, **`instanceof`/downcast** e **`StringBuilder`**. Se a pergunta cair num desses, não invente. Responda em três passos:

1. Diga com honestidade que o conceito ainda não está no código da dupla.
2. Mostre onde algo parecido já acontece com classes do Java (coleções, exceções, repositórios do Spring).
3. Explique onde e como vocês o usariam, como nas perguntas 6.11, 6.20 e 6.21.

---

## Perguntas para treinar em voz alta

Estas perguntas não têm resposta escrita. Respondam juntos, um explicando para o outro, como se o professor estivesse perguntando.

1. Mostre no Postman o caminho completo de um empréstimo: cadastro do leitor, login, retirada, devolução com atraso e a multa no histórico.
2. Por que vocês escolheram Spring Boot e um banco com JPA, em vez de guardar tudo em listas na memória?
3. O que é uma transação, e onde ela aparece no JavaBook?
4. Explique a diferença entre a camada de controller, a de serviço e a de repositório, usando o `POST /emprestimos` como exemplo.
5. Quais conceitos das Unidades 01 a 11 vocês conseguem mostrar no código? E quais ainda faltam?
6. Se a biblioteca quisesse cobrar R$ 2,00 por dia de atraso, qual linha vocês mudariam? E se quisesse um prazo de 14 dias?
7. O que aconteceria com o sistema se alguém apagasse a pasta `data/`?

## Verificação

Você terminou o plano de estudos quando conseguir:

- responder às perguntas 🟢 e 🟡 de todas as etapas sem abrir a resposta;
- explicar pelo menos metade das perguntas 🔴 com suas palavras;
- explicar herança, interface e polimorfismo com os termos dos slides, dizendo onde cada um aparece no JavaBook e o que ainda falta;
- mostrar no Postman o caminho de um empréstimo, da retirada à multa.
