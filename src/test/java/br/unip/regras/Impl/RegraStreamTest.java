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

class RegraStreamTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSugerirToListParaCollectLegado() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/stream/Consulta.java", """
                package br.unip.stream;

                import java.util.List;
                import java.util.stream.Collectors;

                public class Consulta {
                    public List<String> listar(List<String> entrada) {
                        return entrada.stream().collect(Collectors.toList());
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraStream regra = new RegraStream();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertEquals(1, ocorrencias.size());
        Ocorrencia ocorrencia = ocorrencias.get(0);
        assertEquals(Severidade.BAIXA, ocorrencia.severidade());
        assertTrue(ocorrencia.trechoSugerido().contains(".toList()"));
        assertEquals(1, relatorio.getTotalElementosDaClasse("Consulta"));
    }

    @Test
    void deveIgnorarCollectQueNaoSejaToList() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/stream/SemMatch.java", """
                package br.unip.stream;

                import java.util.List;
                import java.util.stream.Collectors;

                public class SemMatch {
                    public List<String> listar(List<String> entrada) {
                        return entrada.stream().collect(Collectors.toSet());
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraStream regra = new RegraStream();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertTrue(ocorrencias.isEmpty());
        assertEquals(0, relatorio.getTotalOcorrencias());
    }
}
