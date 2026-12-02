import { API_BASE_URL as DEFAULT_API_BASE_URL } from "./config.js";
import "./style.css";

const PROFILE_KEY = "mh-collection.mobile.profile.v1";
const SERVER_KEY = "mh-collection.mobile.server.v1";
const LIBRARY_KEY = "mh-collection.mobile.library.v1";
const HASH_ITERATIONS = 310_000;
const SCAN_INTERVAL_MS = 5_000;
const HEALTH_TIMEOUT_MS = 3_000;
const SWIPE_THRESHOLD_PX = 55;
const SCREEN_NAMES = ["Servidor", "Catálogo", "Whish List", "Coleção Pessoal"];
const encoder = new TextEncoder();

const authScreen = document.querySelector("#auth-screen");
const authTitle = document.querySelector("#auth-title");
const appScreen = document.querySelector("#app-screen");
const swipeStage = document.querySelector("#swipe-stage");
const screenIndicator = document.querySelector("#screen-indicator");
const appPages = ["server", "catalog", "wishlist", "collection"]
  .map(name => document.querySelector(`#${name}-screen`));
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
const serverSettings = document.querySelector("#server-settings");
const serverUrlInput = document.querySelector("#server-url");
const connectionLost = document.querySelector("#connection-lost");
const connectionLostMessage = document.querySelector("#connection-lost-message");
const apkDownload = document.querySelector("#apk-download");
const libraryError = document.querySelector("#library-error");
const wishlistGrid = document.querySelector("#wishlist-grid");
const wishlistCount = document.querySelector("#wishlist-count");
const wishlistEmpty = document.querySelector("#wishlist-empty");
const collectionGrid = document.querySelector("#collection-grid");
const collectionCount = document.querySelector("#collection-count");
const collectionEmpty = document.querySelector("#collection-empty");

let profile;
let catalog = [];
let library = emptyLibrary();
let libraryLoadError = null;
let unlocked = false;
let connected = false;
let hasLostConnection = false;
let serverBaseUrl = loadServerBaseUrl();
let nextCheckAt = 0;
let checkTimer = null;
let countdownTimer = null;
let checkInProgress = false;
let currentScreen = 0;
let touchStart = null;
const pendingLibraryActions = new Set();

function emptyLibrary() {
  return {
    wishlist: [],
    collection: []
  };
}

function readLibrary() {
  const saved = localStorage.getItem(LIBRARY_KEY);
  if (!saved) return emptyLibrary();

  const parsed = JSON.parse(saved);
  const isRecord = value => value !== null && typeof value === "object" && !Array.isArray(value);
  const hasId = value => typeof value === "number" && Number.isFinite(value)
    || typeof value === "string" && value.length > 0;
  const isDoll = value => isRecord(value) && hasId(value.idmh);
  const isAccessory = value => isRecord(value) && hasId(value.idmh);
  if (!parsed || !Array.isArray(parsed.wishlist)
      || !Array.isArray(parsed.collection)
      || !parsed.wishlist.every(item =>
        isRecord(item) && isDoll(item.doll) && typeof item.note === "string"
        && (item.accessoriesKnown === undefined || typeof item.accessoriesKnown === "boolean")
        && (item.accessories === undefined
          || Array.isArray(item.accessories) && item.accessories.every(isAccessory)))
      || !parsed.collection.every(item =>
        isRecord(item) && isDoll(item.doll)
        && (item.accessoriesKnown === undefined || typeof item.accessoriesKnown === "boolean")
        && (item.accessories === undefined
          || Array.isArray(item.accessories) && item.accessories.every(isAccessory))
        && Array.isArray(item.instances) && item.instances.length > 0
        && item.instances.every(instance =>
          isRecord(instance) && typeof instance.id === "string"
          && typeof instance.note === "string" && Array.isArray(instance.accessories)
          && instance.accessories.every(accessoryId => typeof accessoryId === "string")))) {
    throw new Error("Os dados locais da coleção estão inválidos.");
  }
  const legacyAccessories = isRecord(parsed.accessoriesByDoll)
    ? parsed.accessoriesByDoll
    : {};
  const migrateAccessories = item => {
    if (item.accessoriesKnown === true && Array.isArray(item.accessories)) return item;
    const savedAccessories = legacyAccessories[String(item.doll.idmh)];
    return Array.isArray(savedAccessories) && savedAccessories.every(isAccessory)
      ? { ...item, accessories: savedAccessories, accessoriesKnown: true }
      : { ...item, accessories: [], accessoriesKnown: false };
  };
  return {
    wishlist: parsed.wishlist.map(migrateAccessories),
    collection: parsed.collection.map(migrateAccessories)
  };
}

