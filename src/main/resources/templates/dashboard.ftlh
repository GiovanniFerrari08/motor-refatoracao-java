<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Dashboard - Modernizador Java</title>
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
        --color-arch: #d9534f;
        --color-syn: #5bc0de;
    }

    /* ==========================================================================
       Estilos Globais e Tipografia
       ========================================================================== */
    body {
        background-color: var(--bg-dark);
        color: var(--text-main);
        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Helvetica, Arial, sans-serif;
        margin: 0;
        padding: 20px;
    }

    .btn-primary {
        display: inline-block;
        background-color: var(--accent-blue);
        color: #ffffff;
        padding: 10px 20px;
        text-decoration: none;
        border-radius: 6px;
        font-weight: 600;
        margin-bottom: 24px;
        transition: background-color 0.2s;
        border: 1px solid rgba(240, 246, 252, 0.1);
    }

    .btn-primary:hover {
        background-color: #388bfd;
    }

    .dashboard-header h1 {
        color: var(--accent-blue);
        margin-bottom: 5px;
    }

    .dashboard-header p {
        color: var(--text-muted);
        margin-top: 0;
        margin-bottom: 30px;
    }

    /* ==========================================================================
       Estruturas de Layout (Grids)
       ========================================================================== */
    .metrics-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
        gap: 20px;
        margin-bottom: 24px;
    }

    .charts-grid {
        display: flex;
        flex-direction: row;
        gap: 20px;
        align-items: stretch;
    }

    .charts-grid > * {
        flex: 1;
        min-width: 0;
    }

    @media (max-width: 1000px) {
        .charts-grid {
            flex-direction: column;
        }
    }

    /* ==========================================================================
       Componentes: Cards de Métricas (Linha Superior)
       ========================================================================== */
    .dash-card {
        background-color: var(--card-bg);
        border: 1px solid var(--border-color);
        border-radius: 10px;
        padding: 24px;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        text-align: center;
        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
    }

    .dash-card h3 {
        font-size: 14px;
        color: var(--text-main);
        font-weight: 500;
        margin: 10px 0;
    }

    .metric-value {
        font-size: 36px;
        font-weight: bold;
        margin: 10px 0;
    }

    .text-blue { color: var(--accent-blue); }
    .text-orange { color: var(--accent-orange); }
    .text-green { color: var(--accent-green); }

    .card-subtitle {
        font-size: 12px;
        color: var(--text-muted);
    }

    .icon-box {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        background-color: rgba(255,255,255,0.05);
    }

    /* ==========================================================================
       Componentes: Gráficos de Rosca (Donut)
       ========================================================================== */
    .donut-chart {
        width: 120px;
        height: 120px;
        border-radius: 50%;
        background: var(--border-color);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 10px;
    }

    .donut-inner {
        width: 90px;
        height: 90px;
        border-radius: 50%;
        background-color: var(--card-bg);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        font-weight: bold;
        color: var(--text-muted);
    }

    .donut-chart-category {
        width: 160px;
        height: 160px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        margin: 0 auto;
    }

    .donut-inner-category {
        width: 116px;
        height: 116px;
        border-radius: 50%;
        background-color: var(--card-bg);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
    }

    .chart-legend {
        display: flex;
        flex-direction: column;
        gap: 10px;
        margin-top: 15px;
        font-size: 13px;
    }

    .legend-item {
        display: flex;
        align-items: center;
        gap: 8px;
    }

    .legend-color {
        width: 12px;
        height: 12px;
        border-radius: 3px;
    }

    /* ==========================================================================
       Componentes: Gráfico de Barras Horizontal
       ========================================================================== */
    .bar-chart-container {
        width: 100%;
        margin-top: 10px;
        flex-grow: 1;
    }

    .bar-row {
        display: flex;
        align-items: center;
        margin-bottom: 16px;
        gap: 15px;
    }

    .bar-label {
        width: 140px;
        font-size: 13px;
        text-align: right;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        color: var(--text-main);
    }

    .bar-track {
        flex-grow: 1;
        background-color: var(--border-color);
        height: 24px;
        border-radius: 4px;
        overflow: hidden;
        display: flex;
    }

    .bar-fill {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: flex-end;
        padding-right: 10px;
        font-size: 12px;
        font-weight: bold;
        color: #fff;
        background-color: var(--accent-orange);
        min-width: 20px;
    }

    /* ==========================================================================
       Componentes: Cards de Visão Geral (Linha Inferior)
       ========================================================================== */
    .category-overview-card {
        background-color: var(--card-bg);
        border: 1px solid var(--border-color);
        border-radius: 10px;
        width: 100%;
        display: flex;
        flex-direction: column;
        overflow: hidden;
    }

    .category-overview-header {
        padding: 18px 24px;
        background-color: rgba(255, 255, 255, 0.02);
        border-bottom: 1px solid var(--border-color);
    }

    .category-overview-header h3 {
        margin: 0 0 4px 0;
        font-size: 16px;
    }

    .category-overview-header p {
        margin: 0;
        font-size: 12px;
        color: var(--text-muted);
    }

    .category-overview-body {
        display: flex;
        padding: 24px;
        gap: 30px;
        align-items: center;
        flex-grow: 1;
    }

    .package-overview-body {
        display: flex;
        flex-direction: column;
        padding: 24px;
        flex-grow: 1;
    }

    @media (max-width: 1200px) {
        .category-overview-body {
            flex-direction: column;
            align-items: stretch;
        }
    }

    /* ==========================================================================
       Componentes: Listas de Categorias e Badges
       ========================================================================== */
    .category-lists-container {
        flex-grow: 1;
        display: flex;
        flex-direction: column;
        gap: 16px;
        justify-content: center;
    }

    .category-box {
        border: 1px solid var(--border-color);
        border-radius: 8px;
        overflow: hidden;
    }

    .category-box-header {
        padding: 10px 14px;
        font-size: 13px;
        font-weight: 600;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }

    .rule-list {
        list-style: none;
        padding: 0;
        margin: 0;
    }

    .rule-list li {
        padding: 10px 14px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        border-bottom: 1px solid rgba(48, 54, 61, 0.5);
        font-size: 13px;
    }

    .rule-list li:last-child {
        border-bottom: none;
    }

    .badge-arch {
        background-color: var(--color-arch);
        color: white;
        padding: 2px 8px;
        border-radius: 12px;
        font-size: 11px;
        font-weight: bold;
    }

    .badge-syn {
        background-color: var(--color-syn);
        color: #000;
        padding: 2px 8px;
        border-radius: 12px;
        font-size: 11px;
        font-weight: bold;
    }
