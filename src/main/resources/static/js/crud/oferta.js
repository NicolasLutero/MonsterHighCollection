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
    variacao: document.getElementById("offer-variation"),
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
    bonecasSelecionadasList: document.getElementById("offer-bonecas-selecionadas"),
    acessoriosSelecionadosList: document.getElementById("offer-acessorios-selecionados"),
    bonecasSearch: document.getElementById("offer-bonecas-search"),
    acessoriosSearch: document.getElementById("offer-acessorios-search"),
    analyzeButton: document.getElementById("analyze-offer-button"),
    analysisPanel: document.getElementById("offer-analysis-panel"),
    closeAnalysisButton: document.getElementById("close-analysis-button"),
    analysisDate: document.getElementById("analysis-date"),
    analysisOfferValue: document.getElementById("analysis-offer-value"),
    analysisPredictedValue: document.getElementById("analysis-predicted-value"),
    analysisDifference: document.getElementById("analysis-difference"),
    analysisDifferencePercent: document.getElementById("analysis-difference-percent"),
    analysisDifferenceCard: document.getElementById("analysis-difference-card"),
    analysisItems: document.getElementById("analysis-items"),
    analysisEmpty: document.getElementById("analysis-empty"),
    analyzeImpactButton: document.getElementById("analyze-impact-button"),
    impactStatus: document.getElementById("impact-status"),
    impactResults: document.getElementById("impact-results"),
    impactDolls: document.getElementById("impact-dolls"),
    impactAccessories: document.getElementById("impact-accessories"),
    impactOffers: document.getElementById("impact-offers"),
    impactDollsEmpty: document.getElementById("impact-dolls-empty"),
    impactAccessoriesEmpty: document.getElementById("impact-accessories-empty"),
    impactOffersEmpty: document.getElementById("impact-offers-empty"),
    navbar: document.querySelector(".navbar"),
    page: document.querySelector(".crud-page")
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
    elements.bonecasSearch.addEventListener("input", () => renderizarItensDisponiveis("boneca", elements.bonecasSearch.value));
    elements.acessoriosSearch.addEventListener("input", () => renderizarItensDisponiveis("acessorio", elements.acessoriosSearch.value));
    elements.analyzeButton.addEventListener("click", analisarOfertaSelecionada);
    elements.analyzeImpactButton.addEventListener("click", analisarImpactoOferta);
    elements.closeAnalysisButton.addEventListener("click", fecharPainelAnalise);
}

async function carregarBonecas() {
    try {
        const resposta = await fetch("/crud/oferta/api/bonecas");
        if (!resposta.ok) throw new Error("Erro ao carregar bonecas.");
        state.bonecas = await resposta.json();
        renderizarItensDisponiveis("boneca", elements.bonecasSearch.value);
        renderizarInstancias("boneca");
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
        renderizarItensDisponiveis("acessorio", elements.acessoriosSearch.value);
        renderizarInstancias("acessorio");
        atualizarValorPrevisto();
    } catch (erro) {
        console.error(erro);
        elements.acessoriosList.innerHTML = '<div class="empty-list">Não foi possível carregar os acessórios.</div>';
        mostrarMensagem(erro.message, "error");
    }
}

function renderizarItensDisponiveis(tipo, filtro = "") {
    const catalogo = tipo === "boneca" ? state.bonecas : state.acessorios;
    const lista = tipo === "boneca" ? elements.bonecasList : elements.acessoriosList;
    lista.replaceChildren();
    const termo = filtro.trim().toLowerCase();
    const filtrados = catalogo.filter((item) => (item.nome || "").toLowerCase().includes(termo));
    filtrados.forEach((itemCatalogo) => {
        const item = document.createElement("div");
        item.className = "checkbox-item";
        const nome = document.createElement("span");
        nome.textContent = itemCatalogo.nome;
        const valor = document.createElement("span");
        valor.className = "checkbox-item-value";
        valor.textContent = formatarMoeda(itemCatalogo.valor_estimado);
        const adicionar = document.createElement("button");
        adicionar.type = "button";
        adicionar.className = "add-item-button";
        adicionar.textContent = "Adicionar";
        adicionar.setAttribute("aria-label", `Adicionar ${itemCatalogo.nome} à oferta`);
        adicionar.addEventListener("click", () => adicionarInstancia(tipo, Number(itemCatalogo.idmh)));
        item.append(nome, valor, adicionar);
        lista.appendChild(item);
    });

    if (filtrados.length === 0) {
        lista.innerHTML = `<div class="empty-list">${tipo === "boneca" ? "Nenhuma boneca encontrada." : "Nenhum acessório encontrado."}</div>`;
    }
}