try {
  library = readLibrary();
  const saved = localStorage.getItem(LIBRARY_KEY);
  if (saved && saved !== JSON.stringify(library)) {
    try {
      localStorage.setItem(LIBRARY_KEY, JSON.stringify(library));
    } catch {
      libraryLoadError = "Não foi possível remover do armazenamento local os dados do catálogo que não estão na sua Whish List ou Coleção Pessoal.";
    }
  }
} catch (error) {
  libraryLoadError = error instanceof Error
    ? error.message
    : "Não foi possível ler os dados locais da coleção.";
}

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
  hasLostConnection = false;
  clearTimeout(checkTimer);
  clearInterval(countdownTimer);
  appScreen.hidden = true;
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
  appScreen.hidden = false;
  greeting.textContent = profile.name;
  serverUrlInput.value = serverOrigin(serverBaseUrl);
  apkDownload.href = `${serverBaseUrl}/app/download`;
  showLibraryError(libraryLoadError);
  catalog = savedDolls();
  renderCatalog();
  renderLibraries();
  showScreen(0);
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
  if (state === "disconnected") {
    hasLostConnection = true;
  } else if (state === "connected") {
    hasLostConnection = false;
  }
  connectionIndicator.dataset.state = state;
  connectionLabel.textContent = message || ({
    checking: "Verificando servidor...",
    connected: "Conectado",
    disconnected: "Sem conexão"
  })[state];
  connectionDetail.hidden = state !== "disconnected";
  connectionLost.hidden = !hasLostConnection;
  connectionLostMessage.textContent = connectionDetail.textContent;
}

function showLibraryError(message) {
  libraryError.textContent = message
    ? `${message} Não será possível salvar alterações locais. Se os dados estiverem inválidos, limpe os dados do aplicativo para recriá-los.`
    : "";
  libraryError.hidden = !message;
}

function saveLibrary(nextLibrary) {
  if (libraryLoadError) {
    showLibraryError(libraryLoadError);
    return false;
  }
  try {
    const persistedLibrary = {
      wishlist: nextLibrary.wishlist,
      collection: nextLibrary.collection
    };
    localStorage.setItem(LIBRARY_KEY, JSON.stringify(persistedLibrary));
    library = persistedLibrary;
    showLibraryError(null);
    if (!connected) catalog = savedDolls();
    return true;
  } catch (error) {
    showLibraryError(error instanceof Error
      ? `Não foi possível salvar a coleção neste dispositivo: ${error.message}`
      : "Não foi possível salvar a coleção neste dispositivo.");
    return false;
  }
}

function showScreen(index) {
  const nextScreen = Math.max(0, Math.min(SCREEN_NAMES.length - 1, index));
  const changed = currentScreen !== nextScreen;
  currentScreen = nextScreen;
  appPages.forEach((page, pageIndex) => {
    page.hidden = pageIndex !== currentScreen;
  });
  screenIndicator.textContent = `${SCREEN_NAMES[currentScreen]} · deslize para navegar`;
  if (changed) swipeStage.focus({ preventScroll: true });
}

function savedDolls(source = library) {
  const dolls = new Map();
  for (const item of [...source.wishlist, ...source.collection]) {
    dolls.set(String(item.doll.idmh), item.doll);
  }
  return [...dolls.values()];
}

function isTextEntry(target) {
  return target instanceof Element
    && Boolean(target.closest("input, textarea, select, [contenteditable='true']"));
}

swipeStage.addEventListener("touchstart", event => {
  if (event.touches.length !== 1 || isTextEntry(event.target)) {
    touchStart = null;
    return;
  }
  const touch = event.touches[0];
  touchStart = { x: touch.clientX, y: touch.clientY };
}, { passive: true });

swipeStage.addEventListener("touchend", event => {
  if (!touchStart || event.changedTouches.length !== 1) return;
  const touch = event.changedTouches[0];
  const deltaX = touch.clientX - touchStart.x;
  const deltaY = touch.clientY - touchStart.y;
  touchStart = null;
  if (Math.abs(deltaX) < SWIPE_THRESHOLD_PX || Math.abs(deltaX) <= Math.abs(deltaY)) return;
  showScreen(currentScreen + (deltaX < 0 ? 1 : -1));
}, { passive: true });

