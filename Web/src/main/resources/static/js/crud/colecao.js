const state = { colecoes: [], colecaoSelecionada: null };

const elements = {
    form: document.getElementById("collection-form"),
    id: document.getElementById("collection-id"),
    nome: document.getElementById("collection-name"),
    geracao: document.getElementById("collection-generation"),
    ano: document.getElementById("collection-year"),
    search: document.getElementById("collection-search"),
    list: document.getElementById("collections-list"),
    count: document.getElementById("collection-count"),
    formTitle: document.getElementById("form-title"),
    formSubtitle: document.getElementById("form-subtitle"),
    formMessage: document.getElementById("form-message"),
    newButton: document.getElementById("new-collection-button"),
    cancelButton: document.getElementById("cancel-button"),
    deleteButton: document.getElementById("delete-button")
};

document.addEventListener("DOMContentLoaded", () => {
    carregarColecoes();
    prepararEventos();
});

function prepararEventos() {
    elements.form.addEventListener("submit", salvarColecao);
    elements.newButton.addEventListener("click", novaColecao);
    elements.cancelButton.addEventListener("click", novaColecao);
    elements.deleteButton.addEventListener("click", excluirColecaoAtual);
    elements.search.addEventListener("input", () => renderizarColecoes(elements.search.value));
}

async function carregarColecoes() {
    try {
        const resposta = await fetch("/crud/colecao/api/colecoes");
        if (!resposta.ok) throw new Error("Erro ao carregar coleções");
        state.colecoes = await resposta.json();
        renderizarColecoes();
    } catch (erro) {
        console.error(erro);
        elements.list.innerHTML = '<div class="empty-list">Não foi possível carregar as coleções.</div>';
        mostrarMensagem("Não foi possível carregar as coleções.", "error");
    }
}

function renderizarColecoes(filtro = "") {
    const termo = filtro.trim().toLowerCase();
    const colecoesFiltradas = state.colecoes.filter((colecao) =>
        (colecao.nome || "").toLowerCase().includes(termo)
    );

    elements.count.textContent = `${colecoesFiltradas.length} coleção${colecoesFiltradas.length === 1 ? "" : "s"}`;
    elements.list.innerHTML = "";

    if (colecoesFiltradas.length === 0) {
        elements.list.innerHTML = '<div class="empty-list">Nenhuma coleção encontrada.</div>';
        return;
    }

    colecoesFiltradas.forEach((colecao) => {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "line-item" + (state.colecaoSelecionada && state.colecaoSelecionada.idmh === colecao.idmh ? " selected" : "");
        item.innerHTML = `
            <span class="line-item-name">${colecao.nome}</span>
            <span class="line-item-details">Geração ${colecao.geracao} · ${colecao.ano}</span>
        `;
        item.addEventListener("click", () => selecionarColecao(colecao));
        elements.list.appendChild(item);
    });
}

function selecionarColecao(colecao) {
    state.colecaoSelecionada = colecao;
    elements.id.value = colecao.idmh;
    elements.nome.value = colecao.nome || "";
    elements.geracao.value = colecao.geracao || "";
    elements.ano.value = colecao.ano || "";
    elements.formTitle.textContent = "Editar coleção";
    elements.formSubtitle.textContent = "Atualize as informações da coleção.";
    elements.deleteButton.style.display = "inline-flex";
    renderizarColecoes(elements.search.value);
}

function novaColecao() {
    state.colecaoSelecionada = null;
    elements.form.reset();
    elements.id.value = "";
    elements.formTitle.textContent = "Nova coleção";
    elements.formSubtitle.textContent = "Preencha os dados da coleção.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
}

async function salvarColecao(evento) {
    evento.preventDefault();

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        geracao: Number(elements.geracao.value),
        nome: elements.nome.value.trim(),
        ano: Number(elements.ano.value)
    };

    try {
        const resposta = await fetch("/crud/colecao/api/salvar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao salvar a coleção.");
        }

        mostrarMensagem("Coleção salva com sucesso.", "success");
        await carregarColecoes();
        const selecionada = resultado.colecao;
        const item = state.colecoes.find((colecao) => colecao.idmh === selecionada.idmh);
        if (item) selecionarColecao(item);
        else novaColecao();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao salvar a coleção.", "error");
    }
}

async function excluirColecaoAtual() {
    if (!elements.id.value) return;

    const idmh = Number(elements.id.value);
    try {
        const resposta = await fetch(`/crud/colecao/api/${idmh}`, { method: "DELETE" });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao excluir a coleção.");
        }

        mostrarMensagem("Coleção excluída com sucesso.", "success");
        novaColecao();
        await carregarColecoes();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao excluir a coleção.", "error");
    }
}

function mostrarMensagem(mensagem, tipo) {
    elements.formMessage.textContent = mensagem;
    elements.formMessage.className = `form-message ${tipo === "success" ? "success" : "error"}`;
}

function limparMensagem() {
    elements.formMessage.textContent = "";
    elements.formMessage.className = "form-message";
}