</style>
</head>
<body>

<!-- Cabeçalho -->
<div class="dashboard-header">
    <h1>🚀 DASHBOARD</h1>
    <p>Visão Geral de Modernização (Target: Java 21 LTS)</p>
</div>

<!-- Ações Rápidas -->
<div style="display: flex; gap: 10px; align-items: center; margin-bottom: 24px;">
    <a href="pacotes.html" class="btn-primary" style="margin: 0;">📦 Ver Lista de Pacotes</a>

    <#if (pacotes?size == 0)>
        <span style="color: var(--text-muted);">Nenhuma refatoração necessária encontrada nos pacotes.</span>
    </#if>
</div>

<!-- Métricas Principais -->
<div class="metrics-grid">
    <div class="dash-card">
        <div class="icon-box" style="color: var(--accent-blue);">📄</div>
        <h3>Classes Analisadas</h3>
        <div class="metric-value text-blue">${totalClasses!"0"}</div>
    </div>

    <div class="dash-card">
        <div class="icon-box" style="color: var(--accent-orange);">⚠️</div>
        <h3>Total de Ocorrências</h3>
        <div class="metric-value text-orange">${totalOcorrencias!"0"}</div>
    </div>

    <div class="dash-card">
        <div class="icon-box" style="color: var(--accent-green);">⏱️</div>
        <h3>Esforço Manual Poupado</h3>
        <div class="metric-value text-green">${esforcoPoupado!"0 Horas"}</div>
        <span class="card-subtitle">Cálculo baseado em refatoração automatizada.</span>
    </div>

    <div class="dash-card">
        <h3>Índice de Modernização</h3>

        <#assign indice = indiceModernizacao!0>
        <#assign corIndice = "var(--accent-green)">

        <#if (indice < 50)>
            <#assign corIndice = "#ff7b72">
        <#elseif (indice < 80)>
            <#assign corIndice = "var(--accent-orange)">
        </#if>

        <div class="donut-chart" style="background: conic-gradient(${corIndice} ${indice}%, var(--border-color) 0);">
            <div class="donut-inner" style="color: ${corIndice};">${indice}%</div>
        </div>

        <span class="card-subtitle">
            <#if (indice >= 80)>
                Código altamente modernizado
            <#elseif (indice >= 50)>
                Débito técnico moderado
            <#else>
                Alto débito técnico
            </#if>
        </span>
    </div>
</div>

<!-- Lógica de Cálculo: Distribuição de Categorias -->
<#assign totalArch = 0>
<#if ocorrenciasArquiteturais??>
    <#list ocorrenciasArquiteturais as regra, qtd>
        <#assign totalArch = totalArch + qtd>
    </#list>
</#if>

<#assign totalSyn = 0>
<#if ocorrenciasSintaticas??>
    <#list ocorrenciasSintaticas as regra, qtd>
        <#assign totalSyn = totalSyn + qtd>
    </#list>
</#if>

<#assign somaCategorias = totalArch + totalSyn>
<#assign porcArch = 0>
<#assign porcSyn = 0>