swipeStage.addEventListener("touchcancel", () => {
  touchStart = null;
}, { passive: true });

swipeStage.addEventListener("keydown", event => {
  if (isTextEntry(event.target)) return;
  if (event.key === "ArrowRight") {
    showScreen(currentScreen + 1);
  } else if (event.key === "ArrowLeft") {
    showScreen(currentScreen - 1);
  }
});

document.querySelector("#check-server-button").addEventListener("click", () => {
  clearTimeout(checkTimer);
  nextCheckAt = Date.now();
  updateCountdown();
  checkServer();
});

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
    connectionDetail.textContent = connectionFailureMessage(error);
    updateConnectionStatus("disconnected");
    catalog = savedDolls();
    renderCatalog();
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
    return "Falha de rede/CORS. Confira o IP, a porta, o Wi-Fi e as permissões de acesso.";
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
    const dollsById = new Map(dolls.map(doll => [String(doll.idmh), doll]));
    const next = {
      ...library,
      wishlist: library.wishlist.map(item => ({
        ...item,
        doll: dollsById.get(String(item.doll.idmh)) || item.doll
      })),
      collection: library.collection.map(item => ({
        ...item,
        doll: dollsById.get(String(item.doll.idmh)) || item.doll
      }))
    };
    saveLibrary(next);
    renderCatalog();
  } catch (error) {
    connected = false;
    connectionDetail.textContent = connectionFailureMessage(error);
    updateConnectionStatus("disconnected");
    catalog = savedDolls();
    renderCatalog();
  } finally {
    clearTimeout(timeout);
  }
}

