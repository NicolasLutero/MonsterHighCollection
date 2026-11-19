let bonecas = [];
let linhas = [];
let personagens = [];

let bonecaSelecionada = null;

let linhaSelecionada = null;
let personagemSelecionado = null;


// ================================================================
// ELEMENTOS
// ================================================================

const dollForm = document.getElementById("doll-form");

const dollId = document.getElementById("doll-id");
const dollName = document.getElementById("doll-name");

const dollSearch = document.getElementById("doll-search");
const dollsList = document.getElementById("dolls-list");
const dollCount = document.getElementById("doll-count");

const newDollButton = document.getElementById("new-doll-button");
const cancelButton = document.getElementById("cancel-button");

const formTitle = document.getElementById("form-title");
const formSubtitle = document.getElementById("form-subtitle");
const formMessage = document.getElementById("form-message");


// ================================================================
// COMBO - LINHA
// ================================================================

const lineCombo = document.querySelector(
    "#line-combo-button + .combo-content"
).parentElement;

const lineComboButton =
    document.getElementById("line-combo-button");

const lineComboContent =
    document.getElementById("line-combo");

const lineComboLabel =
    document.getElementById("line-combo-label");

const lineSearch =
    document.getElementById("line-search");

const lineOptions =
    document.getElementById("line-options");

const selectedLineCount =
    document.getElementById("selected-line-count");


// ================================================================
// COMBO - PERSONAGEM
// ================================================================

const characterCombo = document.querySelector(
    "#character-combo-button + .combo-content"
).parentElement;

const characterComboButton =
    document.getElementById("character-combo-button");

const characterComboContent =
    document.getElementById("character-combo");

const characterComboLabel =
    document.getElementById("character-combo-label");

const characterSearch =
    document.getElementById("character-search");

const characterOptions =
    document.getElementById("character-options");

const selectedCharacterCount =
    document.getElementById("selected-character-count");


// ================================================================
// INICIALIZAÇÃO
// ================================================================

document.addEventListener("DOMContentLoaded", () => {

    carregarLinhas();
    carregarPersonagens();
    carregarBonecas();

});


// ================================================================
// LINHAS
// ================================================================

async function carregarLinhas() {

    try {

        const resposta =
            await fetch("api/linhas");


        if (!resposta.ok) {
            throw new Error("Erro ao carregar linhas.");
        }


        linhas =
            await resposta.json();


        renderizarLinhas();

    } catch (erro) {

        console.error(erro);

        lineOptions.innerHTML = `
            <div class="no-options">
                Não foi possível carregar as linhas.
            </div>
        `;
    }
}


function renderizarLinhas(filtro = "") {

    const texto =
        filtro.toLowerCase().trim();


    const linhasFiltradas =
        linhas.filter(linha =>
            linha.nome.toLowerCase().includes(texto)
        );


    lineOptions.innerHTML = "";


    if (linhasFiltradas.length === 0) {

        lineOptions.innerHTML = `
            <div class="no-options">
                Nenhuma linha encontrada.
            </div>
        `;

        return;
    }


    linhasFiltradas.forEach(linha => {

        const option =
            document.createElement("div");


        option.className =
            "combo-option";


        option.innerHTML = `
            <input
                type="radio"
                name="boneca-linha"
                value="${linha.idmh}"
                ${linhaSelecionada === linha.idmh
                    ? "checked"
                    : ""}
            >

            <span>
                ${linha.nome}

                <small>
                    Geração ${linha.geracao} · ${linha.ano}
                </small>
            </span>
        `;


        const radio =
            option.querySelector("input");


        radio.addEventListener(
            "change",
            () => selecionarLinha(linha)
        );


        option.addEventListener(
            "click",
            evento => {

                if (evento.target !== radio) {

                    radio.checked = true;

                    selecionarLinha(linha);
                }

            }
        );


        lineOptions.appendChild(option);

    });
}


// ================================================================
// SELECIONAR LINHA
// ================================================================

