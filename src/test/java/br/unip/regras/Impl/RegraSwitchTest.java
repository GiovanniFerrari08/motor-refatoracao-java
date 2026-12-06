package br.unip.regras.Impl;

import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.testsupport.SpoonTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import spoon.reflect.CtModel;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegraSwitchTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSugerirSwitchExpressionParaSintaxeLegada() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/fluxo/Selecionador.java", """
                package br.unip.fluxo;

                public class Selecionador {
                    public int converter(int codigo) {
                        switch (codigo) {
                            case 1:
                                return 10;
                            default:
                                return 0;
                        }
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraSwitch regra = new RegraSwitch();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertEquals(1, ocorrencias.size());
        Ocorrencia ocorrencia = ocorrencias.get(0);
        assertEquals(Severidade.ALTA, ocorrencia.severidade());
        assertTrue(ocorrencia.trechoSugerido().contains("-> {"));
        assertEquals(1, relatorio.getTotalElementosDaClasse("Selecionador"));
    }

    @Test
    void deveIgnorarSwitchSemCasos() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/fluxo/Vazio.java", """
                package br.unip.fluxo;

                public class Vazio {
                    public void executar(int codigo) {
                        switch (codigo) {
                        }
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraSwitch regra = new RegraSwitch();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertTrue(ocorrencias.isEmpty());
        assertEquals(0, relatorio.getTotalOcorrencias());
    }
}