serverSettings.addEventListener("submit", event => {
  event.preventDefault();
  try {
    serverBaseUrl = normalizeServerUrl(serverUrlInput.value);
    localStorage.setItem(SERVER_KEY, serverBaseUrl);
    serverUrlInput.value = serverOrigin(serverBaseUrl);
    apkDownload.href = `${serverBaseUrl}/app/download`;
    catalog = savedDolls();
    renderCatalog();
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
  if (!connected && catalog.length > 0) {
    catalogStatus.hidden = false;
    catalogStatus.textContent = filtered.length > 0
      ? "Exibindo catálogo salvo neste dispositivo."
      : "Nenhuma boneca encontrada no catálogo salvo.";
  } else {
    catalogStatus.hidden = filtered.length !== 0;
    catalogStatus.textContent = catalog.length === 0
      ? connected
        ? "O catálogo ainda não possui bonecas."
        : "Aguardando conexão para carregar o catálogo."
      : "Nenhuma boneca encontrada com esse termo.";
  }
}

function createDollCard(doll) {
  const card = document.createElement("article");
  card.className = "doll-card";
  const dollId = doll.idmh;
  const accessoriesPanelId = `doll-accessories-${dollId}`;

  const monogram = document.createElement("div");
  monogram.className = "doll-monogram";
  monogram.setAttribute("aria-hidden", "true");
  monogram.textContent = (doll.nome || "MH").trim().slice(0, 2).toLocaleUpperCase("pt-BR");

  const details = document.createElement("div");
  details.className = "doll-details";

  const title = document.createElement("span");
  title.className = "doll-name";
  title.textContent = doll.nome || "Boneca sem nome";
  details.append(title);

  const collection = document.createElement("span");
  collection.className = "doll-collection";
  collection.textContent = doll.colecao || "Coleção não informada";
  details.append(collection);

  const characters = document.createElement("span");
  characters.className = "doll-characters";
  characters.textContent = Array.isArray(doll.personagens)
    ? doll.personagens.join(" · ")
    : "Personagem não informado";
  details.append(characters);

  const price = document.createElement("span");
  price.className = "doll-price";
  price.textContent = formatPrice(doll.valor_estimado);
  details.append(price);

  if (typeof doll.variacao_7_dias === "number") {
    const variation = document.createElement("span");
    variation.className = `variation ${doll.variacao_7_dias >= 0 ? "positive" : "negative"}`;
    variation.textContent = `${doll.variacao_7_dias >= 0 ? "+" : ""}${formatPrice(doll.variacao_7_dias)} em 7 dias`;
    details.append(variation);
  }

  const accessories = document.createElement("section");
  accessories.id = accessoriesPanelId;
  accessories.className = "accessories-panel";
  accessories.hidden = true;
  const accessoriesTitle = document.createElement("h4");
  accessoriesTitle.textContent = "Acessórios";
  const accessoriesContent = document.createElement("div");
  accessoriesContent.className = "accessories-content";
  accessoriesContent.append(accessoriesMessage("Carregando acessórios..."));
  accessories.append(accessoriesTitle, accessoriesContent);

  const summary = document.createElement("button");
  summary.className = "doll-summary";
  summary.type = "button";
  summary.setAttribute("aria-expanded", "false");
  summary.setAttribute("aria-controls", accessoriesPanelId);

  const toggle = document.createElement("span");
  toggle.className = "doll-toggle";
  toggle.setAttribute("aria-hidden", "true");
  toggle.textContent = "⌄";
  summary.append(monogram, details, toggle);

  summary.addEventListener("click", () => {
    const opening = accessories.hidden;
    accessories.hidden = !opening;
    summary.setAttribute("aria-expanded", String(opening));
    if (opening) {
      loadAccessories(dollId, accessories);
    }
  });

  const actions = document.createElement("div");
  actions.className = "doll-actions";

  const wishlistButton = document.createElement("button");
  wishlistButton.type = "button";
  wishlistButton.className = "secondary-button";
  const wished = library.wishlist.some(item => String(item.doll.idmh) === String(dollId));
  wishlistButton.textContent = wished ? "Remover da Whish List" : "Adicionar à Whish List";
  wishlistButton.addEventListener("click", () => toggleWishlist(doll));

  const collectionButton = document.createElement("button");
  collectionButton.type = "button";
  collectionButton.className = "primary-button compact-button";
  const owned = library.collection.find(item => String(item.doll.idmh) === String(dollId));
  collectionButton.textContent = owned
    ? `Tenho ${owned.instances.length} · adicionar outra`
    : "Adicionar à Coleção";
  collectionButton.addEventListener("click", () => addToCollection(doll));
  actions.append(wishlistButton, collectionButton);

  card.append(summary, actions, accessories);
  return card;
}

function accessoriesMessage(text) {
  const message = document.createElement("p");
  message.className = "accessories-message";
  message.textContent = text;
  return message;
}

async function loadAccessories(dollId, panel) {
  const savedAccessories = savedAccessoriesFor(dollId);
  if (savedAccessories !== null) {
    renderAccessories(panel, savedAccessories);
    return;
  }

  const content = panel.querySelector(".accessories-content");
  content.replaceChildren(accessoriesMessage("Carregando acessórios..."));
  try {
    const accessories = await fetchAccessories(dollId);
    if (accessories === null) {
      content.replaceChildren(accessoriesMessage("Conecte-se ao servidor para carregar os acessórios."));
    } else {
      renderAccessories(panel, accessories);
    }
  } catch (error) {
    content.replaceChildren(accessoriesMessage(error instanceof Error
      ? `Não foi possível carregar os acessórios. ${connectionFailureMessage(error)}`
      : "Não foi possível carregar os acessórios."));
  }
}

function savedAccessoriesFor(dollId) {
  const savedItem = [...library.wishlist, ...library.collection].find(
    item => String(item.doll.idmh) === String(dollId) && item.accessoriesKnown);
  return savedItem?.accessoriesKnown ? savedItem.accessories : null;
}

async function fetchAccessories(dollId) {
  const saved = savedAccessoriesFor(dollId);
  if (saved !== null) return saved;

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), HEALTH_TIMEOUT_MS);
  try {
    const response = await fetch(
      `${serverBaseUrl}/catalog/dolls/${encodeURIComponent(dollId)}/accessories`,
      { headers: { Accept: "application/json" }, signal: controller.signal }
    );
    if (!response.ok) {
      throw new Error(`O servidor respondeu com status ${response.status}.`);
    }
    const accessories = await response.json();
    if (!Array.isArray(accessories)) {
      throw new Error("A resposta dos acessórios está em formato inesperado.");
    }
    const isSavedDoll = library.wishlist.some(
      item => String(item.doll.idmh) === String(dollId))
      || library.collection.some(item => String(item.doll.idmh) === String(dollId));
    if (!isSavedDoll) return accessories;

    const next = {
      ...library,
      wishlist: library.wishlist.map(item =>
        String(item.doll.idmh) === String(dollId)
          ? { ...item, accessories, accessoriesKnown: true }
          : item),
      collection: library.collection.map(item =>
        String(item.doll.idmh) === String(dollId)
          ? { ...item, accessories, accessoriesKnown: true }
          : item)
    };
    saveLibrary(next);
    renderLibraries();
    return accessories;
  } finally {
    clearTimeout(timeout);
  }
}

