package br.unip;

import br.unip.core.AnalisadorDeProjetos;
import br.unip.regras.Impl.*;
import br.unip.regras.RegraModernizacao;
import picocli.CommandLine;

import java.io.File;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "java -jar refatorador.jar",
        version = "1.0",
        sortOptions = false,
        synopsisHeading = "",
        customSynopsis = ""
)
public class Main implements Callable<Integer> {

    @CommandLine.Parameters(
            index = "0",
            paramLabel = "<DIRETORIO>",
            description = "O caminho absoluto ou relativo da pasta do projeto legado."
    )
    private File diretorioProjeto;

    @CommandLine.Option(names = {"-h", "--help"}, usageHelp = true, description = "Exibe este painel de ajuda e encerra a execução.")
    private boolean helpRequested;

    @CommandLine.Option(names = {"-v", "--version"}, versionHelp = true, description = "Exibe a versão atual do motor de análise.")
    private boolean versionRequested;

    public static void main(String[] args) {
        if (args.length > 0) {
            executarModoCli(args);
        } else {
            executarModoInterativo();
        }
    }


    // ====================================================================
    // MODOS DE INICIALIZAÇÃO
    // ====================================================================

    /*
     * Executa o programa de forma silenciosa via terminal, recebendo e
     * processando os argumentos diretamente sem interação contínua.
     */
    private static void executarModoCli(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }

    /*
     * Mantém o usuário em um loop via console, solicitando o caminho do projeto.
     * Ideal para execuções isoladas com duplo clique no .jar.
     */
    private static void executarModoInterativo() {
        exibirCabecalhoBoasVindas();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Insira o caminho do diretório (ou digite '-h' para ajuda, 'sair' para encerrar): ");
            String entrada = scanner.nextLine().trim();

            if (entrada.equalsIgnoreCase("sair") || entrada.equalsIgnoreCase("exit")) {
                System.out.println("Encerrando o programa.");
                break;
            }

            if (entrada.isEmpty()) {
                System.out.println("Erro: Nenhum caminho informado.\n");
                continue;
            }

            if (processarComandoEspecial(entrada)) {
                continue;
            }

            System.out.println("\nInicializando motor...\n");
            int exitCode = new CommandLine(new Main()).execute(entrada);

            // Código 0 indica sucesso total no ciclo de vida do Callable (call)
            if (exitCode == 0) {
                break;
            } else {
                System.out.println("\nPor favor, tente novamente.\n");
            }
        }

        scanner.close();
        System.exit(0);
    }


    // ====================================================================
    // FLUXO DO MOTOR (PICOCLI)
    // ====================================================================

    /*
     * Método gatilho acionado pelo Picocli após realizar o parse
     * e o binding da entrada do usuário com os atributos da classe.
     */
    @Override
    public Integer call() {
        if (!isDiretorioValido(diretorioProjeto)) {
            System.err.println("❌ ERRO: O caminho informado não existe ou não é uma pasta válida: " + diretorioProjeto.getAbsolutePath());
            return 1;
        }

        List<RegraModernizacao> regras = instanciarRegras();
        AnalisadorDeProjetos motor = new AnalisadorDeProjetos(regras);

        motor.analisar(diretorioProjeto.getAbsolutePath());

        return 0;
    }


    // ====================================================================
    // MÉTODOS UTILITÁRIOS
    // ====================================================================

    private static void exibirCabecalhoBoasVindas() {
        System.out.println("==========================================================================");
        System.out.println("            [MOTOR DE ANÁLISE ESTÁTICA - MODERNIZADOR JAVA]");
        System.out.println("                   Versão: 4.1.0 | Target: Java 21 LTS");
        System.out.println("==========================================================================\n");
    }

    /*
     * Impede que solicitações de ajuda ou versão encerrem abruptamente
     * o programa quando acionadas de dentro do laço interativo.
     */
    private static boolean processarComandoEspecial(String entrada) {
        if (entrada.equals("-h") || entrada.equals("--help")) {
            new CommandLine(new Main()).usage(System.out);
            System.out.println();
            return true;
        }

        if (entrada.equals("-v") || entrada.equals("--version")) {
            new CommandLine(new Main()).printVersionHelp(System.out);
            System.out.println();
            return true;
        }

        return false;
    }

    private boolean isDiretorioValido(File diretorio) {
        return diretorio != null && diretorio.exists() && diretorio.isDirectory();
    }

    /*
     * Centraliza a injeção de dependências das regras. Para escalar o sistema,
     * basta adicionar novas implementações de RegraModernizacao nesta lista.
     */
    private List<RegraModernizacao> instanciarRegras() {
        return List.of(
                new RegraVar(),
                new RegraTextBlocks(),
                new RegraSwitch(),
                new RegraStream(),
                new RegraVirtualThreads(),
                new RegraRecord()
        );
    }
}