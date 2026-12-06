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

class RegraVarTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSugerirVarParaDeclaracaoComTipoExplicito() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/varios/Servicos.java", """
                package br.unip.varios;

                import java.util.ArrayList;
                import java.util.List;

                public class Servicos {
                    public void executar() {
                        List<String> nomes = new ArrayList<>();
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraVar regra = new RegraVar();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertEquals(1, ocorrencias.size());
        Ocorrencia ocorrencia = ocorrencias.get(0);
        assertEquals(Severidade.BAIXA, ocorrencia.severidade());
        assertTrue(ocorrencia.trechoSugerido().startsWith("var nomes = "));
        assertTrue(ocorrencia.trechoSugerido().contains("ArrayList<String>()"));
        assertEquals(1, relatorio.getTotalElementosDaClasse("Servicos"));
    }

    @Test
    void deveIgnorarDeclaracoesSemInferenciaPermitida() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/varios/Guards.java", """
                package br.unip.varios;

                public class Guards {
                    public void executar() {
                        String nome;
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraVar regra = new RegraVar();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertTrue(ocorrencias.isEmpty());
        assertEquals(0, relatorio.getTotalOcorrencias());
    }
}
