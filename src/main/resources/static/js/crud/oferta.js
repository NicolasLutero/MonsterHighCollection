const state = {
    ofertas: [],
    bonecas: [],
    acessorios: [],
    ofertaSelecionada: null,
    bonecasSelecionadas: [],
    acessoriosSelecionados: []
};

const elements = {
    form: document.getElementById("offer-form"),
    id: document.getElementById("offer-id"),
    valor: document.getElementById("offer-value"),
    valorPrevisto: document.getElementById("offer-value-predicted"),
    data: document.getElementById("offer-date"),
    search: document.getElementById("offer-search"),
    list: document.getElementById("offers-list"),
    count: document.getElementById("offer-count"),
    formTitle: document.getElementById("form-title"),
    formSubtitle: document.getElementById("form-subtitle"),
    formMessage: document.getElementById("form-message"),
    newButton: document.getElementById("new-offer-button"),
    cancelButton: document.getElementById("cancel-button"),
    deleteButton: document.getElementById("delete-button"),
    bonecasList: document.getElementById("offer-bonecas"),
    acessoriosList: document.getElementById("offer-acessorios"),
    bonecasSearch: document.getElementById("offer-bonecas-search"),
    acessoriosSearch: document.getElementById("offer-acessorios-search")
};

document.addEventListener("DOMContentLoaded", () => {
    carregarBonecas();
    carregarAcessorios();
    carregarOfertas();
    prepararEventos();
});

function prepararEventos() {
    elements.form.addEventListener("submit", salvarOferta);
    elements.newButton.addEventListener("click", novaOferta);
    elements.cancelButton.addEventListener("click", novaOferta);
    elements.deleteButton.addEventListener("click", excluirOfertaAtual);
    elements.search.addEventListener("input", () => renderizarOfertas(elements.search.value));
    elements.bonecasSearch.addEventListener("input", () => renderizarCheckboxesBonecas(elements.bonecasSearch.value));
    elements.acessoriosSearch.addEventListener("input", () => renderizarCheckboxesAcessorios(elements.acessoriosSearch.value));
}

async function carregarBonecas() {
    try {
        const resposta = await fetch("/crud/oferta/api/bonecas");
        if (!resposta.ok) throw new Error("Erro ao carregar bonecas.");
        state.bonecas = await resposta.json();
        renderizarCheckboxesBonecas(elements.bonecasSearch.value);
        atualizarValorPrevisto();
    } catch (erro) {
        console.error(erro);
        elements.bonecasList.innerHTML = '<div class="empty-list">Não foi possível carregar as bonecas.</div>';
        mostrarMensagem(erro.message, "error");
    }
}

async function carregarAcessorios() {
    try {
        const resposta = await fetch("/crud/oferta/api/acessorios");
        if (!resposta.ok) throw new Error("Erro ao carregar acessórios.");
        state.acessorios = await resposta.json();
        renderizarCheckboxesAcessorios(elements.acessoriosSearch.value);
        atualizarValorPrevisto();
    } catch (erro) {
        console.error(erro);
        elements.acessoriosList.innerHTML = '<div class="empty-list">Não foi possível carregar os acessórios.</div>';
        mostrarMensagem(erro.message, "error");
    }
}

function renderizarCheckboxesBonecas(filtro = "") {
    elements.bonecasList.innerHTML = "";
    const termo = filtro.trim().toLowerCase();
    const filtradas = state.bonecas.filter((boneca) => (boneca.nome || "").toLowerCase().includes(termo));
    filtradas.forEach((boneca) => {
        const item = document.createElement("label");
        item.className = "checkbox-item";
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.value = boneca.idmh;
        checkbox.checked = state.bonecasSelecionadas.includes(Number(boneca.idmh));
        checkbox.addEventListener("change", () => atualizarSelecao("boneca", Number(boneca.idmh), checkbox.checked));
        const nome = document.createElement("span");
        nome.textContent = boneca.nome;
        const valor = document.createElement("span");
        valor.className = "checkbox-item-value";
        valor.textContent = formatarMoeda(boneca.valor_estimado);
        item.append(checkbox, nome, valor);
        elements.bonecasList.appendChild(item);
    });

    if (filtradas.length === 0) {
        elements.bonecasList.innerHTML = '<div class="empty-list">Nenhuma boneca encontrada.</div>';
    }
}

function renderizarCheckboxesAcessorios(filtro = "") {
    elements.acessoriosList.innerHTML = "";
    const termo = filtro.trim().toLowerCase();
    const filtrados = state.acessorios.filter((acessorio) => (acessorio.nome || "").toLowerCase().includes(termo));
    filtrados.forEach((acessorio) => {
        const item = document.createElement("label");
        item.className = "checkbox-item";
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.value = acessorio.idmh;
        checkbox.checked = state.acessoriosSelecionados.includes(Number(acessorio.idmh));
        checkbox.addEventListener("change", () => atualizarSelecao("acessorio", Number(acessorio.idmh), checkbox.checked));
        const nome = document.createElement("span");
        nome.textContent = acessorio.nome;
        const valor = document.createElement("span");
        valor.className = "checkbox-item-value";
        valor.textContent = formatarMoeda(acessorio.valor_estimado);
        item.append(checkbox, nome, valor);
        elements.acessoriosList.appendChild(item);
    });

    if (filtrados.length === 0) {
        elements.acessoriosList.innerHTML = '<div class="empty-list">Nenhum acessório encontrado.</div>';
    }
}

