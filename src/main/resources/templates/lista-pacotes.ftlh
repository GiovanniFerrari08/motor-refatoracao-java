<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Relatório de Modernização - Lista de Pacotes</title>
    <style>
        /* ==========================================================================
           Variáveis de Cores (Tema Escuro)
           ========================================================================== */
        :root {
            --bg-dark: #0d1117;
            --card-bg: #161b22;
            --border-color: #30363d;
            --text-main: #c9d1d9;
            --text-muted: #8b949e;
            --accent-blue: #58a6ff;
            --accent-orange: #f0883e;
            --accent-green: #3fb950;
            --accent-purple: #bc8cff;
        }

        /* ==========================================================================
           Estilos Globais
           ========================================================================== */
        body {
            background-color: var(--bg-dark);
            color: var(--text-main);
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Helvetica, Arial, sans-serif;
            margin: 0;
            padding: 30px;
        }

        .container {
            max-width: 100%;
            margin: 0 auto;
        }

        /* ==========================================================================
           Componentes
           ========================================================================== */

        /* Cabeçalho e Navegação */
        .dashboard-header h1 {
            color: var(--text-main);
            margin-bottom: 5px;
            font-size: 1.4rem;
            text-transform: uppercase;
        }

        .dashboard-header p {
            color: var(--text-muted);
            margin-top: 0;
            margin-bottom: 20px;
            font-size: 0.9rem;
        }

        .breadcrumbs {
            font-size: 0.95rem;
            margin-bottom: 24px;
            color: var(--text-muted);
        }

        .breadcrumbs a {
            color: var(--accent-blue);
            text-decoration: none;
        }

        .breadcrumbs a:hover {
            text-decoration: underline;
        }

        /* Tabelas */
        table {
            width: 100%;
            border-collapse: separate;
            border-spacing: 0;
            background-color: var(--card-bg);
            border: 1px solid var(--border-color);
            border-radius: 8px;
            margin-bottom: 30px;
            overflow: hidden;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
        }

        th, td {
            padding: 16px;
            border-bottom: 1px solid var(--border-color);
            border-right: 1px solid var(--border-color);
            text-align: center;
        }

        th {
            background-color: rgba(255, 255, 255, 0.03);
            font-weight: 600;
            color: var(--text-main);
            font-size: 0.95rem;
        }

        th:last-child, td:last-child {
            border-right: none;
        }

        tr:last-child td {
            border-bottom: none;
        }

        .text-left {
            text-align: left;
        }

        td a {
            color: var(--accent-blue);
            text-decoration: none;
            font-weight: 500;
        }

        td a:hover {
            text-decoration: underline;
        }

        /* Ícones Customizados */
        .icon-folder {
            font-size: 1.2rem;
            margin-right: 8px;
            vertical-align: middle;
        }

        /* Barras de Progresso e Métricas */
        .progress-wrapper {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }

        .progress-bar-container {
            display: flex;
            width: 200px;
            height: 18px;
            background-color: var(--bg-dark);
            border-radius: 4px;
            overflow: hidden;
            border: 1px solid var(--border-color);
        }

        .progress-green { background-color: var(--accent-green); height: 100%; }
        .progress-orange { background-color: var(--accent-orange); height: 100%; }

        .progress-label {
            font-size: 0.85rem;
            font-weight: 600;
            width: 75px;
            text-align: left;
            color: var(--text-muted);
        }

        /* Controles de Filtro */
        .filtros-container {
            display: flex;
            gap: 12px;
            margin-bottom: 15px;
        }

        .btn-filtro {
            background-color: var(--card-bg);
            color: var(--text-main);
            border: 1px solid var(--border-color);
            padding: 8px 16px;
            border-radius: 6px;
            cursor: pointer;
            font-size: 0.9rem;
            transition: all 0.2s ease;
        }

        .btn-filtro:hover {
            border-color: var(--text-muted);
            background-color: rgba(255, 255, 255, 0.05);
        }

        .btn-filtro.ativo {
            background-color: var(--accent-blue);
            color: #ffffff;
            border-color: var(--accent-blue);
            font-weight: 600;
        }

        /* Rodapé */
        .footer {
            text-align: center;
            font-size: 0.85rem;
            color: var(--text-muted);
            margin-top: 30px;
        }
    </style>
