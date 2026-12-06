<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Classe ${nomeClasse}</title>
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

        /* Cores Específicas do Diff de Código */
        --diff-header-bg: rgba(255, 255, 255, 0.03);
        --diff-del-bg: rgba(248, 81, 73, 0.15);
        --diff-add-bg: rgba(46, 160, 67, 0.15);
        --diff-del-text: #ff7b72;
        --diff-add-text: #3fb950;
    }

    /* ==========================================================================
       Estilos Globais
       ========================================================================== */
    body {
        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Helvetica, Arial, sans-serif;
        background-color: var(--bg-dark);
        color: var(--text-main);
        margin: 0;
        padding: 30px;
    }

    .container {
        max-width: 1200px;
        margin: 0 auto;
    }

    /* ==========================================================================
       Componentes
       ========================================================================== */

    /* Navegação (Breadcrumb) */
    .breadcrumb {
        padding: 12px 16px;
        background: var(--card-bg);
        border: 1px solid var(--border-color);
        border-radius: 8px;
        margin-bottom: 24px;
        font-size: 0.95rem;
        color: var(--text-muted);
        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
    }

    .breadcrumb a {
        color: var(--accent-blue);
        text-decoration: none;
    }

    .breadcrumb a:hover {
        text-decoration: underline;
    }

    /* Cards de Diff de Código */
    .diff-card {
        border: 1px solid var(--border-color);
        border-radius: 8px;
        margin-bottom: 24px;
        background-color: var(--card-bg);
        overflow: hidden;
        color: var(--text-main);
        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
    }

    .diff-header {
        background-color: var(--diff-header-bg);
        padding: 12px 16px;
        border-bottom: 1px solid var(--border-color);
        display: flex;
        align-items: center;
        gap: 10px;
        font-weight: 600;
        color: var(--text-main);
    }

    .diff-icon {
        background-color: var(--bg-dark);
        color: var(--accent-blue);
        padding: 4px 8px;
        border-radius: 6px;
        font-size: 12px;
        font-family: monospace;
        border: 1px solid var(--border-color);
    }

    .diff-body {
        display: flex;
        flex-direction: column;
        font-family: 'Courier New', Courier, monospace;
        font-size: 13px;
        line-height: 1.5;
    }

    .diff-row {
        display: flex;
        width: 100%;
        align-items: stretch;
    }

    /* Status das Linhas (Removida vs Adicionada) */
    .legacy-row {
        background-color: var(--diff-del-bg);
    }

    .modern-row {
        background-color: var(--diff-add-bg);
    }

    .line-number {
        width: 40px;
        min-width: 40px;
        padding: 6px 8px;
        text-align: right;
        color: var(--text-muted);
        user-select: none;
        background-color: rgba(0, 0, 0, 0.1);
        border-right: 1px solid var(--border-color);
    }

    .diff-marker {
        width: 24px;
        min-width: 24px;
        padding: 6px 0;
        text-align: center;
        font-weight: bold;
        user-select: none;
    }

    .legacy-row .diff-marker { color: var(--diff-del-text); }
    .modern-row .diff-marker { color: var(--diff-add-text); }

    .diff-code {
        padding: 6px 8px;
        flex-grow: 1;
        overflow-x: auto;
    }

    .diff-code pre {
        margin: 0;
        white-space: pre-wrap;
        color: var(--text-main);
    }

    .diff-footer {
        padding: 10px 16px;
        background-color: var(--diff-header-bg);
        border-top: 1px dashed var(--border-color);
        font-size: 13px;
        color: var(--text-muted);
    }
    
    /* Badges de Severidade */
    .badge-severidade {
        font-size: 0.75rem;
        padding: 2px 8px;
        border-radius: 12px;
        font-weight: bold;
        margin-left: 10px; /* Colado ao tÃ­tulo */
        text-transform: uppercase;
    }
    .badge-baixa {
        background-color: rgba(63, 185, 80, 0.2);
        color: var(--accent-green);
        border: 1px solid rgba(63, 185, 80, 0.5);
    }
    .badge-media {
        background-color: rgba(240, 136, 62, 0.2);
        color: var(--accent-orange);
        border: 1px solid rgba(240, 136, 62, 0.5);
    }
    .badge-alta {
        background-color: rgba(248, 81, 73, 0.2);
        color: #ff7b72;
        border: 1px solid rgba(248, 81, 73, 0.5);
    }
</style>
</head>
<body>
    <div class="container">

        <!-- Cabeçalho / Navegação -->
        <div class="breadcrumb">
            <a href="${caminhoRaiz}dashboard.html">🏠 Home</a> /
            <a href="lista-classes.html">📦 ${nomePacote}</a> /
            📄 ${nomeClasse}.java
        </div>

        <h2>Detalhes da Refatoração</h2>

        <!-- Detalhamento de Ocorrências (Diffs) -->
        <#list ocorrencias as oc>
        <div class="diff-card">
            <div class="diff-header">
                <span class="diff-icon">&lt;/&gt;</span>
                <span class="diff-title">Sugestão ${oc?index + 1}: ${(oc.nomeRegra())!"Regra Desconhecida"}</span>
                <span class="badge-severidade badge-${(oc.severidade())?lower_case}">${oc.severidade()}</span>
            </div>

            <div class="diff-body">
                <!-- Código Legado -->
                <div class="diff-row legacy-row">
                    <div class="line-number">${(oc.linha())!""}</div>
                    <div class="diff-marker">-</div>
                    <div class="diff-code">
                        <pre><code>${(oc.trechoOriginal())!""}</code></pre>
                    </div>
                </div>

                <!-- Código Refatorado -->
                <div class="diff-row modern-row">
                    <div class="line-number">${(oc.linha())!""}</div>
                    <div class="diff-marker">+</div>
                    <div class="diff-code">
                        <pre><code>${(oc.trechoSugerido())!""}</code></pre>
                    </div>
                </div>
            </div>

            <!-- Justificativa da Regra -->
            <div class="diff-footer">
                <strong>💡 Motivo:</strong> ${(oc.justificativa())!"Nenhuma justificativa fornecida."}
            </div>
        </div>
        </#list>

    </div>
</body>
</html>