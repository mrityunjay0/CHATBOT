function token() {
  return localStorage.getItem("jwt") || "";
}

function setStatus() {
  const t = token();
  document.getElementById("status").innerHTML =
    t ? `<span class="ok">Logged in</span> (token saved)` : `<span class="err">Not logged in</span>`;
}

function authHeaders() {
  const t = token();
  if (!t) throw new Error("Login first");
  return { "Authorization": "Bearer " + t };
}

async function apiFetch(path, options = {}) {
  const headers = new Headers(options.headers || {});

  // Only set JSON content-type when sending a body
  if (options.body !== undefined && options.body !== null) {
    headers.set("Content-Type", "application/json");
  }

  const res = await fetch(path, {
    ...options,
    headers
  });

  const text = await res.text();
  let data;
  try { data = text ? JSON.parse(text) : {}; }
  catch { data = { raw: text }; }

  if (!res.ok) {
    const msg =
      data?.message || data?.error ||
      (typeof data === "object" ? JSON.stringify(data) : "") ||
      (res.status + " " + res.statusText);
    throw new Error(msg);
  }
  return data;
}

function show(elId, msg, ok = true) {
  const el = document.getElementById(elId);
  el.innerHTML = msg ? `<div class="${ok ? "ok" : "err"}">${msg}</div>` : "";
}

function escapeHtml(s) {
  return (s || "")
    .replaceAll("&","&amp;")
    .replaceAll("<","&lt;")
    .replaceAll(">","&gt;")
    .replaceAll('"',"&quot;")
    .replaceAll("'","&#039;");
}

function selectedProjectId() {
  const v = document.getElementById("projectSelect").value;
  if (!v) throw new Error("Select a project first");
  return Number(v);
}

function addChatLine(role, text) {
  const box = document.getElementById("chatBox");
  const div = document.createElement("div");
  div.className = "msg";
  div.innerHTML = `<b>${role}:</b> ${escapeHtml(text)}`;
  box.appendChild(div);
  box.scrollTop = box.scrollHeight;
}

async function register() {
  try {
    const email = document.getElementById("regEmail").value.trim();
    const password = document.getElementById("regPass").value;

    await apiFetch("/auth/register", {
      method: "POST",
      body: JSON.stringify({ email, password })
    });

    show("regOut", "Registered ✅ Now login.");
  } catch (e) {
    show("regOut", e.message, false);
  }
}

async function login() {
  try {
    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPass").value;

    const data = await apiFetch("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password })
    });

    localStorage.setItem("jwt", data.token);
    setStatus();
    show("loginOut", "Login successful ✅");
    await loadProjects();
  } catch (e) {
    show("loginOut", e.message, false);
  }
}

function logout() {
  localStorage.removeItem("jwt");
  setStatus();

  show("loginOut", "");
  show("projOut", "");
  show("promptOut", "");
  show("chatOut", "");
  show("histOut", "");

  document.getElementById("projectSelect").innerHTML = `<option value="">-- select project --</option>`;
  document.getElementById("promptList").textContent = "";
  document.getElementById("chatBox").innerHTML = "";
}

async function createProject() {
  try {
    const name = document.getElementById("projectName").value.trim();
    if (!name) throw new Error("Project name required");

    await apiFetch("/projects/create", {
      method: "POST",
      headers: authHeaders(),
      body: JSON.stringify({ name })
    });

    document.getElementById("projectName").value = "";
    show("projOut", "Project created ✅");
    await loadProjects();
  } catch (e) {
    show("projOut", e.message, false);
  }
}

async function loadProjects() {
  try {
    const projects = await apiFetch("/projects/getAll", {
      method: "GET",
      headers: authHeaders()
    });

    const sel = document.getElementById("projectSelect");
    sel.innerHTML = `<option value="">-- select project --</option>`;

    for (const p of projects) {
      const opt = document.createElement("option");
      opt.value = p.id;
      opt.textContent = `#${p.id} - ${p.name}`;
      sel.appendChild(opt);
    }

    show("projOut", `Loaded ${projects.length} project(s) ✅`);
  } catch (e) {
    show("projOut", e.message, false);
  }
}

