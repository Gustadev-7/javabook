# Requisitos do JavaBook

Esta página registra o enunciado acadêmico. As escolhas da dupla ficam no [registro de decisões](decisions.md).

## Exigências acadêmicas

- A comunicação pelo Postman é suficiente para demonstrar o sistema. A interface gráfica é opcional.
- O sistema deve usar um banco de dados com JPA e Hibernate.
- A dupla deve entregar os diagramas de entidade-relacionamento e de classes e explicar o código na apresentação.

## Usuários e acesso

- **RF01 · Cadastro e autenticação.** Permitir o registro e o login de usuários.
- **RF02 · Gerenciamento de perfil.** Permitir que o usuário atualize os próprios dados pessoais e consulte seu histórico. Incluir endereço caso haja entrega.
- **RF03 · Controle de permissões.** Adotar um tipo de controle de permissões escolhido pela dupla.

## Catálogo e acervo

- **RF04 · Cadastro de livros.** Permitir que administradores registrem título, autor, editora, ano de publicação, ISBN, sinopse, capa, categoria ou gênero e quantidade de exemplares físicos ou digitais.
- **RF05 · Controle de exemplares.** Identificar cada cópia física individualmente para acompanhar seu estado, como disponível ou emprestada.
- **RF06 · Busca e filtros.** Permitir pesquisar o catálogo por título, no mínimo.

## Locação, reserva e devolução

- **RF07 · Solicitação de locação.** Permitir que o usuário solicite pela internet um livro disponível para retirada ou envio, ou que o operador registre a retirada presencial.
- **RF08 · Reservas.** Permitir que usuários entrem numa fila de espera quando todos os exemplares de um livro estiverem emprestados.
- **RF09 · Renovação.** Permitir que o usuário estenda o prazo de devolução pelo próprio acesso ao sistema se não houver reservas pendentes para a obra.
- **RF10 · Devolução.** Registrar a devolução, atualizar a disponibilidade e encaminhar o exemplar ao próximo usuário da fila.

## Financeiro, notificações e relatórios

- **RF11 · Taxas e multas.** Calcular automaticamente o valor da locação se o modelo for comercial e as multas por atraso.
- **RF12 · Notificações.** Enviar alertas por e-mail ou painel sobre confirmação de locação, proximidade do vencimento, atraso e disponibilidade de livros reservados.
- **RF13 · Relatórios.** Gerar relatórios de livros mais alugados, usuários ativos, inadimplência e movimentação do acervo.

## Questões para discutir

- Quais modalidades de acervo e retirada entrarão na entrega? Confirmar a interpretação dos RF04 e RF07, incluindo exemplares digitais e envio.
- Quais permissões cada papel terá e como funcionará o login?
- Quais serão os prazos de empréstimo, renovação e retirada de reservas?
- Como o sistema demonstrará multas, notificações e relatórios pelo Postman?
