const rankings = {
    offers: { items: [], descending: true },
    dolls: { items: [], descending: true },
    accessories: { items: [], descending: true }
};

const tableBodies = {
    offers: document.getElementById("offers-ranking"),
    dolls: document.getElementById("dolls-ranking"),
    accessories: document.getElementById("accessories-ranking")
};

const emptyMessages = {
    offers: document.getElementById("offers-empty"),
    dolls: document.getElementById("dolls-empty"),
    accessories: document.getElementById("accessories-empty")
};

const counts = {
    offers: document.getElementById("offers-count"),
    dolls: document.getElementById("dolls-count"),
    accessories: document.getElementById("accessories-count")
};

const statusMessage = document.getElementById("ranking-status");

document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".order-button").forEach((button) => {
        button.addEventListener("click", () => {
            const key = button.dataset.ranking;
            rankings[key].descending = !rankings[key].descending;
            button.textContent = rankings[key].descending
                ? "Inverter ordem (atual: maiores altas primeiro)"
                : "Inverter ordem (atual: maiores quedas primeiro)";
            renderizarRanking(key);
        });
    });
    carregarRankings();
});

async function carregarRankings() {
    try {
        const response = await fetch("/ranking/api");
        if (!response.ok) {
            throw new Error("Não foi possível carregar os rankings.");
        }
        const result = await response.json();
        rankings.offers.items = result.ofertas || [];
        rankings.dolls.items = result.bonecas || [];
        rankings.accessories.items = result.acessorios || [];
        Object.keys(rankings).forEach(renderizarRanking);
        statusMessage.textContent = "Rankings ordenados pela variação do valor previsto nos últimos sete dias.";
    } catch (error) {
        console.error(error);
        statusMessage.textContent = error.message || "Erro ao carregar os rankings.";
        statusMessage.classList.add("change-down");
    }
}

function renderizarRanking(key) {
    const state = rankings[key];
    const tbody = tableBodies[key];
    const ordered = [...state.items].sort((a, b) => {
        const left = a.variacao_7_dias;
        const right = b.variacao_7_dias;
        if (left == null) return right == null ? 0 : 1;
        if (right == null) return -1;
        const difference = state.descending ? Number(right) - Number(left) : Number(left) - Number(right);
        return difference || Number(a.idmh) - Number(b.idmh);
    });

    tbody.replaceChildren();
    counts[key].textContent = `(${ordered.length})`;
    emptyMessages[key].hidden = ordered.length > 0;
    emptyMessages[key].textContent = ordered.length > 0
        ? ""
        : "Nenhum registro disponível.";

    ordered.forEach((item) => {
        const row = document.createElement("tr");
        if (key === "offers") {
            adicionarCelula(row, formatarData(item.data));
            const description = document.createElement("td");
            description.textContent = `Oferta #${item.idmh}: ${(item.itens || []).join(", ") || "sem itens"}`;
            row.appendChild(description);
            adicionarCelula(row, formatarMoeda(item.valor_real), "numeric");
            adicionarCelula(row, formatarMoeda(item.valor_previsto_7_dias), "numeric");
            adicionarCelula(row, formatarMoeda(item.valor_previsto_atual), "numeric");
        } else if (key === "dolls") {
            adicionarCelula(row, item.nome);
            adicionarCelula(row, item.linha || "Sem linha");
            adicionarCelula(row, formatarMoeda(item.valor_previsto_7_dias), "numeric");
            adicionarCelula(row, formatarMoeda(item.valor_previsto_atual), "numeric");
        } else {
            adicionarCelula(row, item.nome);
            adicionarCelula(row, item.boneca || "Sem boneca");
            adicionarCelula(row, item.linha || "Sem linha");
            adicionarCelula(row, formatarMoeda(item.valor_previsto_7_dias), "numeric");
            adicionarCelula(row, formatarMoeda(item.valor_previsto_atual), "numeric");
        }
        adicionarVariacao(row, item.variacao_7_dias);
        tbody.appendChild(row);
    });
}

function adicionarCelula(row, text, className = "") {
    const cell = document.createElement("td");
    cell.textContent = text ?? "—";
    if (className) cell.className = className;
    row.appendChild(cell);
}

function adicionarVariacao(row, variation) {
    const cell = document.createElement("td");
    cell.className = "numeric";
    if (variation == null) {
        cell.textContent = "Indisponível";
        cell.classList.add("change-unavailable");
    } else {
        const value = Number(variation);
        cell.textContent = `${value > 0 ? "+" : ""}${formatarMoeda(value)}`;
        cell.classList.add(value > 0 ? "change-up" : value < 0 ? "change-down" : "");
    }
    row.appendChild(cell);
}

function formatarMoeda(value) {
    if (value == null || !Number.isFinite(Number(value))) return "—";
    return Number(value).toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });
}

function formatarData(date) {
    if (!date) return "—";
    const [year, month, day] = String(date).split("-");
    return `${day}/${month}/${year}`;
}