<#if (somaCategorias > 0)>
    <#assign porcArch = (totalArch / somaCategorias) * 100>
    <#assign porcSyn = (totalSyn / somaCategorias) * 100>
</#if>

<!-- Seção de Gráficos -->
<div class="charts-grid">

    <!-- Card: Distribuição de Débito Técnico -->
    <div class="category-overview-card">
        <div class="category-overview-header">
            <h3>Distribuição de Débito Técnico</h3>
            <p>Impacto Arquitetural & Performance vs. Modernização Sintática</p>
        </div>

        <div class="category-overview-body">

            <div style="display: flex; flex-direction: column; align-items: center; min-width: 170px;">
                <div class="donut-chart-category"
                     style="background: conic-gradient(var(--color-arch) 0% ${porcArch?c}%, var(--color-syn) ${porcArch?c}% 100%);">
                    <div class="donut-inner-category">
                        <span style="font-size: 22px; font-weight: bold; color: var(--text-main);">${somaCategorias}</span>
                        <span style="font-size: 11px; color: var(--text-muted); text-transform: uppercase;">Ocorrências</span>
                    </div>
                </div>

                <div class="chart-legend">
                    <div class="legend-item">
                        <span class="legend-color" style="background-color: var(--color-arch);"></span>
                        <span>Arquitetural: <strong>${porcArch?string("0.#")}%</strong> (${totalArch})</span>
                    </div>
                    <div class="legend-item">
                        <span class="legend-color" style="background-color: var(--color-syn);"></span>
                        <span>Sintática: <strong>${porcSyn?string("0.#")}%</strong> (${totalSyn})</span>
                    </div>
                </div>
            </div>

            <!-- Listagem de Categorias -->
            <div class="category-lists-container">
                <!-- Categoria: Arquitetural -->
                <div class="category-box">
                    <div class="category-box-header" style="background-color: rgba(217, 83, 79, 0.1); border-bottom: 1px solid var(--color-arch); color: #ff7b72;">
                        <span>Arquiteturais e Performance</span>
                        <span class="badge-arch">${totalArch}</span>
                    </div>
                    <ul class="rule-list">
                        <#if ocorrenciasArquiteturais?? && (ocorrenciasArquiteturais?size > 0)>
                            <#list ocorrenciasArquiteturais as regra, quantidade>
                                <li>
                                    <span>${regra}</span>
                                    <span class="badge-arch">${quantidade}</span>
                                </li>
                            </#list>
                        <#else>
                            <li style="color: var(--text-muted);">Nenhuma ocorrência arquitetural.</li>
                        </#if>
                    </ul>
                </div>

                <!-- Categoria: Sintática -->
                <div class="category-box">
                    <div class="category-box-header" style="background-color: rgba(91, 192, 222, 0.1); border-bottom: 1px solid var(--color-syn); color: #79c0ff;">
                        <span>Modernização Sintática</span>
                        <span class="badge-syn">${totalSyn}</span>
                    </div>
                    <ul class="rule-list">
                        <#if ocorrenciasSintaticas?? && (ocorrenciasSintaticas?size > 0)>
                            <#list ocorrenciasSintaticas as regra, quantidade>
                                <li>
                                    <span>${regra}</span>
                                    <span class="badge-syn">${quantidade}</span>
                                </li>
                            </#list>
                        <#else>
                            <li style="color: var(--text-muted);">Nenhuma ocorrência sintática.</li>
                        </#if>
                    </ul>
                </div>
            </div>
        </div>
    </div>

    <!-- Card: Ocorrências por Pacote -->
    <div class="category-overview-card">
        <div class="category-overview-header">
            <h3>Ocorrências por Pacote</h3>
            <p>Top pacotes com maior débito técnico</p>
        </div>

        <div class="package-overview-body">
            <div class="bar-chart-container">
                <#if ocorrenciasPorPacote?? && (ocorrenciasPorPacote?size > 0)>
                    <#list ocorrenciasPorPacote as pacote, quantidade>
                        <#assign porcentagem = (quantidade / maxOcorrenciasPacote) * 100>
                        <div class="bar-row">
                            <div class="bar-label" title="${pacote}">
                                ${pacote}
                            </div>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${porcentagem?c}%;">
                                    ${quantidade}
                                </div>
                            </div>
                        </div>
                    </#list>
                <#else>
                    <div style="color: var(--text-muted); padding: 20px 0; text-align: center; width: 100%;">
                        Nenhum dado de pacote disponível.
                    </div>
                </#if>
            </div>

            <!-- Rodapé do Card -->
            <div style="text-align: center; width: 100%; margin-top: auto; padding-top: 20px; font-size: 13px; color: var(--text-muted);">
                Total de ocorrências: ${totalOcorrencias!"0"}
            </div>
        </div>
    </div>

</div>
</body>
</html>