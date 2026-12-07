# Diagrama de entidade-relacionamento

O JavaBook parte de **cinco tabelas**. Por exemplo, `livro` descreve o título, enquanto `exemplar` tem uma linha para cada cópia física. O [diagrama de classes](classes.md) mostra quais objetos Java representam esses registros durante a execução.

## Visão geral dos dados

```mermaid
erDiagram
    livro ||--o{ exemplar : possui
    usuario ||--o{ emprestimo : realiza
    exemplar ||--o{ emprestimo : tem_historico
    usuario ||--o{ reserva : solicita
    livro ||--o{ reserva : recebe
    exemplar |o--o{ reserva : atende

    livro {
        bigint id PK
        varchar titulo
        varchar autor
        varchar editora
        int ano_publicacao
        varchar isbn UK
        text sinopse
        varchar capa_url
        varchar categoria
    }

    exemplar {
        bigint id PK
        varchar codigo UK
        varchar situacao
        bigint livro_id FK
    }

    usuario {
        bigint id PK
        varchar nome
        varchar email UK
        varchar senha_hash
        varchar papel
        varchar token_hash UK
        timestamp token_expira_em
    }

    emprestimo {
        bigint id PK
        bigint usuario_id FK
        bigint exemplar_id FK
        date data_retirada
        date data_prevista_devolucao
        date data_devolucao
        decimal valor_multa
    }

    reserva {
        bigint id PK
        bigint usuario_id FK
        bigint livro_id FK
        bigint exemplar_id FK
        timestamp feita_em
        varchar situacao
    }

```

Cada coluna marcada com `PK` identifica o registro na própria tabela. Uma `FK` aponta para um registro em outra tabela. `UK` indica um valor único, como o código de cada cópia.

## Catálogo (RF04, RF05 e RF06)

- **`livro`** guarda os dados da obra, que são iguais para todas as cópias.
- **`exemplar`** guarda cada cópia física. A chave estrangeira `livro_id` diz a qual livro a cópia pertence.
- **Cardinalidade:** um livro possui zero ou mais exemplares, e cada exemplar pertence a um único livro. O zero permite cadastrar o livro antes das cópias. O contrário não é possível: um exemplar não existe sem livro, então `livro_id` é obrigatório.
- **`situacao`** guarda o nome do valor do enum `SituacaoExemplar`. Na proposta de circulação, uma cópia separada para retirada fica `RESERVADO`. Ela deixa de contar como disponível até a retirada ou a liberação.

### Origem de cada dado

