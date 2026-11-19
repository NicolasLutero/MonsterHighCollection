import { API_BASE_URL as DEFAULT_API_BASE_URL } from "./config.js";
import "./style.css";

const PROFILE_KEY = "mh-collection.mobile.profile.v1";
const SERVER_KEY = "mh-collection.mobile.server.v1";
const HASH_ITERATIONS = 310_000;
const SCAN_INTERVAL_MS = 5_000;
const HEALTH_TIMEOUT_MS = 3_000;
const encoder = new TextEncoder();

const authScreen = document.querySelector("#auth-screen");
const authTitle = document.querySelector("#auth-title");
const catalogScreen = document.querySelector("#catalog-screen");
const setupForm = document.querySelector("#setup-form");
const loginForm = document.querySelector("#login-form");
const authDescription = document.querySelector("#auth-description");
const authError = document.querySelector("#auth-error");
const greeting = document.querySelector("#profile-greeting");
const catalogStatus = document.querySelector("#catalog-status");
const dollsGrid = document.querySelector("#dolls-grid");
const dollCount = document.querySelector("#doll-count");
const searchInput = document.querySelector("#catalog-search");
const connectionIndicator = document.querySelector("#connection-indicator");
const connectionLabel = document.querySelector("#connection-label");
const connectionDetail = document.querySelector("#connection-detail");
const scanCountdown = document.querySelector("#scan-countdown");
const serverSettingsToggle = document.querySelector("#server-settings-toggle");
const serverSettings = document.querySelector("#server-settings");
const serverUrlInput = document.querySelector("#server-url");

let profile;
let catalog = [];
let unlocked = false;
let connected = false;
let serverBaseUrl = loadServerBaseUrl();
let nextCheckAt = 0;
let checkTimer = null;
let countdownTimer = null;
let checkInProgress = false;

function normalizeServerUrl(value) {
  const parsed = new URL(value.trim());
  if (!["http:", "https:"].includes(parsed.protocol)
      || parsed.username
      || parsed.password
      || parsed.search
      || parsed.hash) {
    throw new Error("Informe um endereço HTTP ou HTTPS válido, sem credenciais.");
  }
  parsed.pathname = parsed.pathname.replace(/\/+$/, "");
  if (!parsed.pathname.endsWith("/api/mobile/v1")) {
    parsed.pathname = `${parsed.pathname}/api/mobile/v1`.replace(/\/{2,}/g, "/");
  }
  return parsed.toString().replace(/\/+$/, "");
}

function loadServerBaseUrl() {
  try {
    return normalizeServerUrl(localStorage.getItem(SERVER_KEY) || DEFAULT_API_BASE_URL);
  } catch {
    return normalizeServerUrl(DEFAULT_API_BASE_URL);
  }
}

function readProfile() {
  const saved = localStorage.getItem(PROFILE_KEY);
  if (!saved) return null;

  const parsed = JSON.parse(saved);
  if (typeof parsed.name !== "string"
      || typeof parsed.salt !== "string"
      || typeof parsed.passwordHash !== "string"
      || !Number.isInteger(parsed.iterations)
      || parsed.iterations < 100_000
      || parsed.iterations > 1_000_000) {
    throw new Error("Os dados locais do perfil estão inválidos.");
  }
  return parsed;
}

function showAuthError(message) {
  authError.textContent = message;
  authError.hidden = false;
}

function clearAuthError() {
  authError.textContent = "";
  authError.hidden = true;
}

function showAuth() {
  unlocked = false;
  connected = false;
  clearTimeout(checkTimer);
  clearInterval(countdownTimer);
  catalogScreen.hidden = true;
  authScreen.hidden = false;
  clearAuthError();

  try {
    profile = readProfile();
  } catch (error) {
    profile = null;
    authDescription.textContent = "Não foi possível ler o perfil salvo neste dispositivo.";
    setupForm.hidden = true;
    loginForm.hidden = true;
    showAuthError(error.message);
    return;
  }

  const firstAccess = profile === null;
  setupForm.hidden = !firstAccess;
  loginForm.hidden = firstAccess;
  authTitle.textContent = firstAccess ? "Crie seu acesso" : "Bem-vinda de volta";
  authDescription.textContent = firstAccess
    ? "Configure seu acesso para começar a montar sua coleção."
    : `Digite sua senha para continuar, ${profile.name}.`;
  if (firstAccess) {
    document.querySelector("#profile-name").focus();
  } else {
    document.querySelector("#login-password").focus();
  }
}

async function derivePasswordHash(password, salt, iterations = HASH_ITERATIONS) {
  const key = await crypto.subtle.importKey(
    "raw",
    encoder.encode(password),
    "PBKDF2",
    false,
    ["deriveBits"]
  );
  const bits = await crypto.subtle.deriveBits(
    {
      name: "PBKDF2",
      salt,
      iterations,
      hash: "SHA-256"
    },
    key,
    256
  );
  return new Uint8Array(bits);
}

function toBase64(bytes) {
  return btoa(String.fromCharCode(...bytes));
}

