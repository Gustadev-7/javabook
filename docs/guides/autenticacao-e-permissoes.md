# Autenticação e permissões no JavaBook

O login gera um token para a conta. Em uma requisição protegida, o Postman envia esse valor no cabeçalho `Authorization: Bearer <token>`.

A classe `AcessoUsuario` calcula o hash do token recebido e busca a conta que tem esse hash e um vencimento futuro. Encontrar a conta é a **autenticação**. Para cadastrar um livro ou exemplar, a classe também confere se o papel da conta é `ADMIN`. Essa segunda checagem é a **autorização**.

| Requisição de cadastro no catálogo | Resposta esperada |
| --- | --- |
| Token ausente, incorreto ou vencido | `401 Unauthorized` |
| Token válido de uma conta leitora | `403 Forbidden` |
| Token válido de administrador e dados de cadastro válidos | `201 Created` |

## Preparar a conta administrativa local

1. Pare a instância da aplicação se ela estiver rodando. Na raiz do projeto, inicie a aplicação com o console do H2 habilitado só para essa sessão e com acesso limitado à máquina local.

   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1 --spring.h2.console.enabled=true"
   ```

2. No Postman, cadastre uma conta exclusiva para a demonstração em `POST /usuarios`. Escolha uma senha local e guarde o e-mail usado.
3. Abra `http://127.0.0.1:8080/h2-console`. Use a URL JDBC `jdbc:h2:file:./data/javabook;DB_CLOSE_ON_EXIT=FALSE`, usuário `sa` e senha vazia, conforme a configuração local do projeto.
4. No console, substitua o e-mail do exemplo pelo e-mail cadastrado e execute o comando. Confira se o H2 informa que uma linha foi alterada.

   ```sql
   UPDATE usuario
   SET papel = 'ADMIN'
   WHERE email = 'admin.demo@example.com';
   ```

5. Encerre a sessão com o console e inicie a aplicação normalmente. Faça login com a conta promovida e consulte `GET /usuarios/me`. A resposta deve mostrar `"papel": "ADMIN"`. Use esse token nos cadastros do catálogo.

## Rodar a coleção completa

No Postman, crie ou selecione um ambiente local e informe o e-mail e a senha da conta de demonstração nas variáveis `emailAdmin` e `senhaAdmin`. Importe o [postman.json](../../postman.json) e execute a coleção na ordem pelo Collection Runner. O login disponibiliza o token administrativo às requisições de cadastro durante a execução.
