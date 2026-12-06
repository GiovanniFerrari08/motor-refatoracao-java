```mermaid
classDiagram
    class Main {
        +main(args: String[]) void
    }

    class AnalisadorDeProjetos {
        -regras: List~RegraModernizacao~
        +analisarProjeto(caminhoProjeto: String): void
    }

    class Relatorio {
        -caminhoProjeto: String
        -dataAnalise: LocalDateTime
        -ocorrencias: List~Ocorrencia~
        -totalElementosPorClasse: Map~String, Integer~
        -totalClassesProjeto: long
        +adicionarOcorrencias(novasOcorrencias: List~Ocorrencia~) void
        +registrarElementosAnalisados(nomeClasse: String, quantidade: int) void
        +getTotalOcorrencias() int
        +calcularEsforcoPoupadoHoras() double
        +getResumoPorSeveridade() Map~Severidade, Long~
        +getOcorrencias() List~Ocorrencia~
    }

    class Ocorrencia {
        <<record>>
        +caminhoArquivo: String
        +linha: int
        +nomeRegra: String
        +severidade: Severidade
        +trechoOriginal: String
        +trechoSugerido: String
        +categoria: CategoriaModernizacao
        +tempoMinutos: int
        +justificativa: String
        +getNomeClasse() String
        +getNomePacote() String
    }

    class CategoriaModernizacao {
        <<enumeration>>
        SINTATICA
        ARQUITETURAL
    }

    class Severidade {
        <<enumeration>>
        BAIXA
        MEDIA
        ALTA
    }

    class RegraModernizacao {
        <<interface>>
        +getNomeExibicao() String
        +getTempoEstimadoMinutos() int
        +analisar(arvore: CtModel, relatorio: Relatorio) List~Ocorrencia~
    }

    class RegraRecord { }
    class RegraStream { }
    class RegraSwitch { }
    class RegraTextBlocks { }
    class RegraVar { }
    class RegraVirtualThreads { }

    class GeradorHtml {
        +gerar(relatorio: Relatorio): void
    }

    class LoggerTerminal {
        +log(mensagem: String): void
    }

    %% Relacionamentos
    Main --> AnalisadorDeProjetos : inicia
    AnalisadorDeProjetos --> Relatorio : cria/popula
    AnalisadorDeProjetos --> RegraModernizacao : executa
    AnalisadorDeProjetos --> GeradorHtml : utiliza
    AnalisadorDeProjetos --> LoggerTerminal : utiliza

    Relatorio "1" *-- "*" Ocorrencia : contem
    Ocorrencia --> CategoriaModernizacao : categoriza
    Ocorrencia --> Severidade : classifica

    RegraModernizacao <|.. RegraRecord
    RegraModernizacao <|.. RegraStream
    RegraModernizacao <|.. RegraSwitch
    RegraModernizacao <|.. RegraTextBlocks
    RegraModernizacao <|.. RegraVar
    RegraModernizacao <|.. RegraVirtualThreads

    RegraModernizacao ..> Ocorrencia : produz
```