function adicionarInstancia(tipo, idmh) {
    const selecao = tipo === "boneca" ? state.bonecasSelecionadas : state.acessoriosSelecionados;
    selecao.push({ idmh, conservacao: 1 });
    renderizarInstancias(tipo);
    invalidarEstimativa();
    atualizarValorPrevisto();
}

function renderizarInstancias(tipo) {
    const selecao = tipo === "boneca" ? state.bonecasSelecionadas : state.acessoriosSelecionados;
    const catalogo = tipo === "boneca" ? state.bonecas : state.acessorios;
    const lista = tipo === "boneca" ? elements.bonecasSelecionadasList : elements.acessoriosSelecionadosList;
    lista.replaceChildren();

    selecao.forEach((instancia, index) => {
        const itemCatalogo = catalogo.find((item) => Number(item.idmh) === Number(instancia.idmh));
        if (!itemCatalogo) return;

        const item = document.createElement("div");
        item.className = "selected-item";
        const nome = document.createElement("span");
        nome.className = "selected-item-name";
        nome.textContent = itemCatalogo.nome;

        const label = document.createElement("label");
        label.className = "conservation-field";
        label.textContent = " Conservação (0 a 1)";
        const conservacao = document.createElement("input");
        conservacao.type = "number";
        conservacao.min = "0";
        conservacao.max = "1";
        conservacao.step = "any";
        conservacao.required = true;
        conservacao.value = String(instancia.conservacao ?? 1);
        conservacao.setAttribute("aria-label", `Conservação de ${itemCatalogo.nome}`);
        conservacao.addEventListener("input", () => {
            instancia.conservacao = conservacao.value === "" ? null : Number(conservacao.value);
            invalidarEstimativa();
            atualizarValorPrevisto();
        });
        label.appendChild(conservacao);

        const remover = document.createElement("button");
        remover.type = "button";
        remover.className = "remove-item-button";
        remover.textContent = "Remover";
        remover.setAttribute("aria-label", `Remover ${itemCatalogo.nome} da oferta`);
        remover.addEventListener("click", () => {
            selecao.splice(index, 1);
            renderizarInstancias(tipo);
            invalidarEstimativa();
            atualizarValorPrevisto();
        });

        item.append(nome, label, remover);
        lista.appendChild(item);
    });

    if (selecao.length === 0) {
        lista.innerHTML = '<div class="empty-list">Nenhuma unidade adicionada.</div>';
    }
}

function atualizarValorPrevisto() {
    atualizarVariacao();
}

function invalidarEstimativa() {
    elements.valorPrevisto.value = "";
}

function atualizarVariacao() {
    const selecoes = [
        ...state.bonecasSelecionadas.map((instancia) => ({
            instancia,
            item: state.bonecas.find((boneca) => Number(boneca.idmh) === Number(instancia.idmh))
        })),
        ...state.acessoriosSelecionados.map((instancia) => ({
            instancia,
            item: state.acessorios.find((acessorio) => Number(acessorio.idmh) === Number(instancia.idmh))
        }))
    ];

    if (selecoes.length === 0) {
        elements.variacao.value = formatarVariacao(0);
        return;
    }

    if (selecoes.some(({ item }) =>
        item?.variacao_7_dias == null || !Number.isFinite(Number(item.variacao_7_dias)))) {
        elements.variacao.value = "Indisponível";
        return;
    }

    const variacao = selecoes.reduce((total, { instancia, item }) =>
        total + Number(item.variacao_7_dias) * Number(instancia.conservacao || 0), 0);
    elements.variacao.value = formatarVariacao(Math.round(variacao * 100) / 100);
}

