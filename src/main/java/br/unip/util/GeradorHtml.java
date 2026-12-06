package br.unip.util;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class GeradorHtml {

    public static String exportar(Relatorio relatorio, String diretorioSaida) {
        try {
            Configuration cfg = new Configuration(Configuration.VERSION_2_3_32);
            cfg.setClassForTemplateLoading(GeradorHtml.class, "/templates");
            cfg.setDefaultEncoding(StandardCharsets.UTF_8.name());
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);

            Path pastaRelatorio = Paths.get(diretorioSaida, "relatorio-modernizador");
            Files.createDirectories(pastaRelatorio);

            /*
             * OTIMIZAÇÃO 1: Agrupa os pacotes em memória usando o método nativo da Ocorrencia.
             * Isso elimina milhares de acessos desnecessários ao disco rígido.
             */
            Map<String, List<Ocorrencia>> ocorrenciasPorPacoteDesordenado = relatorio.getOcorrencias().stream()
                    .collect(Collectors.groupingBy(Ocorrencia::getNomePacote));

            Map<String, List<Ocorrencia>> ocorrenciasPorPacote = ocorrenciasPorPacoteDesordenado.entrySet().stream()
                    .sorted((e1, e2) -> Integer.compare(e2.getValue().size(), e1.getValue().size()))
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (v1, v2) -> v1,
                            LinkedHashMap::new
                    ));

            /*
             * -----------------------------------------------------------------
             * Fase 1: Processamento e Geração do Dashboard Principal
             * -----------------------------------------------------------------
             */
            Template templateDashboard = cfg.getTemplate("dashboard.ftlh");
            Map<String, Object> dadosDashboard = new HashMap<>();

            long totalOcorrenciasGlobais = relatorio.getTotalOcorrencias();
            long totalElementosGlobais = relatorio.getTotalElementosGlobais();

            double indiceDouble = 100.0;

            if (totalElementosGlobais > 0) {
                double porcentagemDesatualizada = ((double) totalOcorrenciasGlobais / totalElementosGlobais) * 100.0;
                indiceDouble = Math.max(0, 100.0 - porcentagemDesatualizada);
            } else {
                System.err.println("[AVISO] Nenhum elemento analisado foi registrado. O índice será fixado em 100%.");
            }

            int indiceModernizacao = (int) Math.round(indiceDouble);
            String esforcoPoupado = String.format(Locale.US, "%.1f Horas", relatorio.calcularEsforcoPoupadoHoras());

            Map<String, Integer> contagemPorPacote = new LinkedHashMap<>();
            int maxOcorrenciasPacote = 0;
            int contadorPacotes = 0;

            for (Map.Entry<String, List<Ocorrencia>> entry : ocorrenciasPorPacote.entrySet()) {
                if (contadorPacotes >= 6) {
                    break;
                }

                int quantidade = entry.getValue().size();
                contagemPorPacote.put(entry.getKey(), quantidade);

                if (quantidade > maxOcorrenciasPacote) {
                    maxOcorrenciasPacote = quantidade;
                }

                contadorPacotes++;
            }

            Map<String, Integer> contagemSintatica = new HashMap<>();
            Map<String, Integer> contagemArquitetural = new HashMap<>();

            for (Ocorrencia oc : relatorio.getOcorrencias()) {
                String nomeRegra = oc.nomeRegra();
                if (oc.categoria() == CategoriaModernizacao.ARQUITETURAL) {
                    contagemArquitetural.put(nomeRegra, contagemArquitetural.getOrDefault(nomeRegra, 0) + 1);
                } else {
                    contagemSintatica.put(nomeRegra, contagemSintatica.getOrDefault(nomeRegra, 0) + 1);
                }
            }

            Map<String, Integer> arquiteturaisOrdenadas = contagemArquitetural.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .collect(Collectors.toMap(
                            Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new
                    ));

            Map<String, Integer> sintaticasOrdenadas = contagemSintatica.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .collect(Collectors.toMap(
                            Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new
                    ));

            long classesComDebito = relatorio.getOcorrencias().stream()
                    .map(GeradorHtml::extrairClasse)
                    .distinct()
                    .count();

            dadosDashboard.put("dataHora", relatorio.getDataAnalise().toString());
            dadosDashboard.put("diretorioBase", relatorio.getCaminhoProjeto());
            dadosDashboard.put("totalOcorrencias", relatorio.getTotalOcorrencias());
            dadosDashboard.put("totalClasses", classesComDebito);
            dadosDashboard.put("esforcoPoupado", esforcoPoupado);
            dadosDashboard.put("ocorrenciasPorPacote", contagemPorPacote);
            dadosDashboard.put("maxOcorrenciasPacote", maxOcorrenciasPacote);
            dadosDashboard.put("ocorrenciasArquiteturais", arquiteturaisOrdenadas);
            dadosDashboard.put("ocorrenciasSintaticas", sintaticasOrdenadas);
            dadosDashboard.put("pacotes", ocorrenciasPorPacote.keySet());
            dadosDashboard.put("indiceModernizacao", indiceModernizacao);

            processarTemplate(templateDashboard, dadosDashboard, pastaRelatorio.resolve("dashboard.html").toFile());

            /*
             * -----------------------------------------------------------------
             * Fase 2: Geração das Páginas Estruturais (Com Virtual Threads)
             * -----------------------------------------------------------------
             */
            Template templateListaPacotes = cfg.getTemplate("lista-pacotes.ftlh");
            Template templatePacote = cfg.getTemplate("pacote.ftlh");
            Template templateClasse = cfg.getTemplate("classe.ftlh");

            long totalClassesProjeto = relatorio.getTotalClassesProjeto();

            Map<String, Object> dadosListaPacotes = new HashMap<>();
            dadosListaPacotes.put("nomeProjeto", "Familia Parsec API");
            dadosListaPacotes.put("dataGeracao", relatorio.getDataAnalise().toString());
            dadosListaPacotes.put("nomePacote", "Visão Geral dos Pacotes");
            dadosListaPacotes.put("totalClassesProjeto", totalClassesProjeto);
            dadosListaPacotes.put("totalOcorrenciasProjeto", relatorio.getTotalOcorrencias());
            dadosListaPacotes.put("percentualGeralVerde", indiceModernizacao);
            dadosListaPacotes.put("percentualGeralLaranja", 100 - indiceModernizacao);

            List<Map<String, Object>> listaPacotesData = new ArrayList<>();

            // OTIMIZAÇÃO 2: Dispara a geração de HTML em Virtual Threads (Java 21)
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {

                for (Map.Entry<String, List<Ocorrencia>> entradaPacote : ocorrenciasPorPacote.entrySet()) {
                    String nomePacote = entradaPacote.getKey();
                    List<Ocorrencia> ocsPacote = entradaPacote.getValue();

                    Path pastaDoPacote = pastaRelatorio.resolve(nomePacote.replace(".", "/"));
                    Files.createDirectories(pastaDoPacote);

                    Map<String, List<Ocorrencia>> ocorrenciasPorClasse = ocsPacote.stream()
                            .collect(Collectors.groupingBy(GeradorHtml::extrairClasse));

                    Map<String, Object> dadosPacote = new HashMap<>();
                    dadosPacote.put("nomePacote", nomePacote);

                    int profundidade = nomePacote.split("\\.").length;
                    dadosPacote.put("caminhoRaiz", "../".repeat(profundidade));

                    List<Map<String, Object>> listaClassesData = new ArrayList<>();

                    int somaTotalLaranjaPacote = ocsPacote.size();
                    int somaTotalElementosPacote = 0;

                    for (Map.Entry<String, List<Ocorrencia>> entradaClasse : ocorrenciasPorClasse.entrySet()) {
                        Map<String, Object> dadosDaClasse = new HashMap<>();
                        String nomeClasse = entradaClasse.getKey();
                        List<Ocorrencia> ocsClasse = entradaClasse.getValue();

                        int totalLaranjaClasse = ocsClasse.size();
                        int totalElementosAnalisadosClasse = relatorio.getTotalElementosDaClasse(nomeClasse);

                        if (totalElementosAnalisadosClasse < totalLaranjaClasse) {
                            totalElementosAnalisadosClasse = totalLaranjaClasse;
                        }

                        somaTotalElementosPacote += totalElementosAnalisadosClasse;

                        int classeVerde = 100;
                        int classeLaranja = 0;

                        if (totalElementosAnalisadosClasse > 0) {
                            classeLaranja = (int) Math.round(((double) totalLaranjaClasse / totalElementosAnalisadosClasse) * 100.0);
                            classeVerde = 100 - classeLaranja;
                        }

                        dadosDaClasse.put("nomeClasse", nomeClasse);
                        dadosDaClasse.put("linkClasse", nomeClasse + ".html");
                        dadosDaClasse.put("ocorrenciasClasse", totalLaranjaClasse);
                        dadosDaClasse.put("potencialClasseVerde", classeVerde);
                        dadosDaClasse.put("potencialClasseLaranja", classeLaranja);
                        dadosDaClasse.put("regraDominanteClasse", obterRegraPredominante(ocsClasse));
                        dadosDaClasse.put("categoriaDominante", obterCategoriaPredominante(ocsClasse));

                        listaClassesData.add(dadosDaClasse);

                        // Delega a gravação do arquivo da classe para uma Virtual Thread
                        executor.submit(() -> {
                            Map<String, Object> dadosClasse = new HashMap<>();
                            dadosClasse.put("nomePacote", nomePacote);
                            dadosClasse.put("nomeClasse", nomeClasse);
                            dadosClasse.put("ocorrencias", ocsClasse);
                            dadosClasse.put("caminhoRaiz", "../".repeat(profundidade));

                            processarTemplate(templateClasse, dadosClasse, pastaDoPacote.resolve(nomeClasse + ".html").toFile());
                        });
                    }

                    int pacoteVerde = 100;
                    int pacoteLaranja = 0;

                    if (somaTotalElementosPacote > 0) {
                        pacoteLaranja = (int) Math.round(((double) somaTotalLaranjaPacote / somaTotalElementosPacote) * 100.0);
                        pacoteVerde = 100 - pacoteLaranja;
                    }

                    Map<String, Object> dadosDoPacoteParaLista = new HashMap<>();
                    dadosDoPacoteParaLista.put("nomePacote", nomePacote);
                    dadosDoPacoteParaLista.put("linkPacote", nomePacote.replace(".", "/") + "/lista-classes.html");
                    dadosDoPacoteParaLista.put("ocorrenciasPacote", somaTotalLaranjaPacote);
                    dadosDoPacoteParaLista.put("potencialPacoteVerde", pacoteVerde);
                    dadosDoPacoteParaLista.put("potencialPacoteLaranja", pacoteLaranja);
                    dadosDoPacoteParaLista.put("regraDominantePacote", obterRegraPredominante(ocsPacote));
                    dadosDoPacoteParaLista.put("categoriaDominante", obterCategoriaPredominante(ocsPacote));

                    listaPacotesData.add(dadosDoPacoteParaLista);

                    dadosPacote.put("classesLista", listaClassesData);
                    dadosPacote.put("totalClassesPacote", ocorrenciasPorClasse.size());
                    dadosPacote.put("percentualPacoteVerde", pacoteVerde);
                    dadosPacote.put("percentualPacoteLaranja", pacoteLaranja);

                    // Delega a gravação do index do pacote para uma Virtual Thread
                    executor.submit(() -> {
                        processarTemplate(templatePacote, dadosPacote, pastaDoPacote.resolve("lista-classes.html").toFile());
                    });
                }

                dadosListaPacotes.put("pacotesLista", listaPacotesData);

                // Delega a gravação da visão geral de pacotes para uma Virtual Thread
                executor.submit(() -> {
                    processarTemplate(templateListaPacotes, dadosListaPacotes, pastaRelatorio.resolve("pacotes.html").toFile());
                });

                // O try-with-resources faz o executor.awaitTermination() automaticamente aqui!
                // O código só avança quando todas as gravações paralelas terminarem.
            }

            return pastaRelatorio.toAbsolutePath().toString();

        } catch (Exception e) {
            System.err.println("Erro interno no motor de templates: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static String obterRegraPredominante(List<Ocorrencia> ocorrencias) {
        if (ocorrencias == null || ocorrencias.isEmpty()) {
            return "Nenhuma";
        }
        return ocorrencias.stream()
                .collect(Collectors.groupingBy(Ocorrencia::nomeRegra, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Variadas");
    }

    private static String obterCategoriaPredominante(List<Ocorrencia> ocorrencias) {
        if (ocorrencias == null || ocorrencias.isEmpty()) {
            return "";
        }
        return ocorrencias.stream()
                .collect(Collectors.groupingBy(Ocorrencia::categoria, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey().name())
                .orElse("");
    }

    /*
     * Modificado para tratar a exceção internamente, permitindo seu uso dentro de lambdas (Threads).
     */
    private static void processarTemplate(Template template, Map<String, Object> dados, File arquivoSaida) {
        try (Writer out = new FileWriter(arquivoSaida, StandardCharsets.UTF_8)) {
            template.process(dados, out);
        } catch (Exception e) {
            System.err.println("Erro ao gravar arquivo " + arquivoSaida.getName() + ": " + e.getMessage());
        }
    }

    private static String extrairClasse(Ocorrencia oc) {
        String caminho = oc.caminhoArquivo().replace("\\", "/");
        int lastSlash = caminho.lastIndexOf('/');
        String nomeArquivo = lastSlash >= 0 ? caminho.substring(lastSlash + 1) : caminho;
        return nomeArquivo.replace(".java", "");
    }
}