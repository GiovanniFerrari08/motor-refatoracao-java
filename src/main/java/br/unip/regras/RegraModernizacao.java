package br.unip.regras;

import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import spoon.reflect.CtModel;

import java.util.List;

public interface RegraModernizacao {

    String getNomeExibicao();

    int getTempoEstimadoMinutos();

    List<Ocorrencia> analisar(CtModel arvoreAST, Relatorio relatorio);
}
