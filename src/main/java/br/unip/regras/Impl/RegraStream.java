package br.unip.regras.Impl;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtExpression;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.List;

public class RegraStream implements RegraModernizacao {

    @Override
    public String getNomeExibicao() {
        return "Encerramento Tradicional de Streams";
    }

    @Override
    public int getTempoEstimadoMinutos() {
        return 10;
    }

    /*
     * Varre a Árvore Sintática (AST) em busca de invocações de métodos.
     * O objetivo é identificar o uso legado da API de Streams na conversão para listas.
     */
    @Override
    public List<Ocorrencia> analisar(CtModel arvore, Relatorio relatorio) {
        List<Ocorrencia> ocorrencias = new ArrayList<>();
        List<CtInvocation<?>> invocacoes = arvore.getElements(new TypeFilter<>(CtInvocation.class));

        for (CtInvocation<?> invocacao : invocacoes) {

            if (invocacao.getExecutable() == null ||
                    !invocacao.getExecutable().getSimpleName().equals("collect")) {
                continue;
            }

            CtClass<?> classePai = invocacao.getParent(CtClass.class);
            if (classePai != null && classePai.getPosition().getFile() != null) {
                relatorio.registrarElementosAnalisados(classePai.getSimpleName(), 1);
            }

            List<CtExpression<?>> argumentos = invocacao.getArguments();
            if (argumentos.size() != 1) {
                continue;
            }

            /*
             * Inspeciona o argumento do método collect.
             * Valida se a chamada corresponde especificamente a "Collectors.toList()".
             */
            CtExpression<?> argumento = argumentos.get(0);

            if (argumento instanceof CtInvocation<?> argInvocacao) {

                String nomeMetodoArg = argInvocacao.getExecutable().getSimpleName();
                String nomeClasseArg = "";

                if (argInvocacao.getExecutable().getDeclaringType() != null) {
                    nomeClasseArg = argInvocacao.getExecutable().getDeclaringType().getSimpleName();
                }

                if (nomeClasseArg.equals("Collectors") && nomeMetodoArg.equals("toList")) {

                    int linha = invocacao.getPosition().isValidPosition() ? invocacao.getPosition().getLine() : 0;
                    String arquivo = invocacao.getPosition().isValidPosition() ? invocacao.getPosition().getFile().getAbsolutePath() : "Desconhecido";

                    String trechoOriginal = invocacao.toString();

                    /*
                     * Constrói o trecho sugerido tratando as possíveis variações
                     * de formatação do código original gerado pelo Spoon
                     * (Fully Qualified Name, imports normais ou imports estáticos).
                     */
                    String trechoSugerido = trechoOriginal.replace(".collect(java.util.stream.Collectors.toList())", ".toList()");
                    trechoSugerido = trechoSugerido.replace(".collect(Collectors.toList())", ".toList()");
                    trechoSugerido = trechoSugerido.replace(".collect(toList())", ".toList()");

                    Ocorrencia ocorrencia = new Ocorrencia(
                            arquivo,
                            linha,
                            "Encerramento Tradicional de Streams",
                            Severidade.BAIXA,
                            trechoOriginal,
                            trechoSugerido,
                            CategoriaModernizacao.ARQUITETURAL,
                            getTempoEstimadoMinutos(),
                            "Substitua o verbo '.collect(Collectors.toList())' pelo método nativo '.toList()' (Java 16+). Além de reduzir a verbosidade, o novo método garante que a lista retornada seja imutável, promovendo um código mais seguro."
                    );

                    ocorrencias.add(ocorrencia);
                }
            }
        }

        return ocorrencias;
    }
}