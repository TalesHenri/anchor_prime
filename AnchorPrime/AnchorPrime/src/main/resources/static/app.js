const state = {
    token: localStorage.getItem("token"),
    usuario: null,
    pedidos: []
};

const $ = (selector) => document.querySelector(selector);
const money = (value) => Number(value || 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
const date = (value) => value ? new Date(value).toLocaleDateString("pt-BR", { timeZone: "UTC" }) : "";
const datetime = (value) => value ? new Date(value).toLocaleString("pt-BR") : "";

document.querySelectorAll("[data-auth-tab]").forEach((button) => {
    button.addEventListener("click", () => {
        document.querySelectorAll("[data-auth-tab]").forEach((tab) => tab.classList.remove("active"));
        button.classList.add("active");
        $("#loginForm").classList.toggle("hidden", button.dataset.authTab !== "login");
        $("#cadastroForm").classList.toggle("hidden", button.dataset.authTab !== "cadastro");
    });
});

$("#loginForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.target));
    await login(data);
});

$("#cadastroForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.target));
    data.telefone = null;
    data.cpf = null;
    await api("/api/auth/cadastro-cliente", { method: "POST", body: data, auth: false });
    await login({ identificador: data.email, senha: data.senha });
});

$("#pedidoForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = event.target;
    const data = Object.fromEntries(new FormData(form));
    const id = data.id;
    delete data.id;
    data.quantidade = Number(data.quantidade);
    data.valorUnitario = Number(data.valorUnitario);
    data.dataEntrega = data.dataEntrega || null;

    await api(id ? `/api/pedidos/${id}` : "/api/pedidos", {
        method: id ? "PUT" : "POST",
        body: data
    });
    form.reset();
    $("#submitPedido").textContent = "Confirmar";
    $("#cancelEdit").classList.add("hidden");
    await loadPedidos();
    toast(id ? "Pedido alterado." : "Pedido confirmado.");
});

$("#cancelEdit").addEventListener("click", () => {
    $("#pedidoForm").reset();
    $("#pedidoForm [name=id]").value = "";
    $("#submitPedido").textContent = "Confirmar";
    $("#cancelEdit").classList.add("hidden");
});

$("#logoutButton").addEventListener("click", () => {
    localStorage.removeItem("token");
    location.reload();
});

$("#alertButton").addEventListener("click", async () => {
    $("#alertPanel").classList.toggle("hidden");
    await loadAlertas(true);
});

$("#newUserButton").addEventListener("click", async () => {
    $("#usersPanel").classList.remove("hidden");
    $("#supplierUserForm").classList.toggle("hidden");
    await loadUsuarios();
    $("#usersPanel").scrollIntoView({ behavior: "smooth", block: "start" });
});

$("#manageUsersButton").addEventListener("click", async () => {
    $("#usersPanel").classList.toggle("hidden");
    $("#supplierUserForm").classList.add("hidden");
    await loadUsuarios();
    if (!$("#usersPanel").classList.contains("hidden")) {
        $("#usersPanel").scrollIntoView({ behavior: "smooth", block: "start" });
    }
});

$("#historyButton").addEventListener("click", async () => {
    $("#historyPanel").classList.toggle("hidden");
    $("#activeTable").classList.toggle("hidden");
    $("#pedidoForm").classList.toggle("hidden", !$("#historyPanel").classList.contains("hidden") || state.usuario.role !== "CLIENT");
    if (!$("#historyPanel").classList.contains("hidden")) {
        await loadHistory();
    }
});

$("#loadHistoryButton").addEventListener("click", loadHistory);

$("#supplierUserForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.target));
    data.telefone = null;
    data.cpf = null;
    await api("/api/usuarios", { method: "POST", body: data });
    event.target.reset();
    $("#supplierUserForm").classList.add("hidden");
    await loadUsuarios();
    toast("Acesso da Fornecedor Beta criado.");
});

async function login(data) {
    const response = await api("/api/auth/login", { method: "POST", body: data, auth: false });
    state.token = response.token;
    localStorage.setItem("token", state.token);
    await boot();
}

