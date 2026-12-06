# Planos de implementação

Registre aqui os planos que a dupla precisa consultar ao retomar o trabalho. Use a [lista de tarefas](../docs/tasks.md) para acompanhar o andamento geral.

Para cada etapa, indique o status, o objetivo, os arquivos envolvidos, o que os alunos vão aprender e como vão verificar o resultado. Marque como aprovada só depois da confirmação de um aluno. A execução segue o [modo guiado](../AGENTS.md#guided-development).

## Base Spring Boot

**Status:** proposto.

**Objetivo:** iniciar o JavaBook com Java 21 e Maven Wrapper e responder à primeira chamada pelo Postman.

**Arquivos envolvidos:** `pom.xml`, arquivos do Maven Wrapper e as classes de entrada e de status em `src/main/java/`. O caminho completo de cada classe será indicado junto com o código.

**O que vamos aprender:** como iniciar uma aplicação Spring Boot, para que serve o Maven Wrapper e como o Spring encaminha uma requisição para um método Java.

**Como verificar:** rodar a aplicação pelo terminal do VS Code, enviar `GET /status` pelo Postman e obter `200 OK`. Explicar qual método recebeu a requisição e onde a resposta foi definida.

**Etapa seguinte:** configurar o H2 em arquivo com JPA e Hibernate e verificar que um livro cadastrado continua disponível após reiniciar a aplicação.