function formatarMoeda(valor) {
    return Number(valor || 0).toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });
}

function formatarVariacao(valor) {
    const valorFormatado = formatarMoeda(valor);
    return Number(valor) > 0 ? `+${valorFormatado}` : valorFormatado;
}

function analisarOfertaSelecionada() {
    if (!elements.form.reportValidity()) {
        return;
    }
    limparResultadoImpacto();

    const itens = [
        ...state.bonecasSelecionadas.map((instancia) => {
            const boneca = state.bonecas.find((item) => Number(item.idmh) === Number(instancia.idmh));
            const valorIntacto = Number(boneca?.valor_estimado || 0);
            const valor = valorIntacto * Number(instancia.conservacao);
            return { nome: boneca?.nome || "Boneca", conservacao: Number(instancia.conservacao), valorIntacto, valor, desgaste: valorIntacto - valor };
        }),
        ...state.acessoriosSelecionados.map((instancia) => {
            const acessorio = state.acessorios.find((item) => Number(item.idmh) === Number(instancia.idmh));
            const valorIntacto = Number(acessorio?.valor_estimado || 0);
            const valor = valorIntacto * Number(instancia.conservacao);
            return { nome: acessorio?.nome || "Acessório", conservacao: Number(instancia.conservacao), valorIntacto, valor, desgaste: valorIntacto - valor };
        })
    ];

    const valorOfertado = Number(elements.valor.value);
    const valorEstimado = itens.reduce((total, item) => total + item.valor, 0);
    const diferenca = Math.round((valorOfertado - valorEstimado) * 100) / 100;
    const percentual = valorEstimado > 0 ? (diferenca / valorEstimado) * 100 : null;

    elements.analysisDate.textContent = `Data da oferta: ${formatarData(elements.data.value)}`;
    elements.analysisOfferValue.textContent = formatarMoeda(valorOfertado);
    elements.analysisPredictedValue.textContent = formatarMoeda(valorEstimado);
    elements.analysisDifference.textContent = `${diferenca > 0 ? "+" : ""}${formatarMoeda(diferenca)}`;
    elements.analysisDifferencePercent.textContent = percentual === null
        ? "Percentual indisponível: os itens não têm valor estimado positivo."
        : `${percentual > 0 ? "+" : ""}${percentual.toFixed(2).replace(".", ",")}% em relação ao valor estimado`;
    elements.analysisDifferenceCard.classList.toggle("above", diferenca > 0);
    elements.analysisDifferenceCard.classList.toggle("below", diferenca < 0);
    renderizarItensAnalise(itens, valorOfertado, valorEstimado);
    elements.analysisPanel.hidden = false;
    elements.analysisPanel.setAttribute("aria-hidden", "false");
    elements.navbar.inert = true;
    elements.page.inert = true;
    document.body.classList.add("analysis-open");
    elements.closeAnalysisButton.focus();
}

async function analisarImpactoOferta() {
    if (!elements.form.reportValidity()) return;

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        valor: Number(elements.valor.value),
        data: elements.data.value,
        bonecas: state.bonecasSelecionadas.map(({ idmh, conservacao }) => ({ idmh, conservacao })),
        acessorios: state.acessoriosSelecionados.map(({ idmh, conservacao }) => ({ idmh, conservacao }))
    };

    elements.analyzeImpactButton.disabled = true;
    elements.analyzeImpactButton.textContent = "Analisando influência...";
    elements.impactStatus.hidden = false;
    elements.impactStatus.textContent = "Enviando as ofertas ao estimador. Nenhum dado será salvo.";
    elements.impactStatus.className = "impact-status";
    elements.impactResults.hidden = true;

    try {
        const resposta = await fetch("/crud/oferta/api/impacto", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const resultado = await resposta.json();
        if (!resposta.ok) {
            throw new Error(resultado.erro || "Não foi possível analisar a influência da oferta.");
        }

        renderizarGrupoImpacto(resultado.bonecas, elements.impactDolls, elements.impactDollsEmpty);
        renderizarGrupoImpacto(resultado.acessorios, elements.impactAccessories, elements.impactAccessoriesEmpty);
        renderizarGrupoImpacto(resultado.ofertas, elements.impactOffers, elements.impactOffersEmpty);
        elements.impactResults.hidden = false;
        const quantidade = (resultado.bonecas?.length || 0)
            + (resultado.acessorios?.length || 0)
            + (resultado.ofertas?.length || 0);
        elements.impactStatus.textContent = quantidade === 0
            ? "Nenhuma boneca, acessório ou oferta variou pelo menos 1%."
            : `${quantidade} boneca(s), acessório(s) ou oferta(s) variaram pelo menos 1%.`;
        elements.impactStatus.className = "impact-status success";
    } catch (erro) {
        console.error(erro);
        elements.impactStatus.textContent = erro.message || "Não foi possível analisar a influência da oferta.";
        elements.impactStatus.className = "impact-status error";
    } finally {
        elements.analyzeImpactButton.disabled = false;
        elements.analyzeImpactButton.textContent = "Ver influência desta oferta";
    }
}

