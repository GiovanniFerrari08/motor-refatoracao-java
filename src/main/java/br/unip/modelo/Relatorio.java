package br.unip.modelo;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/*
 * Representa o resultado final da varredura de um projeto legado.
 * Agrega todas as oportunidades de refatoração encontradas e fornece
 * métricas consolidadas para a geração do dashboard HTML.
 */
public class Relatorio {

    private final String caminhoProjeto;
    private final LocalDateTime dataAnalise;
    private final List<Ocorrencia> ocorrencias;
    private final Map<String, Integer> totalElementosPorClasse;
    private long totalClassesProjeto;

    public Relatorio(String caminhoProjeto) {
        this.caminhoProjeto = caminhoProjeto;
        this.dataAnalise = LocalDateTime.now();
        this.ocorrencias = new ArrayList<>();
        this.totalElementosPorClasse = new HashMap<>();
        this.totalClassesProjeto = 0;
    }


    // ====================================================================
    // MODIFICADORES DE ESTADO (POPULAÇÃO DE DADOS)
    // ====================================================================

    /*
     * Injeta os problemas estruturais ou sintáticos encontrados pelas regras.
     */
    public void adicionarOcorrencias(List<Ocorrencia> novasOcorrencias) {
        if (novasOcorrencias != null) {
            this.ocorrencias.addAll(novasOcorrencias);
        }
    }

    /*
     * Registra a quantidade de elementos (métodos, variáveis, etc.) inspecionados em uma classe.
     * Utilizado para calcular o índice de modernização e cobertura da análise.
     */
    public void registrarElementosAnalisados(String nomeClasse, int quantidade) {
        this.totalElementosPorClasse.put(
                nomeClasse,
                this.totalElementosPorClasse.getOrDefault(nomeClasse, 0) + quantidade
        );
    }

    public void setTotalClassesProjeto(long totalClassesProjeto) {
        this.totalClassesProjeto = totalClassesProjeto;
    }


    // ====================================================================
    // MÉTRICAS E AGREGAÇÕES (DASHBOARD)
    // ====================================================================

    public int getTotalOcorrencias() {
        return this.ocorrencias.size();
    }

    public double calcularEsforcoPoupadoHoras() {
        int totalMinutos = ocorrencias.stream()
                .mapToInt(Ocorrencia::tempoMinutos)
                .sum();
        return totalMinutos / 60.0;
    }

    /*
     * Agrupa a contagem de ocorrências pelo nível de severidade.
     * Fundamental para a renderização dos gráficos no painel de relatórios.
     */
    public Map<Severidade, Long> getResumoPorSeveridade() {
        return ocorrencias.stream()
                .collect(Collectors.groupingBy(Ocorrencia::severidade, Collectors.counting()));
    }

    public int getTotalElementosDaClasse(String nomeClasse) {
        return totalElementosPorClasse.getOrDefault(nomeClasse, 0);
    }

    public long getTotalElementosGlobais() {
        return totalElementosPorClasse.values().stream().mapToLong(Integer::longValue).sum();
    }

    public long getTotalClassesProjeto() {
        return this.totalClassesProjeto;
    }


    // ====================================================================
    // ACESSORES BÁSICOS
    // ====================================================================

    public String getCaminhoProjeto() {
        return caminhoProjeto;
    }

    public LocalDateTime getDataAnalise() {
        return dataAnalise;
    }

    /*
     * Retorna uma visão imutável para garantir que a lista de ocorrências
     * não seja adulterada acidentalmente fora do ciclo de análise.
     */
    public List<Ocorrencia> getOcorrencias() {
        return Collections.unmodifiableList(ocorrencias);
    }
}