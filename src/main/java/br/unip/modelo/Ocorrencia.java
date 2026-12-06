package br.unip.modelo;

import java.nio.file.Path;

/*
 * Representa um débito técnico (ou ponto de melhoria) encontrado no código legado.
 * Contém o contexto exato de onde a violação ocorreu e qual a sugestão de correção.
 */
public record Ocorrencia(
        String caminhoArquivo,
        int linha,
        String nomeRegra,
        Severidade severidade,
        String trechoOriginal,
        String trechoSugerido,
        CategoriaModernizacao categoria,
        int tempoMinutos,
        String justificativa
) {

    /*
     * Isola o nome da classe a partir do caminho físico do arquivo.
     * Otimizado usando manipulação direta de String para evitar chamadas de disco (I/O).
     */
    public String getNomeClasse() {
        if (caminhoArquivo == null || caminhoArquivo.isBlank()) {
            return "Desconhecido";
        }

        try {
            String caminhoNormalizado = caminhoArquivo.replace("\\", "/");
            int ultimaBarra = caminhoNormalizado.lastIndexOf('/');
            String nomeArquivo = ultimaBarra >= 0 ? caminhoNormalizado.substring(ultimaBarra + 1) : caminhoNormalizado;

            return nomeArquivo.replace(".java", "");
        } catch (Exception e) {
            return "Desconhecido";
        }
    }

    /*
     * Deduz o nome do pacote (Fully Qualified Name) analisando o caminho do arquivo.
     * Possui heurísticas para estruturais Maven/Gradle e domínios padrão da linguagem Java.
     */
    public String getNomePacote() {
        if (caminhoArquivo == null || caminhoArquivo.isBlank()) {
            return "default";
        }

        String caminhoNormalizado = caminhoArquivo.replace("\\", "/");

        // Heurística 1: Tenta encontrar a raiz estrutural do projeto (Maven/Gradle)
        String[] raizesProjeto = {
                "src/main/java/",
                "src/test/java/",
                "target/generated-sources/annotations/"
        };

        for (String raiz : raizesProjeto) {
            int index = caminhoNormalizado.indexOf(raiz);
            if (index != -1) {
                return formatarCaminhoParaPacote(caminhoNormalizado.substring(index + raiz.length()));
            }
        }

        // Heurística 2: Se for um diretório customizado, procura pelo início comum de pacotes web
        String[] dominiosComuns = { "/org/", "/com/", "/br/", "/net/", "/io/" };

        for (String dominio : dominiosComuns) {
            int index = caminhoNormalizado.indexOf(dominio);
            if (index != -1) {
                // Pega a string a partir do nome do domínio (ignorando a primeira barra do index)
                return formatarCaminhoParaPacote(caminhoNormalizado.substring(index + 1));
            }
        }

        // Heurística 3: Fallback (Se tudo falhar, retorna o nome da pasta pai)
        try {
            Path parent = Path.of(caminhoArquivo).getParent();
            return parent != null ? parent.getFileName().toString() : "default";
        } catch (Exception e) {
            return "default";
        }
    }

    /*
     * Método auxiliar utilitário para converter barras em pontos.
     * Ex: org/thingsboard/server/service/Classe.java -> org.thingsboard.server.service
     */
    private String formatarCaminhoParaPacote(String caminhoRelativo) {
        int ultimaBarra = caminhoRelativo.lastIndexOf('/');
        if (ultimaBarra != -1) {
            return caminhoRelativo.substring(0, ultimaBarra).replace("/", ".");
        }
        return "default";
    }
}