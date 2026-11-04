// ============================================================
// ESTADO
// ============================================================

let obras = [];

let obraSelecionada = null;


// ============================================================
// ELEMENTOS
// ============================================================

const worksList =
    document.getElementById("works-list");

const workSearch =
    document.getElementById("work-search");

const workCount =
    document.getElementById("work-count");

const form =
    document.getElementById("work-form");

const formTitle =
    document.getElementById("form-title");

const formSubtitle =
    document.getElementById("form-subtitle");

const formMessage =
    document.getElementById("form-message");

const workId =
    document.getElementById("work-id");

const workTitle =
    document.getElementById("work-title");

const workYear =
    document.getElementById("work-year");

const newWorkButton =
    document.getElementById("new-work-button");

const cancelButton =
    document.getElementById("cancel-button");


// ============================================================
// INICIALIZAÇÃO
// ============================================================

document.addEventListener("DOMContentLoaded", () => {

    carregarObras();

    prepararEventos();

});


// ============================================================
// DADOS
// ============================================================

async function carregarObras() {

    try {

        const response =
            await fetch("/crud/api/obras");

        if (!response.ok) {

            throw new Error(
                `Erro ao carregar obras: ${response.status}`
            );

        }

        obras = await response.json();

        renderizarObras();

    } catch (erro) {

        console.error(
            "Erro ao carregar obras:",
            erro
        );

        obras = [];

        renderizarObras();

        mostrarMensagem(
            "Não foi possível carregar as obras.",
            "error"
        );

    }

}


// ============================================================
// EVENTOS
// ============================================================

function prepararEventos() {

    newWorkButton.addEventListener(
        "click",
        novaObra
    );


    cancelButton.addEventListener(
        "click",
        novaObra
    );


    form.addEventListener(
        "submit",
        salvarObra
    );


    workSearch.addEventListener(
        "input",
        () => {

            renderizarObras(
                workSearch.value
            );

        }
    );

}


// ============================================================
// LISTA DE OBRAS
// ============================================================

function renderizarObras(filtro = "") {

    worksList.innerHTML = "";

    const termo =
        filtro.trim().toLowerCase();


    const obrasFiltradas =
        obras.filter(obra =>
            obra.titulo
                .toLowerCase()
                .includes(termo)
        );


    workCount.textContent =
        `${obras.length} ${
            obras.length === 1
                ? "obra"
                : "obras"
        }`;


    if (obrasFiltradas.length === 0) {

        worksList.innerHTML = `
            <div class="empty-list">
                Nenhuma obra encontrada.
            </div>
        `;

        return;
    }


    obrasFiltradas.forEach(obra => {

        const button =
            document.createElement("button");


        button.type = "button";

        button.className =
            "line-item";


        if (
            obraSelecionada !== null &&
            obra.idmh === obraSelecionada.idmh
        ) {

            button.classList.add(
                "selected"
            );

        }


        button.innerHTML = `

            <span class="line-item-name">
                ${escaparHtml(obra.titulo)}
            </span>

            <span class="line-item-details">
                ${obra.ano}
            </span>

        `;


        button.addEventListener(
            "click",
            () => {

                selecionarObra(
                    obra.idmh
                );

            }
        );


        worksList.appendChild(button);

    });

}


// ============================================================
// SELEÇÃO DE OBRA
// ============================================================

function selecionarObra(idmh) {

    const obra =
        obras.find(
            item => item.idmh === idmh
        );


    if (!obra) {

        mostrarMensagem(
            "Não foi possível encontrar a obra selecionada.",
            "error"
        );

        return;
    }


    obraSelecionada = obra;


    workId.value =
        obra.idmh;

    workTitle.value =
        obra.titulo;

    workYear.value =
        obra.ano;


    formTitle.textContent =
        "Editar obra";


    formSubtitle.textContent =
        `Editando a obra #${obra.idmh}`;


    renderizarObras(
        workSearch.value
    );


    limparMensagem();

}


// ============================================================
// NOVA OBRA
// ============================================================

function novaObra() {

    obraSelecionada = null;


    form.reset();


    workId.value = "";


    formTitle.textContent =
        "Nova obra";


    formSubtitle.textContent =
        "Preencha os dados da obra.";


    renderizarObras(
        workSearch.value
    );


    limparMensagem();

}


// ============================================================
// SALVAR
// ============================================================

async function salvarObra(event) {

    event.preventDefault();


    const dados = {

        idmh: workId.value
            ? Number(workId.value)
            : null,

        titulo:
            workTitle.value.trim(),

        ano:
            Number(workYear.value)

    };


    try {

        const url =
            dados.idmh
                ? "/crud/api/obra/atualizar"
                : "/crud/api/obra/nova";


        const response =
            await fetch(url, {

                method: "POST",

                headers: {
                    "Content-Type":
                        "application/json"
                },

                body:
                    JSON.stringify(dados)

            });


        if (!response.ok) {

            let mensagem =
                "Erro ao salvar obra.";


            try {

                const erro =
                    await response.json();


                if (erro.erro) {

                    mensagem =
                        erro.erro;

                }

            } catch (_) {
                // Resposta não contém JSON
            }


            throw new Error(
                mensagem
            );

        }


        const obra =
            await response.json();


        console.log(
            "Obra salva:",
            obra
        );


        mostrarMensagem(

            dados.idmh
                ? "Obra atualizada com sucesso."
                : "Obra criada com sucesso.",

            "success"

        );


        await carregarObras();

    } catch (erro) {

        console.error(
            "Erro ao salvar obra:",
            erro
        );


        mostrarMensagem(
            erro.message,
            "error"
        );

    }

}


// ============================================================
// MENSAGENS
// ============================================================

function mostrarMensagem(
    texto,
    tipo
) {

    formMessage.textContent =
        texto;


    formMessage.className =
        `form-message ${tipo}`;

}


function limparMensagem() {

    formMessage.textContent =
        "";


    formMessage.className =
        "form-message";

}


// ============================================================
// SEGURANÇA
// ============================================================

function escaparHtml(valor) {

    return String(valor)

        .replaceAll(
            "&",
            "&amp;"
        )

        .replaceAll(
            "<",
            "&lt;"
        )

        .replaceAll(
            ">",
            "&gt;"
        )

        .replaceAll(
            '"',
            "&quot;"
        )

        .replaceAll(
            "'",
            "&#039;"
        );

}
