const state = {
    acessorios: [],
    bonecas: [],
    acessorioSelecionado: null
};

const elements = {
    form: document.getElementById("accessory-form"),
    id: document.getElementById("accessory-id"),
    nome: document.getElementById("accessory-name"),
    boneca: document.getElementById("accessory-boneca"),
    search: document.getElementById("accessory-search"),
    list: document.getElementById("accessories-list"),
    count: document.getElementById("accessory-count"),
    formTitle: document.getElementById("form-title"),
    formSubtitle: document.getElementById("form-subtitle"),
    formMessage: document.getElementById("form-message"),
    newButton: document.getElementById("new-accessory-button"),
    cancelButton: document.getElementById("cancel-button"),
    deleteButton: document.getElementById("delete-button")
};

document.addEventListener("DOMContentLoaded", () => {
    carregarBonecas();
    carregarAcessorios();
    prepararEventos();
});

function prepararEventos() {
    elements.form.addEventListener("submit", salvarAcessorio);
    elements.newButton.addEventListener("click", novoAcessorio);
    elements.cancelButton.addEventListener("click", novoAcessorio);
    elements.deleteButton.addEventListener("click", excluirAcessorioAtual);
    elements.search.addEventListener("input", () => renderizarAcessorios(elements.search.value));
}

async function carregarBonecas() {
    try {
        const resposta = await fetch("/crud/acessorio/api/bonecas");
        if (!resposta.ok) throw new Error("Erro ao carregar bonecas");
        state.bonecas = await resposta.json();
        popularBonecas();
    } catch (erro) {
        console.error(erro);
        elements.boneca.innerHTML = '<option value="">Não foi possível carregar as bonecas</option>';
    }
}

function popularBonecas() {
    elements.boneca.innerHTML = '<option value="">Selecione uma boneca</option>';
    state.bonecas.forEach((boneca) => {
        const option = document.createElement("option");
        option.value = boneca.idmh;
        option.textContent = boneca.nome;
        elements.boneca.appendChild(option);
    });
}

async function carregarAcessorios() {
    try {
        const resposta = await fetch("/crud/acessorio/api/acessorios");
        if (!resposta.ok) throw new Error("Erro ao carregar acessórios");
        state.acessorios = await resposta.json();
        renderizarAcessorios();
    } catch (erro) {
        console.error(erro);
        elements.list.innerHTML = '<div class="empty-list">Não foi possível carregar os acessórios.</div>';
        mostrarMensagem("Não foi possível carregar os acessórios.", "error");
    }
}

function renderizarAcessorios(filtro = "") {
    const termo = filtro.trim().toLowerCase();
    const acessoriosFiltrados = state.acessorios.filter((acessorio) =>
        (acessorio.nome || "").toLowerCase().includes(termo)
    );

    elements.count.textContent = `${acessoriosFiltrados.length} acessóri${acessoriosFiltrados.length === 1 ? "o" : "os"}`;
    elements.list.innerHTML = "";

    if (acessoriosFiltrados.length === 0) {
        elements.list.innerHTML = '<div class="empty-list">Nenhum acessório encontrado.</div>';
        return;
    }

    acessoriosFiltrados.forEach((acessorio) => {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "line-item" + (state.acessorioSelecionado && state.acessorioSelecionado.idmh === acessorio.idmh ? " selected" : "");
        const bonecaNome = acessorio.boneca && acessorio.boneca.nome ? acessorio.boneca.nome : "Boneca não informada";
        const valorEstimado = acessorio.valor_estimado == null
            ? "Valor estimado indisponível"
            : `Estimado: ${formatarMoeda(acessorio.valor_estimado)}`;
        const variacao = acessorio.variacao_7_dias == null
            ? "Variação (7 dias): indisponível"
            : `Variação (7 dias): ${formatarVariacao(acessorio.variacao_7_dias)}`;
        item.innerHTML = `
            <span class="line-item-name">${acessorio.nome}</span>
            <span class="line-item-details">${bonecaNome} · ${valorEstimado} · ${variacao}</span>
        `;
        item.addEventListener("click", () => selecionarAcessorio(acessorio));
        elements.list.appendChild(item);
    });
}

function formatarMoeda(valor) {
    return Number(valor).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function formatarVariacao(valor) {
    const sinal = Number(valor) > 0 ? "+" : "";
    return `${sinal}${formatarMoeda(valor)}`;
}

function selecionarAcessorio(acessorio) {
    state.acessorioSelecionado = acessorio;
    elements.id.value = acessorio.idmh;
    elements.nome.value = acessorio.nome || "";
    elements.boneca.value = acessorio.boneca && acessorio.boneca.idmh ? String(acessorio.boneca.idmh) : "";
    elements.formTitle.textContent = "Editar acessório";
    elements.formSubtitle.textContent = "Atualize as informações do acessório.";
    elements.deleteButton.style.display = "inline-flex";
    renderizarAcessorios(elements.search.value);
}

function novoAcessorio() {
    state.acessorioSelecionado = null;
    elements.form.reset();
    elements.id.value = "";
    elements.formTitle.textContent = "Novo acessório";
    elements.formSubtitle.textContent = "Preencha os dados do acessório.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
}

async function salvarAcessorio(evento) {
    evento.preventDefault();

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        nome: elements.nome.value.trim(),
        boneca: elements.boneca.value ? Number(elements.boneca.value) : null
    };

    try {
        const resposta = await fetch("/crud/acessorio/api/salvar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao salvar o acessório.");
        }

        mostrarMensagem("Acessório salvo com sucesso.", "success");
        await carregarAcessorios();
        const selecionado = resultado.acessorio;
        const item = state.acessorios.find((acessorio) => acessorio.idmh === selecionado.idmh);
        if (item) selecionarAcessorio(item);
        else novoAcessorio();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao salvar o acessório.", "error");
    }
}

async function excluirAcessorioAtual() {
    if (!elements.id.value) return;

    const idmh = Number(elements.id.value);
    try {
        const resposta = await fetch(`/crud/acessorio/api/${idmh}`, { method: "DELETE" });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao excluir o acessório.");
        }

        mostrarMensagem("Acessório excluído com sucesso.", "success");
        novoAcessorio();
        await carregarAcessorios();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao excluir o acessório.", "error");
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
