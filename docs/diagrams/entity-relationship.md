# Diagrama de entidade-relacionamento

Este diagrama mostra como o JavaBook guarda os dados no banco. Cada parte do sistema acrescenta suas tabelas aqui depois de modelada. O [diagrama de classes](classes.md) mostra como o Java representa os mesmos dados.

## Catálogo (RF04, RF05 e RF06)

```mermaid
erDiagram
    livro ||--o{ exemplar : possui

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
```

### Como ler

- **`livro`** guarda os dados da obra, que são iguais para todas as cópias.
- **`exemplar`** guarda cada cópia física. A chave estrangeira `livro_id` diz a qual livro a cópia pertence.
- **Cardinalidade:** um livro possui zero ou mais exemplares, e cada exemplar pertence a um único livro. O zero permite cadastrar o livro antes das cópias. O contrário não é possível: um exemplar não existe sem livro, então `livro_id` é obrigatório.
- **`situacao`** guarda o nome do valor do enum `SituacaoExemplar` (`DISPONIVEL` ou `EMPRESTADO`).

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