function renderAccessories(panel, accessories) {
  const content = panel.querySelector(".accessories-content");
  if (accessories.length === 0) {
    content.replaceChildren(accessoriesMessage("Esta boneca não possui acessórios cadastrados."));
    return;
  }

  const list = document.createElement("ul");
  list.className = "accessories-list";
  for (const accessory of accessories) {
    const item = document.createElement("li");
    item.className = "accessory-item";
    const name = document.createElement("span");
    name.textContent = accessory.nome || "Acessório sem nome";
    const price = document.createElement("span");
    price.className = "accessory-price";
    price.textContent = formatPrice(accessory.valor_estimado);
    item.append(name, price);
    list.append(item);
  }
  content.replaceChildren(list);
}

function toggleWishlist(doll) {
  const dollId = String(doll.idmh);
  const existing = library.wishlist.some(item => String(item.doll.idmh) === dollId);
  if (existing) {
    const saved = saveLibrary({
      ...library,
      wishlist: library.wishlist.filter(item => String(item.doll.idmh) !== dollId)
    });
    if (saved) {
      showAppFeedback(`${doll.nome} foi removida da Whish List.`);
      renderLibraries();
      renderCatalog();
    }
    return;
  }

  addToWishlist(doll);
}

async function addToWishlist(doll) {
  const dollId = String(doll.idmh);
  if (pendingLibraryActions.has(dollId)
      || library.wishlist.some(item => String(item.doll.idmh) === dollId)) return;
  pendingLibraryActions.add(dollId);
  try {
    let accessories = savedAccessoriesFor(doll.idmh);
    let accessoriesKnown = accessories !== null;
    let loadError = null;
    if (!accessoriesKnown) {
      try {
        accessories = await fetchAccessories(doll.idmh);
        accessoriesKnown = true;
      } catch (error) {
        loadError = error;
        accessories = [];
      }
    }
    const next = {
      ...library,
      wishlist: [
        ...library.wishlist,
        { doll, note: "", accessories, accessoriesKnown }
      ]
    };
    if (saveLibrary(next)) {
      showAppFeedback(loadError
        ? `${doll.nome} foi salva na Whish List. Os acessórios serão carregados quando o servidor estiver disponível.`
        : `${doll.nome} foi adicionada à Whish List.`);
      renderLibraries();
      renderCatalog();
    }
  } finally {
    pendingLibraryActions.delete(dollId);
  }
}

async function addToCollection(doll) {
  const dollId = String(doll.idmh);
  if (pendingLibraryActions.has(dollId)) return;
  pendingLibraryActions.add(dollId);
  try {
    const cachedEntry = library.collection.find(
      item => String(item.doll.idmh) === dollId);
    let accessories = cachedEntry?.accessories ?? savedAccessoriesFor(doll.idmh);
    let accessoriesKnown = cachedEntry?.accessoriesKnown ?? accessories !== null;
    let loadError = null;
    if (!accessoriesKnown) {
      try {
        accessories = await fetchAccessories(doll.idmh);
        accessoriesKnown = true;
      } catch (error) {
        loadError = error;
        accessories = [];
      }
    }

    const existingIndex = library.collection.findIndex(
      item => String(item.doll.idmh) === dollId);
    const existing = existingIndex >= 0 ? library.collection[existingIndex] : null;
    const instance = {
      id: crypto.randomUUID(),
      note: "",
      accessories: []
    };
    const entry = existing
      ? { ...existing, doll, accessories, accessoriesKnown, instances: [...existing.instances, instance] }
      : { doll, accessories, accessoriesKnown, instances: [instance] };
    const collection = existing
      ? library.collection.map((item, index) => index === existingIndex ? entry : item)
      : [...library.collection, entry];
    const next = {
      ...library,
      collection,
      wishlist: library.wishlist.filter(item => String(item.doll.idmh) !== dollId)
    };
    if (saveLibrary(next)) {
      showAppFeedback(loadError
        ? `${doll.nome} foi salva na coleção. Os acessórios serão carregados quando o servidor estiver disponível.`
        : `${doll.nome} foi adicionada à Coleção Pessoal.`);
      renderLibraries();
      renderCatalog();
    }
  } finally {
    pendingLibraryActions.delete(dollId);
  }
}

