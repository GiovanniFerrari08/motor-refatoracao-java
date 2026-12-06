package legado;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class GerenciadorManutencao {

    public void registrarManutencao() {

        // --- REGRA 1: VAR (O motor DEVE apitar) ---
        List<String> pecasTrocadas = new ArrayList<>();
        Map<String, Double> custos = new HashMap<String, Double>();
        Double valorTotal = calcularCustoPecas(pecasTrocadas);

        // --- REGRA 1: CORNER CASES (O motor deve ignorar) ---
        String mecanicoResponsavel;
        int quilometragemAtual = 15000;
        String modeloMoto = "Meteor 350";
        mecanicoResponsavel = "Roberto";


        // --- REGRA 2: TEXT BLOCKS ---
        // Concatenação engessada com quebra de linha manual
        String relatorioSql = "SELECT id, cliente, valor_total \n" +
                "FROM ordens_servico \n" +
                "WHERE status = 'CONCLUIDO' \n" +
                "ORDER BY data DESC";


        // --- REGRA 3: SWITCH EXPRESSIONS ---
        // Switch antigo, verboso e com risco de esquecer o break (fall-through)
        String tipoServico = "REVISAO";
        int tempoEstimadoHoras;

        switch (tipoServico) {
            case "REVISAO":
                tempoEstimadoHoras = 4;
                break;
            case "TROCA_OLEO":
                tempoEstimadoHoras = 1;
                break;
            case "MOTOR":
                tempoEstimadoHoras = 15;
                break;
            default:
                tempoEstimadoHoras = 2;
                break;
        }


        // --- REGRA 4: STREAMS ---
        // Uso do collect verboso que retorna lista mutável
        List<String> pecasFormatadas = pecasTrocadas.stream()
                .map(peca -> peca.toUpperCase()).collect(Collectors.toList());


        // --- REGRA 5: VIRTUAL THREADS ---
        // Alocação de pool de threads pesadas do Sistema Operacional
        ExecutorService poolLegado = Executors.newFixedThreadPool(10);
        poolLegado.submit(() -> {
            System.out.println("Executando tarefa pesada no SO...");
        });


        // Utilizando as variáveis para o compilador Java não reclamar de código ocioso
        System.out.println("Manutenção da " + modeloMoto + " aos " + quilometragemAtual + "km.");
        System.out.println("Responsável: " + mecanicoResponsavel + " | Total: R$" + valorTotal);
        System.out.println("Tempo estimado: " + tempoEstimadoHoras + "h");
        System.out.println("Query: " + relatorioSql);
        System.out.println("Peças: " + pecasFormatadas);
    }

    private Double calcularCustoPecas(List<String> pecas) {
        return 450.50;
    }
}

// --- REGRA 6: RECORDS ---
// POJO Anêmico (Sem regra de negócio, apenas dados).
// Colocado aqui no mesmo arquivo para o Spoon capturar facilmente no teste.
class ClienteDTO {
    private String nome;
    private String telefone;
    private String email;

    public ClienteDTO(String nome, String telefone, String email) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}