async function boot() {
    if (!state.token) return showAuth();
    try {
        state.usuario = await api("/api/auth/me");
        document.body.classList.add("logged-in");
        $("#empresaBadge").textContent = `${state.usuario.empresa} - ${state.usuario.role}`;
        $("#auth").classList.add("hidden");
        $("#app").classList.remove("hidden");
        $("#adminActions").classList.toggle("hidden", state.usuario.role !== "SUPPLIER_ADMIN");
        $("#pedidoForm").classList.toggle("hidden", state.usuario.role !== "CLIENT");
        await loadPedidos();
        await loadAlertas(false);
        setInterval(() => loadAlertas(false), 15000);
        if ("serviceWorker" in navigator) {
            navigator.serviceWorker.register("/sw.js").catch(() => {});
        }
        // Solicitar permissão de notificação para usuários Fornecedor Beta
        if (state.usuario.role === "SUPPLIER" || state.usuario.role === "SUPPLIER_ADMIN") {
            solicitarPermissaoNotificacao();
        }
    } catch (error) {
        localStorage.removeItem("token");
        showAuth();
    }
}

function showAuth() {
    document.body.classList.remove("logged-in");
    $("#auth").classList.remove("hidden");
    $("#app").classList.add("hidden");
}

async function loadPedidos() {
    state.pedidos = await api("/api/pedidos");
    updateAutocompleteOptions();
    const body = $("#pedidosBody");
    body.innerHTML = "";
    state.pedidos.forEach((pedido) => body.appendChild(renderPedido(pedido)));
}

function updateAutocompleteOptions() {
    fillDatalist("#marcaOptions", state.pedidos.map((pedido) => pedido.marca));
    fillDatalist("#itemOptions", state.pedidos.map((pedido) => pedido.item));
}

function fillDatalist(selector, values) {
    const uniqueValues = [...new Set(values.filter((value) => value && value.trim()))].sort((a, b) => a.localeCompare(b, "pt-BR"));
    $(selector).innerHTML = uniqueValues.map((value) => `<option value="${escapeHtml(value)}"></option>`).join("");
}

function renderPedido(pedido) {
    const tr = document.createElement("tr");
    const Fornecedor Beta = state.usuario.role === "SUPPLIER" || state.usuario.role === "SUPPLIER_ADMIN";
    const statusOptions = Fornecedor Beta ? ["PENDENTE", "PRODUZINDO", "ENTREGUE"] : ["PENDENTE", "ENTREGUE"];
    tr.innerHTML = `
        <td>${escapeHtml(pedido.proposito)}</td>
        <td>${escapeHtml(pedido.solicitante)}<br><small>${datetime(pedido.solicitadoEm)}</small></td>
        <td>${escapeHtml(pedido.mesSolicitado)}</td>
        <td>${escapeHtml(pedido.marca)}</td>
        <td>${escapeHtml(pedido.item)}</td>
        <td>${escapeHtml(pedido.cor || "")}</td>
        <td>${pedido.quantidade}</td>
        <td>${money(pedido.valorUnitario)}</td>
        <td><strong>${money(pedido.valorTotal)}</strong></td>
        <td>${date(pedido.dataEntrega)}</td>
        <td>${selectHtml("status", pedido.id, pedido.statusPedido, statusOptions)}</td>
        <td>${Fornecedor Beta ? selectHtml("pagamento", pedido.id, pedido.statusPagamento, ["PENDENTE", "PAGO"]) : pagamentoHtml(pedido.statusPagamento)}</td>
        <td>${pedido.atualizadoPor ? `${escapeHtml(pedido.atualizadoPor)}<br><small>${datetime(pedido.atualizadoEm)}</small>` : ""}</td>
        <td><div class="row-actions"><button data-edit="${pedido.id}" class="ghost">Alterar</button></div></td>
    `;
    tr.querySelector("[data-edit]").addEventListener("click", () => editPedido(pedido));
    tr.querySelectorAll("select").forEach((select) => {
        select.addEventListener("change", () => updateSelect(select));
    });
    return tr;
}

function renderHistoryPedido(pedido) {
    const tr = document.createElement("tr");
    tr.innerHTML = `
        <td>${escapeHtml(pedido.proposito)}</td>
        <td>${escapeHtml(pedido.solicitante)}<br><small>${datetime(pedido.solicitadoEm)}</small></td>
        <td>${escapeHtml(pedido.mesSolicitado)}</td>
        <td>${escapeHtml(pedido.marca)}</td>
        <td>${escapeHtml(pedido.item)}</td>
        <td>${escapeHtml(pedido.cor || "")}</td>
        <td>${pedido.quantidade}</td>
        <td>${money(pedido.valorUnitario)}</td>
        <td><strong>${money(pedido.valorTotal)}</strong></td>
        <td>${date(pedido.dataEntrega)}</td>
        <td>${pedido.statusPedido}${pedido.dataStatus ? `<br><small>${date(pedido.dataStatus)}</small>` : ""}</td>
        <td>${pagamentoHtml(pedido.statusPagamento)}</td>
        <td>${pedido.atualizadoPor ? `${escapeHtml(pedido.atualizadoPor)}<br><small>${datetime(pedido.atualizadoEm)}</small>` : ""}</td>
    `;
    return tr;
}

