const state = { personagens: [], personagemSelecionado: null };

const elements = {
    form: document.getElementById("character-form"),
    id: document.getElementById("character-id"),
    nome: document.getElementById("character-name"),
    search: document.getElementById("character-search"),
    list: document.getElementById("characters-list"),
    count: document.getElementById("character-count"),
    formTitle: document.getElementById("form-title"),
    formSubtitle: document.getElementById("form-subtitle"),
    formMessage: document.getElementById("form-message"),
    newButton: document.getElementById("new-character-button"),
    cancelButton: document.getElementById("cancel-button"),
    deleteButton: document.getElementById("delete-button")
};

document.addEventListener("DOMContentLoaded", () => {
    carregarPersonagens();
    prepararEventos();
});

function prepararEventos() {
    elements.form.addEventListener("submit", salvarPersonagem);
    elements.newButton.addEventListener("click", novoPersonagem);
    elements.cancelButton.addEventListener("click", novoPersonagem);
    elements.deleteButton.addEventListener("click", excluirPersonagemAtual);
    elements.search.addEventListener("input", () => renderizarPersonagens(elements.search.value));
}

async function carregarPersonagens() {
    try {
        const resposta = await fetch("/crud/personagem/api/personagens");
        if (!resposta.ok) throw new Error("Erro ao carregar personagens");
        state.personagens = await resposta.json();
        renderizarPersonagens();
    } catch (erro) {
        console.error(erro);
        elements.list.innerHTML = '<div class="empty-list">Não foi possível carregar os personagens.</div>';
        mostrarMensagem("Não foi possível carregar os personagens.", "error");
    }
}

function renderizarPersonagens(filtro = "") {
    const termo = filtro.trim().toLowerCase();
    const personagensFiltrados = state.personagens.filter((personagem) =>
        (personagem.nome || "").toLowerCase().includes(termo)
    );

    elements.count.textContent = `${personagensFiltrados.length} personagem${personagensFiltrados.length === 1 ? "" : "s"}`;
    elements.list.innerHTML = "";

    if (personagensFiltrados.length === 0) {
        elements.list.innerHTML = '<div class="empty-list">Nenhum personagem encontrado.</div>';
        return;
    }

    personagensFiltrados.forEach((personagem) => {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "line-item" + (state.personagemSelecionado && state.personagemSelecionado.idmh === personagem.idmh ? " selected" : "");
        item.innerHTML = `
            <span class="line-item-name">${personagem.nome}</span>
            <span class="line-item-details">Cadastro de personagem</span>
        `;
        item.addEventListener("click", () => selecionarPersonagem(personagem));
        elements.list.appendChild(item);
    });
}

function selecionarPersonagem(personagem) {
    state.personagemSelecionado = personagem;
    elements.id.value = personagem.idmh;
    elements.nome.value = personagem.nome || "";
    elements.formTitle.textContent = "Editar personagem";
    elements.formSubtitle.textContent = "Atualize as informações do personagem.";
    elements.deleteButton.style.display = "inline-flex";
    renderizarPersonagens(elements.search.value);
}

function novoPersonagem() {
    state.personagemSelecionado = null;
    elements.form.reset();
    elements.id.value = "";
    elements.formTitle.textContent = "Novo personagem";
    elements.formSubtitle.textContent = "Preencha os dados do personagem.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
}

async function salvarPersonagem(evento) {
    evento.preventDefault();

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        nome: elements.nome.value.trim()
    };

    try {
        const resposta = await fetch("/crud/personagem/api/salvar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao salvar o personagem.");
        }

        mostrarMensagem("Personagem salvo com sucesso.", "success");
        await carregarPersonagens();
        const selecionado = resultado.personagem;
        const item = state.personagens.find((personagem) => personagem.idmh === selecionado.idmh);
        if (item) selecionarPersonagem(item);
        else novoPersonagem();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao salvar o personagem.", "error");
    }
}

async function excluirPersonagemAtual() {
    if (!elements.id.value) return;

    const idmh = Number(elements.id.value);
    try {
        const resposta = await fetch(`/crud/personagem/api/${idmh}`, { method: "DELETE" });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao excluir o personagem.");
        }

        mostrarMensagem("Personagem excluído com sucesso.", "success");
        novoPersonagem();
        await carregarPersonagens();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao excluir o personagem.", "error");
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
