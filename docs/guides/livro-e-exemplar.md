# Livro e Exemplar

## Pergunta

Por que o JavaBook separa `Livro` e `Exemplar` em vez de guardar tudo numa única classe?

## Explicação

Um **livro** é a obra: título, autor, editora, ano, ISBN, sinopse, capa e categoria. Esses dados são iguais para todas as cópias.

Um **exemplar** é uma cópia física que fica na estante. Cada cópia tem seu próprio código e sua própria situação. Uma cópia pode estar emprestada enquanto outra do mesmo livro continua disponível.

Se tudo ficasse numa classe só, teríamos dois problemas:

- **Repetição.** Com três cópias, os dados da obra apareceriam três vezes. Para corrigir o nome da editora, seria preciso alterar todas as cópias.
- **Estado misturado.** Um único campo `disponivel` no livro não diz *qual* cópia está emprestada (RF05).

Por isso, o livro tem uma lista de exemplares, e cada exemplar aponta para o seu livro. Um livro tem zero ou mais exemplares: ele pode ser cadastrado antes das cópias chegarem. Já um exemplar sempre pertence a um livro.

A quantidade de exemplares do RF04 não é guardada num atributo. O livro conta os exemplares da lista com `contarExemplares()` e `contarExemplaresDisponiveis()`. Se a quantidade fosse um número separado, ela poderia ficar diferente das cópias realmente cadastradas.

## Exemplo

A biblioteca tem três cópias de *Dom Casmurro*:

| Objeto | Dados |
| --- | --- |
| `Livro` | titulo = "Dom Casmurro", autor = "Machado de Assis", isbn = "978-85-0000-000-0" |
| `Exemplar` | codigo = "JB-0001", situacao = `DISPONIVEL` |
| `Exemplar` | codigo = "JB-0002", situacao = `EMPRESTADO` |
| `Exemplar` | codigo = "JB-0003", situacao = `DISPONIVEL` |

O ISBN e os códigos são apenas ilustrativos.

- `contarExemplares()` devolve 3 e `contarExemplaresDisponiveis()` devolve 2.
- No banco, há uma linha em `livro` e três linhas em `exemplar` com o mesmo `livro_id`.
- Chamar `emprestar()` no exemplar JB-0002 lança `ExemplarIndisponivelException`, porque ele já está emprestado.
- Chamar `devolver()` no exemplar JB-0001 lança `ExemplarJaDisponivelException`, porque ele não estava emprestado.
- Antes de as cópias serem cadastradas, o livro já existia com a lista vazia, e `contarExemplares()` devolvia 0.

Nas próximas partes, a **reserva** (RF08) vai apontar para o `Livro`, porque o usuário quer a obra e aceita qualquer cópia. Já a **locação** (RF07) vai apontar para um `Exemplar`, porque a biblioteca entrega uma cópia específica.

Veja o [DER](../diagrams/entity-relationship.md) e o [diagrama de classes](../diagrams/classes.md).

## Verificação

Conseguimos explicar com nossas palavras:

1. Qual é a diferença entre `Livro` e `Exemplar`, usando um exemplo diferente de *Dom Casmurro*?
2. Por que a chave estrangeira `livro_id` fica na tabela `exemplar`, e não o contrário?
3. Por que a quantidade de exemplares é calculada, e não guardada?
4. Por que `situacao` não tem setter e só muda por `emprestar()` e `devolver()`? Que exceção cada método lança, e por quê?
5. Por que um livro pode ter zero exemplares, mas um exemplar não pode existir sem livro?
6. Por que a reserva aponta para o livro e a locação aponta para o exemplar?
