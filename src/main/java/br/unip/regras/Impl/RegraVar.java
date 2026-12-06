package br.unip.regras.Impl;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtConstructorCall;
import spoon.reflect.code.CtExpression;
import spoon.reflect.code.CtLambda;
import spoon.reflect.code.CtLocalVariable;
import spoon.reflect.code.CtNewArray;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.List;

public class RegraVar implements RegraModernizacao {

    @Override
    public String getNomeExibicao() {
        return "Uso de 'var'";
    }

    @Override
    public int getTempoEstimadoMinutos() {
        return 3;
    }

    /*
     * Inspeciona a Árvore Sintática (AST) em busca de declarações de variáveis locais
     * com tipagem explícita. O objetivo é sugerir o uso de 'var' para delegar
     * a inferência de tipo ao compilador, reduzindo a verbosidade.
     */
    @Override
    public List<Ocorrencia> analisar(CtModel arvore, Relatorio relatorio) {
        List<Ocorrencia> ocorrencias = new ArrayList<>();
        List<CtLocalVariable<?>> variaveis = arvore.getElements(new TypeFilter<>(CtLocalVariable.class));

        for (CtLocalVariable<?> variavel : variaveis) {

            CtExpression<?> expressaoDireita = variavel.getDefaultExpression();

            // Ignora variáveis apenas declaradas sem atribuição (ex: String nome;)
            if (expressaoDireita == null) {
                continue;
            }

            CtClass<?> classePai = variavel.getParent(CtClass.class);
            if (classePai != null && classePai.getPosition().getFile() != null) {
                relatorio.registrarElementosAnalisados(classePai.getSimpleName(), 1);
            }

            /*
             * Cláusulas de Guarda:
             * 1. Ignora se a variável já utiliza 'var' (tipo implícito).
             * 2. Ignora estruturas onde a inferência de tipo não é permitida pelo Java,
             *    como Lambdas diretas ou inicialização implícita de arrays (ex: {1, 2}).
             */
            if (variavel.getType().isImplicit() ||
                    expressaoDireita instanceof CtLambda ||
                    (expressaoDireita instanceof CtNewArray && !expressaoDireita.toString().startsWith("new"))) {
                continue;
            }

            String tipoOriginal = variavel.getType().toString();
            String expressaoOriginal = expressaoDireita.toString();

            /*
             * Tratamento de Exibição:
             * Limpa os pacotes absolutos (Fully Qualified Names) gerados pelo Spoon
             * para melhorar a legibilidade no relatório (ex: java.util.List -> List).
             */
            tipoOriginal = tipoOriginal.replaceAll("\\b[a-z0-9_]+\\.", "");
            expressaoOriginal = expressaoOriginal.replaceAll("\\b[a-z0-9_]+\\.", "");

            String nomeVar = variavel.getSimpleName();
            String codigoOriginal = tipoOriginal + " " + nomeVar + " = " + expressaoOriginal + ";";

            /*
             * Tratamento do Operador Diamante (<>):
             * Ao substituir a tipagem explícita por 'var', o compilador perde a referência
             * do tipo genérico caso a instanciação utilize o diamante vazio.
             * Aqui, copiamos os generics do lado esquerdo para a nova expressão.
             */
            String expressaoSugerida = expressaoOriginal;

            if (expressaoDireita instanceof CtConstructorCall && expressaoOriginal.contains("<>")) {
                String tipoCompletoEsquerda = variavel.getType().toString();
                int inicioGen = tipoCompletoEsquerda.indexOf('<');
                int fimGen = tipoCompletoEsquerda.lastIndexOf('>');

                if (inicioGen != -1 && fimGen != -1) {
                    String generics = tipoCompletoEsquerda.substring(inicioGen, fimGen + 1);

                    // Garante que o genérico copiado também não traga pacotes absolutos (FQNs)
                    generics = generics.replaceAll("\\b[a-z0-9_]+\\.", "");

                    expressaoSugerida = expressaoOriginal.replaceFirst("<>", generics);
                }
            }

            String codigoSugerido = "var " + nomeVar + " = " + expressaoSugerida + ";";

            int linha = variavel.getPosition().isValidPosition() ? variavel.getPosition().getLine() : 0;
            String arquivo = variavel.getPosition().isValidPosition() ? variavel.getPosition().getFile().getAbsolutePath() : "Desconhecido";

            Ocorrencia ocorrencia = new Ocorrencia(
                    arquivo,
                    linha,
                    "Uso redundante de tipagem explícita",
                    Severidade.BAIXA,
                    codigoOriginal,
                    codigoSugerido,
                    CategoriaModernizacao.SINTATICA,
                    getTempoEstimadoMinutos(),
                    "Utilize 'var' para delegar a inferência de tipos ao compilador, reduzindo a verbosidade visual."
            );

            ocorrencias.add(ocorrencia);
        }

        return ocorrencias;
    }
}