function selectHtml(type, id, value, options) {
    return `<select data-type="${type}" data-id="${id}">${options.map((option) => (
        `<option value="${option}" ${option === value ? "selected" : ""}>${option}</option>`
    )).join("")}</select>`;
}

function pagamentoHtml(status) {
    return `<span class="status-pill ${status === "PAGO" ? "paid" : "pending"}">${status}</span>`;
}

async function updateSelect(select) {
    const id = select.dataset.id;
    if (select.dataset.type === "status") {
        const body = { statusPedido: select.value };
        const Fornecedor Beta = state.usuario.role === "SUPPLIER" || state.usuario.role === "SUPPLIER_ADMIN";
        if (Fornecedor Beta) {
            const dataStatus = prompt("Informe a data desta alteração de status (AAAA-MM-DD):", new Date().toISOString().slice(0, 10));
            if (!dataStatus) {
                await loadPedidos();
                return;
            }
            body.dataStatus = dataStatus;
        }
        await api(`/api/pedidos/${id}/status`, { method: "PATCH", body });
    } else {
        await api(`/api/pedidos/${id}/pagamento`, { method: "PATCH", body: { statusPagamento: select.value } });
    }
    await loadPedidos();
}

async function loadHistory() {
    const yearInput = $("#historyYear");
    if (!yearInput.value) {
        yearInput.value = new Date().getFullYear();
    }
    const pedidos = await api(`/api/pedidos/historico?ano=${yearInput.value}`);
    const body = $("#historyBody");
    body.innerHTML = "";
    pedidos.forEach((pedido) => body.appendChild(renderHistoryPedido(pedido)));
    if (!pedidos.length) {
        body.innerHTML = `<tr><td colspan="13">Nenhum pedido no histórico deste ano.</td></tr>`;
    }
}

function editPedido(pedido) {
    const form = $("#pedidoForm");
    form.classList.remove("hidden");
    form.elements.id.value = pedido.id;
    form.elements.proposito.value = pedido.proposito;
    form.elements.marca.value = pedido.marca;
    form.elements.item.value = pedido.item;
    form.elements.cor.value = pedido.cor || "";
    form.elements.quantidade.value = pedido.quantidade;
    form.elements.valorUnitario.value = pedido.valorUnitario;
    form.elements.dataEntrega.value = pedido.dataEntrega || "";
    $("#submitPedido").textContent = "Confirmar alteração";
    $("#cancelEdit").classList.remove("hidden");
    form.scrollIntoView({ behavior: "smooth", block: "start" });
}

async function loadAlertas(markSeen) {
    const alertas = await api("/api/alertas");
    $("#alertCount").textContent = alertas.length;
    updateAppBadge(alertas.length);
    $("#alertPanel").innerHTML = alertas.length
        ? alertas.map((alerta) => `<div class="alert-item"><strong>${escapeHtml(alerta.mensagem)}</strong><span>${datetime(alerta.criadoEm)}</span></div>`).join("")
        : "<p>Nenhum alerta pendente.</p>";
    // Disparar notificação nativa se chegou alerta novo (apenas quando app em background)
    if (!markSeen && alertas.length > 0) {
        const novoId = alertas[0].id;
        if (ultimoAlertaId !== null && novoId !== ultimoAlertaId && !document.hasFocus()) {
            const novos = alertas.filter((a) => a.id > ultimoAlertaId);
            novos.forEach((a) => dispararNotificacaoAlerta(a));
        }
        if (ultimoAlertaId === null || novoId !== ultimoAlertaId) {
            ultimoAlertaId = novoId;
        }
    }
    if (markSeen && alertas.length) {
        await api("/api/alertas/vistos", { method: "POST" });
        $("#alertCount").textContent = "0";
        updateAppBadge(0);
    }
}


