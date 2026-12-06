<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Pacote: ${nomePacote}</title>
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

    a {
        color: var(--accent-blue);
        text-decoration: none;
    }

    a:hover {
        text-decoration: underline;
    }

    /* ==========================================================================
       Componentes
       ========================================================================== */

    /* Navegação (Breadcrumb) */
    .breadcrumb {
        font-size: 0.95rem;
        margin-bottom: 24px;
        color: var(--text-muted);
    }

    .breadcrumb a {
        color: var(--accent-blue);
        text-decoration: none;
    }

    .breadcrumb a:hover {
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

    /* Ícone de Classe */
    .icon-class {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 22px;
        height: 22px;
        background-color: var(--accent-blue);
        color: #ffffff;
        border-radius: 50%;
        font-weight: bold;
        font-size: 12px;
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
</style>
</head>
<body>

    <!-- Cabeçalho / Navegação -->
    <div class="breadcrumb">
        <a href="${caminhoRaiz}dashboard.html">Início</a> >
        <a href="${caminhoRaiz}pacotes.html">Visão Geral dos Pacotes</a> >
        ${nomePacote}
    </div>

    <!-- Tabela de Resumo do Pacote -->
    <table>
        <thead>
            <tr>
                <th>Nome do Pacote</th>
                <th>Total de Classes Afetadas</th>
                <th>Nível de Modernização do Pacote</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td><strong>${nomePacote}</strong></td>
                <td>${totalClassesPacote!'0'}</td>
                <td>
                    <div class="progress-wrapper">
                        <div class="progress-bar-container">
                            <div class="progress-orange" style="width: ${percentualPacoteLaranja!'100'}%;"></div>
                            <div class="progress-green" style="width: ${percentualPacoteVerde!'0'}%;"></div>
                        </div>
                        <span class="progress-label">${percentualPacoteVerde!'0'}%</span>
                    </div>
                </td>
            </tr>
        </tbody>
    </table>

    <!-- Controles de Exibição -->
    <div class="filtros-container">
        <button class="btn-filtro ativo" onclick="filtrarTabela('TODOS', this)">Todas as Classes</button>
        <button class="btn-filtro" onclick="filtrarTabela('ARQUITETURAL', this)">Apenas Arquitetural</button>
        <button class="btn-filtro" onclick="filtrarTabela('SINTATICA', this)">Apenas Sintática</button>
    </div>

    <!-- Tabela de Detalhamento das Classes -->
    <table>
        <thead>
            <tr>
                <th class="text-left">Classe Analisada</th>
                <th>Total Ocorrências</th>
                <th>Densidade de Débito Técnico</th>
                <th>Tipo de Refatoração Dominante</th>
            </tr>
        </thead>
        <tbody>
            <#list classesLista as classe>
            <tr class="linha-tabela" data-categoria="${classe.categoriaDominante!''}">
                <td class="text-left">
                    <span class="icon-class">C</span>
                    <a href="${classe.linkClasse}">${classe.nomeClasse}</a>
                </td>
                <td>${classe.ocorrenciasClasse}</td>
                <td>
                    <div class="progress-wrapper">
                        <div class="progress-bar-container">
                            <div class="progress-orange" style="width: ${classe.potencialClasseLaranja}%;"></div>
                            <div class="progress-green" style="width: ${classe.potencialClasseVerde}%;"></div>
                        </div>
                        <span class="progress-label">${classe.potencialClasseVerde}%</span>
                    </div>
                </td>
                <td>${classe.regraDominanteClasse}</td>
            </tr>
            </#list>
        </tbody>
    </table>

    <!-- Lógica de Interação da Tabela -->
    <script>
        function filtrarTabela(categoriaAlvo, botaoClicado) {

            const botoes = document.querySelectorAll('.btn-filtro');
            botoes.forEach(btn => btn.classList.remove('ativo'));
            botaoClicado.classList.add('ativo');

            const linhas = document.querySelectorAll('.linha-tabela');

            linhas.forEach(linha => {
                const categoriaDaLinha = linha.getAttribute('data-categoria').toUpperCase();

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