const state = {
    bonecas: [],
    colecoes: [],
    personagens: [],
    bonecaSelecionada: null,
    colecaoSelecionada: null,
    personagemSelecionado: null
};

const elements = {};

document.addEventListener("DOMContentLoaded", inicializar);

function inicializar() {
    Object.assign(elements, {
        dollForm: document.getElementById("doll-form"),
        dollId: document.getElementById("doll-id"),
        dollName: document.getElementById("doll-name"),
        dollSearch: document.getElementById("doll-search"),
        dollsList: document.getElementById("dolls-list"),
        dollCount: document.getElementById("doll-count"),
        newDollButton: document.getElementById("new-doll-button"),
        cancelButton: document.getElementById("cancel-button"),
        deleteButton: document.getElementById("delete-button"),
        formTitle: document.getElementById("form-title"),
        formSubtitle: document.getElementById("form-subtitle"),
        formMessage: document.getElementById("form-message"),
        collectionSelect: document.getElementById("collection-select"),
        selectedCollectionCount: document.getElementById("selected-collection-count"),
        characterSelect: document.getElementById("character-select"),
        selectedCharacterCount: document.getElementById("selected-character-count")
    });

    elements.dollForm.addEventListener("submit", salvarBoneca);
    elements.newDollButton.addEventListener("click", novaBoneca);
    elements.cancelButton.addEventListener("click", novaBoneca);
    elements.deleteButton.addEventListener("click", excluirBoneca);
    elements.deleteButton.style.display = "none";
    elements.dollSearch.addEventListener("input", () => renderizarBonecas(elements.dollSearch.value));
    elements.collectionSelect.addEventListener("change", () => {
        state.colecaoSelecionada = elements.collectionSelect.value
            ? Number(elements.collectionSelect.value)
            : null;
        elements.selectedCollectionCount.textContent = state.colecaoSelecionada === null
            ? "0 selecionadas"
            : "1 selecionada";
        limparMensagem();
    });
    elements.characterSelect.addEventListener("change", () => {
        state.personagemSelecionado = elements.characterSelect.value
            ? Number(elements.characterSelect.value)
            : null;
        elements.selectedCharacterCount.textContent = state.personagemSelecionado === null
            ? "0 selecionadas"
            : "1 selecionada";
        limparMensagem();
    });

    carregarDados();
}

async function carregarDados() {
    await Promise.all([
        carregarColecoes(),
        carregarPersonagens(),
        carregarBonecas()
    ]);
}

async function carregarColecoes() {
    try {
        const resposta = await fetch("/crud/boneca/api/colecoes");
        if (!resposta.ok) throw new Error("Erro ao carregar coleções.");
        state.colecoes = await resposta.json();
        renderizarColecoes();
    } catch (erro) {
        console.error(erro);
        elements.collectionSelect.innerHTML = '<option value="">Não foi possível carregar as coleções</option>';
        mostrarMensagem(erro.message, "error");
    }
}

function renderizarColecoes() {
    const selecionada = state.colecaoSelecionada;
    elements.collectionSelect.innerHTML = '<option value="">Selecione uma coleção</option>';

    state.colecoes.forEach((colecao) => {
        const option = document.createElement("option");
        option.value = colecao.idmh;
        option.textContent = `${colecao.nome} · Geração ${colecao.geracao} · ${colecao.ano}`;
        option.selected = Number(selecionada) === Number(colecao.idmh);
        elements.collectionSelect.appendChild(option);
    });
}

async function carregarPersonagens() {
    try {
        const resposta = await fetch("/crud/boneca/api/personagens");
        if (!resposta.ok) throw new Error("Erro ao carregar personagens.");
        state.personagens = await resposta.json();
        renderizarPersonagens();
    } catch (erro) {
        console.error(erro);
        elements.characterSelect.innerHTML = '<option value="">Não foi possível carregar os personagens</option>';
        mostrarMensagem(erro.message, "error");
    }
}

function renderizarPersonagens() {
    const selecionado = state.personagemSelecionado;
    elements.characterSelect.innerHTML = '<option value="">Selecione um personagem</option>';

    state.personagens.forEach((personagem) => {
        const option = document.createElement("option");
        option.value = personagem.idmh;
        option.textContent = personagem.nome;
        option.selected = Number(selecionado) === Number(personagem.idmh);
        elements.characterSelect.appendChild(option);
    });
}

async function carregarBonecas() {
    try {
        const resposta = await fetch("/crud/boneca/api/bonecas");
        if (!resposta.ok) throw new Error("Erro ao carregar bonecas.");
        state.bonecas = await resposta.json();
        renderizarBonecas(elements.dollSearch.value);
    } catch (erro) {
        console.error(erro);
        elements.dollsList.innerHTML = '<div class="empty-list">Não foi possível carregar as bonecas.</div>';
        mostrarMensagem(erro.message, "error");
    }
}

