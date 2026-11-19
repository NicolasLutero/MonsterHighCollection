// ============================================================
// ESTADO
// ============================================================

// Os dados abaixo são provisórios.
// Posteriormente serão substituídos pelas respostas dos endpoints.

let linhas = [];
let obras = [];

let linhaSelecionada = null;

const obrasSelecionadas = new Set();

// ============================================================
// ELEMENTOS
// ============================================================

const linesList = document.getElementById("lines-list");
const lineSearch = document.getElementById("line-search");
const lineCount = document.getElementById("line-count");

const form = document.getElementById("line-form");
const formTitle = document.getElementById("form-title");
const formSubtitle = document.getElementById("form-subtitle");
const formMessage = document.getElementById("form-message");

const lineId = document.getElementById("line-id");
const lineGeneration = document.getElementById("line-generation");
const lineName = document.getElementById("line-name");
const lineYear = document.getElementById("line-year");

const newLineButton = document.getElementById("new-line-button");
const cancelButton = document.getElementById("cancel-button");

const combo = document.querySelector(".combo");
const comboButton = document.getElementById("works-combo-button");
const comboLabel = document.getElementById("works-combo-label");

const worksSearch = document.getElementById("works-search");
const worksOptions = document.getElementById("works-options");

const selectAllWorks = document.getElementById("select-all-works");
const clearAllWorks = document.getElementById("clear-all-works");

const selectedWorksCount =
    document.getElementById("selected-works-count");

// ============================================================
// INICIALIZAÇÃO
// ============================================================

document.addEventListener("DOMContentLoaded", () => {
    carregarLinhas();
    carregarObras();
    prepararEventos();
});

// ============================================================
// DADOS
// ============================================================

async function carregarLinhas() {

    try {
        const resposta = await fetch("api/linhas");
        if (!resposta.ok) {
            throw new Error(
                `Erro ao carregar linhas: ${resposta.status}`
            );
        }
        linhas = await resposta.json();
        renderizarLinhas();

    } catch (erro) {
        console.error("Erro ao carregar linhas:", erro);
        linhas = [];
        renderizarLinhas();
    }
}

async function carregarObras() {
    try {
        const resposta = await fetch("api/obras");
        if (!resposta.ok) {
            throw new Error(
                `Erro ao carregar obras: ${resposta.status}`
            );
        }
        obras = await resposta.json();
        renderizarObras();

    } catch (erro) {
        console.error("Erro ao carregar obras:", erro);
        obras = [];
        renderizarObras();
    }
}

// ============================================================
// EVENTOS
// ============================================================

function prepararEventos() {

    newLineButton.addEventListener("click", novaLinha);

    cancelButton.addEventListener("click", novaLinha);

    form.addEventListener("submit", salvarLinha);

    lineSearch.addEventListener("input", () => {
        renderizarLinhas(lineSearch.value);
    });

    comboButton.addEventListener("click", () => {

        const aberto = combo.classList.toggle("open");

        comboButton.setAttribute(
            "aria-expanded",
            String(aberto)
        );

        if (aberto) {
            worksSearch.focus();
        }
    });

    worksSearch.addEventListener("input", () => {
        filtrarObras(worksSearch.value);
    });

    selectAllWorks.addEventListener("click", () => {
        marcarObrasVisiveis(true);
    });

    clearAllWorks.addEventListener("click", () => {
        marcarObrasVisiveis(false);
    });

    // Fecha o combo ao clicar fora dele.
    document.addEventListener("click", event => {

        if (!combo.contains(event.target)) {

            combo.classList.remove("open");

            comboButton.setAttribute(
                "aria-expanded",
                "false"
            );
        }
    });
}

// ============================================================
// LISTA DE LINHAS
// ============================================================

function renderizarLinhas(filtro = "") {

    linesList.innerHTML = "";

    const termo = filtro.trim().toLowerCase();

    const linhasFiltradas = linhas.filter(linha =>
        linha.nome.toLowerCase().includes(termo)
    );

    lineCount.textContent =
        `${linhas.length} ${
            linhas.length === 1 ? "linha" : "linhas"
        }`;

    if (linhasFiltradas.length === 0) {

        linesList.innerHTML = `
            <div class="empty-list">
                Nenhuma linha encontrada.
            </div>
        `;

        return;
    }

    linhasFiltradas.forEach(linha => {

        const button = document.createElement("button");

        button.type = "button";
        button.className = "line-item";

        if (
            linhaSelecionada !== null &&
            linha.idmh === linhaSelecionada.idmh
        ) {
            button.classList.add("selected");
        }

        button.innerHTML = `
            <span class="line-item-name">
                ${escaparHtml(linha.nome)}
            </span>

            <span class="line-item-details">
                Geração ${linha.geracao} · ${linha.ano}
            </span>
        `;

        button.addEventListener("click", () => {
            selecionarLinha(linha.idmh);
        });

        linesList.appendChild(button);
    });
}

// ============================================================
// SELEÇÃO DE LINHA
// ============================================================

