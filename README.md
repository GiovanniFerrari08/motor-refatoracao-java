# Motor de Refatoração Java

Ferramenta de **análise estática** que lê o código-fonte de projetos Java legados (a partir do Java 8), identifica estruturas antigas e **gera automaticamente o código refatorado** com recursos modernos disponíveis até o **Java 21 LTS**. O resultado é um relatório HTML navegável com o código original, o código sugerido, a justificativa de cada mudança e uma estimativa do esforço manual poupado.

Projeto desenvolvido como Trabalho de Conclusão de Curso (TCC) em Ciência da Computação na Universidade Paulista (UNIP), 2026: *Desenvolvimento de Software para a Refatoração de Código Legado Java*.

![Dashboard do relatório](docs/img/dashboard.png)

---

## Sumário

- [Como funciona](#como-funciona)
- [Regras de modernização](#regras-de-modernização)
- [Requisitos](#requisitos)
- [Como compilar](#como-compilar)
- [Como executar](#como-executar)
- [O relatório HTML](#o-relatório-html)
- [Testes](#testes)
- [Resultados em projetos reais](#resultados-em-projetos-reais)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Limitações conhecidas](#limitações-conhecidas)
- [Tecnologias](#tecnologias)
- [Autores](#autores)

---

## Como funciona

1. A ferramenta varre recursivamente a pasta do projeto em busca de arquivos `.java`.
2. A biblioteca [Spoon](https://spoon.gforge.inria.fr/) monta a **AST** (árvore de sintaxe abstrata) do projeto, o `CtModel`.
3. Cada regra consulta a árvore com filtros de tipo (`TypeFilter`), que percorrem os nós pelo padrão **Visitor**. Por isso a análise entende a estrutura do código e não depende de busca textual.
4. As seis regras rodam **em paralelo** e, para cada ocorrência, geram o trecho original, o trecho modernizado, a severidade e a justificativa.
5. O relatório HTML é gerado com **FreeMarker**, usando **Virtual Threads** para gravar as páginas.

A ferramenta é **somente leitura**: não altera os arquivos analisados. Ela apenas cria a pasta `relatorio-modernizador` dentro do projeto analisado.

## Regras de modernização

| Regra (como aparece no relatório) | Recurso | Categoria | Severidade | Tempo estimado |
|---|---|---|---|---|
| Uso redundante de tipagem explícita | `var` (Java 10) | Sintática | Baixa | 3 min |
| Concatenação Excessiva de Strings (Text Blocks) | Text Blocks (Java 15) | Sintática | Média | 3 min |
| Substituição de Switch Tradicional | Switch Expressions (Java 14) | Sintática | Alta | 10 min |
| POJOs compatíveis com Records | Records (Java 16) | Arquitetural | Média | 10 min |
| Encerramento Tradicional de Streams | `Stream.toList()` (Java 16) | Arquitetural | Baixa | 10 min |
| Gerenciamento de Concorrência Legado | Virtual Threads (Java 21) | Arquitetural | Alta | 30 min |

O **tempo estimado** é o tempo que um desenvolvedor levaria para fazer o ajuste manualmente. A soma de todas as ocorrências gera o indicador **Esforço Manual Poupado**.

Exemplos (antes → depois):

```java
// var
List<String> pecasTrocadas = new ArrayList<>();
var pecasTrocadas = new ArrayList<String>();

// Records
class ClienteDTO { /* 3 atributos e seus getters/setters... */ }
public record ClienteDTO(String nome, String telefone, String email) {}

// Streams
pecas.stream().map(p -> p.toUpperCase()).collect(Collectors.toList())
pecas.stream().map(p -> p.toUpperCase()).toList()

// Virtual Threads
Executors.newFixedThreadPool(10)
Executors.newVirtualThreadPerTaskExecutor()
```

## Requisitos

- **JDK 21** ou superior
- **Maven 3.9** ou superior (apenas para compilar)

## Como compilar

```bash
mvn package
```

O comando compila o projeto, roda os testes e gera dois arquivos em `target/`. Use o que tem **todas as dependências**:

```
target/Motor-de-refatoracao-java-4.1.0-jar-with-dependencies.jar
```

## Como executar

**Modo direto**, informando a pasta do projeto a analisar:

```bash
java -jar target/Motor-de-refatoracao-java-4.1.0-jar-with-dependencies.jar "C:\caminho\do\projeto"
```

**Modo interativo**, sem argumentos (o programa pede o caminho; digite `sair` para encerrar):

```bash
java -jar target/Motor-de-refatoracao-java-4.1.0-jar-with-dependencies.jar
```

**Ajuda e versão:**

```bash
java -jar target/Motor-de-refatoracao-java-4.1.0-jar-with-dependencies.jar -h
java -jar target/Motor-de-refatoracao-java-4.1.0-jar-with-dependencies.jar -v
```

**Teste rápido com o exemplo incluído** (código legado escrito para demonstrar todas as regras):

```bash
java -jar target/Motor-de-refatoracao-java-4.1.0-jar-with-dependencies.jar exemplos
```

Resultado esperado: **14 pontos de melhoria** e relatório em `exemplos/relatorio-modernizador/dashboard.html`.

> **Acentos no terminal do Windows:** se aparecerem caracteres estranhos, rode `chcp 65001` antes e acrescente `-Dstdout.encoding=UTF-8` ao comando `java`.

## O relatório HTML

Abra `relatorio-modernizador/dashboard.html` no navegador. O relatório tem quatro níveis:

| Página | O que mostra |
|---|---|
| **Dashboard** | Classes com sugestões, total de ocorrências, esforço manual poupado, índice de modernização, distribuição arquitetural × sintática e os pacotes com mais ocorrências. |
| **Lista de pacotes** | Ocorrências e densidade de débito técnico por pacote, com filtros por categoria. |
| **Pacote** | As classes do pacote, com ocorrências e regra dominante. |
| **Classe** | Cada sugestão com o código original (vermelho), o código modernizado (verde), a severidade e o motivo. |

![Lista de pacotes](docs/img/pacotes.png)

![Detalhes de uma classe](docs/img/classe.png)

O **Índice de Modernização** indica quanto do código analisado já está moderno: abaixo de 50% é *alto débito técnico*, de 50% a 79% é *débito técnico moderado* e a partir de 80% é *código altamente modernizado*.

## Testes

```bash
mvn test
```

São **17 casos de teste** em 9 classes (JUnit 5). Cada regra tem um cenário positivo (a estrutura legada deve ser encontrada) e um negativo (a estrutura deve ser ignorada, evitando falsos positivos).

Cobertura medida com JaCoCo nas classes do motor: **89,9%** das instruções, **89,0%** das linhas e **57,3%** dos ramos.

## Resultados em projetos reais

Execução sobre a pasta raiz de cada repositório (incluindo o código de testes):

| Projeto | Versão analisada | Java | Arquivos na AST | Ocorrências |
|---|---|---|---|---|
| [ThingsBoard](https://github.com/thingsboard/thingsboard) | v2.4.3 | 8 | 1.128 | 5.943 |
| [JavaRosa](https://github.com/getodk/javarosa) | v6.0.0 | 17 | 480 | 3.793 |
| [Stirling PDF](https://github.com/Stirling-Tools/Stirling-PDF) | v2.14.3 | 25 | 1.738 | 30.028 |

## Estrutura do repositório

```
motor-refatoracao-java/
├── pom.xml
├── src/
│   ├── main/java/br/unip/
│   │   ├── Main.java                 # Interface de linha de comando (Picocli)
│   │   ├── core/                     # AnalisadorDeProjetos: monta a AST e orquestra as regras
│   │   ├── modelo/                   # Ocorrencia, Relatorio, Severidade, CategoriaModernizacao
│   │   ├── regras/                   # Interface RegraModernizacao
│   │   │   └── Impl/                 # As seis regras
│   │   └── util/                     # GeradorHtml (FreeMarker) e LoggerTerminal
│   ├── main/resources/templates/     # Templates do relatório HTML
│   └── test/java/br/unip/            # Testes JUnit 5
├── exemplos/legado/                  # Código legado de exemplo
└── docs/                             # Diagramas (Mermaid) e imagens
```

Diagramas: [classes](docs/diagrama-classes.md) e [sequência](docs/diagrama-sequencia.md).

## Limitações conhecidas

- **Sem as dependências do projeto analisado** (modo `noClasspath` do Spoon): as informações de tipo são parciais.
- **Text Blocks:** a sugestão usa apenas os textos literais e descarta as variáveis da concatenação.
- **Virtual Threads:** a regra verifica o nome do método e pode apontar chamadas que já usam Virtual Threads.
- **Índice de modernização:** pode variar até 1 ponto percentual entre execuções, porque as regras registram métricas em paralelo.
- **Código analisado:** precisa ser sintaticamente válido e compatível com o nível de linguagem Java 21.

As refatorações geradas são **recomendações**: o desenvolvedor deve revisá-las antes de aplicar.

## Tecnologias

- Java 21
- [Spoon](https://spoon.gforge.inria.fr/) 11.5: análise e AST
- [Picocli](https://picocli.info/) 4.7: linha de comando
- [FreeMarker](https://freemarker.apache.org/) 2.3: relatório HTML
- JUnit 5 e JaCoCo: testes e cobertura
- Maven: build

## Autores

- [Giovanni Ferrari Moyses](https://github.com/GiovanniFerrari08)
- [Guilherme Campos de Andrade](https://github.com/guicamposa)
- [Maycon Weslley Viana Cardoso](https://github.com/cmaycon)
- [Nicolas Brunaldi de Oliveira](https://github.com/NicolasBrunaldi)

Orientador: Prof. Me. Álvaro André Colombero Prado

Universidade Paulista (UNIP), Ciência da Computação, 2026.
