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

class RegraVirtualThreadsTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSugerirVirtualThreadsParaPoolLegado() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/concorrencia/ExecutorLegado.java", """
                package br.unip.concorrencia;

                import java.util.concurrent.ExecutorService;
                import java.util.concurrent.Executors;

                public class ExecutorLegado {
                    public ExecutorService criar() {
                        return Executors.newFixedThreadPool(4);
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraVirtualThreads regra = new RegraVirtualThreads();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertEquals(1, ocorrencias.size());
        Ocorrencia ocorrencia = ocorrencias.get(0);
        assertEquals(Severidade.ALTA, ocorrencia.severidade());
        assertTrue(ocorrencia.trechoSugerido().contains("newVirtualThreadPerTaskExecutor()"));
        assertEquals(1, relatorio.getTotalElementosDaClasse("ExecutorLegado"));
    }

    @Test
    void deveIgnorarMetodosQueNaoEstaoNaListaLegada() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/concorrencia/ExecutorNovo.java", """
                package br.unip.concorrencia;

                import java.util.concurrent.ExecutorService;
                import java.util.concurrent.Executors;

                public class ExecutorNovo {
                    public ExecutorService criar() {
                        return Executors.newWorkStealingPool();
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraVirtualThreads regra = new RegraVirtualThreads();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertTrue(ocorrencias.isEmpty());
        assertEquals(0, relatorio.getTotalOcorrencias());
    }
}
