// ============================================================
// ESTADO DA BUSCA
// ============================================================

const anosSelecionados = new Set();
const obrasSelecionadas = new Set();
const colecoesSelecionadas = new Set();
const personagensSelecionadas = new Set();


// ============================================================
// ELEMENTOS
// ============================================================

const yearsContainer = document.getElementById("years-container");
const worksContainer = document.getElementById("works-container");
const collectionsContainer = document.getElementById("collections-container");
const charactersContainer = document.getElementById("characters-container");
const dollsContainer = document.getElementById("dolls-container");


// ============================================================
// CARREGAMENTO DOS ANOS
// ============================================================

fetch("/consulta/anos")
    .then(response => response.json())
    .then(anos => {
        for (const ano of anos) {
            const label = document.createElement("label");
            label.className = "option";

            label.innerHTML = `
                <input type="checkbox" value="${ano}">
                <span>${ano}</span>
            `;

            const checkbox = label.querySelector("input");

            checkbox.addEventListener("change", () => {
                if (checkbox.checked) {
                    anosSelecionados.add(Number(checkbox.value));
                } else {
                    anosSelecionados.delete(Number(checkbox.value));
                }

                atualizarObras();
                atualizarResumo();
            });

            yearsContainer.appendChild(label);
        }
    });

// ============================================================
// ATUALIZAÇÃO DAS OBRAS
// ============================================================

async function atualizarObras() {
    const response = await fetch("/consulta/obras", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            anos: [...anosSelecionados]
        })
    });
    const obrasDisponiveis = await response.json();

    worksContainer.innerHTML = "";

    [...obrasDisponiveis]
        .sort()
        .forEach(obra => {
            const label = document.createElement("label");
            label.className = "option";

            label.innerHTML = `
                <input type="checkbox" value="${obra}">
                <span>${obra}</span>
            `;

            const checkbox = label.querySelector("input");

            checkbox.checked = obrasSelecionadas.has(obra);

            checkbox.addEventListener("change", () => {
                if (checkbox.checked) {
                    obrasSelecionadas.add(obra);
                } else {
                    obrasSelecionadas.delete(obra);
                }

                atualizarColecoes();
                atualizarResumo();
            });

            worksContainer.appendChild(label);
        });
}

// ============================================================
// ATUALIZAÇÃO DAS COLEÇÕES
// ============================================================

async function atualizarColecoes() {
    const response = await fetch("/consulta/colecoes", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            obras: [...obrasSelecionadas]
        })
    });
    const colecoesDisponiveis = await response.json();

    collectionsContainer.innerHTML = "";

    [...colecoesDisponiveis]
        .sort()
        .forEach(colecao => {
            const label = document.createElement("label");
            label.className = "option";

            label.innerHTML = `
                <input type="checkbox" value="${colecao}">
                <span>${colecao}</span>
            `;

            const checkbox = label.querySelector("input");

            checkbox.checked = colecoesSelecionadas.has(colecao);

            checkbox.addEventListener("change", () => {
                if (checkbox.checked) {
                    colecoesSelecionadas.add(colecao);
                } else {
                    colecoesSelecionadas.delete(colecao);
                }

                atualizarPersonagens();
                atualizarBonecas();
                atualizarResumo();
            });

            collectionsContainer.appendChild(label);
        });
}

// ============================================================
// ATUALIZAÇÃO DAS PERSONAGENS
// ============================================================

async function atualizarPersonagens() {
    const response = await fetch("/consulta/personagens", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            colecoes: [...colecoesSelecionadas]
        })
    });
    const personagensDisponiveis = await response.json();

    charactersContainer.innerHTML = "";

    [...personagensDisponiveis]
        .sort()
        .forEach(personagem => {
            const label = document.createElement("label");
            label.className = "option";

            label.innerHTML = `
                <input type="checkbox" value="${personagem}">
                <span>${personagem}</span>
            `;

            const checkbox = label.querySelector("input");

            checkbox.checked = personagensSelecionadas.has(personagem);

            checkbox.addEventListener("change", () => {
                if (checkbox.checked) {
                    personagensSelecionadas.add(personagem);
                } else {
                    personagensSelecionadas.delete(personagem);
                }

                atualizarBonecas();
                atualizarResumo();
            });

            charactersContainer.appendChild(label);
        });
}


// ============================================================
// ACESSÓRIOS
// ============================================================

const cacheAcessorios = new Map();

async function buscarAcessorios(nomeBoneca) {
    if (cacheAcessorios.has(nomeBoneca)) {
        return cacheAcessorios.get(nomeBoneca);
    }

    const response = await fetch(
        `/consulta/acessorio?nome=${encodeURIComponent(nomeBoneca)}`
    );

    if (!response.ok) {
        throw new Error("Erro ao buscar acessórios.");
    }

    const acessorios = await response.json();
    cacheAcessorios.set(nomeBoneca, acessorios);

    return acessorios;
}

