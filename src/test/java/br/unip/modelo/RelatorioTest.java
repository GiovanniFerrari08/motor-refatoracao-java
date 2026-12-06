package br.unip.modelo;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RelatorioTest {

    @Test
    void deveAcumularOcorrenciasEMetricas() {
        // Arrange
        Relatorio relatorio = new Relatorio("C:\\projeto");
        Ocorrencia baixa = new Ocorrencia("C:\\projeto\\src\\main\\java\\a\\A.java", 1, "Regra 1", Severidade.BAIXA, "o1", "s1", CategoriaModernizacao.SINTATICA, 3, "j1");
        Ocorrencia alta = new Ocorrencia("C:\\projeto\\src\\main\\java\\a\\B.java", 2, "Regra 2", Severidade.ALTA, "o2", "s2", CategoriaModernizacao.ARQUITETURAL, 30, "j2");

        // Act
        relatorio.adicionarOcorrencias(List.of(baixa, alta));
        relatorio.registrarElementosAnalisados("Cliente", 3);
        relatorio.registrarElementosAnalisados("Cliente", 2);
        Map<Severidade, Long> resumo = relatorio.getResumoPorSeveridade();

        // Assert
        assertEquals(2, relatorio.getTotalOcorrencias());
        assertEquals(5, relatorio.getTotalElementosDaClasse("Cliente"));
        assertEquals(1L, resumo.get(Severidade.BAIXA));
        assertEquals(1L, resumo.get(Severidade.ALTA));
        assertEquals(0.55, relatorio.calcularEsforcoPoupadoHoras());
    }

    @Test
    void deveManterListaDeOcorrenciasImutavel() {
        // Arrange
        Relatorio relatorio = new Relatorio("C:\\projeto");
        relatorio.adicionarOcorrencias(List.of(
                new Ocorrencia("C:\\projeto\\src\\main\\java\\a\\A.java", 1, "Regra", Severidade.MEDIA, "o", "s", CategoriaModernizacao.SINTATICA, 10, "j")
        ));

        // Act + Assert
        assertThrows(UnsupportedOperationException.class, () -> relatorio.getOcorrencias().add(
                new Ocorrencia("C:\\projeto\\src\\main\\java\\a\\B.java", 2, "Regra", Severidade.ALTA, "o", "s", CategoriaModernizacao.ARQUITETURAL, 20, "j")
        ));
    }
}
