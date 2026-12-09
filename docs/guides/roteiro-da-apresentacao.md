# Roteiro da apresentação

Este roteiro prepara a dupla para as duas partes que o professor disse que vai cobrar:

1. **Os 4 pilares da POO** no código: abstração, encapsulamento, herança e polimorfismo.
2. **A movimentação** de um livro, seguindo os 8 passos da demonstração no Postman, do cadastro ao relatório.

Para cada passo, o roteiro mostra o caminho que o pedido faz dentro do código, na ordem em que as linhas rodam. Durante a apresentação, deixe o Postman e o IntelliJ abertos lado a lado. Envie o pedido no Postman e mostre no IntelliJ as linhas que o atenderam.

> Os links usam números de linha do código no commit `d26d14c`. Se o código mudar, confira os links antes da apresentação.

## Antes de começar

- [ ] A conta de administrador já foi promovida para `ADMIN`, como explica o guia [Autenticação e permissões](autenticacao-e-permissoes.md). O `POST /usuarios` sempre cria um `LEITOR`, então não dá para criar um admin pelo Postman.
- [ ] O ambiente do Postman tem as variáveis `emailAdmin` e `senhaAdmin` com os dados dessa conta.
- [ ] A aplicação está rodando no IntelliJ, e `GET /status` responde `{"status": "ok"}`.
- [ ] Os arquivos principais estão abertos no IntelliJ: `Exemplar.java`, `Circulacao.java`, `Emprestimo.java` e `Relatorios.java`.
- [ ] Vocês combinaram quem fala em cada passo.

---

## Parte 1 — Os 4 pilares no código

Em cada pilar: o que ele significa, onde mostrar no código e uma fala pronta de uns 30 segundos. As falas são um ponto de partida: digam com as palavras de vocês.

### 1. Abstração

**Significado:** representar no código só o que importa para o problema e deixar o resto de fora.

**Onde mostrar:**