async function carregarAcessorios(nomeBoneca, container) {

    container.innerHTML = `
        <div class="accessories-loading">
            Carregando acessórios...
        </div>
    `;

    try {

        const acessorios = await buscarAcessorios(nomeBoneca);

        if (acessorios.length === 0) {

            container.innerHTML = `
                <div class="no-accessories">
                    Nenhum acessório encontrado.
                </div>
            `;

            return;
        }

        const lista = document.createElement("div");
        lista.className = "accessories-list";

        acessorios.forEach(acessorio => {

            const item = document.createElement("div");
            item.className = "accessory";

            const valor = acessorio.valor_estimado != null
                ? `R$ ${Number(acessorio.valor_estimado)
                    .toFixed(2)
                    .replace(".", ",")}`
                : "Não informado";
            const nome = Array.from(acessorio.nome || "");
            const nomeExibido = nome.length > 20
                ? `${nome.slice(0, 20).join("")}…`
                : nome.join("");
            const variacao = formatarVariacaoPercentual(
                acessorio.valor_estimado,
                acessorio.variacao_7_dias
            );

            const nomeElement = document.createElement("span");
            nomeElement.className = "accessory-name";
            nomeElement.textContent = nomeExibido;
            nomeElement.title = acessorio.nome || "";

            const valorElement = document.createElement("span");
            valorElement.className = "accessory-value";
            valorElement.textContent = valor;

            const variacaoElement = document.createElement("span");
            variacaoElement.className = `accessory-variation ${variacao.classe}`;
            variacaoElement.textContent = variacao.texto;

            item.append(nomeElement, valorElement, variacaoElement);

            lista.appendChild(item);
        });

        container.innerHTML = "";
        container.appendChild(lista);

    } catch (error) {

        console.error(error);

        container.innerHTML = `
            <div class="no-accessories">
                Não foi possível carregar os acessórios.
            </div>
        `;
    }
}


// ============================================================
// CRIAÇÃO DO CAMPO DE ACESSÓRIOS
// ============================================================

function criarSecaoAcessorios(nomeBoneca, quantidade) {

    const wrapper = document.createElement("div");
    wrapper.className = "accessories-wrapper";

    const button = document.createElement("button");

    button.type = "button";
    button.className = "accessories-toggle";

    button.innerHTML = `
        <span>
            Acessórios
            <span class="accessory-count">(${quantidade})</span>
        </span>

        <span class="accessories-arrow">▼</span>
    `;

    const container = document.createElement("div");
    container.className = "accessories";

    let carregado = false;

    button.addEventListener("click", async () => {

        const aberto = container.classList.toggle("open");

        button.classList.toggle("open", aberto);

        if (aberto && !carregado) {

            carregado = true;

            await carregarAcessorios(
                nomeBoneca,
                container
            );
        }
    });

    wrapper.appendChild(button);
    wrapper.appendChild(container);

    return wrapper;
}


// ============================================================
// ATUALIZAÇÃO DAS BONECAS
// ============================================================

async function atualizarBonecas() {
    const response = await fetch("/consulta/bonecas", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            colecoes: [...colecoesSelecionadas],
            personagens: [...personagensSelecionadas]
        })
    });

    const bonecas = await response.json();

    dollsContainer.innerHTML = "";

    if (bonecas.length === 0) {
        dollsContainer.innerHTML = `
            <div class="no-results">
                Nenhuma boneca encontrada.
            </div>
        `;

        return;
    }

    for (const boneca of bonecas) {
        const card = document.createElement("article");
        card.className = "doll-card";


        // -------------------------
        // PERSONAGENS
        // -------------------------

        const personagens = boneca.personagens
            .map(personagem => `
                <span class="character-tag">
                    ${personagem}
                </span>
            `)
            .join("");


        // -------------------------
        // VALOR
        // -------------------------

        const valorBoneca = boneca.valor_estimado;

        let valorCompleto = null;

        try {
            const acessorios = await buscarAcessorios(boneca.nome);

            const valoresConhecidos = acessorios.every(
                acessorio => acessorio.valor_estimado !== null
            );

            if (valorBoneca !== null && valoresConhecidos) {
                valorCompleto = valorBoneca + acessorios.reduce(
                    (total, acessorio) =>
                        total + Number(acessorio.valor_estimado),
                    0
                );
            }
        } catch (error) {
            console.error(error);
        }

        const formatarValor = valor =>
            valor !== null
                ? `R$ ${Number(valor).toFixed(2).replace(".", ",")}`
                : "Não informado";


        // -------------------------
        // CONTEÚDO PRINCIPAL
        // -------------------------

        card.innerHTML = `

            <h3>${boneca.nome}</h3>

            <div class="doll-info">
                <strong>Coleção</strong>
                ${boneca.colecao}
            </div>

            <div class="doll-info">

                <strong>Personagens</strong>

                <div class="doll-characters">
                    ${personagens}
                </div>

            </div>

            <div class="doll-value">
                <div>
                    <strong>Completa:</strong>
                    ${formatarValor(valorCompleto)}
                </div>
            
                <div>
                    <strong>S/ Acessórios:</strong>
                    ${formatarValor(valorBoneca)}
                </div>
                <div>
                    <strong>Últimos 7 Dias:</strong>
                    ${boneca.variacao_7_dias != null
                        ? formatarVariacao(boneca.variacao_7_dias)
                        : "Indisponível"}
                </div>
            </div>
        `;


        // -------------------------
        // ACESSÓRIOS
        // -------------------------

        /*
         * Como o endpoint atual não retorna
         * a quantidade de acessórios, inicialmente
         * mostramos apenas "Acessórios".
         *
         * O número pode posteriormente vir
         * diretamente do endpoint /bonecas.
         */

        const accessoriesSection =
            criarSecaoAcessorios(
                boneca.nome,
                "ver"
            );

        card.appendChild(accessoriesSection);

        dollsContainer.appendChild(card);
    }
}

