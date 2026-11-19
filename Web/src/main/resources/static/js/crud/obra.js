const state = { obras: [], obraSelecionada: null };

const elements = {
    form: document.getElementById("work-form"),
    id: document.getElementById("work-id"),
    titulo: document.getElementById("work-title"),
    ano: document.getElementById("work-year"),
    search: document.getElementById("work-search"),
    list: document.getElementById("works-list"),
    count: document.getElementById("work-count"),
    formTitle: document.getElementById("form-title"),
    formSubtitle: document.getElementById("form-subtitle"),
    formMessage: document.getElementById("form-message"),
    newButton: document.getElementById("new-work-button"),
    cancelButton: document.getElementById("cancel-button"),
    deleteButton: document.getElementById("delete-button")
};

document.addEventListener("DOMContentLoaded", () => {
    carregarObras();
    prepararEventos();
});

function prepararEventos() {
    elements.form.addEventListener("submit", salvarObra);
    elements.newButton.addEventListener("click", novaObra);
    elements.cancelButton.addEventListener("click", novaObra);
    elements.deleteButton.addEventListener("click", excluirObraAtual);
    elements.search.addEventListener("input", () => renderizarObras(elements.search.value));
}

async function carregarObras() {
    try {
        const resposta = await fetch("/crud/obra/api/obras");
        if (!resposta.ok) throw new Error("Erro ao carregar obras");
        state.obras = await resposta.json();
        renderizarObras();
    } catch (erro) {
        console.error(erro);
        elements.list.innerHTML = '<div class="empty-list">Não foi possível carregar as obras.</div>';
        mostrarMensagem("Não foi possível carregar as obras.", "error");
    }
}

function renderizarObras(filtro = "") {
    const termo = filtro.trim().toLowerCase();
    const obrasFiltradas = state.obras.filter((obra) =>
        (obra.titulo || "").toLowerCase().includes(termo)
    );

    elements.count.textContent = `${obrasFiltradas.length} obra${obrasFiltradas.length === 1 ? "" : "s"}`;
    elements.list.innerHTML = "";

    if (obrasFiltradas.length === 0) {
        elements.list.innerHTML = '<div class="empty-list">Nenhuma obra encontrada.</div>';
        return;
    }

    obrasFiltradas.forEach((obra) => {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "line-item" + (state.obraSelecionada && state.obraSelecionada.idmh === obra.idmh ? " selected" : "");
        item.innerHTML = `
            <span class="line-item-name">${obra.titulo}</span>
            <span class="line-item-details">${obra.ano}</span>
        `;
        item.addEventListener("click", () => selecionarObra(obra));
        elements.list.appendChild(item);
    });
}

function selecionarObra(obra) {
    state.obraSelecionada = obra;
    elements.id.value = obra.idmh;
    elements.titulo.value = obra.titulo || "";
    elements.ano.value = obra.ano || "";
    elements.formTitle.textContent = "Editar obra";
    elements.formSubtitle.textContent = "Atualize as informações da obra.";
    elements.deleteButton.style.display = "inline-flex";
    renderizarObras(elements.search.value);
}

function novaObra() {
    state.obraSelecionada = null;
    elements.form.reset();
    elements.id.value = "";
    elements.formTitle.textContent = "Nova obra";
    elements.formSubtitle.textContent = "Preencha os dados da obra.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
}

async function salvarObra(evento) {
    evento.preventDefault();

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        titulo: elements.titulo.value.trim(),
        ano: Number(elements.ano.value)
    };

    try {
        const resposta = await fetch("/crud/obra/api/salvar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao salvar a obra.");
        }

        mostrarMensagem("Obra salva com sucesso.", "success");
        await carregarObras();
        const selecionada = resultado.obra;
        const item = state.obras.find((obra) => obra.idmh === selecionada.idmh);
        if (item) selecionarObra(item);
        else novaObra();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao salvar a obra.", "error");
    }
}

async function excluirObraAtual() {
    if (!elements.id.value) return;

    const idmh = Number(elements.id.value);
    try {
        const resposta = await fetch(`/crud/obra/api/${idmh}`, { method: "DELETE" });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao excluir a obra.");
        }

        mostrarMensagem("Obra excluída com sucesso.", "success");
        novaObra();
        await carregarObras();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao excluir a obra.", "error");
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
