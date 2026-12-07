# Registro de decisões

Registre aqui as decisões que afetam mais de uma tarefa. Para cada decisão, anote o que foi escolhido e o motivo.

## Acordos iniciais

- **Planejamento e revisão.** Trabalhar em etapas pequenas e aprovadas para que os alunos consigam explicar e verificar as mudanças. Os alunos fazem os commits após a revisão.
- **Modelagem antes do código.** Desenhar os dados e as classes da parte do sistema em discussão antes de implementá-la. Começaremos pelo catálogo, com Livro e Exemplar.
- **Idiomas.** Usar inglês na apresentação pública, nas instruções dos agentes e nos nomes dos arquivos em `docs/`. Os arquivos em `docs/guides/` podem ter nomes em português. Usar português na documentação acadêmica e nas explicações para a dupla, com nomes de domínio em português sem acentos no código.
- **Tarefas e aprendizado.** Usar uma lista Markdown para acompanhar o trabalho e escrever guias curtos conforme surgirem conceitos que a dupla precise entender para avançar.
- **Diagramas.** Desenhar o DER e o diagrama de classes em Mermaid, dentro de arquivos Markdown na pasta `docs/diagrams/`. O texto fica versionado, as mudanças aparecem no diff, o GitHub e o IntelliJ mostram o diagrama renderizado e os dois agentes conseguem editá-lo. Arquivos do draw.io e imagens são difíceis de revisar.
- **Simplicidade e conceitos de POO.** Continuar escolhendo o design mais simples, mas sem deixar de fora os [conceitos de POO exigidos](requirements.md#conceitos-de-poo-exigidos). Ao planejar uma parte do sistema, verificar quais conceitos ela pode cobrir de forma natural. Quando a solução mais simples não usar um conceito que ainda falta, propor onde ele pode entrar e explicar por quê.

## Base e modelo aprovados

- **Ambiente.** Usar Java 21, Spring Boot e Maven Wrapper. O Wrapper permite que a dupla rode os mesmos comandos usando a versão do Maven definida no projeto.
- **Banco.** Usar H2 em arquivo com JPA e Hibernate. Cada aluno terá seu banco local. A configuração do banco vai para o Git e os arquivos com os dados ficam fora dele.
- **Demonstração.** Usar Postman para enviar requisições e verificar as respostas da API, conforme o enunciado.
- **Modelo inicial.** Partir de cinco tabelas: `usuario`, `livro`, `exemplar`, `emprestimo` e `reserva`. O catálogo começa pelas cópias físicas. O empréstimo registra uma cópia específica e a reserva entra na fila do livro. Veja o [DER](diagrams/entity-relationship.md) e o [diagrama de classes](diagrams/classes.md).
- **Autenticação (RF01).** Guardar o hash da senha com BCrypt. Após o login, gerar um token aleatório e devolver seu valor ao cliente. A própria tabela `usuario` guarda apenas o hash do token e seu vencimento. A validade inicial é de 24 horas. Cada novo login substitui o token da conta. Nas rotas protegidas, o cliente enviará `Authorization: Bearer <token>`.
- **Permissões do catálogo (RF03 e RF04).** Exigir o papel `ADMIN` no cadastro de livros e exemplares e manter as consultas públicas. O cadastro público cria leitores. Para preparar a demonstração, a dupla promove uma conta específica no H2 local. O [guia de autenticação e permissões](guides/autenticacao-e-permissoes.md) descreve o procedimento.
- **Retirada presencial (RF07).** Operadores e administradores registram a retirada para um leitor e uma cópia disponível. O prazo inicial é de sete dias corridos a partir da retirada. O empréstimo e a mudança de situação do exemplar são gravados na mesma transação.
- **Devolução e multa (RF10 e RF11).** Operadores e administradores registram a devolução. O empréstimo é gratuito. A partir do dia seguinte ao vencimento, a multa é de R$ 1,00 por dia corrido de atraso. A devolução registra a data e o valor calculado e encaminha a cópia na mesma transação.
- **Fila de reservas (RF08 e RF10).** Um leitor autenticado entra na fila quando o livro tem cópias e nenhuma está disponível. Cada leitor pode ter uma reserva pendente por livro. Na devolução, a primeira reserva em espera recebe a cópia. A equipe registra a retirada apenas para o leitor indicado. As operações que mudam a disponibilidade do livro usam o mesmo bloqueio no banco para preservar a ordem.
- **Renovação e histórico (RF02 e RF09).** O leitor consulta os próprios empréstimos do mais recente ao mais antigo e pode renovar um empréstimo em andamento quando o livro está sem reservas pendentes. Cada renovação acrescenta sete dias corridos à data prevista atual.
- **Avisos (RF12).** Uma tarefa do Spring prepara os avisos a cada minuto com base nos empréstimos em andamento e nas reservas aguardando retirada. O lembrete começa dois dias corridos antes do vencimento e o aviso de atraso começa no dia seguinte. `GET /avisos/me` devolve a lista da conta autenticada. A lista é reconstruída a partir do banco a cada execução.
- **Relatórios (RF13).** Administradores consultam `GET /relatorios`. O mês atual é o período padrão e `inicio` e `fim` permitem selecionar outro período, incluindo os dois dias. Usuário ativo é o leitor com pelo menos uma retirada no período. A inadimplência distingue os empréstimos atualmente em atraso das multas registradas nas devoluções do período. A movimentação agrupa retiradas e devoluções pelo mês de cada operação.

## Organização dos pacotes

- Usar `javabook` como pacote raiz e como identificador de grupo do Maven (`groupId`).
- Manter a classe que inicia a aplicação e a rota inicial de status no pacote raiz. Usar `javabook.catalogo` para livros e exemplares, `javabook.usuarios` para perfil e acesso, `javabook.circulacao` para empréstimos e reservas, `javabook.avisos` para os avisos periódicos e `javabook.relatorios` para as consultas gerenciais. Criar cada pacote quando houver código para ele.
- Na migração, mover a classe principal e o teste para `src/main/java/javabook/` e `src/test/java/javabook/`. Ajustar as declarações de pacote e o `groupId` do projeto no `pom.xml`. Confirmar a compilação e a inicialização com o Maven Wrapper.

## Decisões em aberto

- **Acesso na circulação (RF03).** Definir as permissões das demais operações de circulação.
- **Acervo e retirada (RF04 e RF07).** Confirmar se a entrega final cobre só exemplares físicos e retirada presencial e se o professor espera um pedido online além do registro no balcão. Acervo digital e envio dependem dessa revisão.
- **Prazo de retirada (RF08 a RF10).** Definir o prazo para retirar uma cópia separada.
- **Financeiro (RF11).** Definir se o sistema registrará quitação das multas.