function renderizarGrupoImpacto(itens, corpo, mensagemVazia) {
    corpo.replaceChildren();
    const linhas = Array.isArray(itens) ? itens : [];
    mensagemVazia.hidden = linhas.length > 0;
    mensagemVazia.textContent = linhas.length > 0
        ? ""
        : "Nenhuma alteração de pelo menos 1%.";

    linhas.forEach((impacto) => {
        const linha = document.createElement("tr");
        linha.className = impacto.direcao === "subiu" ? "impact-up"
            : impacto.direcao === "desceu" ? "impact-down" : "";
        const nome = document.createElement("td");
        nome.textContent = impacto.nome || "Item";
        const data = document.createElement("td");
        data.textContent = impacto.data ? formatarData(impacto.data) : "—";
        const itemMaisCaro = document.createElement("td");
        itemMaisCaro.textContent = impacto.item_mais_caro
            ? `${impacto.item_mais_caro.nome} (${formatarMoeda(impacto.item_mais_caro.valor_estimado)})`
            : "—";
        const anterior = document.createElement("td");
        anterior.textContent = formatarMoeda(impacto.valor_anterior);
        const novo = document.createElement("td");
        novo.textContent = formatarMoeda(impacto.valor_novo);
        const variacao = document.createElement("td");
        const percentual = impacto.variacao_percentual == null
            ? "percentual indisponível (base zero)"
            : `${Number(impacto.variacao_percentual) > 0 ? "+" : ""}${Number(impacto.variacao_percentual).toFixed(2).replace(".", ",")}%`;
        variacao.textContent = `${impacto.variacao_absoluta > 0 ? "+" : ""}${formatarMoeda(impacto.variacao_absoluta)} (${percentual})`;
        if (corpo === elements.impactOffers) {
            linha.append(nome, data, itemMaisCaro, anterior, novo, variacao);
        } else {
            linha.append(nome, anterior, novo, variacao);
        }
        corpo.appendChild(linha);
    });
}

function limparResultadoImpacto() {
    elements.impactStatus.hidden = true;
    elements.impactStatus.textContent = "";
    elements.impactResults.hidden = true;
    elements.impactDolls.replaceChildren();
    elements.impactAccessories.replaceChildren();
    elements.impactOffers.replaceChildren();
}