</head>
<body>

    <div class="container">
        <!-- Cabeçalho / Navegação -->
        <div class="breadcrumbs">
            <a href="Dashboard.html">Início</a> &gt; <span>${nomePacote}</span>
        </div>

        <!-- Tabela de Resumo Geral -->
        <table>
            <thead>
                <tr>
                    <th>Classes Analisadas</th>
                    <th>Total de Ocorrências</th>
                    <th>Nível Geral de Modernização</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>${totalClassesProjeto!'0'}</td>
                    <td>${totalOcorrenciasProjeto!'0'}</td>
                    <td>
                        <div class="progress-wrapper">
                            <div class="progress-bar-container">
                                <div class="progress-orange" style="width: ${percentualGeralLaranja!'0'}%;"></div>
                                <div class="progress-green" style="width: ${percentualGeralVerde!'0'}%;"></div>
                            </div>
                            <span class="progress-label">${percentualGeralVerde!'0'}%</span>
                        </div>
                    </td>
                </tr>
            </tbody>
        </table>

        <!-- Controles de Exibição -->
        <div class="filtros-container">
            <button class="btn-filtro ativo" onclick="filtrarTabela('TODOS', this)">Todos os Pacotes</button>
            <button class="btn-filtro" onclick="filtrarTabela('ARQUITETURAL', this)">Apenas Arquitetural</button>
            <button class="btn-filtro" onclick="filtrarTabela('SINTATICA', this)">Apenas Sintática</button>
        </div>

        <!-- Tabela de Detalhamento dos Pacotes -->
        <table>
            <thead>
                <tr>
                    <th class="text-left">Pacote</th>
                    <th>Total Ocorrências</th>
                    <th>Densidade de Débito Técnico</th>
                    <th>Tipo de Refatoração Dominante</th>
                </tr>
            </thead>
            <tbody>
                <#list pacotesLista as pacote>
                <tr class="linha-tabela" data-categoria="${pacote.categoriaDominante!''}">
                    <td class="text-left">
                        <span class="icon-folder">📁</span>
                        <a href="${pacote.linkPacote}">${pacote.nomePacote}</a>
                    </td>
                    <td>${pacote.ocorrenciasPacote}</td>
                    <td>
                        <div class="progress-wrapper">
                            <div class="progress-bar-container">
                                <div class="progress-orange" style="width: ${pacote.potencialPacoteLaranja}%;"></div>
                                <div class="progress-green" style="width: ${pacote.potencialPacoteVerde}%;"></div>
                            </div>
                            <span class="progress-label">${pacote.potencialPacoteVerde}%</span>
                        </div>
                    </td>
                    <td>${pacote.regraDominantePacote}</td>
                </tr>
                </#list>
            </tbody>
        </table>

        <!-- Rodapé -->
        <div class="footer">
            Relatório gerado pela ferramenta de análise estática
        </div>
    </div>

    <!-- Lógica de Interação da Tabela -->
    <script>
        function filtrarTabela(categoriaAlvo, botaoClicado) {

            const botoes = document.querySelectorAll('.btn-filtro');
            botoes.forEach(btn => btn.classList.remove('ativo'));
            botaoClicado.classList.add('ativo');

            const linhas = document.querySelectorAll('.linha-tabela');

            linhas.forEach(linha => {
                let rawCategoria = linha.getAttribute('data-categoria') || "";
                let categoriaDaLinha = rawCategoria.toUpperCase().trim()
                                         .normalize("NFD").replace(/[\u0300-\u036f]/g, "");

                if (categoriaAlvo === 'TODOS' || categoriaDaLinha === categoriaAlvo) {
                    linha.style.display = '';
                } else {
                    linha.style.display = 'none';
                }
            });
        }
    </script>

</body>
</html>