function showAppFeedback(message) {
  const feedback = document.querySelector("#app-feedback");
  feedback.textContent = message || "";
  feedback.hidden = !message;
}

function renderLibraries() {
  const wishlist = library.wishlist;
  wishlistCount.textContent = String(wishlist.length);
  wishlistEmpty.hidden = wishlist.length !== 0;
  wishlistGrid.replaceChildren(...wishlist.map(createWishlistCard));

  const collection = library.collection;
  const totalCopies = collection.reduce((sum, item) => sum + item.instances.length, 0);
  collectionCount.textContent = String(totalCopies);
  collectionEmpty.hidden = collection.length !== 0;
  collectionGrid.replaceChildren(...collection.map(createCollectionCard));
}

function createLibraryDollSummary(doll) {
  const summary = document.createElement("div");
  summary.className = "library-doll-summary";

  const monogram = document.createElement("div");
  monogram.className = "doll-monogram";
  monogram.setAttribute("aria-hidden", "true");
  monogram.textContent = (doll.nome || "MH").trim().slice(0, 2).toLocaleUpperCase("pt-BR");

  const details = document.createElement("div");
  details.className = "doll-details";
  const name = document.createElement("span");
  name.className = "doll-name";
  name.textContent = doll.nome || "Boneca sem nome";
  const collectionName = document.createElement("span");
  collectionName.className = "doll-collection";
  collectionName.textContent = doll.colecao || "Coleção não informada";
  details.append(name, collectionName);
  summary.append(monogram, details);
  return summary;
}

function createWishlistCard(item) {
  const card = document.createElement("article");
  card.className = "library-card";
  card.append(createLibraryDollSummary(item.doll));

  const noteLabel = document.createElement("label");
  noteLabel.className = "note-label";
  noteLabel.textContent = "Anotações";
  const note = document.createElement("textarea");
  note.className = "note-input";
  note.rows = 3;
  note.maxLength = 4000;
  note.placeholder = "Escreva suas anotações sobre esta boneca";
  note.value = item.note;
  note.dataset.wishlistId = String(item.doll.idmh);
  noteLabel.append(note);
  card.append(noteLabel);

  const actions = document.createElement("div");
  actions.className = "library-actions";
  const addButton = document.createElement("button");
  addButton.type = "button";
  addButton.className = "primary-button compact-button";
  addButton.textContent = "Adicionar à Coleção";
  addButton.addEventListener("click", () => addToCollection(item.doll));
  const removeButton = document.createElement("button");
  removeButton.type = "button";
  removeButton.className = "text-button";
  removeButton.textContent = "Remover da Whish List";
  removeButton.addEventListener("click", () => toggleWishlist(item.doll));
  actions.append(addButton, removeButton);
  card.append(actions);
  return card;
}

