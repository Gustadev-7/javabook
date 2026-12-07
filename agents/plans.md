# Planos de implementação

Registre aqui os planos que a dupla precisa consultar ao retomar o trabalho. Use a [lista de tarefas](../docs/tasks.md) para acompanhar o andamento geral.

Para cada etapa, indique o status, o objetivo, os arquivos envolvidos, o que os alunos vão aprender e como vão verificar o resultado. Marque como aprovada só depois da confirmação de um aluno. Siga o [fluxo de implementação e revisão](../AGENTS.md#implementation-and-review-workflow). Os testes vêm depois da revisão dos alunos.

Antes de propor o código, consulte o [requisito da etapa](../docs/requirements.md), as [decisões](../docs/decisions.md) e os [diagramas](../docs/diagrams/entity-relationship.md). Inclua um exemplo verificável e indique qualquer decisão em aberto que afete a etapa.

## Base Spring Boot

**Status:** inicialização verificada pelo aluno. A base está registrada no commit `24945b4`.

**Resultado:** o Maven Wrapper usou Java 21.0.11, e o log mostrou `Started JavaBookApplication` com o Tomcat na porta `8080`.

## Simplificar o pacote raiz

**Status:** aprovado para execução guiada.

**Objetivo:** usar o pacote `javabook` e ligar a declaração `package` à localização do arquivo Java. Os arquivos, a estrutura futura e a verificação estão na [decisão sobre pacotes](../docs/decisions.md#organização-dos-pacotes).

**Como verificar:** executar `mvnw.cmd clean test-compile` e iniciar a aplicação com `mvnw.cmd spring-boot:run`.

## Primeira rota HTTP

**Status:** proposto.

**Objetivo:** criar `GET /status` e entender como o Spring encaminha uma requisição para um método Java.

**Arquivo previsto:** `src/main/java/javabook/StatusController.java`, após simplificar o pacote raiz.

**Como verificar:** enviar `GET /status` pelo Postman e obter `200 OK` com `{"status":"ok"}`. Identificar qual método recebeu a requisição e onde a resposta foi definida.

## Primeiros passos do catálogo (RF04 a RF06)

**Status:** próximos planos, a detalhar um por vez.

1. Configurar H2 em arquivo com JPA e Hibernate e gravar um livro. Reiniciar a aplicação e verificar se o livro ainda existe.
2. Cadastrar exemplares físicos com código único e conferir a quantidade associada ao livro.
3. Buscar por título. Como exemplo para revisão, buscar por `Casmurro` encontra *Dom Casmurro* e um título inexistente retorna uma lista vazia.

O acesso administrativo ao cadastro faz parte do RF04. A etapa de teste da persistência precisa ser integrada ao controle de permissões definido no RF03 antes de considerar o cadastro completo.

## Primeira rota protegida (RF02 e RF03)

**Status:** testes executados com H2 em memória.

**Objetivo:** consultar a própria conta com `GET /usuarios/me` e entender como o token identifica o usuário. Essa consulta inicia o trabalho de perfil e acesso.

**Arquivos:** `UsuarioController.java`, `UsuarioRepository.java` e o [diagrama de classes](../docs/diagrams/classes.md).

**Como verificar depois da revisão:** fazer login, copiar o token e enviar `Authorization: Bearer <token>` para obter `200 OK` com os dados da conta. Enviar a requisição sem token, com token incorreto ou vencido, ou com o token substituído por um novo login deve retornar `401 Unauthorized`.

## Permissões do catálogo (RF03 e RF04)

**Status:** teste de inicialização e duas execuções completas da coleção aprovados com H2 em memória.

**Objetivo:** reutilizar a validação do token e exigir o papel `ADMIN` para cadastrar livros e exemplares.

**Arquivos:** `AcessoUsuario.java`, `UsuarioController.java`, `LivroController.java`, `ExemplarController.java`, [diagrama de classes](../docs/diagrams/classes.md) e [guia de autenticação e permissões](../docs/guides/autenticacao-e-permissoes.md).

**Como verificar depois da revisão:** conferir `401` sem token válido, `403` com token de leitor e `201` com token administrativo e dados válidos. Conferir que as consultas continuam públicas e atualizar a coleção Postman.

## Atualizar o próprio perfil (RF02)

**Status:** teste de inicialização e duas execuções da coleção aprovados com H2 em memória.

**Objetivo:** editar nome e e-mail com `PUT /usuarios/me`. O token identifica a conta. O e-mail continua sendo o identificador usado no login.

**Arquivos:** `UsuarioController.java`, `Usuario.java` e o [diagrama de classes](../docs/diagrams/classes.md).

**Como verificar depois da revisão:** conferir a atualização com `GET /usuarios/me`, repetir o `PUT` com o mesmo e-mail e testar dados inválidos, e-mail de outra conta e token ausente. Verificar também que a conta entra com o novo e-mail.

## Retirada presencial (RF07)

**Status:** teste de inicialização, duas execuções da coleção e teste de retirada simultânea aprovados com H2 em memória.

**Objetivo:** registrar em `POST /emprestimos` a retirada de uma cópia física por um leitor, com prazo de sete dias corridos. A operação é restrita a operadores e administradores.

**Arquivos:** pacote `javabook.circulacao`, classes `Exemplar`, `ExemplarRepository` e `AcessoUsuario`, além dos diagramas de [classes](../docs/diagrams/classes.md) e [entidade-relacionamento](../docs/diagrams/entity-relationship.md).

**Como verificar depois da revisão:** realizar a retirada e consultar o exemplar para ver a situação `EMPRESTADO`. Repetir a retirada da mesma cópia para verificar `409`. Conferir `403` ao tentar registrar a retirada com um token de leitor.

## Devolução e multa (RF10 e RF11)

**Status:** teste de inicialização, duas execuções da coleção e testes de atraso e devolução simultânea aprovados com H2 em memória.

**Objetivo:** registrar a devolução em `POST /emprestimos/{id}/devolucao`, liberar a cópia e calcular R$ 1,00 por dia corrido de atraso.

**Arquivos:** `Emprestimo.java`, `EmprestimoController.java`, `EmprestimoRepository.java`, `Circulacao.java`, `Exemplar.java` e os diagramas de [classes](../docs/diagrams/classes.md) e [entidade-relacionamento](../docs/diagrams/entity-relationship.md).

**Como verificar depois da revisão:** devolver no prazo e conferir multa zero e exemplar disponível. Em um H2 isolado, ajustar a data prevista de um empréstimo de teste para simular atraso e conferir o valor gravado. Repetir a devolução para verificar `409` e testar os papéis de acesso.

## Fila de reservas (RF08 e RF10)

**Status:** teste de inicialização, duas execuções completas da coleção e teste de reserva simultânea aprovados com H2 em memória.

**Objetivo:** entrar na fila por `POST /livros/{livroId}/reservas`, separar a cópia devolvida para o primeiro leitor em espera e concluir a reserva na retirada.

**Arquivos:** `Reserva.java`, `SituacaoReserva.java`, `ReservaRepository.java`, `ReservaController.java`, `Circulacao.java`, repositórios de livro, empréstimo e exemplar, `Exemplar.java`, `ExemplarController.java` e diagramas.

**Como verificar depois da revisão:** colocar dois leitores na fila pela mesma cópia, recusar uma reserva duplicada, devolver e confirmar que só o primeiro pode retirar. Devolver novamente e conferir que a cópia foi separada para o segundo leitor.

## Renovação e histórico (RF02 e RF09)

**Status:** teste de inicialização, duas execuções completas da coleção e teste de renovação com cópia separada aprovados com H2 em memória.

**Objetivo:** usar `POST /emprestimos/{id}/renovacao` para acrescentar sete dias corridos à data prevista atual e `GET /emprestimos/me` para consultar os próprios empréstimos.

**Arquivos:** `EmprestimoController.java`, `Circulacao.java`, `Emprestimo.java`, repositórios de empréstimo e reserva, `Exemplar.java` e diagramas.

**Como verificar depois da revisão:** conferir as datas antes e depois da renovação. Tentar renovar empréstimos devolvidos, de outro leitor e de livros com reserva pendente. Consultar o histórico de dois leitores e conferir a ordem e a separação dos dados.

## Avisos automáticos (RF12)

**Status:** teste de inicialização, duas execuções completas da coleção e testes dos avisos gerados pelo agendador aprovados no H2 em memória.

**Objetivo:** gerar em segundo plano confirmações de empréstimo, lembretes de vencimento, avisos de atraso e avisos de reserva pronta. Consultar os avisos da própria conta em `GET /avisos/me`.

**Arquivos:** pacote `javabook.avisos`, `JavaBookApplication.java`, repositórios de empréstimo e reserva, `Reserva.java` e diagramas.

**Como verificar depois da revisão:** criar empréstimos com vencimentos diferentes e separar uma reserva, aguardar a atualização agendada e conferir os quatro tipos no Postman. Conferir que outro leitor vê apenas os próprios avisos.

## Relatórios gerenciais (RF13)

**Status:** teste de inicialização, duas execuções completas da coleção e conferência dos quatro relatórios com dados conhecidos aprovados em H2 em memória.

**Objetivo:** consultar em `GET /relatorios` o ranking de livros, o número de leitores ativos, os empréstimos em atraso e multas registradas e a movimentação mensal. A rota é administrativa, com período padrão do mês atual.

**Arquivos:** pacote `javabook.relatorios`, `EmprestimoRepository.java`, `Exemplar.java` e diagramas.

**Como verificar depois da revisão:** conferir as contagens com empréstimos conhecidos, incluindo retirada e devolução em meses diferentes. Testar também um período vazio, datas inválidas e a recusa a contas sem permissão.
