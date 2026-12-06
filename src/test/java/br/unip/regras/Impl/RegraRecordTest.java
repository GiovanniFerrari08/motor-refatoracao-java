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

class RegraRecordTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSugerirRecordParaClasseAnemica() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/dominio/Cliente.java", """
                package br.unip.dominio;

                public class Cliente {
                    private String nome;
                    private int idade;

                    public String getNome() {
                        return nome;
                    }

                    public void setNome(String nome) {
                        this.nome = nome;
                    }

                    public int getIdade() {
                        return idade;
                    }

                    public void setIdade(int idade) {
                        this.idade = idade;
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraRecord regra = new RegraRecord();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertEquals(1, ocorrencias.size());
        Ocorrencia ocorrencia = ocorrencias.get(0);
        assertEquals("POJOs compatíveis com Records", ocorrencia.nomeRegra());
        assertEquals(Severidade.MEDIA, ocorrencia.severidade());
        assertTrue(ocorrencia.trechoSugerido().contains("public record Cliente("));
        assertEquals(1, relatorio.getTotalElementosDaClasse("Cliente"));
    }

    @Test
    void deveIgnorarClasseComLogicaDeNegocio() throws IOException {
        // Arrange
        Path projeto = tempDir.resolve("projeto");
        SpoonTestSupport.writeJavaFile(projeto, "src/main/java/br/unip/dominio/Conta.java", """
                package br.unip.dominio;

                public class Conta {
                    private double saldo;

                    public double getSaldo() {
                        return saldo;
                    }

                    public void setSaldo(double saldo) {
                        this.saldo = saldo;
                    }

                    public void aplicarJuros() {
                        this.saldo *= 1.1;
                    }
                }
                """);

        CtModel model = SpoonTestSupport.buildModel(projeto);
        Relatorio relatorio = new Relatorio(projeto.toString());
        RegraRecord regra = new RegraRecord();

        // Act
        List<Ocorrencia> ocorrencias = regra.analisar(model, relatorio);

        // Assert
        assertTrue(ocorrencias.isEmpty());
        assertEquals(0, relatorio.getTotalOcorrencias());
    }
}
