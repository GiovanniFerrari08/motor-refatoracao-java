package br.unip.regras.Impl;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import spoon.reflect.CtModel;
import spoon.reflect.code.BinaryOperatorKind;
import spoon.reflect.code.CtAssignment;
import spoon.reflect.code.CtBinaryOperator;
import spoon.reflect.code.CtLiteral;
import spoon.reflect.code.CtLocalVariable;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.List;

public class RegraTextBlocks implements RegraModernizacao {

    @Override
    public String getNomeExibicao() {
        return "Blocos de Texto (Text Blocks)";
    }

    @Override
    public int getTempoEstimadoMinutos() {
        return 3;
    }

    /*
     * Inspeciona a Árvore Sintática (AST) em busca de operações binárias
     * que representem concatenações excessivas de Strings.
     */
    @Override
    public List<Ocorrencia> analisar(CtModel arvoreAST, Relatorio relatorio) {
        List<Ocorrencia> ocorrencias = new ArrayList<>();
        List<CtBinaryOperator<?>> operadores = arvoreAST.getElements(new TypeFilter<>(CtBinaryOperator.class));

        for (CtBinaryOperator<?> operador : operadores) {

            if (operador.getKind() != BinaryOperatorKind.PLUS) {
                continue;
            }

            if (operador.getType() == null || !operador.getType().getQualifiedName().equals("java.lang.String")) {
                continue;
            }

            CtClass<?> classePai = operador.getParent(CtClass.class);
            if (classePai != null && classePai.getPosition().getFile() != null) {
                relatorio.registrarElementosAnalisados(classePai.getSimpleName(), 1);
            }

            /*
             * Garante que a avaliação ocorra apenas no nó raiz da concatenação.
             * Se o pai também é uma soma de Strings, este nó é apenas um fragmento
             * intermediário na cadeia de processamento e deve ser ignorado.
             */
            if (operador.getParent() instanceof CtBinaryOperator<?> pai) {
                if (pai.getKind() == BinaryOperatorKind.PLUS &&
                        pai.getType() != null &&
                        pai.getType().getQualifiedName().equals("java.lang.String")) {
                    continue;
                }
            }

            String trechoOriginal = operador.toString();

            /*
             * Verifica se a string final possui quebras de linha ou aspas escapadas.
             * Apenas concatenações visualmente poluídas justificam a conversão.
             */
            if (trechoOriginal.contains("\\n") || trechoOriginal.contains("\\\"")) {

                int linha = operador.getPosition().isValidPosition() ? operador.getPosition().getLine() : 0;
                String arquivo = operador.getPosition().isValidPosition() ? operador.getPosition().getFile().getAbsolutePath() : "Desconhecido";

                String prefixo = "";
                String sufixo = "";

                // Captura o contexto da atribuição para manter o trecho sugerido coeso no relatório
                if (operador.getParent() instanceof CtLocalVariable<?> varLocal) {
                    prefixo = varLocal.getType().getSimpleName() + " " + varLocal.getSimpleName() + " = ";
                    sufixo = ";";
                } else if (operador.getParent() instanceof CtAssignment<?, ?> atribuicao) {
                    prefixo = atribuicao.getAssigned().toString() + " = ";
                    sufixo = ";";
                }

                trechoOriginal = prefixo + trechoOriginal + sufixo;
                String trechoSugerido = prefixo + simularTextBlock(operador) + sufixo;

                Ocorrencia ocorrencia = new Ocorrencia(
                        arquivo,
                        linha,
                        "Concatenação Excessiva de Strings (Text Blocks)",
                        Severidade.MEDIA,
                        trechoOriginal,
                        trechoSugerido,
                        CategoriaModernizacao.SINTATICA,
                        getTempoEstimadoMinutos(),
                        "Substitua a concatenação com '+' e escapes ('\\n') pela sintaxe de Text Blocks (\"\"\") introduzida no Java 15 para melhor formatação."
                );

                ocorrencias.add(ocorrencia);
            }
        }
        return ocorrencias;
    }

    /*
     * Extrai apenas os textos puros da árvore de concatenação (removendo os
     * operadores e escapes originais) e monta a estrutura visual do Text Block.
     */
    private String simularTextBlock(CtBinaryOperator<?> raiz) {
        List<CtLiteral<?>> literais = raiz.getElements(new TypeFilter<>(CtLiteral.class));

        StringBuilder sb = new StringBuilder();
        sb.append("\"\"\"\n");

        for (CtLiteral<?> literal : literais) {
            if (literal.getValue() instanceof String texto) {
                sb.append(texto);
            }
        }
        sb.append("\"\"\"");

        return sb.toString();
    }
}