function selecionarLinha(linha) {

    linhaSelecionada =
        linha.idmh;


    lineComboLabel.textContent =
        linha.nome;


    selectedLineCount.textContent =
        "1 selecionada";


    fecharLinhaCombo();


    renderizarLinhas(lineSearch.value);
}


// ================================================================
// COMBO LINHA
// ================================================================

lineComboButton.addEventListener(
    "click",
    evento => {

        evento.stopPropagation();


        if (lineCombo.classList.contains("open")) {

            fecharLinhaCombo();

        } else {

            fecharPersonagemCombo();

            abrirLinhaCombo();
        }

    }
);


function abrirLinhaCombo() {

    lineCombo.classList.add("open");

    lineComboButton.setAttribute(
        "aria-expanded",
        "true"
    );


    renderizarLinhas(
        lineSearch.value
    );


    lineSearch.focus();
}


function fecharLinhaCombo() {

    lineCombo.classList.remove("open");

    lineComboButton.setAttribute(
        "aria-expanded",
        "false"
    );
}


lineSearch.addEventListener(
    "input",
    () => {
        renderizarLinhas(
            lineSearch.value
        );
    }
);


// ================================================================
// PERSONAGENS
// ================================================================

async function carregarPersonagens() {

    try {

        const resposta =
            await fetch("api/personagens");


        if (!resposta.ok) {
            throw new Error(
                "Erro ao carregar personagens."
            );
        }


        personagens =
            await resposta.json();


        renderizarPersonagens();

    } catch (erro) {

        console.error(erro);

        characterOptions.innerHTML = `
            <div class="no-options">
                Não foi possível carregar os personagens.
            </div>
        `;
    }
}


function renderizarPersonagens(filtro = "") {

    const texto =
        filtro.toLowerCase().trim();


    const personagensFiltrados =
        personagens.filter(personagem =>
            personagem.nome
                .toLowerCase()
                .includes(texto)
        );


    characterOptions.innerHTML = "";


    if (personagensFiltrados.length === 0) {

        characterOptions.innerHTML = `
            <div class="no-options">
                Nenhum personagem encontrado.
            </div>
        `;

        return;
    }


    personagensFiltrados.forEach(personagem => {

        const option =
            document.createElement("div");


        option.className =
            "combo-option";


        option.innerHTML = `
            <input
                type="radio"
                name="boneca-personagem"
                value="${personagem.idmh}"
                ${personagemSelecionado === personagem.idmh
                    ? "checked"
                    : ""}
            >

            <span>
                ${personagem.nome}
            </span>
        `;


        const radio =
            option.querySelector("input");


        radio.addEventListener(
            "change",
            () => selecionarPersonagem(personagem)
        );


        option.addEventListener(
            "click",
            evento => {

                if (evento.target !== radio) {

                    radio.checked = true;

                    selecionarPersonagem(personagem);
                }

            }
        );


        characterOptions.appendChild(option);

    });
}


// ================================================================
// SELECIONAR PERSONAGEM
// ================================================================

function selecionarPersonagem(personagem) {

    personagemSelecionado =
        personagem.idmh;


    characterComboLabel.textContent =
        personagem.nome;


    selectedCharacterCount.textContent =
        "1 selecionada";


    fecharPersonagemCombo();


    renderizarPersonagens(
        characterSearch.value
    );
}


// ================================================================
// COMBO PERSONAGEM
// ================================================================

characterComboButton.addEventListener(
    "click",
    evento => {

        evento.stopPropagation();


        if (
            characterCombo.classList.contains("open")
        ) {

            fecharPersonagemCombo();

        } else {

            fecharLinhaCombo();

            abrirPersonagemCombo();
        }

    }
);


function abrirPersonagemCombo() {

    characterCombo.classList.add("open");

    characterComboButton.setAttribute(
        "aria-expanded",
        "true"
    );


    renderizarPersonagens(
        characterSearch.value
    );


    characterSearch.focus();
}