function renderizarBonecas(filtro = "") {
    const texto = filtro.trim().toLowerCase();
    const bonecasFiltradas = state.bonecas.filter((boneca) =>
        (boneca.nome || "").toLowerCase().includes(texto)
    );

    elements.dollCount.textContent = `${bonecasFiltradas.length} boneca${bonecasFiltradas.length === 1 ? "" : "s"}`;
    elements.dollsList.innerHTML = "";

    if (bonecasFiltradas.length === 0) {
        elements.dollsList.innerHTML = '<div class="empty-list">Nenhuma boneca encontrada.</div>';
        return;
    }

    bonecasFiltradas.forEach((boneca) => {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "line-item" + (state.bonecaSelecionada?.idmh === boneca.idmh ? " selected" : "");

        const colecaoNome = boneca.colecao?.nome || "Coleção não encontrada";
        const personagens = Array.isArray(boneca.personagens) && boneca.personagens.length > 0
            ? boneca.personagens.map((personagem) => personagem.nome ?? personagem).join(", ")
            : "Sem personagem";
        const valorEstimado = boneca.valor_estimado == null
            ? "Valor estimado indisponível"
            : `Estimado: ${formatarMoeda(boneca.valor_estimado)}`;
        const variacao = boneca.variacao_7_dias == null
            ? "Variação (7 dias): indisponível"
            : `Variação (7 dias): ${formatarVariacao(boneca.variacao_7_dias)}`;

        const nome = document.createElement("span");
        nome.className = "line-item-name";
        nome.textContent = boneca.nome;
        const detalhes = document.createElement("span");
        detalhes.className = "line-item-details";
        detalhes.textContent = `${colecaoNome} · ${personagens} · ${valorEstimado} · ${variacao}`;
        item.append(nome, detalhes);
        item.addEventListener("click", () => selecionarBoneca(boneca));
        elements.dollsList.appendChild(item);
    });
}

function formatarMoeda(valor) {
    return Number(valor).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function formatarVariacao(valor) {
    const sinal = Number(valor) > 0 ? "+" : "";
    return `${sinal}${formatarMoeda(valor)}`;
}

function selecionarBoneca(boneca, limparAviso = true) {
    state.bonecaSelecionada = boneca;
    elements.dollId.value = boneca.idmh;
    elements.dollName.value = boneca.nome;

    state.colecaoSelecionada = boneca.colecao?.idmh ?? null;
    elements.collectionSelect.value = state.colecaoSelecionada === null ? "" : String(state.colecaoSelecionada);
    elements.selectedCollectionCount.textContent = state.colecaoSelecionada === null
        ? "0 selecionadas"
        : "1 selecionada";

    const personagem = Array.isArray(boneca.personagens) ? boneca.personagens[0] : null;
    state.personagemSelecionado = personagem?.idmh ?? null;
    elements.characterSelect.value = state.personagemSelecionado === null ? "" : String(state.personagemSelecionado);
    elements.selectedCharacterCount.textContent = state.personagemSelecionado === null
        ? "0 selecionadas"
        : "1 selecionada";

    elements.formTitle.textContent = "Editar boneca";
    elements.formSubtitle.textContent = `Alterando a boneca #${boneca.idmh}`;
    elements.deleteButton.style.display = "inline-flex";
    if (limparAviso) {
        limparMensagem();
    }
    renderizarBonecas(elements.dollSearch.value);
}

function novaBoneca() {
    state.bonecaSelecionada = null;
    state.colecaoSelecionada = null;
    state.personagemSelecionado = null;
    elements.dollForm.reset();
    elements.dollId.value = "";
    elements.collectionSelect.value = "";
    elements.characterSelect.value = "";
    elements.selectedCollectionCount.textContent = "0 selecionadas";
    elements.selectedCharacterCount.textContent = "0 selecionadas";
    elements.formTitle.textContent = "Nova boneca";
    elements.formSubtitle.textContent = "Preencha os dados da boneca.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
    renderizarBonecas(elements.dollSearch.value);
    elements.dollName.focus();
}

async function salvarBoneca(evento) {
    evento.preventDefault();

    if (state.colecaoSelecionada === null) {
        mostrarMensagem("Selecione uma coleção para a boneca.", "error");
        return;
    }

    if (state.personagemSelecionado === null) {
        mostrarMensagem("Selecione um personagem para a boneca.", "error");
        return;
    }

    const dados = {
        idmh: elements.dollId.value ? Number(elements.dollId.value) : null,
        nome: elements.dollName.value.trim(),
        colecao: state.colecaoSelecionada,
        personagem: state.personagemSelecionado
    };

    if (!dados.nome) {
        mostrarMensagem("Informe o nome da boneca.", "error");
        return;
    }

    try {
        const resposta = await fetch("/crud/boneca/api/salvar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dados)
        });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao salvar a boneca.");
        }

        mostrarMensagem(
            dados.idmh ? "Boneca atualizada com sucesso." : "Boneca criada com sucesso.",
            "success"
        );
        await carregarBonecas();

        const bonecaSalva = state.bonecas.find((boneca) => boneca.idmh === resultado.boneca?.idmh);
        if (bonecaSalva) selecionarBoneca(bonecaSalva, false);
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao salvar a boneca.", "error");
    }
}

async function excluirBoneca() {
    if (!state.bonecaSelecionada?.idmh) {
        mostrarMensagem("Selecione uma boneca para excluir.", "error");
        return;
    }

    if (!window.confirm(`Deseja realmente excluir a boneca "${state.bonecaSelecionada.nome}"?`)) {
        return;
    }

    try {
        const resposta = await fetch(`/crud/boneca/api/${state.bonecaSelecionada.idmh}`, {
            method: "DELETE"
        });
        const resultado = await resposta.json();
        if (!resposta.ok || !resultado.sucesso) {
            throw new Error(resultado.erro || "Erro ao excluir a boneca.");
        }

        novaBoneca();
        mostrarMensagem("Boneca excluída com sucesso.", "success");
        await carregarBonecas();
    } catch (erro) {
        console.error(erro);
        mostrarMensagem(erro.message || "Erro ao excluir a boneca.", "error");
    }
}

function mostrarMensagem(texto, tipo) {
    elements.formMessage.className = `form-message ${tipo || ""}`.trim();
    elements.formMessage.textContent = texto;
}

function limparMensagem() {
    elements.formMessage.className = "form-message";
    elements.formMessage.textContent = "";
}