function formatarVariacao(valor) {
    const sinal = Number(valor) > 0 ? "+" : "";
    return `${sinal}R$ ${Number(valor).toFixed(2).replace(".", ",")}`;
}

function formatarVariacaoPercentual(valorAtual, variacao) {
    if (valorAtual == null || variacao == null) {
        return { texto: "Indisponível", classe: "neutral" };
    }

    const atual = Number(valorAtual);
    const diferenca = Number(variacao);
    if (!Number.isFinite(atual) || !Number.isFinite(diferenca)) {
        return { texto: "Indisponível", classe: "neutral" };
    }
    if (diferenca === 0) {
        return { texto: "0,00%", classe: "neutral" };
    }

    const valorAnterior = atual - diferenca;
    if (valorAnterior <= 0) {
        return { texto: "Indisponível", classe: "neutral" };
    }

    const percentual = diferenca / valorAnterior * 100;
    const sinal = percentual > 0 ? "+" : "";
    const seta = percentual > 0 ? "▲" : "▼";
    const textoPercentual = `${sinal}${percentual.toFixed(2).replace(".", ",")}%`;
    return {
        texto: `${seta} ${textoPercentual}`,
        classe: percentual > 0 ? "up" : "down"
    };
}


// ============================================================
// RESUMO DA SELEÇÃO
// ============================================================

function atualizarResumo() {

    const yearsElement =
        document.getElementById("selected-years");

    const worksElement =
        document.getElementById("selected-works");

    const collectionsElement =
        document.getElementById("selected-collections");

    const charactersElement =
        document.getElementById("selected-characters");

    const anos =
        [...anosSelecionados]
            .sort((a, b) => a - b);

    const obras =
        [...obrasSelecionadas]
            .sort();

    const colecoes =
        [...colecoesSelecionadas]
            .sort();

    const personagens =
        [...personagensSelecionadas]
            .sort();

    yearsElement.textContent =
        anos.length > 0
            ? anos.join(", ")
            : "Todos";

    worksElement.textContent =
        obras.length > 0
            ? obras.join(", ")
            : "Todas";

    collectionsElement.textContent =
        colecoes.length > 0
            ? colecoes.join(", ")
            : "Todas";

    charactersElement.textContent =
        personagens.length > 0
            ? personagens.join(", ")
            : "Todas";
}


// ============================================================
// CAMPOS RETRÁTEIS
// ============================================================

document.querySelectorAll(".filter-header")
    .forEach(button => {

        button.addEventListener("click", () => {

            const filter =
                button.closest(".filter");

            filter.classList.toggle("open");
        });
    });


// ============================================================
// INICIALIZAÇÃO
// ============================================================

atualizarObras();
atualizarColecoes();
atualizarPersonagens();
atualizarBonecas();
atualizarResumo();


// ============================================================
// CARROSSEL
// ============================================================

const track =
    document.querySelector(".carousel-track");

const slides =
    document.querySelectorAll(".carousel-slide");

const prevButton =
    document.querySelector(".carousel-button.prev");

const nextButton =
    document.querySelector(".carousel-button.next");

const indicators =
    document.querySelector(".carousel-indicators");

let currentSlide = 0;


// Cria indicadores

slides.forEach((_, index) => {

    const indicator =
        document.createElement("button");

    indicator.className =
        "carousel-indicator";

    indicator.addEventListener("click", () => {

        currentSlide = index;

        atualizarCarrossel();
    });

    indicators.appendChild(indicator);
});


function atualizarCarrossel() {

    track.style.transform =
        `translateX(-${currentSlide * 100}%)`;

    document
        .querySelectorAll(".carousel-indicator")
        .forEach((indicator, index) => {

            indicator.classList.toggle(
                "active",
                index === currentSlide
            );
        });
}


function proximoSlide() {

    currentSlide =
        (currentSlide + 1) % slides.length;

    atualizarCarrossel();
}


function slideAnterior() {

    currentSlide =
        (currentSlide - 1 + slides.length)
        % slides.length;

    atualizarCarrossel();
}


nextButton.addEventListener(
    "click",
    proximoSlide
);

prevButton.addEventListener(
    "click",
    slideAnterior
);


// Troca automaticamente a cada 5 segundos.

setInterval(
    proximoSlide,
    5000
);

atualizarCarrossel();