async function loadPrompts() {
  try {
    const projectId = selectedProjectId();

    const prompts = await apiFetch(`/projects/${projectId}/prompts/getAll`, {
      method: "GET",
      headers: authHeaders()
    });

    show("promptOut", `Loaded ${prompts.length} prompt(s) ✅`);

    document.getElementById("promptList").textContent =
      prompts.map(p => `#${p.id} ${p.name}\n${p.content}\n---`).join("\n");
  } catch (e) {
    if (e.message.includes("Select a project first")) return;
    show("promptOut", e.message, false);
  }
}

async function createPrompt() {
  try {
    const projectId = selectedProjectId();
    const name = document.getElementById("promptName").value.trim();
    const content = document.getElementById("promptContent").value.trim();

    if (!name) throw new Error("Prompt name required");
    if (!content) throw new Error("Prompt content required");

    await apiFetch(`/projects/${projectId}/prompts/create`, {
      method: "POST",
      headers: authHeaders(),
      body: JSON.stringify({ name, content })
    });

    document.getElementById("promptName").value = "";
    document.getElementById("promptContent").value = "";

    show("promptOut", "Prompt created ✅");
    await loadPrompts();
  } catch (e) {
    show("promptOut", e.message, false);
  }
}

async function sendChat() {
  try {
    const projectId = selectedProjectId();
    const message = document.getElementById("chatMsg").value.trim();
    if (!message) throw new Error("Message required");

    addChatLine("user", message);
    document.getElementById("chatMsg").value = "";

    const data = await apiFetch(`/projects/${projectId}/chat`, {
      method: "POST",
      headers: authHeaders(),
      body: JSON.stringify({ message })
    });

    addChatLine("assistant", data.reply || "(no reply)");
    show("chatOut", "Sent ✅");
  } catch (e) {
    show("chatOut", e.message, false);
  }
}

async function loadHistory() {
  try {
    const projectId = selectedProjectId();

    const list = await apiFetch(`/projects/${projectId}/history`, {
      method: "GET",
      headers: authHeaders()
    });

    const box = document.getElementById("chatBox");
    box.innerHTML = "";

    for (const m of list) addChatLine(m.role, m.content);

    show("histOut", `History loaded (${list.length}) ✅`);
  } catch (e) {
    if (e.message.includes("Select a project first")) return;
    show("histOut", e.message, false);
  }
}

async function clearHistory() {
  try {
    const projectId = selectedProjectId();

    const data = await apiFetch(`/projects/${projectId}/delete`, {
      method: "DELETE",
      headers: authHeaders()
    });

    show("histOut", `Deleted: ${data.deleted} ✅ ${data.message || ""}`);
    await loadHistory();
  } catch (e) {
    show("histOut", e.message, false);
  }
}

function onProjectChange() {
  document.getElementById("promptList").textContent = "";
  document.getElementById("chatBox").innerHTML = "";
  loadPrompts();
  loadHistory();
}

document.addEventListener("DOMContentLoaded", () => {
  setStatus();

  document.getElementById("regBtn").onclick = register;
  document.getElementById("loginBtn").onclick = login;
  document.getElementById("logoutBtn").onclick = logout;

  document.getElementById("createProjBtn").onclick = createProject;
  document.getElementById("refreshProjBtn").onclick = loadProjects;

  document.getElementById("createPromptBtn").onclick = createPrompt;
  document.getElementById("refreshPromptBtn").onclick = loadPrompts;

  document.getElementById("sendBtn").onclick = sendChat;
  document.getElementById("loadHistBtn").onclick = loadHistory;
  document.getElementById("clearHistBtn").onclick = clearHistory;

  document.getElementById("projectSelect").onchange = onProjectChange;
});