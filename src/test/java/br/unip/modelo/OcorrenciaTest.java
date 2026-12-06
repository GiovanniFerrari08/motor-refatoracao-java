package br.unip.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OcorrenciaTest {

    @Test
    void deveExtrairNomeClasseEPacoteNoPadraoMaven() {
        // Arrange
        String caminho = "C:\\projetos\\app\\src\\main\\java\\br\\unip\\servico\\MeuServico.java";
        Ocorrencia ocorrencia = new Ocorrencia(
                caminho,
                12,
                "Regra",
                Severidade.BAIXA,
                "original",
                "sugerido",
                CategoriaModernizacao.SINTATICA,
                3,
                "justificativa"
        );

        // Act
        String nomeClasse = ocorrencia.getNomeClasse();
        String nomePacote = ocorrencia.getNomePacote();

        // Assert
        assertEquals("MeuServico", nomeClasse);
        assertEquals("br.unip.servico", nomePacote);
    }

    @Test
    void deveRetornarFallbackQuandoCaminhoNaoForInformado() {
        // Arrange
        Ocorrencia ocorrencia = new Ocorrencia(
                null,
                0,
                "Regra",
                Severidade.ALTA,
                "original",
                "sugerido",
                CategoriaModernizacao.ARQUITETURAL,
                30,
                "justificativa"
        );

        // Act
        String nomeClasse = ocorrencia.getNomeClasse();
        String nomePacote = ocorrencia.getNomePacote();

        // Assert
        assertEquals("Desconhecido", nomeClasse);
        assertEquals("default", nomePacote);
    }
}
