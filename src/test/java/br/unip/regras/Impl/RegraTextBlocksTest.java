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

class RegraTextBlocksTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSugerirTextBlockParaConcatenacaoComEscape() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/texto/Mensagem.java", """
                package br.unip.texto;

                public class Mensagem {
                    public String montar(String nome) {
                        String texto = "Linha 1\\n" + "Linha 2";
                        return texto;
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraTextBlocks regra = new RegraTextBlocks();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertEquals(1, ocorrencias.size());
        Ocorrencia ocorrencia = ocorrencias.get(0);
        assertEquals(Severidade.MEDIA, ocorrencia.severidade());
        assertTrue(ocorrencia.trechoSugerido().contains("\"\"\""));
        assertTrue(ocorrencia.trechoSugerido().contains("Linha 1"));
        assertEquals(1, relatorio.getTotalElementosDaClasse("Mensagem"));
    }

    @Test
    void deveIgnorarConcatenacaoSemEscapeRelevante() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/texto/SemAlerta.java", """
                package br.unip.texto;

                public class SemAlerta {
                    public String montar(String nome) {
                        return "Olá " + nome;
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraTextBlocks regra = new RegraTextBlocks();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertTrue(ocorrencias.isEmpty());
        assertEquals(0, relatorio.getTotalOcorrencias());
    }
}