async function selecionarLinha(idmh) {
    const linha = linhas.find(item => item.idmh === idmh);

    if (!linha) {

        mostrarMensagem(
            "Não foi possível encontrar a linha selecionada.",
            "error"
        );

        return;
    }

    linhaSelecionada = linha;

    lineId.value = linha.idmh;
    lineGeneration.value = linha.geracao;
    lineName.value = linha.nome;
    lineYear.value = linha.ano;

    formTitle.textContent = "Editar linha";

    formSubtitle.textContent =
        `Editando a linha #${linha.idmh}`;

    const response = await fetch(`api/obras/por_linha/${linha.idmh}`);
    const dados = await response.json();
    obrasSelecionadas.clear();
    dados.forEach(obra => obrasSelecionadas.add(obra.idmh));

    renderizarObras();
    renderizarLinhas(lineSearch.value);
    atualizarResumoObras();
    limparMensagem();
}

// ============================================================
// NOVA LINHA
// ============================================================

function novaLinha() {

    linhaSelecionada = null;

    form.reset();

    lineId.value = "";

    obrasSelecionadas.clear();

    formTitle.textContent = "Nova linha";

    formSubtitle.textContent =
        "Preencha os dados da linha.";

    renderizarLinhas(lineSearch.value);

    renderizarObras();

    atualizarResumoObras();

    limparMensagem();
}

// ============================================================
// OBRAS
// ============================================================

function renderizarObras() {

    worksOptions.innerHTML = "";

    if (obras.length === 0) {

        worksOptions.innerHTML = `
            <div class="no-options">
                Nenhuma obra disponível.
            </div>
        `;

        atualizarResumoObras();

        return;
    }

    obras.forEach(obra => {

        const label = document.createElement("label");

        label.className = "combo-option";

        label.dataset.name =
            obra.titulo.toLowerCase();

        label.innerHTML = `
            <input
                type="checkbox"
                value="${obra.idmh}"
                ${
                    obrasSelecionadas.has(obra.idmh)
                        ? "checked"
                        : ""
                }
            >

            <span>
                ${escaparHtml(obra.titulo)}
            </span>
        `;

        const checkbox =
            label.querySelector("input");

        checkbox.addEventListener("change", () => {

            if (checkbox.checked) {

                obrasSelecionadas.add(
                    obra.idmh
                );

            } else {

                obrasSelecionadas.delete(
                    obra.idmh
                );
            }

            atualizarResumoObras();
        });

        worksOptions.appendChild(label);
    });

    filtrarObras(worksSearch.value);

    atualizarResumoObras();
}

// ============================================================
// FILTRO DE OBRAS
// ============================================================

function filtrarObras(termo) {

    const filtro =
        termo.trim().toLowerCase();

    document
        .querySelectorAll(".combo-option")
        .forEach(option => {

            const nome =
                option.dataset.name;

            option.classList.toggle(
                "hidden",
                !nome.includes(filtro)
            );
        });
}

// ============================================================
// MARCAR / DESMARCAR OBRAS
// ============================================================

function marcarObrasVisiveis(marcar) {

    document
        .querySelectorAll(
            ".combo-option:not(.hidden) input"
        )
        .forEach(checkbox => {

            checkbox.checked = marcar;

            const id =
                Number(checkbox.value);

            if (marcar) {

                obrasSelecionadas.add(id);

            } else {

                obrasSelecionadas.delete(id);
            }
        });

    atualizarResumoObras();
}

// ============================================================
// RESUMO DAS OBRAS
// ============================================================

function atualizarResumoObras() {

    const quantidade =
        obrasSelecionadas.size;

    selectedWorksCount.textContent =
        `${quantidade} ${
            quantidade === 1
                ? "selecionada"
                : "selecionadas"
        }`;

    if (quantidade === 0) {

        comboLabel.textContent =
            "Selecionar obras";

        return;
    }

    comboLabel.textContent =
        `${quantidade} ${
            quantidade === 1
                ? "obra selecionada"
                : "obras selecionadas"
        }`;
}

// ============================================================
// SALVAR
// ============================================================

async function salvarLinha(event) {

    event.preventDefault();

    const dados = {

        idmh: lineId.value
            ? Number(lineId.value)
            : null,

        geracao:
            Number(lineGeneration.value),

        nome:
            lineName.value.trim(),

        ano:
            Number(lineYear.value),

        obras:
            [...obrasSelecionadas]
    };

    try {

        const url = dados.idmh
            ? "/crud/api/linha/atualizar"
            : "/crud/api/linha/nova";

        const response = await fetch(url, {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(dados)
        });

        if (!response.ok) {

            let mensagem = "Erro ao salvar linha.";

            try {
                const erro = await response.json();

                if (erro.erro) {
                    mensagem = erro.erro;
                }

            } catch (_) {
                // Resposta não contém JSON
            }

            throw new Error(mensagem);
        }

        const linha = await response.json();

        console.log("Linha salva:", linha);

        mostrarMensagem(
            dados.idmh
                ? "Linha atualizada com sucesso."
                : "Linha criada com sucesso.",
            "success"
        );

        await carregarLinhas();

    } catch (erro) {

        console.error("Erro ao salvar linha:", erro);

        mostrarMensagem(
            erro.message,
            "error"
        );
    }
}

// ============================================================
// MENSAGENS
// ============================================================

function mostrarMensagem(texto, tipo) {

    formMessage.textContent = texto;

    formMessage.className =
        `form-message ${tipo}`;
}

function limparMensagem() {

    formMessage.textContent = "";

    formMessage.className =
        "form-message";
}

// ============================================================
// SEGURANÇA
// ============================================================

function escaparHtml(valor) {

    return String(valor)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