function atualizarSelecao(tipo, idmh, selecionado) {
    const selecao = tipo === "boneca" ? state.bonecasSelecionadas : state.acessoriosSelecionados;
    if (selecionado && !selecao.includes(idmh)) {
        selecao.push(idmh);
    } else if (!selecionado) {
        const index = selecao.indexOf(idmh);
        if (index >= 0) selecao.splice(index, 1);
    }
    atualizarValorPrevisto();
}

function atualizarValorPrevisto() {
    const valorBonecas = state.bonecas
        .filter((boneca) => state.bonecasSelecionadas.includes(Number(boneca.idmh)))
        .reduce((total, boneca) => total + Number(boneca.valor_estimado || 0), 0);
    const valorAcessorios = state.acessorios
        .filter((acessorio) => state.acessoriosSelecionados.includes(Number(acessorio.idmh)))
        .reduce((total, acessorio) => total + Number(acessorio.valor_estimado || 0), 0);

    elements.valorPrevisto.value = (Math.round((valorBonecas + valorAcessorios) * 100) / 100).toFixed(2);
}

function formatarMoeda(valor) {
    return Number(valor || 0).toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });
}

async function carregarOfertas() {
    try {
        const resposta = await fetch("/crud/oferta/api/ofertas");
        if (!resposta.ok) throw new Error("Erro ao carregar ofertas");
        state.ofertas = await resposta.json();
        renderizarOfertas();
    } catch (erro) {
        console.error(erro);
        elements.list.innerHTML = '<div class="empty-list">Não foi possível carregar as ofertas.</div>';
        mostrarMensagem("Não foi possível carregar as ofertas.", "error");
    }
}

function renderizarOfertas(filtro = "") {
    const termo = filtro.trim().toLowerCase();
    const ofertasFiltradas = state.ofertas.filter((oferta) => {
        const texto = `${oferta.valor ?? ""} ${oferta.data ?? ""}`.toLowerCase();
        return texto.includes(termo);
    });

    elements.count.textContent = `${ofertasFiltradas.length} oferta${ofertasFiltradas.length === 1 ? "" : "s"}`;
    elements.list.innerHTML = "";

    if (ofertasFiltradas.length === 0) {
        elements.list.innerHTML = '<div class="empty-list">Nenhuma oferta encontrada.</div>';
        return;
    }

    ofertasFiltradas.forEach((oferta) => {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "line-item" + (state.ofertaSelecionada && state.ofertaSelecionada.idmh === oferta.idmh ? " selected" : "");
        const valor = Number(oferta.valor ?? 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
        const valorPrevisto = Number(oferta.valor_previsto ?? 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
        item.innerHTML = `
            <span class="line-item-name">${valor}</span>
            <span class="line-item-details">${oferta.data} · Estimado: ${valorPrevisto} · ${Array.isArray(oferta.bonecas) ? oferta.bonecas.length : 0} bonecas · ${Array.isArray(oferta.acessorios) ? oferta.acessorios.length : 0} acessórios</span>
        `;
        item.addEventListener("click", () => selecionarOferta(oferta));
        elements.list.appendChild(item);
    });
}

function selecionarOferta(oferta) {
    state.ofertaSelecionada = oferta;
    elements.id.value = oferta.idmh;
    elements.valor.value = oferta.valor ?? "";
    elements.data.value = oferta.data || "";
    state.bonecasSelecionadas = Array.isArray(oferta.bonecas) ? oferta.bonecas.map(Number) : [];
    state.acessoriosSelecionados = Array.isArray(oferta.acessorios) ? oferta.acessorios.map(Number) : [];
    renderizarCheckboxesBonecas(elements.bonecasSearch.value);
    renderizarCheckboxesAcessorios(elements.acessoriosSearch.value);
    atualizarValorPrevisto();

    elements.formTitle.textContent = "Editar oferta";
    elements.formSubtitle.textContent = "Atualize as informações da oferta.";
    elements.deleteButton.style.display = "inline-flex";
    renderizarOfertas(elements.search.value);
}

function novaOferta() {
    state.ofertaSelecionada = null;
    state.bonecasSelecionadas = [];
    state.acessoriosSelecionados = [];
    elements.form.reset();
    elements.id.value = "";
    renderizarCheckboxesBonecas(elements.bonecasSearch.value);
    renderizarCheckboxesAcessorios(elements.acessoriosSearch.value);
    atualizarValorPrevisto();
    elements.formTitle.textContent = "Nova oferta";
    elements.formSubtitle.textContent = "Preencha os dados da oferta.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
}

async function salvarOferta(evento) {
    evento.preventDefault();

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        valor: Number(elements.valor.value),
        data: elements.data.value,
        bonecas: state.bonecasSelecionadas,
        acessorios: state.acessoriosSelecionados
    };

    try {
        const resposta = await fetch("/crud/oferta/api/salvar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao salvar a oferta.");
        }

        mostrarMensagem("Oferta salva com sucesso.", "success");
        await carregarOfertas();
        const selecionada = resultado.oferta;
        const item = state.ofertas.find((oferta) => oferta.idmh === selecionada.idmh);
        if (item) selecionarOferta(item);
        else novaOferta();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao salvar a oferta.", "error");
    }
}

async function excluirOfertaAtual() {
    if (!elements.id.value) return;

    const idmh = Number(elements.id.value);
    try {
        const resposta = await fetch(`/crud/oferta/api/${idmh}`, { method: "DELETE" });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao excluir a oferta.");
        }

        mostrarMensagem("Oferta excluída com sucesso.", "success");
        novaOferta();
        await carregarOfertas();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao excluir a oferta.", "error");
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