function fecharPersonagemCombo() {

    characterCombo.classList.remove("open");

    characterComboButton.setAttribute(
        "aria-expanded",
        "false"
    );
}


characterSearch.addEventListener(
    "input",
    () => {

        renderizarPersonagens(
            characterSearch.value
        );

    }
);


// ================================================================
// CLIQUE FORA DOS COMBOS
// ================================================================

document.addEventListener(
    "click",
    evento => {

        if (!lineCombo.contains(evento.target)) {
            fecharLinhaCombo();
        }


        if (!characterCombo.contains(evento.target)) {
            fecharPersonagemCombo();
        }

    }
);


// ================================================================
// BONECAS
// ================================================================

async function carregarBonecas() {

    try {

        const resposta =
            await fetch("api/bonecas");


        if (!resposta.ok) {
            throw new Error(
                "Erro ao carregar bonecas."
            );
        }


        bonecas =
            await resposta.json();


        renderizarBonecas();

    } catch (erro) {

        console.error(erro);

        dollsList.innerHTML = `
            <div class="empty-list">
                Não foi possível carregar as bonecas.
            </div>
        `;
    }
}


function renderizarBonecas(filtro = "") {

    const texto =
        filtro.toLowerCase().trim();


    const bonecasFiltradas =
        bonecas.filter(boneca =>
            boneca.nome
                .toLowerCase()
                .includes(texto)
        );


    dollCount.textContent =
        `${bonecasFiltradas.length} boneca${
            bonecasFiltradas.length === 1
                ? ""
                : "s"
        }`;


    dollsList.innerHTML = "";


    if (bonecasFiltradas.length === 0) {

        dollsList.innerHTML = `
            <div class="empty-list">
                Nenhuma boneca encontrada.
            </div>
        `;

        return;
    }


    bonecasFiltradas.forEach(boneca => {

        const item =
            document.createElement("button");


        item.type = "button";

        item.className =
            "line-item";


        if (
            bonecaSelecionada &&
            bonecaSelecionada.idmh === boneca.idmh
        ) {

            item.classList.add("selected");
        }


        item.innerHTML = `
            <span class="line-item-name">
                ${boneca.nome}
            </span>

            <span class="line-item-details">
                ${obterNomeLinha(boneca.linha)}
                ·
                ${obterNomePersonagem(boneca.personagem)}
            </span>
        `;


        item.addEventListener(
            "click",
            () => selecionarBoneca(boneca)
        );


        dollsList.appendChild(item);

    });
}


// ================================================================
// AUXILIARES
// ================================================================

function obterId(valor) {

    if (
        valor === null ||
        valor === undefined
    ) {
        return null;
    }


    if (typeof valor === "object") {
        return valor.idmh;
    }


    return valor;
}


function obterNomeLinha(linha) {

    const id =
        obterId(linha);


    const encontrada =
        linhas.find(
            item => item.idmh === id
        );


    return encontrada
        ? encontrada.nome
        : "Linha não encontrada";
}


function obterNomePersonagem(personagem) {

    const id =
        obterId(personagem);


    const encontrada =
        personagens.find(
            item => item.idmh === id
        );


    return encontrada
        ? encontrada.nome
        : "Personagem não encontrado";
}


// ================================================================
// SELECIONAR BONECA
// ================================================================

