// ============================================================
// ESTADO DA BUSCA
// ============================================================

const anosSelecionados = new Set();
const obrasSelecionadas = new Set();
const colecoesSelecionadas = new Set();
const personagensSelecionadas = new Set();

// ================================================================================================
// ================================================================================================
// ================================================================================================

// ============================================================
// CARREGAMENTO DOS ANOS
// ============================================================

const yearsContainer = document.getElementById("years-container");
const worksContainer = document.getElementById("works-container");
const collectionsContainer = document.getElementById("collections-container");
console.log(collectionsContainer);
const charactersContainer = document.getElementById("characters-container");
const dollsContainer = document.getElementById("dolls-container");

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

    bonecas.forEach(boneca => {
        const card = document.createElement("article");
        card.className = "doll-card";

        const personagens = boneca.personagens
            .map(personagem => `
                <span class="character-tag">
                    ${personagem}
                </span>
            `)
            .join("");

        const valor = boneca.valor_estimado !== null
            ? `R$ ${boneca.valor_estimado.toFixed(2).replace(".", ",")}`
            : "Não informado";

        card.innerHTML = `
            <h3>${boneca.nome}</h3>

            <div class="doll-info">
                <strong>Colecao</strong>
                ${boneca.colecao}
            </div>

            <div class="doll-info">
                <strong>Personagens</strong>

                <div class="doll-characters">
                    ${personagens}
                </div>
            </div>

            <div class="doll-value">
                Valor estimado: ${valor}
            </div>
        `;

        dollsContainer.appendChild(card);
    });
}

// ============================================================
// RESUMO DA SELEÇÃO
// ============================================================

function atualizarResumo() {
    const yearsElement = document.getElementById("selected-years");
    const worksElement = document.getElementById("selected-works");

    const anos = [...anosSelecionados].sort((a, b) => a - b);
    const obras = [...obrasSelecionadas].sort();

    yearsElement.textContent =
        anos.length > 0 ? anos.join(", ") : "Nenhum";

    worksElement.textContent =
        obras.length > 0 ? obras.join(", ") : "Todas";
}

// ============================================================
// CAMPOS RETRÁTEIS
// ============================================================

document.querySelectorAll(".filter-header").forEach(button => {
    button.addEventListener("click", () => {
        const filter = button.closest(".filter");
        filter.classList.toggle("open");
    });
});

atualizarObras();
atualizarColecoes();
atualizarPersonagens()
atualizarBonecas();
atualizarResumo();

// ============================================================
// CARROSSEL
// ============================================================

const track = document.querySelector(".carousel-track");
const slides = document.querySelectorAll(".carousel-slide");
const prevButton = document.querySelector(".carousel-button.prev");
const nextButton = document.querySelector(".carousel-button.next");
const indicators = document.querySelector(".carousel-indicators");

let currentSlide = 0;

// Cria indicadores
slides.forEach((_, index) => {
    const indicator = document.createElement("button");

    indicator.className = "carousel-indicator";

    indicator.addEventListener("click", () => {
        currentSlide = index;
        atualizarCarrossel();
    });

    indicators.appendChild(indicator);
});

function atualizarCarrossel() {
    track.style.transform = `translateX(-${currentSlide * 100}%)`;

    document.querySelectorAll(".carousel-indicator")
        .forEach((indicator, index) => {
            indicator.classList.toggle(
                "active",
                index === currentSlide
            );
        });
}

function proximoSlide() {
    currentSlide = (currentSlide + 1) % slides.length;
    atualizarCarrossel();
}

function slideAnterior() {
    currentSlide =
        (currentSlide - 1 + slides.length) % slides.length;

    atualizarCarrossel();
}

nextButton.addEventListener("click", proximoSlide);
prevButton.addEventListener("click", slideAnterior);

// Troca automaticamente a cada 5 segundos.
setInterval(proximoSlide, 5000);

atualizarCarrossel();
