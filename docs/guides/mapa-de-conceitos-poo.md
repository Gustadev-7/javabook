# Mapa de conceitos de POO no código

Este mapa explica cada conceito das aulas de POO e mostra **onde** ele aparece no código do JavaBook. Use-o para estudar e na apresentação: quando o professor perguntar "onde vocês usaram herança?", procure o conceito aqui e clique no número da linha para abrir o arquivo nela.

Cada unidade tem duas partes:

1. **O que significa:** o significado de cada conceito, um exemplo fácil de fora do projeto e uma frase dizendo onde ele aparece no JavaBook.
2. **Onde está no código:** uma tabela com o arquivo e a linha de cada exemplo.

Os conceitos seguem a ordem e os termos das Unidades 01 a 11. Conceitos marcados com ❌ **ainda não estão no código**. Nesses casos, a tabela indica a pergunta do [plano de estudos](plano-de-estudos.md) que explica como eles seriam usados.

> **Atenção:** os links usam números de linha. Se alguém mudar o código, os números podem mudar também. Antes da apresentação, clique em alguns links para conferir. O mapa foi conferido com o código do commit `b4af928`.

Todos os arquivos ficam em `src/main/java/javabook/`.

## Índice

- [Unidades 01 e 02 — Classes, objetos, abstração e encapsulamento](#unidades-01-e-02--classes-objetos-abstração-e-encapsulamento)
- [Unidade 03 — Fundamentos da linguagem Java](#unidade-03--fundamentos-da-linguagem-java)
- [Unidade 04 — Semântica de referência, vetores e matrizes](#unidade-04--semântica-de-referência-vetores-e-matrizes)
- [Unidade 05 — Passagem de parâmetros](#unidade-05--passagem-de-parâmetros)
- [Unidade 06 — Associação de objetos](#unidade-06--associação-de-objetos)
- [Unidade 07 A — Herança](#unidade-07-a--herança)
- [Unidade 07 B — Interface](#unidade-07-b--interface)
- [Unidade 08 — Collections](#unidade-08--collections)
- [Unidade 09 — Polimorfismo](#unidade-09--polimorfismo)
- [Unidade 10 — Tratamento de exceções](#unidade-10--tratamento-de-exceções)
- [Unidade 11 — Threads](#unidade-11--threads)
- [Resumo do que ainda falta](#resumo-do-que-ainda-falta)

## Unidades 01 e 02 — Classes, objetos, abstração e encapsulamento

### O que significa

#### Classe

**Significado:** o molde que descreve como um tipo de coisa é (atributos) e o que ela faz (métodos). A classe sozinha não é uma coisa de verdade, é só o projeto.

**Exemplo fácil:** a planta de uma casa. Ela diz quantos quartos a casa tem, mas ninguém mora na planta.

```java
class Carro {
    String modelo;
    void buzinar() { System.out.println("Bi bi!"); }
}
```

**No JavaBook:** `Livro`, `Exemplar`, `Usuario` e `Emprestimo` são classes.

#### Objeto

**Significado:** uma coisa concreta criada a partir da classe, com `new`. Cada objeto tem os próprios valores.

**Exemplo fácil:** as casas construídas a partir da mesma planta. Todas seguem o projeto, mas cada uma tem o seu endereço e a sua cor.

```java
Carro meuCarro = new Carro();
meuCarro.modelo = "Fusca";
Carro outroCarro = new Carro();   // outro objeto, independente do primeiro
```

**No JavaBook:** cada livro cadastrado é um objeto `Livro`, criado com `new Livro(...)`.

#### Atributo

**Significado:** uma característica que cada objeto guarda, como uma variável que pertence ao objeto.

**Exemplo fácil:** o modelo, a cor e o ano de um carro.

**No JavaBook:** `titulo`, `autor` e `isbn` são atributos de `Livro`.

#### Método

**Significado:** uma ação que o objeto sabe fazer. É uma função que pertence à classe.

**Exemplo fácil:** `buzinar()` e `acelerar()` de um carro.

**No JavaBook:** `contarExemplares()` é um método de `Livro`: o próprio livro sabe contar as suas cópias.

#### Construtor

**Significado:** um método especial, com o mesmo nome da classe, que roda no `new` e prepara o objeto novo.

**Exemplo fácil:** todo carro novo sai da fábrica com 0 km.

```java
class Carro {
    int quilometragem;
    Carro() { quilometragem = 0; }   // construtor
}
```

**No JavaBook:** o construtor de `Usuario` já define o papel `LEITOR` em todo cadastro novo.

#### Abstração

**Significado:** representar no código só o que importa para o problema e ignorar o resto.

**Exemplo fácil:** para uma oficina, um carro tem placa, modelo e problemas. A cor do estofado não interessa, então não entra na classe.

**No JavaBook:** `Exemplar` guarda só código, situação e livro. O peso ou a cor da capa da cópia não importam para a biblioteca.

#### Encapsulamento

**Significado:** esconder os dados do objeto (`private`) e deixar que eles mudem só por métodos que conferem as regras. Ninguém de fora mexe direto nos dados.

**Exemplo fácil:** uma conta bancária. Você não altera o saldo direto, você usa `sacar()`, e o método recusa se o saldo não der.

```java
class Conta {
    private double saldo;
    void sacar(double valor) {
        if (valor > saldo) throw new IllegalStateException("Saldo insuficiente.");
        saldo -= valor;
    }
    double getSaldo() { return saldo; }   // só leitura
}
```

**No JavaBook:** `Exemplar` não tem `setSituacao`. A situação só muda por `emprestar()` e `devolver()`, que conferem se a mudança faz sentido. `Usuario` não tem getter da senha.

#### Modificadores de acesso

**Significado:** palavras que dizem quem pode ver um atributo ou método.

| Modificador | Quem enxerga |
|---|---|
| `public` | Todo mundo |
| `protected` | A própria classe, as subclasses e o mesmo pacote |
| sem nada | Só as classes do mesmo pacote |
| `private` | Só a própria classe |

**No JavaBook:** os atributos são `private`, os getters são `public`, e `senhaHash()` não tem modificador, então só o pacote `usuarios` enxerga.

#### Constante (`static final`)

**Significado:** `static` quer dizer que o valor é da classe, igual para todos os objetos. `final` quer dizer que ele não muda depois de definido.

**Exemplo fácil:** o número de rodas de um carro comum é sempre 4.

```java
static final int RODAS = 4;
```

**No JavaBook:** `VALIDADE_TOKEN` (24 horas) e `PRAZO_EMPRESTIMO_DIAS` (7 dias).

#### Enum

**Significado:** um tipo com uma lista fechada de valores possíveis. Impede valores inválidos.

**Exemplo fácil:** os dias da semana. Não existe "segundafeira" com erro de digitação.

```java
enum Semaforo { VERDE, AMARELO, VERMELHO }
Semaforo agora = Semaforo.VERDE;
```

**No JavaBook:** `PapelUsuario` (`LEITOR`, `OPERADOR`, `ADMIN`) e `SituacaoExemplar`. O enum `Aviso.Tipo` ainda tem um construtor: cada valor nasce com a sua mensagem.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Classe | `catalogo/Livro.java` | [20](../../src/main/java/javabook/catalogo/Livro.java#L20) | `Livro` é o molde de todos os livros |
| Objeto | `catalogo/LivroController.java` | [56](../../src/main/java/javabook/catalogo/LivroController.java#L56) | `new Livro(...)` cria um objeto a partir da classe |
| Atributo | `catalogo/Livro.java` | [27](../../src/main/java/javabook/catalogo/Livro.java#L27) | `titulo`, `autor` e `editora` |
| Método | `catalogo/Livro.java` | [123](../../src/main/java/javabook/catalogo/Livro.java#L123) | `contarExemplares()` |
| Construtor | `usuarios/Usuario.java` | [60](../../src/main/java/javabook/usuarios/Usuario.java#L60) | Monta o usuário e já define o papel `LEITOR` |
| Abstração | `catalogo/Exemplar.java` | [18](../../src/main/java/javabook/catalogo/Exemplar.java#L18) | A cópia física guarda só o que importa para a biblioteca: código, situação e livro |
| Encapsulamento (`private` + getter) | `usuarios/Usuario.java` | [92](../../src/main/java/javabook/usuarios/Usuario.java#L92) | Atributos privados, lidos só pelos getters. Não há getter de senha |
| Encapsulamento (sem setter) | `catalogo/Exemplar.java` | [32](../../src/main/java/javabook/catalogo/Exemplar.java#L32) | A situação só muda por `emprestar()`, `devolver()` etc., que conferem a regra antes |
| Encapsulamento (visibilidade de pacote) | `usuarios/Usuario.java` | [71](../../src/main/java/javabook/usuarios/Usuario.java#L71) | `senhaHash()` sem `public`: só o pacote `usuarios` enxerga |
| Encapsulamento (lista protegida) | `catalogo/Livro.java` | [144](../../src/main/java/javabook/catalogo/Livro.java#L144) | `List.copyOf` devolve uma lista que ninguém de fora consegue alterar |
| Constante (`static final`) | `usuarios/UsuarioController.java` | [33](../../src/main/java/javabook/usuarios/UsuarioController.java#L33) | `VALIDADE_TOKEN`, igual para todos os objetos |
| Enum | `usuarios/PapelUsuario.java` | [5](../../src/main/java/javabook/usuarios/PapelUsuario.java#L5) | Os papéis possíveis: `LEITOR`, `OPERADOR`, `ADMIN` |
| Enum com atributo e construtor | `avisos/Aviso.java` | [22](../../src/main/java/javabook/avisos/Aviso.java#L22) | Cada tipo de aviso já nasce com a sua mensagem |

## Unidade 03 — Fundamentos da linguagem Java

### O que significa

#### `String` é imutável

**Significado:** depois de criada, uma `String` nunca muda. Métodos como `strip()` e `toUpperCase()` criam e devolvem uma `String` **nova**.

**Exemplo fácil:**

```java
String nome = "  ana  ";
nome.strip();           // cria "ana", mas ninguém guardou o resultado
System.out.println(nome);   // continua "  ana  "
nome = nome.strip();    // agora sim: nome aponta para a String nova "ana"
```

**No JavaBook:** `normalizarNome` devolve `nome.strip()`, uma `String` nova sem os espaços das pontas.

#### `StringBuilder`

**Significado:** um texto que **pode** mudar. Serve para montar um texto aos poucos sem criar uma `String` nova a cada passo.

**Exemplo fácil:** montar a lista "1, 2, 3, 4, 5".

```java
StringBuilder texto = new StringBuilder();
for (int i = 1; i <= 5; i++) {
    texto.append(i).append(", ");
}
System.out.println(texto.toString());
```

**No JavaBook:** ❌ ainda não é usado, porque o projeto não monta textos em partes.

#### `StringBuffer`

**Significado:** igual ao `StringBuilder`, mas seguro quando várias threads mexem no mesmo texto ao mesmo tempo. Por isso é um pouco mais lento.

**Regra prática:** uma thread só, use `StringBuilder`. Várias threads no mesmo texto, use `StringBuffer`.

**No JavaBook:** ❌ ainda não é usado.

#### Tipo primitivo × classe "embrulho" (wrapper)

**Significado:** `int`, `long`, `double` e `boolean` são **primitivos**: guardam só o valor e nunca são `null`. `Integer`, `Long`, `Double` e `Boolean` são **classes** que embrulham esses valores e podem ser `null`.

**Exemplo fácil:**

```java
int idade = null;       // erro: primitivo não aceita null
Integer idade2 = null;  // ok: significa "idade não informada"
```

**No JavaBook:** o ano de publicação é `Integer`, para poder ficar em branco.

#### Operador ternário

**Significado:** um `if/else` curto que devolve um valor: `condição ? valorSeVerdadeiro : valorSeFalso`.

**Exemplo fácil:**

```java
String resultado = nota >= 6 ? "Aprovado" : "Reprovado";
```

**No JavaBook:** `nome == null ? "" : nome.strip()` troca um nome ausente por um texto vazio.

#### Estruturas de controle (`if`, `for`)

**Significado:** o `if` escolhe um caminho conforme uma condição. O `for` repete um trecho. O `for` com contador (`for (int i = 0; ...)`) anda por índices. O for-each (`for (Tipo x : lista)`) passa por cada item de uma coleção.

**Exemplo fácil:**

```java
for (String fruta : frutas) {
    System.out.println(fruta);
}
```

**No JavaBook:** um for-each conta as cópias disponíveis de um livro, e um `for` com contador percorre os 12 meses do relatório.

#### `var`

**Significado:** deixa o Java descobrir sozinho o tipo de uma variável local, pelo valor atribuído. A variável continua tendo um tipo fixo.

**Exemplo fácil:**

```java
var nome = "Ana";   // o Java entende que é String
```

**No JavaBook:** `for (var ano : movimentoPorAno.entrySet())` no relatório.

#### Bloco de texto (`"""`)

**Significado:** uma `String` escrita em várias linhas, entre três aspas.

**No JavaBook:** as consultas JPQL longas do `EmprestimoRepository`.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| `String` é imutável | `usuarios/UsuarioController.java` | [164](../../src/main/java/javabook/usuarios/UsuarioController.java#L164) | `strip()` devolve uma `String` nova, não altera a original |
| Métodos de `String` | `usuarios/UsuarioController.java` | [169](../../src/main/java/javabook/usuarios/UsuarioController.java#L169) | `strip()` e `toLowerCase()` no e-mail |
| Métodos de `String` | `usuarios/AcessoUsuario.java` | [33](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L33) | `regionMatches` compara o começo do texto, ignorando maiúsculas |
| `StringBuilder` | ❌ | — | Ainda não está no código. Ver a pergunta 6.5 |
| `StringBuffer` | ❌ | — | Ainda não está no código. Ver a pergunta 6.5 |
| Tipo primitivo × classe "embrulho" | `catalogo/Livro.java` | [33](../../src/main/java/javabook/catalogo/Livro.java#L33) | `Integer` (e não `int`) para o ano poder ficar `null` |
| Operador ternário | `usuarios/UsuarioController.java` | [164](../../src/main/java/javabook/usuarios/UsuarioController.java#L164) | `nome == null ? "" : nome.strip()` |
| `for` aprimorado (for-each) | `catalogo/Livro.java` | [131](../../src/main/java/javabook/catalogo/Livro.java#L131) | Percorre as cópias para contar as disponíveis |
| `for` com contador | `relatorios/Relatorios.java` | [116](../../src/main/java/javabook/relatorios/Relatorios.java#L116) | Percorre os 12 meses da matriz |
| `if` / `else if` | `avisos/Avisos.java` | [66](../../src/main/java/javabook/avisos/Avisos.java#L66) | Atrasado ou vencendo em breve |
| `var` | `relatorios/Relatorios.java` | [115](../../src/main/java/javabook/relatorios/Relatorios.java#L115) | O Java descobre o tipo sozinho |
| Bloco de texto (`"""`) | `circulacao/EmprestimoRepository.java` | [37](../../src/main/java/javabook/circulacao/EmprestimoRepository.java#L37) | Consulta escrita em várias linhas |

## Unidade 04 — Semântica de referência, vetores e matrizes

### O que significa

#### Semântica de referência

**Significado:** uma variável de objeto não guarda o objeto, guarda **o endereço** dele na memória. Se você copia a variável, copia o endereço, e as duas passam a apontar para o mesmo objeto.

**Exemplo fácil:** duas pessoas com a chave da mesma casa. Se uma pinta a parede, a outra vê a parede pintada.

```java
Carro a = new Carro();
Carro b = a;            // b aponta para o MESMO carro
b.modelo = "Gol";
System.out.println(a.modelo);   // "Gol"
```

**No JavaBook:** o livro passa `this` para a cópia, que passa a guardar uma referência para o mesmo livro.

#### `==` × `equals()`

**Significado:** em objetos, `==` pergunta "é o **mesmo objeto** na memória?". O `equals()` pergunta "têm o **mesmo valor**?".

**Exemplo fácil:** dois livros novos do mesmo título são iguais (`equals`), mas não são o mesmo livro (`==`).

```java
String a = new String("oi");
String b = new String("oi");
a == b;        // false: objetos diferentes
a.equals(b);   // true: mesmo conteúdo
```

**No JavaBook:** os IDs (`Long`) são comparados com `equals`.

#### Vetor (array)

**Significado:** uma fila de "gavetas" de tamanho **fixo**, todas do mesmo tipo, acessadas por um índice que começa em 0.

**Exemplo fácil:** as notas de 4 provas.

```java
double[] notas = new double[4];
notas[0] = 8.5;   // primeira prova
notas[3] = 7.0;   // última prova (índice 3, não 4)
```

**No JavaBook:** `new byte[32]` guarda os 32 bytes aleatórios do token.

#### Matriz

**Significado:** um vetor de vetores, como uma tabela com linhas e colunas. Acessa com dois índices: `[linha][coluna]`.

**Exemplo fácil:** as notas de 3 alunos em 2 provas.

```java
double[][] notas = new double[3][2];
notas[0][1] = 9.0;   // aluno 0, prova 1
```

**No JavaBook:** `new long[12][2]` no relatório: 12 meses (linhas) × retiradas e devoluções (colunas).

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Referência × valor (`equals` × `==`) | `circulacao/Circulacao.java` | [203](../../src/main/java/javabook/circulacao/Circulacao.java#L203) | Compara IDs `Long` com `equals`, porque `==` compararia endereços |
| Duas variáveis, o mesmo objeto | `catalogo/Livro.java` | [117](../../src/main/java/javabook/catalogo/Livro.java#L117) | O livro passa `this` para a cópia, que guarda uma referência a ele |
| Troca de referência | `avisos/Avisos.java` | [85](../../src/main/java/javabook/avisos/Avisos.java#L85) | `porUsuario` passa a apontar para o mapa novo |
| Vetor | `usuarios/UsuarioController.java` | [155](../../src/main/java/javabook/usuarios/UsuarioController.java#L155) | `new byte[32]`, os bytes aleatórios do token |
| Vetor | `usuarios/AcessoUsuario.java` | [77](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L77) | `byte[] hash`, o resultado do SHA-256 |
| Matriz (criação) | `relatorios/Relatorios.java` | [106](../../src/main/java/javabook/relatorios/Relatorios.java#L106) | `new long[12][2]`: 12 meses × (retiradas, devoluções) |
| Matriz (acesso) | `relatorios/Relatorios.java` | [108](../../src/main/java/javabook/relatorios/Relatorios.java#L108) | `meses[mes - 1][operacao]++` |
| Linha da matriz como vetor | `relatorios/Relatorios.java` | [118](../../src/main/java/javabook/relatorios/Relatorios.java#L118) | `long[] totais = ...[mes]` |

## Unidade 05 — Passagem de parâmetros

### O que significa

#### Passagem por valor (primitivos)

**Significado:** quando você passa um `int` (ou outro primitivo) para um método, ele recebe uma **cópia** do número. Mudar a cópia lá dentro não muda a variável de fora.

**Exemplo fácil:** você dita um número de telefone para alguém anotar. Se a pessoa risca a anotação dela, o seu telefone não muda.

```java
void dobrar(int x) { x = x * 2; }

int n = 5;
dobrar(n);
System.out.println(n);   // continua 5
```

**No JavaBook:** `renovar(int dias)` recebe uma cópia do número de dias.

#### Passagem de referência (objetos)

**Significado:** quando você passa um objeto, o método recebe uma cópia do **endereço**. Então ele mexe no **mesmo objeto**, e quem chamou vê a mudança.

**Exemplo fácil:** você empresta a chave da sua casa. Se a pessoa arruma a sala, a sua sala fica arrumada.

```java
void pintar(Carro c) { c.cor = "azul"; }

Carro meu = new Carro();
pintar(meu);
System.out.println(meu.cor);   // "azul"
```

**No JavaBook:** `adicionarExemplar(exemplar)` liga a cópia ao livro, e quem chamou já recebe a cópia ligada.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Passagem por valor (primitivo) | `circulacao/Emprestimo.java` | [86](../../src/main/java/javabook/circulacao/Emprestimo.java#L86) | `renovar(int dias)` recebe uma cópia do número |
| Passagem de referência (objeto) | `catalogo/Livro.java` | [114](../../src/main/java/javabook/catalogo/Livro.java#L114) | `adicionarExemplar` altera o próprio exemplar recebido |
| Quem chama e vê a mudança | `catalogo/ExemplarController.java` | [71](../../src/main/java/javabook/catalogo/ExemplarController.java#L71) | Depois da chamada, o `exemplar` já está ligado ao livro |

## Unidade 06 — Associação de objetos

### O que significa

#### Associação

**Significado:** quando um objeto **conhece** outro, guardando uma referência para ele num atributo. É uma relação "tem um" ou "usa um".

**Exemplo fácil:** um aluno tem um curso.

```java
class Curso { String nome; }
class Aluno {
    String nome;
    Curso curso;   // associação: o aluno conhece o seu curso
}
```

**No JavaBook:** o `Emprestimo` tem um `Usuario` e um `Exemplar`.

#### Multiplicidade (1 para N, N para 1)

**Significado:** quantos objetos de um lado se ligam a quantos do outro.

**Exemplo fácil:** um curso tem **muitos** alunos (1 para N), e cada aluno tem **um** curso (N para 1).

**No JavaBook:** um `Livro` tem muitos `Exemplar`es (`@OneToMany`), e cada `Exemplar` pertence a um `Livro` (`@ManyToOne`). No banco, a ligação fica na coluna `livro_id` da tabela `exemplar`.

#### Associação opcional

**Significado:** a referência pode ficar vazia (`null`) em parte da vida do objeto.

**Exemplo fácil:** um aluno pode ainda não ter um orientador de TCC.

**No JavaBook:** a reserva só ganha um `Exemplar` quando uma cópia é separada para o leitor. Antes disso, o campo fica `null`.

#### Navegar pela associação

**Significado:** chegar de um objeto a outro seguindo as referências.

**Exemplo fácil:** `aluno.curso.nome` vai do aluno até o nome do curso.

**No JavaBook:** `tituloDoLivro()` vai da cópia até o título do livro dela.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Associação N para 1 | `catalogo/Exemplar.java` | [37](../../src/main/java/javabook/catalogo/Exemplar.java#L37) | Várias cópias apontam para o mesmo livro |
| Associação 1 para N | `catalogo/Livro.java` | [53](../../src/main/java/javabook/catalogo/Livro.java#L53) | Um livro tem uma lista de cópias |
| Associação com o leitor | `circulacao/Emprestimo.java` | [35](../../src/main/java/javabook/circulacao/Emprestimo.java#L35) | O empréstimo aponta para o `Usuario` |
| Associação com a cópia | `circulacao/Emprestimo.java` | [41](../../src/main/java/javabook/circulacao/Emprestimo.java#L41) | O empréstimo aponta para o `Exemplar`, não para o livro |
| Associação com a obra | `circulacao/Reserva.java` | [37](../../src/main/java/javabook/circulacao/Reserva.java#L37) | A reserva aponta para o `Livro`: qualquer cópia serve |
| Associação opcional | `circulacao/Reserva.java` | [43](../../src/main/java/javabook/circulacao/Reserva.java#L43) | A cópia da reserva fica `null` até ser separada |
| Navegar pela associação | `catalogo/Exemplar.java` | [115](../../src/main/java/javabook/catalogo/Exemplar.java#L115) | `tituloDoLivro()` vai da cópia ao livro |
| Objeto que usa outros objetos | `circulacao/Circulacao.java` | [45](../../src/main/java/javabook/circulacao/Circulacao.java#L45) | O serviço recebe os cinco repositórios no construtor |

## Unidade 07 A — Herança

### O que significa

#### Herança (`extends`)

**Significado:** criar uma classe nova a partir de outra que já existe. A nova **herda** os atributos e os métodos da antiga e pode acrescentar os seus. As duas têm uma relação **"é um"**. O objetivo é o **reuso**: não repetir código.

**Exemplo fácil:** um cachorro **é um** animal. Todo animal tem nome, então o cachorro também tem, sem precisar repetir.

```java
class Animal {
    String nome;
    void comer() { System.out.println(nome + " está comendo."); }
}
class Cachorro extends Animal {
    void latir() { System.out.println("Au au!"); }
}

Cachorro rex = new Cachorro();
rex.nome = "Rex";   // herdado de Animal
rex.comer();        // herdado de Animal
rex.latir();        // só do Cachorro
```

**No JavaBook:** `ExemplarIndisponivelException extends IllegalStateException`. A exceção do catálogo **é um** estado inválido.

#### Superclasse e subclasse

**Significado:** a **superclasse** (classe mãe) é a de cima, e a **subclasse** (classe filha) é a que estende. Uma classe pode ter várias filhas, mas só uma mãe direta.

**Exemplo fácil:** `Animal` é a superclasse. `Cachorro` e `Gato` são subclasses.

**No JavaBook:** `IllegalStateException` é a superclasse de `ExemplarIndisponivelException` e de `ExemplarNaoEmprestadoException`.

#### `super(...)`

**Significado:** chama o construtor da superclasse de dentro do construtor da subclasse. Assim a parte comum é preparada pela mãe.

**Exemplo fácil:**

```java
class Animal {
    String nome;
    Animal(String nome) { this.nome = nome; }
}
class Cachorro extends Animal {
    Cachorro(String nome) { super(nome); }   // a mãe guarda o nome
}
```

**No JavaBook:** `super("Exemplar indisponível para empréstimo.")` entrega a mensagem para `IllegalStateException` guardar.

#### `protected`

**Significado:** o atributo ou método fica escondido do resto do código, mas visível para as **subclasses** e para o mesmo pacote.

**Exemplo fácil:** uma receita de família. Os filhos podem usar, mas estranhos não.

**No JavaBook:** o construtor vazio das entidades é `protected`. O resto do código não cria um usuário vazio, mas o Hibernate consegue usá-lo, inclusive nas subclasses que ele cria das entidades.

#### Toda classe herda de `Object`

**Significado:** em Java, uma classe sem `extends` é filha de `Object` automaticamente. Por isso todo objeto já nasce com `equals()`, `toString()` e `getClass()`.

**No JavaBook:** `Usuario`, `Livro` e as outras entidades não têm `extends`, então herdam de `Object`.

#### Redefinição de método (sobrescrita)

**Significado:** a subclasse escreve de novo um método da superclasse, com a **mesma assinatura**, para fazer do seu jeito. A anotação `@Override` pede ao compilador para conferir se esse método existe mesmo na mãe.

**Exemplo fácil:** todo animal emite um som, mas cada um do seu jeito.

```java
class Animal {
    String som() { return "..."; }
}
class Gato extends Animal {
    @Override
    String som() { return "Miau"; }   // redefine o método da mãe
}
```

**No JavaBook:** ❌ nenhuma classe da dupla redefine métodos com `@Override`. O Java faz isso sozinho nos `record`s, redefinindo `equals()`, `hashCode()` e `toString()`.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| `extends` (subclasse e superclasse) | `catalogo/ExemplarIndisponivelException.java` | [7](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L7) | Subclasse de `IllegalStateException` |
| `extends` (subclasse e superclasse) | `catalogo/ExemplarNaoEmprestadoException.java` | [6](../../src/main/java/javabook/catalogo/ExemplarNaoEmprestadoException.java#L6) | Também subclasse de `IllegalStateException` |
| `super(...)` | `catalogo/ExemplarIndisponivelException.java` | [11](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L11) | Chama o construtor da classe mãe com a mensagem |
| `super(...)` | `catalogo/ExemplarNaoEmprestadoException.java` | [10](../../src/main/java/javabook/catalogo/ExemplarNaoEmprestadoException.java#L10) | Idem |
| Método herdado | `circulacao/Circulacao.java` | [110](../../src/main/java/javabook/circulacao/Circulacao.java#L110) | `erro.getMessage()` vem de `Throwable`, lá no alto da hierarquia |
| Herança implícita de `Object` | `usuarios/Usuario.java` | [21](../../src/main/java/javabook/usuarios/Usuario.java#L21) | Sem `extends`, a classe herda de `Object` |
| `protected` | `usuarios/Usuario.java` | [56](../../src/main/java/javabook/usuarios/Usuario.java#L56) | Construtor visível para subclasses (o Hibernate cria subclasses das entidades) |
| `protected` | `catalogo/Exemplar.java` | [42](../../src/main/java/javabook/catalogo/Exemplar.java#L42) | Idem |
| Redefinição automática | `avisos/Aviso.java` | [8](../../src/main/java/javabook/avisos/Aviso.java#L8) | O Java redefine `equals`, `hashCode` e `toString` em todo `record` |
| Redefinição com `@Override` | ❌ | — | Ainda não está no código. Ver a pergunta 6.11 |

## Unidade 07 B — Interface

### O que significa

#### Interface

**Significado:** um **contrato**. Diz **quais** métodos uma classe deve ter, mas não diz **como** eles funcionam. Os métodos são implicitamente `public` e `abstract`, e os campos são constantes (`public static final`). Não dá para fazer `new` de uma interface.

**Exemplo fácil:** uma tomada. Qualquer aparelho com o plugue certo funciona nela, seja geladeira ou carregador. A tomada não sabe o que o aparelho faz por dentro.

```java
interface Pagamento {
    void pagar(double valor);   // public abstract, sem corpo
}
```

**No JavaBook:** os repositórios, como `UsuarioRepository`, são interfaces. Os métodos não têm `public` nem corpo.

#### `implements`

**Significado:** a palavra que uma **classe** usa para dizer "eu cumpro este contrato". A classe é obrigada a escrever todos os métodos da interface. Uma classe pode implementar **várias** interfaces.

**Exemplo fácil:**

```java
class Pix implements Pagamento {
    public void pagar(double valor) { System.out.println("Pix de R$ " + valor); }
}
class Cartao implements Pagamento {
    public void pagar(double valor) { System.out.println("Cartão de R$ " + valor); }
}
```

**No JavaBook:** ❌ nenhuma classe da dupla usa `implements`. Quem implementa os repositórios é o Spring.

#### Interface que estende interface

**Significado:** uma interface pode herdar os métodos de outra com `extends`, e somar os seus.

**No JavaBook:** `UsuarioRepository extends JpaRepository<Usuario, Long>` ganha `save`, `findById` e outros métodos prontos.

#### Variável com o tipo da interface

**Significado:** declarar a variável com o tipo da interface e criar o objeto com uma classe que a implementa. O resto do código só depende do contrato, então dá para trocar a classe mudando uma linha.

**Exemplo fácil:**

```java
List<String> nomes = new ArrayList<>();   // List é a interface, ArrayList é a classe
```

**No JavaBook:** `Map` recebe `HashMap`, `List` recebe `ArrayList`, e `Deque` recebe `ArrayDeque`.

#### Classe abstrata

**Significado:** uma classe que **não pode** ser instanciada com `new`. Ela serve de base para subclasses. Diferente da interface, pode ter atributos e métodos prontos, misturados com métodos `abstract` (sem corpo) que as filhas são obrigadas a escrever.

**Exemplo fácil:** "figura geométrica" não existe sozinha, só quadrados e círculos. Toda figura tem uma cor, mas cada uma calcula a área de um jeito.

```java
abstract class Figura {
    String cor;                   // atributo comum
    abstract double area();       // cada filha calcula do seu jeito
}
class Quadrado extends Figura {
    double lado;
    double area() { return lado * lado; }
}
```

**Interface × classe abstrata:** a interface só diz o que fazer, e uma classe pode implementar várias. A classe abstrata já pode fazer parte do trabalho, mas uma classe só estende uma.

**No JavaBook:** ❌ ainda não há classe abstrata.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Interface (declarada pela dupla) | `usuarios/UsuarioRepository.java` | [12](../../src/main/java/javabook/usuarios/UsuarioRepository.java#L12) | Repositório como interface. Quem a implementa é o Spring |
| Interface que estende interface | `catalogo/LivroRepository.java` | [13](../../src/main/java/javabook/catalogo/LivroRepository.java#L13) | `extends JpaRepository<Livro, Long>` |
| Métodos implicitamente `public abstract` | `usuarios/UsuarioRepository.java` | [16](../../src/main/java/javabook/usuarios/UsuarioRepository.java#L16) | Sem `public` e sem corpo `{ }` |
| Variável do tipo da interface | `relatorios/Relatorios.java` | [47](../../src/main/java/javabook/relatorios/Relatorios.java#L47) | `Map` (interface) recebe `HashMap` (classe) |
| Variável do tipo da interface | `catalogo/Livro.java` | [54](../../src/main/java/javabook/catalogo/Livro.java#L54) | `List` recebe `ArrayList` |
| Variável do tipo da interface | `circulacao/Circulacao.java` | [179](../../src/main/java/javabook/circulacao/Circulacao.java#L179) | `Deque` recebe `ArrayDeque` |
| Classe com `implements` | ❌ | — | Ainda não está no código. Ver as perguntas 6.15 e 6.21 |
| Classe abstrata | ❌ | — | Ainda não está no código. Ver as perguntas 6.15 e 6.21 |

## Unidade 08 — Collections

### O que significa

#### Arranjo × coleção

**Significado:** o **arranjo** (vetor) tem tamanho fixo, definido no `new`. As **coleções** (`List`, `Set`, `Map`...) crescem e diminuem sozinhas e já vêm com métodos prontos, como `add`, `remove` e `contains`.

**No JavaBook:** o token usa um arranjo `byte[32]`, porque o tamanho é sempre 32. As cópias de um livro usam uma lista, porque a quantidade varia.

#### `ArrayList` (lista)

**Significado:** uma lista em ordem, que **aceita repetidos** e é acessada por posição.

**Exemplo fácil:** uma lista de compras.

```java
List<String> compras = new ArrayList<>();
compras.add("arroz");
compras.add("feijão");
compras.add("arroz");          // repetido é aceito
System.out.println(compras.get(0));   // "arroz"
```

**No JavaBook:** as cópias de um livro e a lista de meses do relatório.

#### Lista imutável

**Significado:** uma lista que não pode ser alterada depois de criada. `List.of(...)` e `List.copyOf(...)` criam listas assim. Tentar um `add` gera erro.

**No JavaBook:** `RESERVAS_PENDENTES = List.of(...)` e `listarExemplares()`, que devolve `List.copyOf(...)`.

#### Conjunto (`Set` / `HashSet`)

**Significado:** uma coleção que **não aceita repetidos**. Adicionar um item que já existe não muda nada.

**Exemplo fácil:** a lista de presença da aula. Se o aluno assinar duas vezes, ele continua contando como um.

```java
Set<String> presentes = new HashSet<>();
presentes.add("Ana");
presentes.add("Ana");
System.out.println(presentes.size());   // 1
```

**No JavaBook:** os leitores ativos do relatório. O mesmo leitor com três empréstimos conta uma vez só.

#### Mapa (`Map` / `HashMap`)

**Significado:** guarda pares **chave → valor**. Cada chave aparece uma vez, e você busca o valor pela chave.

**Exemplo fácil:** uma agenda de telefones: nome → número.

```java
Map<String, String> agenda = new HashMap<>();
agenda.put("Ana", "9999-1111");
System.out.println(agenda.get("Ana"));   // "9999-1111"
```

**No JavaBook:** o ranking do relatório (ID do livro → total de retiradas) e os avisos (ID do leitor → lista de avisos).

#### `TreeMap` (mapa ordenado)

**Significado:** um mapa que mantém as chaves **sempre em ordem**. O `HashMap` não garante ordem nenhuma.

**Exemplo fácil:** um dicionário, com as palavras em ordem alfabética.

**No JavaBook:** os anos da movimentação mensal saem do mais antigo para o mais novo.

#### Pilha (LIFO)

**Significado:** o **último** que entra é o **primeiro** que sai (*Last In, First Out*). `push` coloca no topo, e `pop` tira do topo. Em Java, usa-se `Deque` com `ArrayDeque`.

**Exemplo fácil:** uma pilha de pratos. Você sempre pega o de cima, que foi o último colocado.

```java
Deque<String> pratos = new ArrayDeque<>();
pratos.push("prato 1");
pratos.push("prato 2");
System.out.println(pratos.pop());   // "prato 2"
```

**No JavaBook:** o histórico de empréstimos. O mais recente entra por último e aparece primeiro.

#### Fila (FIFO)

**Significado:** o **primeiro** que entra é o **primeiro** que sai (*First In, First Out*). Em Java, existe a interface `Queue`, com `offer` (entrar no fim) e `poll` (sair do começo).

**Exemplo fácil:** a fila do banco.

```java
Queue<String> fila = new ArrayDeque<>();
fila.offer("Ana");
fila.offer("Bruno");
System.out.println(fila.poll());   // "Ana"
```

**No JavaBook:** a fila de reservas é FIFO, mas é feita por uma consulta ao banco que pega a reserva mais antiga. ❌ Não há `Queue` do Java no código.

#### Ordenação com `Comparator`

**Significado:** um `Comparator` diz qual de dois objetos vem primeiro. Dá para encadear critérios de desempate.

**Exemplo fácil:** ordenar alunos pela nota, e quem empatar, pelo nome.

**No JavaBook:** o ranking ordena por retiradas (do maior para o menor), depois por título e por ID.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Arranjo (vetor) | `usuarios/UsuarioController.java` | [155](../../src/main/java/javabook/usuarios/UsuarioController.java#L155) | `byte[32]` de tamanho fixo |
| `ArrayList` | `catalogo/Livro.java` | [54](../../src/main/java/javabook/catalogo/Livro.java#L54) | As cópias de um livro |
| `ArrayList` | `relatorios/Relatorios.java` | [113](../../src/main/java/javabook/relatorios/Relatorios.java#L113) | A lista de meses do relatório |
| Lista imutável | `circulacao/Circulacao.java` | [35](../../src/main/java/javabook/circulacao/Circulacao.java#L35) | `List.of(...)` não aceita mudanças |
| Conjunto (`HashSet`) | `relatorios/Relatorios.java` | [50](../../src/main/java/javabook/relatorios/Relatorios.java#L50) | Leitores ativos, sem repetição |
| Conjunto (adicionar) | `relatorios/Relatorios.java` | [63](../../src/main/java/javabook/relatorios/Relatorios.java#L63) | O mesmo leitor entra uma vez só |
| `HashMap` | `relatorios/Relatorios.java` | [47](../../src/main/java/javabook/relatorios/Relatorios.java#L47) | Ranking: ID do livro → total de retiradas |
| `HashMap` | `avisos/Avisos.java` | [53](../../src/main/java/javabook/avisos/Avisos.java#L53) | ID do leitor → lista de avisos |
| `computeIfAbsent` | `avisos/Avisos.java` | [58](../../src/main/java/javabook/avisos/Avisos.java#L58) | Cria a lista do leitor na primeira vez |
| `TreeMap` (mapa ordenado) | `relatorios/Relatorios.java` | [53](../../src/main/java/javabook/relatorios/Relatorios.java#L53) | Os anos ficam em ordem crescente |
| Pilha (`Deque`) | `circulacao/Circulacao.java` | [179](../../src/main/java/javabook/circulacao/Circulacao.java#L179) | O histórico, do mais recente ao mais antigo |
| Pilha (`push`) | `circulacao/Circulacao.java` | [182](../../src/main/java/javabook/circulacao/Circulacao.java#L182) | Cada empréstimo entra no topo |
| Fila FIFO | `circulacao/ReservaRepository.java` | [24](../../src/main/java/javabook/circulacao/ReservaRepository.java#L24) | A fila de reservas é feita pela consulta: a reserva mais antiga primeiro |
| Fila com `Queue` do Java | ❌ | — | Ainda não está no código. A fila é feita pela consulta acima |
| Ordenação com `Comparator` | `relatorios/Relatorios.java` | [80](../../src/main/java/javabook/relatorios/Relatorios.java#L80) | Ranking por retiradas, título e ID |

## Unidade 09 — Polimorfismo

### O que significa

#### Polimorfismo

**Significado:** "muitas formas". É escrever um código que funciona com valores de tipos diferentes. Nos slides: onde se espera um valor do tipo X, pode-se receber um valor do tipo Y. Os slides mostram três tipos: **coerção**, **sobrecarga** e **inclusão**.

**Exemplo fácil:** o botão "tocar" de um controle remoto funciona na TV, no som e no videogame, e cada aparelho responde do seu jeito.

#### Coerção

**Significado:** o Java converte um tipo em outro **sozinho**, sem você escrever nada, quando não há perda de informação.

**Exemplo fácil:**

```java
int inteiro = 5;
double decimal = inteiro;   // o int vira double sozinho: 5.0
```

**No JavaBook:** em `Math.max(0, ...)`, o `0` é `int` e vira `long` para ser comparado com os dias de atraso.

#### Sobrecarga (overloading)

**Significado:** o **mesmo nome** usado para operações diferentes. Em métodos e construtores, as versões se diferenciam pela quantidade ou pelos tipos dos parâmetros, e o Java escolhe a versão certa pelos argumentos.

**Exemplo fácil:** o `+` soma números e também junta textos. E dois métodos `somar` convivem na mesma classe:

```java
int somar(int a, int b) { return a + b; }
int somar(int a, int b, int c) { return a + b + c; }
```

**No JavaBook:** `Usuario` tem dois construtores, um vazio (para o JPA) e outro com nome, e-mail e senha.

#### Inclusão

**Significado:** onde se espera um objeto de uma classe (ou interface), pode-se passar um objeto de qualquer **subclasse** (ou de qualquer classe que implementa). O método chamado é o do objeto real.

**Exemplo fácil:** uma lista de figuras com quadrados e círculos. O mesmo `area()` calcula de jeitos diferentes, conforme o objeto.

```java
List<Figura> figuras = new ArrayList<>();
figuras.add(new Quadrado());
figuras.add(new Circulo());
for (Figura f : figuras) {
    System.out.println(f.area());   // cada figura calcula do seu jeito
}
```

**No JavaBook:** uma variável `Map` recebe um `HashMap` num lugar e um `TreeMap` em outro. E as exceções do catálogo, por serem filhas, podem ser tratadas como `IllegalStateException`. ❌ Ainda não há polimorfismo com classes criadas pela dupla.

#### `instanceof`

**Significado:** pergunta se um objeto é de uma classe (ou de uma subclasse dela). Devolve `true` ou `false`.

**Exemplo fácil:**

```java
Animal a = new Cachorro();
if (a instanceof Cachorro) {
    System.out.println("É um cachorro!");
}
```

**No JavaBook:** ❌ ainda não é usado. Os blocos `catch` fazem um papel parecido, escolhendo a exceção pelo tipo.

#### `getClass()`

**Significado:** devolve a classe **real** do objeto, mesmo que a variável seja de uma superclasse ou interface. `getSimpleName()` dá só o nome.

**Exemplo fácil:**

```java
Animal a = new Cachorro();
System.out.println(a.getClass().getSimpleName());   // "Cachorro", não "Animal"
```

**No JavaBook:** ❌ ainda não é usado.

#### Downcast

**Significado:** converter um objeto explicitamente, escrevendo o tipo entre parênteses. Se o objeto não for daquele tipo, acontece uma `ClassCastException`. Por isso, normalmente se usa `instanceof` antes.

**Exemplo fácil:**

```java
Animal a = new Cachorro();
if (a instanceof Cachorro) {
    Cachorro c = (Cachorro) a;   // agora dá para chamar latir()
    c.latir();
}
```

**Atenção ao nome:** nos slides, "downcast" aparece como a conversão para a própria classe ou para uma superclasse. Em muitos livros, converter para a superclasse se chama *upcast*, e para a subclasse (como no exemplo acima) se chama *downcast*. Use o termo do professor, mas saiba que essa diferença existe.

**No JavaBook:** ❌ ainda não é usado.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Sobrecarga (construtores) | `usuarios/Usuario.java` | [56](../../src/main/java/javabook/usuarios/Usuario.java#L56) | Construtor sem parâmetros (para o JPA)... |
| Sobrecarga (construtores) | `usuarios/Usuario.java` | [60](../../src/main/java/javabook/usuarios/Usuario.java#L60) | ...e construtor com nome, e-mail e senha (para o cadastro) |
| Sobrecarga (construtores) | `catalogo/Livro.java` | [61](../../src/main/java/javabook/catalogo/Livro.java#L61) | Mesmo padrão no `Livro` |
| Sobrecarga (2 parâmetros) | `usuarios/AcessoUsuario.java` | [56](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L56) | `new ResponseStatusException(status, mensagem)`... |
| Sobrecarga (3 parâmetros) | `circulacao/Circulacao.java` | [110](../../src/main/java/javabook/circulacao/Circulacao.java#L110) | ...e `new ResponseStatusException(status, mensagem, erro)` |
| Coerção | `circulacao/Emprestimo.java` | [80](../../src/main/java/javabook/circulacao/Emprestimo.java#L80) | `Math.max(0, ...)`: o `0` (`int`) vira `long` sozinho |
| Coerção | `relatorios/Relatorios.java` | [100](../../src/main/java/javabook/relatorios/Relatorios.java#L100) | `retiradas() + 1`: o `1` (`int`) vira `long` |
| Inclusão (mesmo tipo, classes diferentes) | `relatorios/Relatorios.java` | [53](../../src/main/java/javabook/relatorios/Relatorios.java#L53) | Uma variável `Map` recebe um `TreeMap` aqui e um `HashMap` na linha 47 |
| Inclusão (subclasse no lugar da superclasse) | `circulacao/Circulacao.java` | [108](../../src/main/java/javabook/circulacao/Circulacao.java#L108) | A exceção filha também **é uma** `IllegalStateException` |
| Inclusão (interface × objeto real) | `usuarios/AcessoUsuario.java` | [22](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L22) | Variável `UsuarioRepository`, objeto de uma classe gerada pelo Spring |
| Polimorfismo com classes da dupla | ❌ | — | Ainda não está no código. Ver a pergunta 6.21 |
| `instanceof` | ❌ | — | Ainda não está no código. Ver a pergunta 6.20 |
| `getClass()` | ❌ | — | Ainda não está no código. Ver a pergunta 6.19 |
| Downcast | ❌ | — | Ainda não está no código. Ver a pergunta 6.20 |

## Unidade 10 — Tratamento de exceções

### O que significa

#### Exceção

**Significado:** um objeto que representa um erro durante a execução. Quando ela acontece, o programa para o que estava fazendo e procura quem trate o erro.

**Exemplo fácil:** tentar sacar mais do que o saldo, ou dividir por zero.

#### `throw`

**Significado:** "lançar" uma exceção, avisando que algo deu errado.

**Exemplo fácil:**

```java
if (idade < 0) {
    throw new IllegalArgumentException("Idade não pode ser negativa.");
}
```

**No JavaBook:** `emprestar()` lança `ExemplarIndisponivelException` se a cópia não está disponível.

#### `try` / `catch` / `finally`

**Significado:** o `try` envolve o código que pode dar erro. O `catch` trata o erro, se ele acontecer. O `finally`, que é opcional, roda sempre, com erro ou sem.

**Exemplo fácil:**

```java
try {
    int resultado = 10 / 0;
} catch (ArithmeticException erro) {
    System.out.println("Não dá para dividir por zero.");
} finally {
    System.out.println("Fim da conta.");
}
```

**No JavaBook:** a `Circulacao` tenta emprestar a cópia e, se der `ExemplarIndisponivelException`, transforma o erro numa resposta HTTP 409. O projeto não usa `finally`.

#### Exceção checked × unchecked

**Significado:**

- **Checked:** o compilador **obriga** a tratar com `try/catch` ou a avisar com `throws`. São erros de fora do programa, como arquivo ou rede.
- **Unchecked:** herdam de `RuntimeException`, e o compilador não obriga. Geralmente são regras quebradas ou erros de programação.

**No JavaBook:** `NoSuchAlgorithmException`, no cálculo do SHA-256, é checked, por isso tem `try/catch`. As exceções do catálogo são unchecked.

#### Exceção própria

**Significado:** criar uma classe de exceção com um nome que já diz qual regra foi quebrada. Ela herda de uma exceção existente.

**Exemplo fácil:**

```java
class SaldoInsuficienteException extends RuntimeException {
    SaldoInsuficienteException() { super("Saldo insuficiente."); }
}
```

**No JavaBook:** `ExemplarIndisponivelException` e `ExemplarNaoEmprestadoException`.

#### `orElseThrow`

**Significado:** uma busca que pode não achar nada devolve um `Optional`. O `orElseThrow` pega o valor, ou lança uma exceção se ele não existir.

**No JavaBook:** `findById(...).orElseThrow(...)` responde 404 quando o livro ou o usuário não existe.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Exceção própria | `catalogo/ExemplarIndisponivelException.java` | [7](../../src/main/java/javabook/catalogo/ExemplarIndisponivelException.java#L7) | Uma classe para cada regra quebrada |
| `throw` | `catalogo/Exemplar.java` | [69](../../src/main/java/javabook/catalogo/Exemplar.java#L69) | Emprestar uma cópia que não está disponível |
| `throw` de exceção do Java | `catalogo/Exemplar.java` | [56](../../src/main/java/javabook/catalogo/Exemplar.java#L56) | `IllegalStateException` ao ligar uma cópia a dois livros |
| `try` / `catch` | `circulacao/Circulacao.java` | [106](../../src/main/java/javabook/circulacao/Circulacao.java#L106) | Tenta emprestar a cópia... |
| `catch` que converte o erro | `circulacao/Circulacao.java` | [108](../../src/main/java/javabook/circulacao/Circulacao.java#L108) | ...e transforma a exceção do domínio em resposta HTTP 409 |
| `try` / `catch` com o banco | `usuarios/UsuarioController.java` | [140](../../src/main/java/javabook/usuarios/UsuarioController.java#L140) | E-mail repetido recusado pelo banco vira 409 |
| Exceção checked | `usuarios/AcessoUsuario.java` | [80](../../src/main/java/javabook/usuarios/AcessoUsuario.java#L80) | `NoSuchAlgorithmException`: o Java obriga a tratar |
| Exceção unchecked | `catalogo/ExemplarNaoEmprestadoException.java` | [6](../../src/main/java/javabook/catalogo/ExemplarNaoEmprestadoException.java#L6) | Herda de `RuntimeException`, então não obriga `try/catch` |
| Exceção com status HTTP | `usuarios/UsuarioController.java` | [60](../../src/main/java/javabook/usuarios/UsuarioController.java#L60) | `ResponseStatusException` com erro 400 |
| `orElseThrow` | `circulacao/Circulacao.java` | [200](../../src/main/java/javabook/circulacao/Circulacao.java#L200) | Lança a exceção se a busca voltar vazia |

## Unidade 11 — Threads

### O que significa

#### Thread

**Significado:** uma linha de execução. Um programa com várias threads faz várias coisas **ao mesmo tempo**.

**Exemplo fácil:** numa cozinha, um cozinheiro faz o arroz enquanto outro faz o feijão.

```java
Thread ajudante = new Thread(() -> System.out.println("Fazendo o feijão"));
ajudante.start();                          // roda em paralelo
System.out.println("Fazendo o arroz");     // a thread principal continua
```

**No JavaBook:** o Spring atende cada pedido HTTP numa thread e roda os avisos numa thread separada. ❌ A dupla não cria `Thread` à mão.

#### Tarefa agendada

**Significado:** um método que roda sozinho, de tempos em tempos, numa thread em segundo plano.

**Exemplo fácil:** o despertador que toca todo dia às 7h.

**No JavaBook:** `@Scheduled` faz o `atualizar()` dos avisos rodar a cada minuto.

#### Condição de corrida

**Significado:** o erro que acontece quando duas threads mexem no mesmo dado ao mesmo tempo, e o resultado depende de quem chega primeiro.

**Exemplo fácil:** duas pessoas compram o último ingresso do show no mesmo segundo, e o sistema vende para as duas.

**No JavaBook:** dois operadores emprestando a última cópia ao mesmo tempo. A trava `PESSIMISTIC_WRITE` faz o segundo pedido esperar o primeiro terminar.

#### `synchronized`

**Significado:** deixa só **uma thread por vez** entrar num método ou trecho de código. As outras esperam a vez.

**Exemplo fácil:** um banheiro com chave: só entra um de cada vez.

```java
synchronized void sacar(double valor) {
    saldo -= valor;
}
```

**No JavaBook:** ❌ não é usado. Quem faz o papel de "um por vez" é a trava do banco.

#### `volatile`

**Significado:** garante que, quando uma thread muda o valor de uma variável, as outras threads enxerguem o valor novo, e não uma cópia antiga guardada.

**No JavaBook:** o mapa de avisos é `volatile`. Quando o agendador troca o mapa, os pedidos HTTP passam a ler o novo.

#### Dados imutáveis entre threads

**Significado:** um objeto que nunca muda pode ser lido por várias threads ao mesmo tempo sem nenhum risco.

**No JavaBook:** o agendador monta um mapa novo, transforma tudo em cópias imutáveis e só então troca a referência, de uma vez só.

### Onde está no código

| Conceito | Arquivo | Linha | O que mostrar |
|---|---|---|---|
| Liga as tarefas em segundo plano | `JavaBookApplication.java` | [12](../../src/main/java/javabook/JavaBookApplication.java#L12) | `@EnableScheduling` |
| Tarefa em outra thread | `avisos/Avisos.java` | [47](../../src/main/java/javabook/avisos/Avisos.java#L47) | `@Scheduled`: o Spring roda `atualizar()` a cada minuto, numa thread própria |
| `volatile` | `avisos/Avisos.java` | [36](../../src/main/java/javabook/avisos/Avisos.java#L36) | Todas as threads enxergam o mapa mais novo |
| Dados imutáveis entre threads | `avisos/Avisos.java` | [82](../../src/main/java/javabook/avisos/Avisos.java#L82) | Listas que não mudam podem ser lidas por várias threads ao mesmo tempo |
| Publicação de uma vez só | `avisos/Avisos.java` | [85](../../src/main/java/javabook/avisos/Avisos.java#L85) | Quem lê vê o mapa antigo inteiro ou o novo inteiro |
| Pedidos simultâneos | `catalogo/LivroRepository.java` | [27](../../src/main/java/javabook/catalogo/LivroRepository.java#L27) | Cada pedido HTTP roda numa thread. A trava faz o segundo esperar o primeiro |
| `Thread`, `Runnable` ou `synchronized` escritos pela dupla | ❌ | — | Ainda não está no código. As threads são criadas pelo Spring |

## Resumo do que ainda falta

Estes conceitos das aulas ainda não aparecem no código da dupla:

| Unidade | Conceito |
|---|---|
| 03 | `StringBuilder` e `StringBuffer` |
| 07 A | Redefinição de método com `@Override` |
| 07 B | Classe com `implements` e classe abstrata |
| 08 | Fila com `Queue` do Java |
| 09 | Polimorfismo com classes da dupla, `instanceof`, `getClass()` e downcast |
| 11 | `Thread`, `Runnable` ou `synchronized` escritos pela dupla |

Se o professor perguntar por um deles, veja a seção "Se o professor perguntar por um conceito que ainda falta" no [plano de estudos](plano-de-estudos.md).