function selecionarBoneca(boneca) {

    bonecaSelecionada =
        boneca;


    dollId.value =
        boneca.idmh;


    dollName.value =
        boneca.nome;


    // ------------------------------------------------------------
    // Linha
    // ------------------------------------------------------------

    linhaSelecionada =
        obterId(boneca.linha);


    const linha =
        linhas.find(
            item => item.idmh === linhaSelecionada
        );


    if (linha) {

        lineComboLabel.textContent =
            linha.nome;

        selectedLineCount.textContent =
            "1 selecionada";

    } else {

        lineComboLabel.textContent =
            "Selecionar linha";

        selectedLineCount.textContent =
            "0 selecionadas";
    }


    // ------------------------------------------------------------
    // Personagem
    // ------------------------------------------------------------

    personagemSelecionado =
        obterId(boneca.personagem);


    const personagem =
        personagens.find(
            item => item.idmh === personagemSelecionado
        );


    if (personagem) {

        characterComboLabel.textContent =
            personagem.nome;

        selectedCharacterCount.textContent =
            "1 selecionada";

    } else {

        characterComboLabel.textContent =
            "Selecionar personagem";

        selectedCharacterCount.textContent =
            "0 selecionadas";
    }


    // ------------------------------------------------------------

    formTitle.textContent =
        "Editar boneca";


    formSubtitle.textContent =
        `Alterando a boneca #${boneca.idmh}`;


    formMessage.textContent = "";


    renderizarLinhas(
        lineSearch.value
    );


    renderizarPersonagens(
        characterSearch.value
    );


    renderizarBonecas(
        dollSearch.value
    );
}


// ================================================================
// NOVA BONECA
// ================================================================

newDollButton.addEventListener(
    "click",
    novaBoneca
);


function novaBoneca() {

    bonecaSelecionada =
        null;


    linhaSelecionada =
        null;


    personagemSelecionado =
        null;


    dollForm.reset();


    // Linha

    lineComboLabel.textContent =
        "Selecionar linha";


    selectedLineCount.textContent =
        "0 selecionadas";


    // Personagem

    characterComboLabel.textContent =
        "Selecionar personagem";


    selectedCharacterCount.textContent =
        "0 selecionadas";


    // Formulário

    formTitle.textContent =
        "Nova boneca";


    formSubtitle.textContent =
        "Preencha os dados da boneca.";


    formMessage.textContent = "";


    fecharLinhaCombo();

    fecharPersonagemCombo();


    renderizarLinhas();

    renderizarPersonagens();

    renderizarBonecas(
        dollSearch.value
    );


    dollName.focus();
}


// ================================================================
// CANCELAR
// ================================================================

cancelButton.addEventListener(
    "click",
    novaBoneca
);


// ================================================================
// PESQUISA DE BONECAS
// ================================================================

dollSearch.addEventListener(
    "input",
    () => {

        renderizarBonecas(
            dollSearch.value
        );

    }
);


// ================================================================
// SALVAR
// ================================================================

dollForm.addEventListener(
    "submit",
    async evento => {

        evento.preventDefault();


        formMessage.className =
            "form-message";


        formMessage.textContent =
            "";


        if (linhaSelecionada === null) {

            formMessage.classList.add(
                "error"
            );

            formMessage.textContent =
                "Selecione uma linha para a boneca.";

            return;
        }


        if (personagemSelecionado === null) {

            formMessage.classList.add(
                "error"
            );

            formMessage.textContent =
                "Selecione um personagem para a boneca.";

            return;
        }


        const dados = {

            idmh: dollId.value
                ? Number(dollId.value)
                : null,

            nome:
                dollName.value.trim(),

            linha:
                linhaSelecionada,

            personagem:
                personagemSelecionado
        };


        const editando =
            bonecaSelecionada !== null;


        const url =
            editando
                ? "api/boneca/atualizar"
                : "api/boneca/nova";


        try {

            const resposta =
                await fetch(
                    url,
                    {
                        method: "POST",

                        headers: {
                            "Content-Type":
                                "application/json"
                        },

                        body:
                            JSON.stringify(dados)
                    }
                );


            const resultado =
                await resposta.json();


            if (!resposta.ok) {

                throw new Error(
                    resultado.erro ||
                    "Erro ao salvar boneca."
                );
            }


            formMessage.classList.add(
                "success"
            );


            formMessage.textContent =
                editando
                    ? "Boneca atualizada com sucesso."
                    : "Boneca criada com sucesso.";


            await carregarBonecas();


            selecionarBoneca(
                resultado
            );

        } catch (erro) {

            console.error(erro);


            formMessage.classList.add(
                "error"
            );


            formMessage.textContent =
                erro.message;
        }

    }
);