function createCollectionCard(entry) {
  const card = document.createElement("article");
  card.className = "library-card collection-card";
  card.append(createLibraryDollSummary(entry.doll));

  const count = document.createElement("p");
  count.className = "owned-count";
  count.textContent = `Você tem ${entry.instances.length} ${entry.instances.length === 1 ? "unidade" : "unidades"}.`;
  card.append(count);

  for (const [index, instance] of entry.instances.entries()) {
    const copy = document.createElement("section");
    copy.className = "collection-copy";
    copy.dataset.instanceId = instance.id;
    const heading = document.createElement("h3");
    heading.textContent = `Exemplar ${index + 1}`;
    copy.append(heading);

    const noteLabel = document.createElement("label");
    noteLabel.className = "note-label";
    noteLabel.textContent = "Anotações deste exemplar";
    const note = document.createElement("textarea");
    note.className = "note-input";
    note.rows = 3;
    note.maxLength = 4000;
    note.placeholder = "Condição, local onde guarda, detalhes...";
    note.value = instance.note;
    note.dataset.collectionDollId = String(entry.doll.idmh);
    note.dataset.instanceId = instance.id;
    noteLabel.append(note);
    copy.append(noteLabel);

    const checklist = document.createElement("fieldset");
    checklist.className = "accessory-checklist";
    const legend = document.createElement("legend");
    legend.textContent = "Acessórios que este exemplar possui";
    checklist.append(legend);
    if (!entry.accessoriesKnown) {
      const message = accessoriesMessage(
        "A lista de acessórios ainda não está salva. Conecte ao servidor e abra esta boneca no Catálogo.");
      checklist.append(message);
    } else if (entry.accessories.length === 0) {
      checklist.append(accessoriesMessage("Nenhum acessório cadastrado para esta boneca."));
    } else {
      for (const accessory of entry.accessories) {
        const label = document.createElement("label");
        label.className = "accessory-checkbox";
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = instance.accessories.includes(String(accessory.idmh));
        checkbox.dataset.collectionDollId = String(entry.doll.idmh);
        checkbox.dataset.instanceId = instance.id;
        checkbox.dataset.accessoryId = String(accessory.idmh);
        const name = document.createElement("span");
        name.textContent = accessory.nome || "Acessório sem nome";
        label.append(checkbox, name);
        checklist.append(label);
      }
    }
    copy.append(checklist);

    const removeCopy = document.createElement("button");
    removeCopy.type = "button";
    removeCopy.className = "text-button remove-copy";
    removeCopy.textContent = "Remover este exemplar";
    removeCopy.addEventListener("click", () => removeCollectionCopy(entry.doll.idmh, instance.id));
    copy.append(removeCopy);
    card.append(copy);
  }

  const addCopy = document.createElement("button");
  addCopy.type = "button";
  addCopy.className = "secondary-button";
  addCopy.textContent = "Adicionar outro exemplar";
  addCopy.addEventListener("click", () => addToCollection(entry.doll));
  card.append(addCopy);
  return card;
}

function updateCollectionEntry(dollId, updater, render = true) {
  const entryIndex = library.collection.findIndex(
    item => String(item.doll.idmh) === String(dollId));
  if (entryIndex < 0) return;
  const collection = library.collection.map((entry, index) =>
    index === entryIndex ? updater(entry) : entry);
  if (saveLibrary({ ...library, collection }) && render) renderLibraries();
}

function removeCollectionCopy(dollId, instanceId) {
  const entry = library.collection.find(
    item => String(item.doll.idmh) === String(dollId));
  if (!entry) return;
  const instances = entry.instances.filter(instance => instance.id !== instanceId);
  const collection = instances.length === 0
    ? library.collection.filter(item => String(item.doll.idmh) !== String(dollId))
    : library.collection.map(item => String(item.doll.idmh) === String(dollId)
      ? { ...item, instances }
      : item);
  if (saveLibrary({ ...library, collection })) {
    showAppFeedback(instances.length === 0
      ? `${entry.doll.nome} foi removida da Coleção Pessoal.`
      : "Exemplar removido da Coleção Pessoal.");
    renderLibraries();
    renderCatalog();
  }
}

wishlistGrid.addEventListener("input", event => {
  const note = event.target.closest("textarea[data-wishlist-id]");
  if (!note) return;
  const id = note.dataset.wishlistId;
  const wishlist = library.wishlist.map(item =>
    String(item.doll.idmh) === id ? { ...item, note: note.value } : item);
  saveLibrary({ ...library, wishlist });
});

collectionGrid.addEventListener("input", event => {
  const note = event.target.closest("textarea[data-collection-doll-id]");
  if (!note) return;
  updateCollectionEntry(note.dataset.collectionDollId, entry => ({
    ...entry,
    instances: entry.instances.map(instance =>
      instance.id === note.dataset.instanceId
        ? { ...instance, note: note.value }
        : instance)
  }), false);
});

collectionGrid.addEventListener("change", event => {
  const checkbox = event.target.closest("input[data-accessory-id]");
  if (!checkbox) return;
  updateCollectionEntry(checkbox.dataset.collectionDollId, entry => ({
    ...entry,
    instances: entry.instances.map(instance => {
      if (instance.id !== checkbox.dataset.instanceId) return instance;
      const selected = new Set(instance.accessories);
      if (checkbox.checked) selected.add(checkbox.dataset.accessoryId);
      else selected.delete(checkbox.dataset.accessoryId);
      return { ...instance, accessories: [...selected] };
    })
  }), false);
});

function formatPrice(value) {
  if (typeof value !== "number" || !Number.isFinite(value)) return "Estimativa indisponível";
  return new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
  }).format(value);
}

searchInput.addEventListener("input", renderCatalog);
showAuth();
