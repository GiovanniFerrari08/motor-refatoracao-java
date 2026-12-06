package br.unip.core;

import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.regras.RegraModernizacao;
import br.unip.util.GeradorHtml;
import br.unip.util.LoggerTerminal;
import spoon.Launcher;
import spoon.reflect.CtModel;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class AnalisadorDeProjetos {

    private final List<RegraModernizacao> regrasAtivas;

    public AnalisadorDeProjetos(List<RegraModernizacao> regras) {
        this.regrasAtivas = regras;
    }

    /*
     * Método orquestrador: Define o ciclo de vida completo da análise do projeto.
     * Delega as etapas para manter a leitura do fluxo em alto nível.
     */
    public Relatorio analisar(String caminhoDiretorio) {
        exibirCabecalho(caminhoDiretorio);
        Relatorio relatorio = new Relatorio(caminhoDiretorio);

        try {
            long inicio = System.currentTimeMillis();

            Launcher launcher = configurarSpoon(caminhoDiretorio);
            CtModel arvore = launcher.buildModel();

            registrarMetricasIniciais(launcher, relatorio, caminhoDiretorio, inicio);

            executarRegrasParalelas(arvore, relatorio);

            exportarResultado(relatorio);

        } catch (spoon.SpoonException e) {
            // Tratamento específico para erros internos do Spoon/JDT
            if (e.getMessage() != null && e.getMessage().contains("Inconsistent Stack")) {
                LoggerTerminal.log("ERRO", "Incompatibilidade de versão de Java detectada no código-fonte!");
                LoggerTerminal.log("ERRO", "O projeto legado utiliza recursos modernos acima do Java 21.");
            } else {
                LoggerTerminal.log("ERRO", "Falha ao construir a árvore sintática (AST): " + e.getMessage());
            }
        } catch (Exception e) {
            // Catch genérico de segurança para outros tipos de erros (ex: I/O, NullPointer)
            LoggerTerminal.log("ERRO", "Falha crítica durante a análise: " + e.getMessage());
        }

        return relatorio;
    }


    // ====================================================================
    // FLUXO PRINCIPAL DE ANÁLISE
    // ====================================================================

    private void exibirCabecalho(String caminhoDiretorio) {
        LoggerTerminal.log("INFO", "Iniciando análise estática de código...");
        LoggerTerminal.log("INFO", "Diretório de origem: " + caminhoDiretorio);
        LoggerTerminal.log("INFO", "Configuração: Java 21 LTS (Concorrência Ativada)");
        LoggerTerminal.log("INFO", "Escaneando arquivos .java recursivamente...");
    }

    /*
     * Prepara o motor do Spoon para interpretar o código-fonte sem a necessidade
     * de resolver as dependências do classpath original do projeto legado.
     */
    private Launcher configurarSpoon(String caminhoDiretorio) {
        Launcher launcher = new Launcher();
        launcher.addInputResource(caminhoDiretorio);
        launcher.getEnvironment().setNoClasspath(true);
        launcher.getEnvironment().setComplianceLevel(21);

        // Otimização: Ignora comentários para acelerar o parsing da árvore sintática
        launcher.getEnvironment().setCommentEnabled(false);

        return launcher;
    }

    private void registrarMetricasIniciais(Launcher launcher, Relatorio relatorio, String caminhoDiretorio, long inicioTempo) {
        long totalArquivosLidos = launcher.getModel().getAllTypes().stream()
                .map(tipo -> tipo.getPosition().getFile())
                .filter(file -> file != null)
                .distinct()
                .count();

        relatorio.setTotalClassesProjeto(totalArquivosLidos);

        long numArquivosFisicos = contarArquivosJava(caminhoDiretorio);
        double tempoSegundos = (System.currentTimeMillis() - inicioTempo) / 1000.0;

        LoggerTerminal.log("INFO", String.format("%,d arquivos carregados na AST (tempo: %.2fs)", numArquivosFisicos, tempoSegundos));
        LoggerTerminal.log("INFO", "Aplicando regras de refatoração concorrentemente...");
    }

    /*
     * Itera sobre as regras injetadas em paralelo, utilizando o ForkJoinPool do Java.
     * Otimizado para CPU-bound: aloca threads correspondentes aos núcleos do processador.
     */
    private void executarRegrasParalelas(CtModel arvore, Relatorio relatorio) {
        regrasAtivas.parallelStream().forEach(regra -> {

            String linhaPontilhada = preencherComPontos("-> Processando " + regra.getNomeExibicao(), 55);
            LoggerTerminal.log("PROCESSANDO", linhaPontilhada);

            List<Ocorrencia> problemasEncontrados = regra.analisar(arvore, relatorio);

            // Bloco crítico: Garante que múltiplas threads possam adicionar ocorrências
            // no mesmo relatório simultaneamente sem corromper a lista.
            synchronized (relatorio) {
                relatorio.adicionarOcorrencias(problemasEncontrados);
            }

            LoggerTerminal.log("OK", linhaPontilhada + " [" + problemasEncontrados.size() + " encontradas]");
        });
    }

    private void exportarResultado(Relatorio relatorio) {
        LoggerTerminal.log("INFO", "Total de pontos de melhoria identificados: " + relatorio.getTotalOcorrencias());
        LoggerTerminal.log("INFO", "Disparando Virtual Threads para renderização do relatório...");

        long inicioHtml = System.currentTimeMillis();

        String caminhoFinal = GeradorHtml.exportar(relatorio, relatorio.getCaminhoProjeto());

        double tempoHtml = (System.currentTimeMillis() - inicioHtml) / 1000.0;

        LoggerTerminal.log("INFO", String.format("Relatório gerado em disco (tempo: %.2fs)", tempoHtml));
        LoggerTerminal.log("INFO", "Relatório salvo em: " + caminhoFinal);
        LoggerTerminal.log("RESULTADO", "Foram identificados " + relatorio.getTotalOcorrencias() + " pontos de melhoria.");
        LoggerTerminal.log("CONCLUÍDO", "Análise finalizada com sucesso!");
    }


    // ====================================================================
    // MÉTODOS UTILITÁRIOS
    // ====================================================================

    private String preencherComPontos(String texto, int tamanhoDesejado) {
        StringBuilder sb = new StringBuilder(texto);
        while (sb.length() < tamanhoDesejado) {
            sb.append('.');
        }
        return sb.toString();
    }

    private long contarArquivosJava(String caminho) {
        try {
            return Files.walk(Paths.get(caminho))
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .count();
        } catch (Exception e) {
            return 0;
        }
    }
}