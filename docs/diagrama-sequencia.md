# Diagrama de Sequência - Motor de Refatoração

```mermaid
sequenceDiagram
    autonumber
    
    actor Usuario
    participant CLI as Main
    participant Analisador as AnalisadorDeProjetos
    participant Spoon as Launcher (Spoon)
    participant Relatorio as Relatorio
    participant Regra as RegraModernizacao
    participant Gerador as GeradorHtml
    
    Usuario->>CLI: Executa o .jar passando diretorio
    activate CLI
    CLI->>CLI: executarModoCli()
    CLI->>Analisador: new AnalisadorDeProjetos(regras)
    
    CLI->>Analisador: analisar(caminho)
    activate Analisador
    
    Analisador->>Relatorio: new Relatorio(caminho)
    activate Relatorio
    Relatorio-->>Analisador: instancia criada
    deactivate Relatorio
    
    Analisador->>Analisador: configurarSpoon(caminho)
    Analisador->>Spoon: buildModel()
    activate Spoon
    Spoon-->>Analisador: CtModel (arvore sintatica)
    deactivate Spoon
    
    Analisador->>Analisador: registrarMetricasIniciais()
    Analisador->>Analisador: executarRegrasParalelas()
    
    note right of Analisador: Execucao paralela
    loop Para cada Regra
        Analisador->>Regra: analisar(arvore, relatorio)
        activate Regra
        Regra-->>Analisador: Lista de Ocorrencias
        deactivate Regra
        
        Analisador->>Relatorio: adicionarOcorrencias()
    end
    
    Analisador->>Analisador: exportarResultado(relatorio)
    Analisador->>Gerador: exportar(relatorio, diretorioSaida)
    activate Gerador
    Gerador-->>Analisador: caminho gerado
    deactivate Gerador
    
    Analisador-->>CLI: Relatorio
    deactivate Analisador
    
    CLI-->>Usuario: Finaliza execucao
    deactivate CLI
```