function updateAppBadge(count) {
    const value = Number(count || 0);
    try {
        if (value > 0 && "setAppBadge" in navigator) {
            navigator.setAppBadge(value).catch(() => {});
        } else if ("clearAppBadge" in navigator) {
            navigator.clearAppBadge().catch(() => {});
        }
    } catch (error) {
        // Alguns celulares/navegadores nao suportam badge no icone do app.
    }
}
async function loadUsuarios() {
    const usuarios = await api("/api/usuarios");
    $("#usersList").innerHTML = usuarios.map((usuario) => `
        <div class="user-item">
            <div><strong>${escapeHtml(usuario.nome)}</strong><br><small>${escapeHtml(usuario.email)} - ${escapeHtml(usuario.empresa)}</small></div>
            <button class="ghost" data-delete-user="${usuario.id}">Excluir</button>
        </div>
    `).join("");
    document.querySelectorAll("[data-delete-user]").forEach((button) => {
        button.addEventListener("click", async () => {
            if (!confirm("Excluir este perfil de acesso?")) return;
            await api(`/api/usuarios/${button.dataset.deleteUser}`, { method: "DELETE" });
            await loadUsuarios();
        });
    });
}

async function api(path, options = {}) {
    const response = await fetch(path, {
        method: options.method || "GET",
        headers: {
            "Content-Type": "application/json",
            ...(options.auth === false || !state.token ? {} : { Authorization: `Bearer ${state.token}` })
        },
        body: options.body ? JSON.stringify(options.body) : undefined
    });
    if (!response.ok) {
        const text = await response.text();
        toast(text || "Não foi possível concluir.");
        throw new Error(text);
    }
    if (response.status === 204) return null;
    const contentType = response.headers.get("content-type") || "";
    return contentType.includes("application/json") ? response.json() : response.text();
}

function toast(message) {
    const el = $("#toast");
    el.textContent = message;
    el.classList.remove("hidden");
    setTimeout(() => el.classList.add("hidden"), 3600);
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, (char) => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    }[char]));
}

boot();

// ── Notificações nativas ──────────────────────────────────────────
let ultimoAlertaId = null;

function solicitarPermissaoNotificacao() {
    if (!("Notification" in window)) return;
    if (Notification.permission === "default") {
        mostrarBannerNotificacao();
    }
}

function mostrarBannerNotificacao() {
    if (document.getElementById("notifBanner")) return;
    const banner = document.createElement("div");
    banner.id = "notifBanner";
    banner.style.cssText = [
        "position:fixed", "bottom:80px", "left:50%", "transform:translateX(-50%)",
        "background:#003247", "color:white", "padding:14px 20px", "border-radius:12px",
        "box-shadow:0 8px 32px rgba(0,0,0,0.3)", "display:flex", "align-items:center",
        "gap:12px", "z-index:9999", "max-width:380px", "width:calc(100% - 32px)"
    ].join(";");
    banner.innerHTML = [
        '<span style="font-size:24px">🔔</span>',
        '<div style="flex:1">',
          '<strong style="display:block;font-size:14px">Ativar notificações?</strong>',
          '<span style="font-size:12px;opacity:0.8">Receba alertas quando a Cliente Alpha fizer pedidos</span>',
        '</div>',
        '<button id="notifSim" style="background:#e51369;color:white;border:none;border-radius:8px;padding:8px 14px;cursor:pointer;font-weight:700;font-size:13px;white-space:nowrap">Ativar</button>',
        '<button id="notifNao" style="background:transparent;color:rgba(255,255,255,0.6);border:none;cursor:pointer;font-size:20px;padding:4px">✕</button>'
    ].join("");
    document.body.appendChild(banner);
    document.getElementById("notifSim").addEventListener("click", () => {
        banner.remove();
        Notification.requestPermission().then((perm) => {
            if (perm === "granted") toast("✅ Notificações ativadas!");
        });
    });
    document.getElementById("notifNao").addEventListener("click", () => banner.remove());
    setTimeout(() => { if (banner.parentNode) banner.remove(); }, 10000);
}

function dispararNotificacaoAlerta(alerta) {
    if (!("Notification" in window) || Notification.permission !== "granted") return;
    const notif = new Notification("⚓ Portal Demo — Novo alerta", {
        body: alerta.mensagem,
        icon: "/icon.svg",
        tag: "alerta-anchor-" + alerta.id,
        requireInteraction: false
    });
    notif.onclick = () => {
        window.focus();
        notif.close();
        document.getElementById("alertPanel").classList.remove("hidden");
        loadAlertas(true);
    };
}






