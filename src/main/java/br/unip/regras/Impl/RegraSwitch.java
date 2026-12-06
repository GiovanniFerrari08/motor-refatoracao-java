package br.unip.regras.Impl;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtCase;
import spoon.reflect.code.CtSwitch;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.List;

public class RegraSwitch implements RegraModernizacao {

    @Override
    public String getNomeExibicao() {
        return "Expressões Antigas de Switch";
    }

    @Override
    public int getTempoEstimadoMinutos() {
        return 10;
    }

    /*
     * Varre a Árvore Sintática (AST) em busca de blocos 'switch' tradicionais.
     * O objetivo é identificar o uso da sintaxe antiga e sugerir a conversão
     * para Switch Expressions (introduzidas no Java 14).
     */
    @Override
    public List<Ocorrencia> analisar(CtModel arvore, Relatorio relatorio) {
        List<Ocorrencia> ocorrencias = new ArrayList<>();
        List<CtSwitch<?>> switchesTradicionais = arvore.getElements(new TypeFilter<>(CtSwitch.class));

        for (CtSwitch<?> switchLegado : switchesTradicionais) {

            if (switchLegado.getCases().isEmpty()) {
                continue;
            }

            CtClass<?> classePai = switchLegado.getParent(CtClass.class);
            if (classePai != null && classePai.getPosition().getFile() != null) {
                relatorio.registrarElementosAnalisados(classePai.getSimpleName(), 1);
            }

            /*
             * Valida se a estrutura ainda utiliza o padrão antigo de dois pontos (":").
             * O parser do Spoon classifica o tipo de caso (CaseKind) diferenciando
             * a sintaxe antiga (COLON) da sintaxe moderna de flecha (ARROW).
             */
            boolean isLegado = false;
            for (CtCase<?> caso : switchLegado.getCases()) {
                if (caso.getCaseKind() != null && caso.getCaseKind().name().equals("COLON")) {
                    isLegado = true;
                    break;
                }
            }

            if (isLegado) {
                int linha = switchLegado.getPosition().isValidPosition() ? switchLegado.getPosition().getLine() : 0;
                String arquivo = switchLegado.getPosition().isValidPosition() ? switchLegado.getPosition().getFile().getAbsolutePath() : "Desconhecido";

                String trechoOriginal = switchLegado.toString();
                String trechoSugerido = simularSwitchExpression(switchLegado);

                Ocorrencia ocorrencia = new Ocorrencia(
                        arquivo,
                        linha,
                        "Substituição de Switch Tradicional",
                        Severidade.ALTA,
                        trechoOriginal,
                        trechoSugerido,
                        CategoriaModernizacao.SINTATICA,
                        getTempoEstimadoMinutos(),
                        "Utilize 'Switch Expressions' (Java 14+) com a sintaxe de flecha (->). Isso elimina a necessidade da palavra 'break', previne erros lógicos (fall-through) e permite retorno direto de valores."
                );

                ocorrencias.add(ocorrencia);
            }
        }

        return ocorrencias;
    }

    /*
     * Gera uma prévia visual da refatoração.
     * Realiza substituições textuais simples (trocando ":" por "->" e removendo "break;")
     * para fins de demonstração da sugestão no painel de relatórios HTML.
     */
    private String simularSwitchExpression(CtSwitch<?> switchLegado) {
        String codigo = switchLegado.toString();

        codigo = codigo.replace(":", " -> {");
        codigo = codigo.replace("break;", "} ");

        codigo = codigo.replaceAll("(?m)^[ \t]*\r?\n", "");

        return codigo + ";";
    }
}