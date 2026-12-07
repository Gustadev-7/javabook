# Tarefas do JavaBook

Adicione uma tarefa por linha no formato `- [ ] Descrição da tarefa`. Quando alguém assumir o trabalho, acrescente o nome ao lado. Marque como concluída com `[x]` após a revisão.

Se a tarefa passar para o outro integrante, deixe uma nota breve abaixo dela com a etapa aprovada, o que já foi verificado e onde retomar.

## Lista de tarefas

- [x] Modelar Livro e Exemplar (DER e diagrama de classes) — Gustavo
- [x] Consultar o próprio perfil com token (RF02 e RF03)
  - Testes de acesso executados com H2 em memória. Casos descritos no [plano](../agents/plans.md#primeira-rota-protegida-rf02-e-rf03).
  - Revisado por Gustavo no Postman: cadastro, login, perfil com e sem token e senha incorreta. As mensagens de erro passaram a aparecer nas respostas.
- [x] Restringir o cadastro do catálogo a administradores (RF03 e RF04)
  - Postman atualizado. Teste de inicialização aprovado e duas execuções da coleção com 36 requisições e 40 verificações, sem falhas.
  - Revisado por Gustavo no Postman: cadastro de livro e exemplar sem token (401), como leitor (403) e como admin (201), e consultas públicas sem token (200).
- [ ] Atualizar nome e e-mail do próprio perfil (RF02)
  - Postman atualizado. Teste de inicialização e duas execuções da coleção aprovados com H2 em memória. Aguardando revisão do resultado.
- [ ] Registrar a retirada presencial de um exemplar (RF07)
  - Postman atualizado. Teste de inicialização, duas execuções da coleção e teste de retirada simultânea aprovados com H2 em memória. Aguardando revisão do resultado.
- [ ] Registrar devolução e calcular multa por atraso (RF10 e RF11)
  - Postman atualizado. Teste de inicialização, duas execuções da coleção e casos de vencimento, atraso e devolução simultânea passaram no H2 em memória. Aguardando revisão do resultado.
- [ ] Registrar fila de reservas e separar a cópia na devolução (RF08 e RF10)
  - Postman atualizado. Teste de inicialização, duas execuções da coleção e teste de reserva simultânea passaram no H2 em memória. Aguardando revisão do resultado.
- [ ] Renovar empréstimo sem reserva pendente e consultar histórico próprio (RF02 e RF09)
  - Postman atualizado. Teste de inicialização, duas execuções da coleção e bloqueio de renovação com cópia separada passaram no H2 em memória. Aguardando revisão do resultado.
- [ ] Gerar avisos em segundo plano e listar os avisos do leitor (RF12)
  - Postman atualizado. Teste de inicialização, duas execuções da coleção e verificação dos quatro tipos de aviso no agendador passaram no H2 em memória. Aguardando revisão do resultado.
- [ ] Consultar os quatro relatórios gerenciais (RF13)
  - Postman atualizado. Teste de inicialização, duas execuções da coleção e conferência dos resultados com dados conhecidos passaram no H2 em memória. Aguardando revisão do resultado.