function fromBase64(value) {
  return Uint8Array.from(atob(value), character => character.charCodeAt(0));
}

function hashesMatch(left, right) {
  if (left.length !== right.length) return false;
  let difference = 0;
  for (let index = 0; index < left.length; index += 1) {
    difference |= left[index] ^ right[index];
  }
  return difference === 0;
}

setupForm.addEventListener("submit", async event => {
  event.preventDefault();
  clearAuthError();

  const name = setupForm.elements.name.value.trim();
  const password = setupForm.elements.password.value;
  const confirmation = setupForm.elements.confirmPassword.value;
  if (name.length === 0) {
    showAuthError("Informe seu nome.");
    return;
  }
  if (password.length < 8) {
    showAuthError("A senha precisa ter pelo menos 8 caracteres.");
    return;
  }
  if (password !== confirmation) {
    showAuthError("As senhas não conferem.");
    return;
  }

  try {
    const salt = crypto.getRandomValues(new Uint8Array(16));
    const passwordHash = await derivePasswordHash(password, salt);
    profile = {
      name,
      salt: toBase64(salt),
      passwordHash: toBase64(passwordHash),
      iterations: HASH_ITERATIONS
    };
    localStorage.setItem(PROFILE_KEY, JSON.stringify(profile));
    setupForm.reset();
    await unlock();
  } catch {
    showAuthError("Não foi possível salvar seu acesso neste dispositivo.");
  }
});

loginForm.addEventListener("submit", async event => {
  event.preventDefault();
  clearAuthError();
  const password = loginForm.elements.password.value;
  loginForm.elements.password.value = "";

  try {
    const candidate = await derivePasswordHash(
      password,
      fromBase64(profile.salt),
      profile.iterations
    );
    if (!hashesMatch(candidate, fromBase64(profile.passwordHash))) {
      showAuthError("Senha incorreta.");
      return;
    }
    await unlock();
  } catch {
    showAuthError("Não foi possível verificar a senha neste dispositivo.");
  }
});

document.querySelector("#lock-button").addEventListener("click", showAuth);
document.addEventListener("visibilitychange", () => {
  if (document.visibilityState === "hidden" && unlocked) {
    showAuth();
  }
});

async function unlock() {
  unlocked = true;
  authScreen.hidden = true;
  catalogScreen.hidden = false;
  greeting.textContent = profile.name;
  serverUrlInput.value = serverOrigin(serverBaseUrl);
  updateConnectionStatus("checking");
  nextCheckAt = Date.now();
  updateCountdown();
  countdownTimer = setInterval(updateCountdown, 250);
  checkServer();
}

function serverOrigin(baseUrl) {
  const parsed = new URL(baseUrl);
  parsed.pathname = parsed.pathname.replace(/\/api\/mobile\/v1\/?$/, "");
  return parsed.toString().replace(/\/+$/, "");
}

function updateConnectionStatus(state, message) {
  connectionIndicator.dataset.state = state;
  connectionLabel.textContent = message || ({
    checking: "Verificando servidor...",
    connected: "Connected",
    disconnected: "Sem conexão"
  })[state];
  connectionDetail.hidden = state !== "disconnected";
}

function updateCountdown() {
  if (!unlocked) return;
  const seconds = Math.max(0, Math.ceil((nextCheckAt - Date.now()) / 1000));
  scanCountdown.textContent = seconds === 0
    ? "Verificando agora..."
    : `Nova verificação em ${seconds}s`;
}

async function checkServer() {
  if (!unlocked || checkInProgress) return;
  checkInProgress = true;
  updateConnectionStatus(connected ? "connected" : "checking");

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), HEALTH_TIMEOUT_MS);
  try {
    const response = await fetch(`${serverBaseUrl}/catalog/health`, {
      headers: { Accept: "application/json" },
      cache: "no-store",
      signal: controller.signal
    });
    if (!response.ok) {
      throw new Error(`O servidor respondeu com status ${response.status}.`);
    }
    const health = await response.json();
    if (health.status !== "UP") {
      throw new Error("O serviço do catálogo não está pronto.");
    }

    const recovered = !connected;
    connected = true;
    updateConnectionStatus("connected");
    if (recovered) {
      await loadCatalog();
    }
  } catch (error) {
    connected = false;
    updateConnectionStatus("disconnected");
    connectionDetail.textContent = connectionFailureMessage(error);
    if (catalog.length === 0) {
      catalogStatus.hidden = false;
      catalogStatus.textContent = connectionDetail.textContent;
      dollsGrid.replaceChildren();
    }
  } finally {
    clearTimeout(timeout);
    checkInProgress = false;
    nextCheckAt = Date.now() + SCAN_INTERVAL_MS;
    updateCountdown();
    clearTimeout(checkTimer);
    if (unlocked) {
      checkTimer = setTimeout(checkServer, SCAN_INTERVAL_MS);
    }
  }
}

