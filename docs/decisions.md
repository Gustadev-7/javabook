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

## Decisões em aberto

- **Acesso (RF01 e RF03).** Confirmar se o login usa token no banco. A proposta guarda um token ativo por usuário na forma de hash. Definir as permissões e como criar a primeira conta administrativa.
- **Acervo e retirada (RF04 e RF07).** Confirmar se a entrega final cobre só exemplares físicos e retirada presencial e se o professor espera um pedido online além do registro no balcão. Acervo digital e envio dependem dessa revisão.
- **Prazos (RF08 a RF10).** Definir os prazos de empréstimo, renovação e retirada de uma cópia separada.
- **Financeiro (RF11).** A proposta é empréstimo gratuito com multa por atraso. Definir o valor diário e se o sistema registrará quitação.
- **Avisos (RF12).** Confirmar se gerar os avisos quando o leitor consulta a API no Postman atende ao requisito de notificações automáticas.
- **Relatórios (RF13).** Definir o que conta como usuário ativo, inadimplência e movimentação do acervo.