| Requisito | Dado pedido | Onde fica |
| --- | --- | --- |
| RF04 | Título | `livro.titulo` |
| RF04 | Autor | `livro.autor` (texto simples nesta etapa) |
| RF04 | Editora | `livro.editora` (texto simples nesta etapa) |
| RF04 | Ano de publicação | `livro.ano_publicacao` |
| RF04 | ISBN | `livro.isbn`, único |
| RF04 | Sinopse | `livro.sinopse` |
| RF04 | Capa | `livro.capa_url`, endereço da imagem da capa |
| RF04 | Categoria ou gênero | `livro.categoria` (texto simples nesta etapa) |
| RF04 | Quantidade de exemplares | Não é coluna. O sistema conta as linhas de `exemplar` com o mesmo `livro_id`, então o número sempre corresponde às cópias cadastradas. Um livro recém-cadastrado tem quantidade 0 |
| RF04 | Exemplares digitais | Fora desta etapa. Ver "Questões para discutir" nos [requisitos](../requirements.md#questões-para-discutir) |
| RF05 | Identificação de cada cópia física | `exemplar.codigo`, único |
| RF05 | Estado da cópia | `exemplar.situacao` |
| RF06 | Busca por título | Consulta em `livro.titulo` |

## Usuários e acesso (RF01, RF02 e RF03)

- `usuario` guarda nome, e-mail, verificação da senha por hash e papel. Os papéis sugeridos são `LEITOR`, `OPERADOR` e `ADMIN`. O cadastro público cria um leitor. A dupla ainda define como criar as primeiras contas da equipe e quais permissões cada papel terá.
- O histórico do leitor vem dos empréstimos associados ao seu usuário. A mesma conta serve para acessar e atualizar o próprio perfil.
- `usuario` guarda o hash do token ativo e seu vencimento. Esses campos ficam vazios até o primeiro login. O Postman recebe o token no login e o envia nas chamadas que exigem autenticação. Um novo login substitui o hash e o vencimento, mantendo um token ativo por conta.
- Se a entrega fizer parte do escopo, a modelagem também precisa incluir o endereço e os dados para acompanhar o envio.

## Empréstimo, reserva e devolução (RF07 a RF10)

- **Empréstimo.** Cada registro liga um leitor à cópia que ele retirou e prevê a devolução para sete dias corridos após a retirada. `data_devolucao` e `valor_multa` ficam vazios enquanto o empréstimo está em andamento. Uma cópia pode ter vários empréstimos ao longo do tempo e só pode ter um em andamento por vez. Retirada, devolução e entrada na fila bloqueiam a linha do livro enquanto consultam e gravam a disponibilidade.
- **Fila.** Cada reserva liga um leitor ao livro que ele quer. A entrada na fila exige um livro com exemplares e nenhuma cópia disponível. No estado `AGUARDANDO`, o campo `exemplar_id` fica vazio. A ordem é dada pelo instante `feita_em`, com o `id` como desempate. Um leitor pode ter só uma reserva pendente para o mesmo livro.
- **Retirada.** Quando uma cópia puder ser separada, a reserva do primeiro leitor recebe o `exemplar_id` e fica `AGUARDANDO_RETIRADA`. Só esse leitor pode retirar a cópia enquanto ela estiver separada. Para o pedido online de retirada de uma cópia já disponível, a proposta usa o mesmo fluxo de separação, respeitando a fila. No balcão, o operador pode abrir o empréstimo diretamente para uma cópia livre.
- **Renovação.** O leitor pode acrescentar sete dias corridos à data prevista atual de um empréstimo próprio em andamento. Tanto a espera quanto a retirada pendente bloqueiam a renovação. A checagem usa o mesmo bloqueio por livro da entrada na fila.
- **Devolução.** Registrar a devolução e, quando houver fila, separar a cópia para o próximo leitor como uma única operação no banco. Se a fila estiver vazia, a cópia volta a ficar disponível. Na retirada, o novo empréstimo começa e a reserva passa para `ATENDIDA`.

**Exemplo.** Ana retira a última cópia de *Dom Casmurro*. Bruno e Carla entram na fila, nessa ordem. Ana tenta renovar e o sistema encontra as duas reservas. Quando Ana devolve, o empréstimo dela recebe a data de devolução e a mesma cópia é separada para Bruno. A reserva da Carla continua aguardando.

## Multas, avisos e relatórios (RF11 a RF13)

- **Multa.** Na devolução, o sistema grava em `valor_multa` R$ 1,00 por dia corrido após o vencimento. Na data prevista ou antes dela, grava R$ 0,00. O empréstimo é gratuito. A forma de registrar pagamento ainda precisa de decisão.
- **Avisos.** Uma tarefa agendada usa os empréstimos em andamento para gerar confirmações, avisos de vencimento próximo e avisos de atraso. Uma reserva com cópia separada gera o aviso de retirada. A lista dos avisos atuais fica em memória e é renovada a partir dessas tabelas.
- **Relatórios.** A API consulta os empréstimos existentes. As retiradas contam para o ranking de livros e para o número de leitores ativos. Retiradas e devoluções entram na movimentação pelas próprias datas. A lista de atrasos considera os empréstimos abertos na data da consulta, enquanto as multas registradas são somadas pela data da devolução.

Consulte as [questões em aberto](../requirements.md#questões-para-discutir) antes de concluir as regras de acervo digital, retirada, envio e prazos.
