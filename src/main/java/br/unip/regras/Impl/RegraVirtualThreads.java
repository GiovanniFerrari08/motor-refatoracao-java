package br.unip.regras.Impl;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.List;

public class RegraVirtualThreads implements RegraModernizacao {

    @Override
    public String getNomeExibicao() {
        return "Pools de Threads Legados por Virtual Threads";
    }

    @Override
    public int getTempoEstimadoMinutos() {
        return 30;
    }

    private static final List<String> METODOS_LEGADOS = List.of(
            "newFixedThreadPool",
            "newCachedThreadPool",
            "newSingleThreadExecutor"
    );

    /*
     * Inspeciona a Árvore Sintática (AST) em busca de invocações de métodos da
     * classe Executors que criam pools tradicionais baseados em Platform Threads.
     * O objetivo é sugerir a adoção de Virtual Threads (Java 21).
     */
    @Override
    public List<Ocorrencia> analisar(CtModel arvore, Relatorio relatorio) {
        List<Ocorrencia> ocorrencias = new ArrayList<>();
        List<CtInvocation<?>> invocacoes = arvore.getElements(new TypeFilter<>(CtInvocation.class));

        for (CtInvocation<?> invocacao : invocacoes) {

            if (invocacao.getExecutable() == null ||
                    invocacao.getExecutable().getDeclaringType() == null ||
                    !invocacao.getExecutable().getDeclaringType().getSimpleName().equals("Executors")) {
                continue;
            }

            CtClass<?> classePai = invocacao.getParent(CtClass.class);
            if (classePai != null && classePai.getPosition().getFile() != null) {
                relatorio.registrarElementosAnalisados(classePai.getSimpleName(), 1);
            }

            String nomeMetodo = invocacao.getExecutable().getSimpleName();

            if (METODOS_LEGADOS.contains(nomeMetodo)) {

                int linha = invocacao.getPosition().isValidPosition() ? invocacao.getPosition().getLine() : 0;
                String arquivo = invocacao.getPosition().isValidPosition() ? invocacao.getPosition().getFile().getAbsolutePath() : "Desconhecido";

                String trechoOriginal = invocacao.toString();

                /*
                 * Constrói o trecho sugerido substituindo a invocação inteira,
                 * dispensando argumentos como o tamanho pré-definido do pool,
                 * e preservando pacotes absolutos (FQN) se presentes na origem.
                 */
                String trechoSugerido = "Executors.newVirtualThreadPerTaskExecutor()";

                if (trechoOriginal.contains("java.util.concurrent.")) {
                    trechoSugerido = "java.util.concurrent." + trechoSugerido;
                }

                Ocorrencia ocorrencia = new Ocorrencia(
                        arquivo,
                        linha,
                        "Gerenciamento de Concorrência Legado",
                        Severidade.ALTA,
                        trechoOriginal,
                        trechoSugerido,
                        CategoriaModernizacao.ARQUITETURAL,
                        getTempoEstimadoMinutos(),
                        "Substitua o pool de Threads do SO (Platform Threads) por Virtual Threads (Java 21). As Virtual Threads são ultraleves, gerenciadas pela JVM e permitem o modelo 'Thread-per-request' seguro, escalando para milhões de tarefas simultâneas sem esgotar a memória RAM."
                );

                ocorrencias.add(ocorrencia);
            }
        }

        return ocorrencias;
    }
}