function connectionFailureMessage(error) {
  if (error?.name === "AbortError") {
    return "Tempo esgotado. Confira se o servidor está ativo e acessível no celular.";
  }
  if (error instanceof TypeError) {
    return "Falha de rede/CORS. Confira o IP, a porta, o Wi-Fi e se o app foi recompilado.";
  }
  return error instanceof Error
    ? error.message
    : "Não foi possível verificar a conexão com o servidor.";
}

async function loadCatalog() {
  catalogStatus.hidden = false;
  catalogStatus.textContent = "Carregando catálogo...";
  dollsGrid.replaceChildren();

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), HEALTH_TIMEOUT_MS);
  try {
    const response = await fetch(`${serverBaseUrl}/catalog/dolls`, {
      headers: { Accept: "application/json" },
      signal: controller.signal
    });
    if (!response.ok) {
      throw new Error(`O servidor respondeu com status ${response.status}.`);
    }
    const dolls = await response.json();
    if (!Array.isArray(dolls)) {
      throw new Error("A resposta do catálogo está em formato inesperado.");
    }
    catalog = dolls;
    renderCatalog();
  } catch (error) {
    catalogStatus.textContent = `Servidor conectado, mas o catálogo não carregou. ${error.message}`;
    connected = false;
    updateConnectionStatus("disconnected");
    connectionDetail.textContent = connectionFailureMessage(error);
  } finally {
    clearTimeout(timeout);
  }
}

serverSettingsToggle.addEventListener("click", () => {
  const opening = serverSettings.hidden;
  serverSettings.hidden = !opening;
  serverSettingsToggle.setAttribute("aria-expanded", String(opening));
  if (opening) serverUrlInput.focus();
});

document.querySelector("#server-settings-cancel").addEventListener("click", () => {
  serverSettings.hidden = true;
  serverSettingsToggle.setAttribute("aria-expanded", "false");
});

serverSettings.addEventListener("submit", event => {
  event.preventDefault();
  try {
    serverBaseUrl = normalizeServerUrl(serverUrlInput.value);
    localStorage.setItem(SERVER_KEY, serverBaseUrl);
    serverUrlInput.value = serverOrigin(serverBaseUrl);
    serverSettings.hidden = true;
    serverSettingsToggle.setAttribute("aria-expanded", "false");
    catalog = [];
    dollsGrid.replaceChildren();
    connected = false;
    clearTimeout(checkTimer);
    updateConnectionStatus("checking");
    nextCheckAt = Date.now();
    updateCountdown();
    checkServer();
  } catch (error) {
    serverUrlInput.setCustomValidity(error.message);
    serverUrlInput.reportValidity();
  }
});

serverUrlInput.addEventListener("input", () => serverUrlInput.setCustomValidity(""));

function renderCatalog() {
  const query = searchInput.value.trim().toLocaleLowerCase("pt-BR");
  const filtered = catalog.filter(doll => {
    const characters = Array.isArray(doll.personagens) ? doll.personagens.join(" ") : "";
    return [doll.nome, doll.colecao, characters]
      .filter(Boolean)
      .join(" ")
      .toLocaleLowerCase("pt-BR")
      .includes(query);
  });

  dollCount.textContent = String(filtered.length);
  dollsGrid.replaceChildren(...filtered.map(createDollCard));
  catalogStatus.hidden = filtered.length !== 0;
  catalogStatus.textContent = catalog.length === 0
    ? "O catálogo ainda não possui bonecas."
    : "Nenhuma boneca encontrada com esse termo.";
}

function createDollCard(doll) {
  const card = document.createElement("article");
  card.className = "doll-card";

  const monogram = document.createElement("div");
  monogram.className = "doll-monogram";
  monogram.setAttribute("aria-hidden", "true");
  monogram.textContent = (doll.nome || "MH").trim().slice(0, 2).toLocaleUpperCase("pt-BR");

  const details = document.createElement("div");
  details.className = "doll-details";

  const title = document.createElement("h3");
  title.textContent = doll.nome || "Boneca sem nome";
  details.append(title);

  const collection = document.createElement("p");
  collection.className = "doll-collection";
  collection.textContent = doll.colecao || "Coleção não informada";
  details.append(collection);

  const characters = document.createElement("p");
  characters.className = "doll-characters";
  characters.textContent = Array.isArray(doll.personagens)
    ? doll.personagens.join(" · ")
    : "Personagem não informado";
  details.append(characters);

  const price = document.createElement("p");
  price.className = "doll-price";
  price.textContent = formatPrice(doll.valor_estimado);
  details.append(price);

  if (typeof doll.variacao_7_dias === "number") {
    const variation = document.createElement("span");
    variation.className = `variation ${doll.variacao_7_dias >= 0 ? "positive" : "negative"}`;
    variation.textContent = `${doll.variacao_7_dias >= 0 ? "+" : ""}${formatPrice(doll.variacao_7_dias)} em 7 dias`;
    details.append(variation);
  }

  card.append(monogram, details);
  return card;
}

function formatPrice(value) {
  if (typeof value !== "number" || !Number.isFinite(value)) return "Estimativa indisponível";
  return new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
  }).format(value);
}

searchInput.addEventListener("input", renderCatalog);
showAuth();
