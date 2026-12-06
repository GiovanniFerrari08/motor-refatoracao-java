package br.unip.core;

import br.unip.modelo.CategoriaModernizacao;
import br.unip.modelo.Ocorrencia;
import br.unip.modelo.Relatorio;
import br.unip.modelo.Severidade;
import br.unip.regras.RegraModernizacao;
import br.unip.testsupport.SpoonTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import spoon.reflect.CtModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalisadorDeProjetosTest {

    @TempDir
    Path tempDir;

    @Test
    void deveConsolidarOcorrenciasERenderizarRelatorio() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        Path sourceRoot = projeto.resolve("src/main/java/br/unip/app");
        Files.createDirectories(sourceRoot);
        Path arquivo = SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/app/Exemplo.java", """
                package br.unip.app;

                public class Exemplo {
                }
                """);

        RegraModernizacao regra = new RegraModernizacao() {
            @Override
            public String getNomeExibicao() {
                return "Regra Fake";
            }

            @Override
            public int getTempoEstimadoMinutos() {
                return 15;
            }

            @Override
            public List<Ocorrencia> analisar(CtModel arvoreAST, Relatorio relatorio) {
                return List.of(new Ocorrencia(
                        arquivo.toString(),
                        7,
                        "Regra Fake",
                        Severidade.ALTA,
                        "original",
                        "sugerido",
                        CategoriaModernizacao.ARQUITETURAL,
                        getTempoEstimadoMinutos(),
                        "justificativa"
                ));
            }
        };

        AnalisadorDeProjetos analisador = new AnalisadorDeProjetos(List.of(regra));

        // Act
        Relatorio relatorio = analisador.analisar(projeto.toString());

        // Assert
        assertEquals(1, relatorio.getTotalOcorrencias());
        assertEquals(1L, relatorio.getTotalClassesProjeto());
        assertEquals(1L, relatorio.getResumoPorSeveridade().get(Severidade.ALTA));
        assertTrue(Files.exists(projeto.resolve("relatorio-modernizador").resolve("dashboard.html")));
        assertTrue(Files.exists(projeto.resolve("relatorio-modernizador").resolve("pacotes.html")));
        assertTrue(Files.exists(projeto.resolve("relatorio-modernizador").resolve("br/unip/app/Exemplo.html")));
    }
}