- [Livro.java:20](../../src/main/java/javabook/catalogo/Livro.java#L20): a **obra**, com título, autor, ISBN.
- [Exemplar.java:18](../../src/main/java/javabook/catalogo/Exemplar.java#L18): a **cópia física**, só com código, situação e livro.
- [Emprestimo.java:43](../../src/main/java/javabook/circulacao/Emprestimo.java#L43): o empréstimo aponta para a cópia, não para a obra.

> **Fala pronta:** "Na biblioteca de verdade, existe a obra 'Dom Casmurro' e existem as cópias físicas na estante. Nós abstraímos isso em duas classes: `Livro` guarda o que é igual para todas as cópias, e `Exemplar` guarda só o que a biblioteca precisa de cada cópia: o código e a situação. A cor ou o peso da cópia não entram, porque não importam para o sistema. E o empréstimo aponta para o exemplar, porque a biblioteca entrega uma cópia específica e precisa saber qual voltou."

### 2. Encapsulamento

**Significado:** esconder os dados do objeto e deixar que eles mudem só por métodos que conferem as regras.

**Onde mostrar:**

- [Exemplar.java:32](../../src/main/java/javabook/catalogo/Exemplar.java#L32): a situação é `private` e **não tem setter**.
- [Exemplar.java:67](../../src/main/java/javabook/catalogo/Exemplar.java#L67): `emprestar()` só aceita uma cópia `DISPONIVEL`.
- [Exemplar.java:92](../../src/main/java/javabook/catalogo/Exemplar.java#L92): `devolver()` só aceita uma cópia `EMPRESTADO`.
- [Usuario.java:71](../../src/main/java/javabook/usuarios/Usuario.java#L71): o hash da senha só é visível dentro do pacote `usuarios`, por isso nunca aparece no JSON.
- [Livro.java:144](../../src/main/java/javabook/catalogo/Livro.java#L144): a lista de cópias sai como uma cópia que não pode ser alterada.

> **Fala pronta:** "O atributo `situacao` do `Exemplar` é privado e não tem `setSituacao`. Ninguém de fora consegue colocar uma cópia emprestada direto como disponível. A situação só muda pelos métodos `emprestar()` e `devolver()`, e cada um confere a regra antes: se tentar emprestar uma cópia que já está emprestada, o próprio objeto lança uma exceção. O mesmo vale para a senha: o `Usuario` não tem getter público para ela, então ela nunca sai numa resposta."

### 3. Herança

**Significado:** criar uma classe a partir de outra que já existe. A filha herda os atributos e métodos da mãe, numa relação "é um".

**Onde mostrar:**

- [ExemplarIndisponivelException.java:7](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L7): `extends IllegalStateException`.
- [ExemplarIndisponivelException.java:11](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L11): `super(...)` chama o construtor da classe mãe.
- [Circulacao.java:110](../../src/main/java/javabook/circulacao/Circulacao.java#L110): `erro.getMessage()` é um método **herdado**. A nossa classe não o escreve.
- [UsuarioRepository.java:12](../../src/main/java/javabook/usuarios/UsuarioRepository.java#L12): a interface herda `save`, `findById` e outros métodos de `JpaRepository`.

> **Fala pronta:** "Usamos herança nas exceções do catálogo. `ExemplarIndisponivelException` estende `IllegalStateException`: um exemplar indisponível **é um** estado inválido. No construtor, o `super` passa a mensagem para a classe mãe guardar. Por isso, lá na `Circulacao`, conseguimos chamar `erro.getMessage()`, mesmo sem ter escrito esse método: ele foi herdado. Os repositórios também usam herança: `UsuarioRepository` estende `JpaRepository` e ganha `save` e `findById` prontos."

**Seja honesto se perguntarem mais:** fora das exceções e dos repositórios, as classes do domínio não usam herança, nem redefinem métodos com `@Override`. Se perguntarem como seria, vejam a pergunta 6.11 do [plano de estudos](plano-de-estudos.md).

### 4. Polimorfismo

**Significado:** "muitas formas". Um mesmo código funciona com valores de tipos diferentes. Os slides mostram três tipos: coerção, sobrecarga e inclusão.

**Onde mostrar:**

- **Sobrecarga:** [Usuario.java:56](../../src/main/java/javabook/usuarios/Usuario.java#L56) e [Usuario.java:60](../../src/main/java/javabook/usuarios/Usuario.java#L60), dois construtores com o mesmo nome e parâmetros diferentes.
- **Coerção:** [Emprestimo.java:80](../../src/main/java/javabook/circulacao/Emprestimo.java#L80). No `Math.max(0, ...)`, o `0` é `int` e vira `long` sozinho.
- **Inclusão:** [Relatorios.java:47](../../src/main/java/javabook/relatorios/Relatorios.java#L47) e [Relatorios.java:53](../../src/main/java/javabook/relatorios/Relatorios.java#L53). A variável `Map` recebe um `HashMap` num lugar e um `TreeMap` no outro.
- **Inclusão com as nossas exceções:** [Circulacao.java:108](../../src/main/java/javabook/circulacao/Circulacao.java#L108). A exceção filha também **é uma** `IllegalStateException`.

> **Fala pronta:** "Temos os três tipos de polimorfismo dos slides. Sobrecarga: o `Usuario` tem dois construtores com o mesmo nome, um vazio para o banco e outro para o cadastro, e o Java escolhe pelos parâmetros. Coerção: no cálculo da multa, o `Math.max` compara o `0`, que é `int`, com os dias de atraso, que são `long`, e o Java converte sozinho. Inclusão: no relatório, a variável é do tipo `Map`, mas num lugar o objeto é um `HashMap` e no outro um `TreeMap`. O código chama os mesmos métodos, e cada classe responde do seu jeito: o `TreeMap` mantém os anos em ordem."

**Seja honesto se perguntarem mais:** o polimorfismo de inclusão aparece com classes do Java, mas ainda não com uma hierarquia criada pela dupla, como o exemplo `ArrayList<Figura>` dos slides. Se perguntarem como seria, expliquem a ideia da pergunta 6.21 do [plano de estudos](plano-de-estudos.md): uma interface `RegraDeAviso` com uma classe para cada tipo de aviso.

---

## Parte 2 — A movimentação, passo a passo

### Visão geral dos 8 passos

| Passo | Pedido na coleção do Postman | Rota | Quem pode | Resposta esperada |
|---|---|---|---|---|
| 1 | Cadastrar usuário + Entrar como administrador | `POST /usuarios` e `POST /usuarios/login` | Público | `201` e `200` |
| 2 | Add Livro (Dom Casmurro) | `POST /livros` | Só ADMIN | `201` |
| 3 | Cadastrar exemplar | `POST /livros/{livroId}/exemplares` | Só ADMIN | `201`, cópia `DISPONIVEL` |
| 4 e 5 | Registrar retirada presencial | `POST /emprestimos` | OPERADOR ou ADMIN | `201`, prazo de 7 dias |
| 6 | Consultar exemplar após a retirada | `GET /livros/{livroId}/exemplares` | Público | `200`, cópia `EMPRESTADO` |
| 7 | Registrar devolução no prazo | `POST /emprestimos/{id}/devolucao` | OPERADOR ou ADMIN | `200`, multa `0.00` |
| 8 | Consultar relatório do mês atual | `GET /relatorios` | Só ADMIN | `200`, com a movimentação do mês |

> **Sobre os passos 4 e 5:** no JavaBook, "fazer o empréstimo" e "registrar a retirada" são a **mesma operação**, a mesma rota `POST /emprestimos`. A retirada no balcão é o próprio empréstimo. Uma sugestão: no passo 5, rodem o pedido **"Tentar emprestar a mesma cópia"**. Ele responde `409` e mostra a regra do encapsulamento funcionando.

### Passo 1 — Cadastrar o leitor e entrar como administrador

**No Postman:** "Cadastrar usuário" envia:

```json
{ "nome": "Leitor de Teste", "email": "leitor...@example.com", "senha": "SenhaDeTeste123" }
```

Depois, "Entrar como administrador" faz o login com a conta que já foi promovida e guarda o token.

**Caminho no código (cadastro):**

1. [UsuarioController.java:50](../../src/main/java/javabook/usuarios/UsuarioController.java#L50): o Spring entrega o JSON ao método `cadastrar`.
2. [UsuarioController.java:57](../../src/main/java/javabook/usuarios/UsuarioController.java#L57): confere nome e e-mail (senão, `400`).
3. [UsuarioController.java:66](../../src/main/java/javabook/usuarios/UsuarioController.java#L66): e-mail já usado? Então `409`.
4. [UsuarioController.java:71](../../src/main/java/javabook/usuarios/UsuarioController.java#L71): o BCrypt transforma a senha em hash.
5. [Usuario.java:66](../../src/main/java/javabook/usuarios/Usuario.java#L66): o construtor define o papel `LEITOR`.
6. [UsuarioController.java:73](../../src/main/java/javabook/usuarios/UsuarioController.java#L73): `save()` grava no banco e devolve o usuário com o ID.
7. [UsuarioController.java:148](../../src/main/java/javabook/usuarios/UsuarioController.java#L148): a resposta leva só ID, nome, e-mail e papel.

**Caminho no código (login):**

1. [UsuarioController.java:94](../../src/main/java/javabook/usuarios/UsuarioController.java#L94): o BCrypt compara a senha digitada com o hash.
2. [UsuarioController.java:99](../../src/main/java/javabook/usuarios/UsuarioController.java#L99): sorteia um token novo.
3. [UsuarioController.java:103](../../src/main/java/javabook/usuarios/UsuarioController.java#L103): guarda **o hash do token**, que vale por 24 horas.

**O que muda no banco:** uma linha nova na tabela `usuario`, com `papel = LEITOR` e a senha só como hash. No login, o admin ganha um `token_hash` e um `token_expira_em`.

**Pilar:** encapsulamento. A senha nunca sai numa resposta.

**Pergunta provável:** *"Por que não dá para cadastrar o admin pelo Postman?"*
Porque o construtor de `Usuario` sempre define `LEITOR`. Se o cadastro público aceitasse o papel no JSON, qualquer pessoa poderia se cadastrar como `ADMIN`.

### Passo 2 — Cadastrar o livro

**No Postman:** "Add Livro (Dom Casmurro)", com o token do admin no cabeçalho `Authorization: Bearer ...`.

**Caminho no código:**

1. [LivroController.java:35](../../src/main/java/javabook/catalogo/LivroController.java#L35): o `POST /livros` chega a `cadastrar`.
2. [LivroController.java:42](../../src/main/java/javabook/catalogo/LivroController.java#L42): exige o papel ADMIN, antes de qualquer validação.
3. [AcessoUsuario.java:30](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L30): `autenticar` descobre o dono do token (senão, `401`).
4. [AcessoUsuario.java:55](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L55): o papel não é ADMIN? Então `403`.
5. [LivroController.java:45](../../src/main/java/javabook/catalogo/LivroController.java#L45): o título é obrigatório (senão, `400`).
6. [LivroController.java:51](../../src/main/java/javabook/catalogo/LivroController.java#L51): ISBN repetido? Então `409`.
7. [LivroController.java:56](../../src/main/java/javabook/catalogo/LivroController.java#L56): cria o objeto `Livro`.
8. [LivroController.java:63](../../src/main/java/javabook/catalogo/LivroController.java#L63): `save()` grava e devolve o livro com o ID.

**O que muda no banco:** uma linha nova na tabela `livro`.

**Pilar:** abstração. `Livro` é a obra, sem nenhuma informação de cópia.

**Pergunta provável:** *"Qual a diferença entre 401 e 403?"*
`401`: o sistema não sabe quem você é (sem token, token errado ou vencido). `403`: o sistema sabe quem você é, mas o seu papel não permite.

### Passo 3 — Cadastrar o exemplar

**No Postman:** "Cadastrar exemplar", com o token do admin. Corpo: `{ "codigo": "JB-..." }`.

**Caminho no código:**

1. [ExemplarController.java:39](../../src/main/java/javabook/catalogo/ExemplarController.java#L39): o pedido chega a `cadastrar`, com o `livroId` vindo do endereço.
2. [ExemplarController.java:46](../../src/main/java/javabook/catalogo/ExemplarController.java#L46): exige o papel ADMIN.
3. [ExemplarController.java:50](../../src/main/java/javabook/catalogo/ExemplarController.java#L50): busca o livro com trava (senão, `404`).
4. [ExemplarController.java:62](../../src/main/java/javabook/catalogo/ExemplarController.java#L62): código repetido? Então `409`.
5. [ExemplarController.java:68](../../src/main/java/javabook/catalogo/ExemplarController.java#L68) e [Exemplar.java:48](../../src/main/java/javabook/catalogo/Exemplar.java#L48): a cópia nova nasce `DISPONIVEL`.
6. [ExemplarController.java:71](../../src/main/java/javabook/catalogo/ExemplarController.java#L71): o livro adiciona a cópia...
7. [Livro.java:117](../../src/main/java/javabook/catalogo/Livro.java#L117) e [Exemplar.java:54](../../src/main/java/javabook/catalogo/Exemplar.java#L54): ...e a cópia passa a apontar para o livro.
8. [ExemplarController.java:72](../../src/main/java/javabook/catalogo/ExemplarController.java#L72): `save()` grava a cópia.

**O que muda no banco:** uma linha nova na tabela `exemplar`, com `situacao = DISPONIVEL` e `livro_id` apontando para o livro.

**Pilares:** abstração (obra × cópia) e encapsulamento. `vincularAoLivro` não é `public`, e só o pacote `catalogo` liga uma cópia a um livro. Também aparece a **associação** (Unidade 06) e a **passagem de referência** (Unidade 05): o livro altera o próprio objeto `exemplar` recebido.

**Pergunta provável:** *"Por que livro e exemplar são classes separadas?"*
Porque um livro pode ter várias cópias, e cada uma tem o seu código e a sua situação. Se tudo ficasse numa classe só, os dados da obra se repetiriam em cada cópia.

### Passos 4 e 5 — Registrar o empréstimo (retirada no balcão)

**No Postman:** "Registrar retirada presencial", com o token do admin. Corpo:

```json
{ "usuarioId": 2, "codigoExemplar": "JB-..." }
```

**Caminho no código:**

1. [EmprestimoController.java:37](../../src/main/java/javabook/circulacao/EmprestimoController.java#L37): o `POST /emprestimos` chega a `registrarRetirada`.
2. [EmprestimoController.java:42](../../src/main/java/javabook/circulacao/EmprestimoController.java#L42) e [AcessoUsuario.java:62](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L62): exige OPERADOR ou ADMIN.
3. [EmprestimoController.java:43](../../src/main/java/javabook/circulacao/EmprestimoController.java#L43): passa o trabalho para o serviço `Circulacao`.
4. [Circulacao.java:82](../../src/main/java/javabook/circulacao/Circulacao.java#L82): `registrarRetirada` começa uma **transação** (`@Transactional`).
5. [Circulacao.java:92](../../src/main/java/javabook/circulacao/Circulacao.java#L92): o usuário precisa ser um leitor.
6. [Circulacao.java:99](../../src/main/java/javabook/circulacao/Circulacao.java#L99): descobre de qual livro é a cópia...
7. [Circulacao.java:101](../../src/main/java/javabook/circulacao/Circulacao.java#L101) e [LivroRepository.java:27](../../src/main/java/javabook/catalogo/LivroRepository.java#L27): ...e **trava** esse livro no banco até o fim da transação.
8. [Circulacao.java:104](../../src/main/java/javabook/circulacao/Circulacao.java#L104): só depois da trava, lê a cópia.
9. [Circulacao.java:190](../../src/main/java/javabook/circulacao/Circulacao.java#L190): a cópia não está separada para uma reserva, então é o caso comum...
10. [Exemplar.java:67](../../src/main/java/javabook/catalogo/Exemplar.java#L67): ...`emprestar()` confere se está `DISPONIVEL` e muda para `EMPRESTADO`.
11. [Circulacao.java:108](../../src/main/java/javabook/circulacao/Circulacao.java#L108): se a cópia não estava disponível, a exceção vira `409`.
12. [Circulacao.java:114](../../src/main/java/javabook/circulacao/Circulacao.java#L114): calcula as datas, hoje e hoje + 7 dias.
13. [Circulacao.java:116](../../src/main/java/javabook/circulacao/Circulacao.java#L116): grava o empréstimo novo.
14. [EmprestimoController.java:46](../../src/main/java/javabook/circulacao/EmprestimoController.java#L46): monta a resposta só com o necessário.

**O que muda no banco:**

- Tabela `emprestimo`: uma linha nova, com `data_retirada` hoje, `data_prevista_devolucao` daqui a 7 dias e `data_devolucao` vazia.
- Tabela `exemplar`: a cópia passa a `EMPRESTADO`. Ninguém chamou `save()` para isso: o Hibernate percebeu a mudança no fim da transação (**dirty checking**).

**Pilares:** encapsulamento (`emprestar()` protege a regra), herança e polimorfismo (a exceção filha de `IllegalStateException`, tratada no `catch`).

**Perguntas prováveis:**

- *"E se dois operadores emprestarem a mesma cópia ao mesmo tempo?"*
  A trava do livro faz o segundo pedido esperar o primeiro terminar. Quando ele lê a cópia, ela já está `EMPRESTADO`, e ele recebe `409`.
- *"Por que o empréstimo aponta para o exemplar e não para o livro?"*
  Porque a biblioteca entrega uma cópia específica e precisa saber qual voltou.

### Passo 6 — Consultar o exemplar depois da retirada

**No Postman:** "Consultar exemplar após a retirada", sem token, porque a consulta é pública.

**Caminho no código:**

1. [ExemplarController.java:77](../../src/main/java/javabook/catalogo/ExemplarController.java#L77): o `GET` chega a `consultar`.
2. [ExemplarController.java:80](../../src/main/java/javabook/catalogo/ExemplarController.java#L80): busca o livro (senão, `404`).
3. [Livro.java:123](../../src/main/java/javabook/catalogo/Livro.java#L123): conta as cópias.
4. [Livro.java:131](../../src/main/java/javabook/catalogo/Livro.java#L131): percorre as cópias e conta as disponíveis.
5. [Livro.java:144](../../src/main/java/javabook/catalogo/Livro.java#L144): devolve a lista protegida.

**Resposta esperada:** `"quantidade": 1`, `"disponiveis": 0` e a cópia com `"situacao": "EMPRESTADO"`.

**Pilares:** encapsulamento (a lista sai protegida) e abstração (a quantidade é calculada, não guardada).

**Pergunta provável:** *"Por que a quantidade de exemplares não fica numa coluna do banco?"*
Porque um número guardado à parte poderia ficar diferente das cópias que existem de verdade. Contando a lista, ele está sempre certo.

### Passo 7 — Registrar a devolução no prazo

**No Postman:** "Registrar devolução no prazo", com o token do admin. Não tem corpo: o ID do empréstimo vai no endereço.

**Caminho no código:**

1. [EmprestimoController.java:56](../../src/main/java/javabook/circulacao/EmprestimoController.java#L56): o pedido chega a `registrarDevolucao`.
2. [EmprestimoController.java:60](../../src/main/java/javabook/circulacao/EmprestimoController.java#L60): exige OPERADOR ou ADMIN.
3. [Circulacao.java:122](../../src/main/java/javabook/circulacao/Circulacao.java#L122): começa a transação da devolução.
4. [Circulacao.java:125](../../src/main/java/javabook/circulacao/Circulacao.java#L125): trava o livro.
5. [Circulacao.java:131](../../src/main/java/javabook/circulacao/Circulacao.java#L131): já foi devolvido? Então `409`.
6. [Circulacao.java:138](../../src/main/java/javabook/circulacao/Circulacao.java#L138) e [Exemplar.java:92](../../src/main/java/javabook/catalogo/Exemplar.java#L92): `devolver()` muda a cópia de `EMPRESTADO` para `DISPONIVEL`.
7. [Circulacao.java:146](../../src/main/java/javabook/circulacao/Circulacao.java#L146): procura o primeiro da fila de reservas. Na demonstração não há ninguém, então a cópia continua `DISPONIVEL`.
8. [Circulacao.java:150](../../src/main/java/javabook/circulacao/Circulacao.java#L150) e [Emprestimo.java:76](../../src/main/java/javabook/circulacao/Emprestimo.java#L76): grava a data de hoje e calcula a multa.
9. [Emprestimo.java:80](../../src/main/java/javabook/circulacao/Emprestimo.java#L80): dias de atraso = `Math.max(0, ...)`. Devolvido antes do vencimento, a diferença é negativa, então vale 0.
10. [Emprestimo.java:81](../../src/main/java/javabook/circulacao/Emprestimo.java#L81): multa = R$ 1,00 × 0 = R$ 0,00.

**O que muda no banco:** o empréstimo ganha `data_devolucao` e `valor_multa = 0.00`, e a cópia volta a `DISPONIVEL`. Tudo sem `save()`, pelo dirty checking.

**Pilares:** encapsulamento (`devolver()` e `registrarDevolucao` protegem as regras) e polimorfismo por coerção (o `0` vira `long` no `Math.max`).

**Perguntas prováveis:**

- *"E se o leitor devolvesse 3 dias depois do vencimento?"*
  `ChronoUnit.DAYS.between` daria 3, e a multa seria R$ 1,00 × 3 = R$ 3,00.
- *"Por que a multa usa `BigDecimal` e não `double`?"*
  O `double` erra centavos em contas simples. O `BigDecimal` faz contas exatas, como dinheiro exige.

### Passo 8 — Consultar o relatório do mês (a movimentação)

**No Postman:** "Consultar relatório do mês atual", com o token do admin e sem datas.

**Caminho no código:**

1. [RelatorioController.java:34](../../src/main/java/javabook/relatorios/RelatorioController.java#L34): o `GET /relatorios` chega a `consultar`.
2. [RelatorioController.java:41](../../src/main/java/javabook/relatorios/RelatorioController.java#L41): exige o papel ADMIN.
3. [RelatorioController.java:44](../../src/main/java/javabook/relatorios/RelatorioController.java#L44): sem datas, usa o mês atual inteiro, do dia 1 ao último dia.
4. [Relatorios.java:45](../../src/main/java/javabook/relatorios/Relatorios.java#L45): `gerar` prepara as coleções: `HashMap` para o ranking, `HashSet` para os leitores e `TreeMap` para os anos.
5. [Relatorios.java:56](../../src/main/java/javabook/relatorios/Relatorios.java#L56) e [EmprestimoRepository.java:40](../../src/main/java/javabook/circulacao/EmprestimoRepository.java#L40): busca os empréstimos com retirada **ou** devolução no período.
6. [Relatorios.java:61](../../src/main/java/javabook/relatorios/Relatorios.java#L61): a retirada foi no período? Então soma no ranking, nos leitores ativos e na movimentação.
7. [Relatorios.java:68](../../src/main/java/javabook/relatorios/Relatorios.java#L68): a devolução foi no período? Então soma na movimentação e nas multas.
8. [Relatorios.java:106](../../src/main/java/javabook/relatorios/Relatorios.java#L106): na primeira vez que aparece um ano, cria a **matriz** `long[12][2]` dele: 12 meses × (retiradas, devoluções).
9. [Relatorios.java:108](../../src/main/java/javabook/relatorios/Relatorios.java#L108): soma 1 na célula do mês e do tipo de movimento. Dezembro fica na linha 11, porque o índice começa em 0.
10. [Relatorios.java:80](../../src/main/java/javabook/relatorios/Relatorios.java#L80): ordena o ranking pelo número de retiradas.
11. [Relatorios.java:112](../../src/main/java/javabook/relatorios/Relatorios.java#L112): transforma as matrizes numa lista de meses...
12. [Relatorios.java:119](../../src/main/java/javabook/relatorios/Relatorios.java#L119): ...pulando os meses sem movimento.

**Resposta esperada:** num banco que só tem a demonstração, o relatório fica parecido com isto (alguns campos foram omitidos para ficar mais curto). Se o banco já tiver outros empréstimos do mês, os números serão maiores.

```json
{
  "livrosMaisEmprestados": [ { "titulo": "Dom Casmurro", "retiradas": 1 } ],
  "usuariosAtivos": 1,
  "inadimplencia": { "emprestimosEmAtraso": [], "totalMultasRegistradas": 0.00 },
  "movimentacao": [ { "mes": "2026-12", "retiradas": 1, "devolucoes": 1 } ]
}
```

**Como a movimentação chega a esses números:** a retirada do passo 4 e a devolução do passo 7 aconteceram em dezembro. A retirada soma 1 em `meses[11][RETIRADAS]`, e a devolução soma 1 em `meses[11][DEVOLUCOES]`. Como só dezembro tem movimento, a lista final tem uma linha só: `"2026-12"`, 1 retirada e 1 devolução.

**Conceitos que aparecem:** matriz e vetor (Unidade 04), `HashMap`, `HashSet` e `TreeMap` (Unidade 08), e polimorfismo de inclusão: a variável `Map` recebe classes diferentes.

**Perguntas prováveis:**

- *"Por que um `HashSet` para os usuários ativos?"*
  Porque o conjunto não aceita repetição. Um leitor com três empréstimos conta uma vez só.
- *"Por que um `TreeMap` para os anos?"*
  Porque ele mantém as chaves em ordem. Assim os meses saem do mais antigo para o mais novo, sem precisar ordenar depois.
- *"Um livro retirado em novembro e devolvido em dezembro aparece no relatório de dezembro?"*
  Aparece só como **devolução**. A consulta busca retirada **ou** devolução no período, mas [Relatorios.java:61](../../src/main/java/javabook/relatorios/Relatorios.java#L61) só conta a retirada se ela for do período, e [Relatorios.java:68](../../src/main/java/javabook/relatorios/Relatorios.java#L68) conta a devolução.

---

## Resumo em uma folha

| Passo | Pilar principal | Linha para mostrar |
|---|---|---|
| 1. Cadastro e login | Encapsulamento | [Usuario.java:71](../../src/main/java/javabook/usuarios/Usuario.java#L71) |
| 2. Livro | Abstração | [Livro.java:20](../../src/main/java/javabook/catalogo/Livro.java#L20) |
| 3. Exemplar | Abstração | [Exemplar.java:18](../../src/main/java/javabook/catalogo/Exemplar.java#L18) |
| 4 e 5. Empréstimo | Encapsulamento e herança | [Exemplar.java:67](../../src/main/java/javabook/catalogo/Exemplar.java#L67) e [ExemplarIndisponivelException.java:7](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L7) |
| 6. Consulta | Encapsulamento | [Livro.java:144](../../src/main/java/javabook/catalogo/Livro.java#L144) |
| 7. Devolução | Polimorfismo (coerção) | [Emprestimo.java:80](../../src/main/java/javabook/circulacao/Emprestimo.java#L80) |
| 8. Relatório | Polimorfismo (inclusão) | [Relatorios.java:53](../../src/main/java/javabook/relatorios/Relatorios.java#L53) |

Para estudar cada conceito com mais calma, use o [mapa de conceitos de POO](mapa-de-conceitos-poo.md) e o [plano de estudos](plano-de-estudos.md).
