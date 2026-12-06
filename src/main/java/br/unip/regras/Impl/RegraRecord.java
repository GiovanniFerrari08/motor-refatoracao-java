package br.unip.regras.Impl;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import spoon.reflect.CtModel;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.declaration.CtField;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.List;

public class RegraRecord implements RegraModernizacao {

    private static final List<String> METODOS_PERMITIDOS = List.of(
            "equals", "hashCode", "toString", "canEqual"
    );

    @Override
    public String getNomeExibicao() {
        return "POJOs para Records";
    }

    @Override
    public int getTempoEstimadoMinutos() {
        return 10;
    }

    /*
     * Varre a Árvore Sintática (AST) em busca de classes anêmicas.
     * Classes que operam apenas como transporte de dados (DTOs) são marcadas
     * como candidatas à conversão para Records.
     */
    @Override
    public List<Ocorrencia> analisar(CtModel arvore, Relatorio relatorio) {
        List<Ocorrencia> ocorrencias = new ArrayList<>();
        List<CtClass<?>> classes = arvore.getElements(new TypeFilter<>(CtClass.class));

        for (CtClass<?> classe : classes) {

            if (!isClasseElegivel(classe) || possuiLogicaDeNegocio(classe)) {
                continue;
            }

            if (classe.getPosition().getFile() != null) {
                relatorio.registrarElementosAnalisados(classe.getSimpleName(), 1);
            }

            ocorrencias.add(criarOcorrencia(classe));
        }

        return ocorrencias;
    }


    // ====================================================================
    // REGRAS DE ELEGIBILIDADE E HEURÍSTICA
    // ====================================================================

    /*
     * Verifica as restrições estruturais básicas. Para ser convertida em Record,
     * a classe precisa ter estado (atributos), não pode ter herança explícita
     * e não pode ser abstrata ou uma interface.
     */
    private boolean isClasseElegivel(CtClass<?> classe) {
        if (classe.isEnum() || classe.isInterface() || classe.isShadow() || classe.isAbstract()) {
            return false;
        }

        if (classe.getSuperclass() != null && !classe.getSuperclass().getSimpleName().equals("Object")) {
            return false;
        }

        return !classe.getFields().isEmpty();
    }

    /*
     * Inspeciona os métodos da classe para garantir que ela é apenas um DTO anêmico.
     * Se possuir métodos além de getters, setters ou métodos básicos de Object,
     * é classificada como contendo lógica de negócio e rejeitada.
     */
    private boolean possuiLogicaDeNegocio(CtClass<?> classe) {
        for (CtMethod<?> metodo : classe.getMethods()) {
            String nomeMetodo = metodo.getSimpleName();

            boolean isGetterOuSetter = nomeMetodo.startsWith("get") ||
                    nomeMetodo.startsWith("set") ||
                    nomeMetodo.startsWith("is");
            boolean isMetodoBasico = METODOS_PERMITIDOS.contains(nomeMetodo);

            if (!isGetterOuSetter && !isMetodoBasico) {
                return true;
            }
        }
        return false;
    }


    // ====================================================================
    // GERAÇÃO DE RESULTADOS
    // ====================================================================

    private Ocorrencia criarOcorrencia(CtClass<?> classe) {
        int linha = classe.getPosition().isValidPosition() ? classe.getPosition().getLine() : 0;
        String arquivo = classe.getPosition().isValidPosition() ? classe.getPosition().getFile().getAbsolutePath() : "Desconhecido";

        String trechoOriginal = "class " + classe.getSimpleName() + " { \n  // " + classe.getFields().size() + " atributos e seus getters/setters... \n}";
        String trechoSugerido = simularRecord(classe);
        String justificativa = "Converta esta classe anêmica para um Record (Java 16). Records eliminam o boilerplate, geram construtores, getters, equals e hashCode nativamente, e garantem a imutabilidade dos dados de transporte.";

        return new Ocorrencia(
                arquivo,
                linha,
                "POJOs compatíveis com Records",
                Severidade.MEDIA,
                trechoOriginal,
                trechoSugerido,
                CategoriaModernizacao.ARQUITETURAL,
                getTempoEstimadoMinutos(),
                justificativa
        );
    }

    /*
     * Constrói uma representação visual de como a classe ficará após
     * a conversão para sugerir ao usuário no dashboard HTML.
     */
    private String simularRecord(CtClass<?> classe) {
        StringBuilder sb = new StringBuilder();
        sb.append("public record ").append(classe.getSimpleName()).append("(");

        List<CtField<?>> atributos = classe.getFields();
        for (int i = 0; i < atributos.size(); i++) {
            CtField<?> atributo = atributos.get(i);

            sb.append(atributo.getType().getSimpleName())
                    .append(" ")
                    .append(atributo.getSimpleName());

            if (i < atributos.size() - 1) {
                sb.append(", ");
            }
        }

        sb.append(") {}");
        return sb.toString();
    }
}