function renderizarItensAnalise(itens, valorOfertado, valorEstimado) {
    elements.analysisItems.replaceChildren();
    elements.analysisEmpty.hidden = itens.length > 0;
    elements.analysisEmpty.textContent = itens.length === 0
        ? "Esta oferta não possui itens associados."
        : "";

    if (itens.length === 0) {
        elements.analysisItems.closest(".analysis-table-container").hidden = true;
        return;
    }

    elements.analysisItems.closest(".analysis-table-container").hidden = false;
    let valorDistribuido = 0;

    itens.forEach((item, index) => {
        const parcela = valorEstimado > 0
            ? index === itens.length - 1
                ? Math.round((valorOfertado - valorDistribuido) * 100) / 100
                : Math.round((valorOfertado * item.valor / valorEstimado) * 100) / 100
            : null;
        if (parcela !== null) {
            valorDistribuido += parcela;
        }

        const row = document.createElement("tr");
        const nome = document.createElement("td");
        nome.textContent = item.nome;
        const conservacao = document.createElement("td");
        conservacao.textContent = Number(item.conservacao).toString();
        const intacto = document.createElement("td");
        intacto.textContent = formatarMoeda(item.valorIntacto);
        const estimado = document.createElement("td");
        estimado.textContent = formatarMoeda(item.valor);
        const desgaste = document.createElement("td");
        desgaste.textContent = formatarMoeda(item.desgaste);
        const parcelaCell = document.createElement("td");
        parcelaCell.textContent = parcela === null
            ? "Indisponível (sem estimativa)"
            : formatarMoeda(parcela);
        row.append(nome, conservacao, intacto, estimado, desgaste, parcelaCell);
        elements.analysisItems.appendChild(row);
    });
}

function formatarData(data) {
    if (!data) return "Data não informada";
    const [ano, mes, dia] = data.split("-");
    return `${dia}/${mes}/${ano}`;
}

function fecharPainelAnalise() {
    elements.analysisPanel.hidden = true;
    elements.analysisPanel.setAttribute("aria-hidden", "true");
    elements.navbar.inert = false;
    elements.page.inert = false;
    document.body.classList.remove("analysis-open");
    elements.analyzeButton.focus();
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
        const variacao = oferta.variacao_7_dias == null
            ? "indisponível"
            : `${Number(oferta.variacao_7_dias) > 0 ? "+" : ""}${Number(oferta.variacao_7_dias).toLocaleString("pt-BR", { style: "currency", currency: "BRL" })}`;
        item.innerHTML = `
            <span class="line-item-name">${valor}</span>
            <span class="line-item-details">${oferta.data} · Estimado: ${valorPrevisto} · Variação (7 dias): ${variacao} · ${Array.isArray(oferta.bonecas) ? oferta.bonecas.length : 0} bonecas · ${Array.isArray(oferta.acessorios) ? oferta.acessorios.length : 0} acessórios</span>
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
    state.bonecasSelecionadas = Array.isArray(oferta.bonecas)
        ? oferta.bonecas.map((item) => typeof item === "object"
            ? { idmh: Number(item.idmh), conservacao: Number(item.conservacao) }
            : { idmh: Number(item), conservacao: 1 })
        : [];
    state.acessoriosSelecionados = Array.isArray(oferta.acessorios)
        ? oferta.acessorios.map((item) => typeof item === "object"
            ? { idmh: Number(item.idmh), conservacao: Number(item.conservacao) }
            : { idmh: Number(item), conservacao: 1 })
        : [];
    elements.valorPrevisto.value = oferta.valor_previsto == null
        ? ""
        : Number(oferta.valor_previsto).toFixed(2);
    renderizarItensDisponiveis("boneca", elements.bonecasSearch.value);
    renderizarItensDisponiveis("acessorio", elements.acessoriosSearch.value);
    renderizarInstancias("boneca");
    renderizarInstancias("acessorio");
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
    elements.valorPrevisto.value = "";
    renderizarItensDisponiveis("boneca", elements.bonecasSearch.value);
    renderizarItensDisponiveis("acessorio", elements.acessoriosSearch.value);
    renderizarInstancias("boneca");
    renderizarInstancias("acessorio");
    atualizarValorPrevisto();
    elements.formTitle.textContent = "Nova oferta";
    elements.formSubtitle.textContent = "Preencha os dados da oferta.";
    elements.deleteButton.style.display = "none";
    limparMensagem();
}

async function salvarOferta(evento) {
    evento.preventDefault();
    if (!elements.form.reportValidity()) return;

    const payload = {
        idmh: elements.id.value ? Number(elements.id.value) : null,
        valor: Number(elements.valor.value),
        data: elements.data.value,
        bonecas: state.bonecasSelecionadas.map((item) => ({
            idmh: Number(item.idmh),
            conservacao: item.conservacao
        })),
        acessorios: state.acessoriosSelecionados.map((item) => ({
            idmh: Number(item.idmh),
            conservacao: item.conservacao
        }))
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
