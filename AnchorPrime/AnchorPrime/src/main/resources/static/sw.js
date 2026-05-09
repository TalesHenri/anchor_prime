const CACHE = "anchor-Fornecedor Beta-v17";
const ASSETS = ["/", "/index.html", "/styles.css", "/app.js", "/manifest.webmanifest", "/icon.svg", "/portal-icon.png", "/fornecedor-logo.png", "/topo-demo-portal.png", "/instalar-app.html"];

self.addEventListener("install", (event) => {
    event.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(ASSETS)));
    self.skipWaiting();
});

self.addEventListener("activate", (event) => {
    event.waitUntil(
        caches.keys().then((keys) =>
            Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k)))
        )
    );
    self.clients.claim();
});

self.addEventListener("fetch", (event) => {
    if (event.request.url.includes("/api/")) return;
    event.respondWith(
        fetch(event.request)
            .then((response) => {
                const copy = response.clone();
                caches.open(CACHE).then((cache) => cache.put(event.request, copy));
                return response;
            })
            .catch(() => caches.match(event.request))
    );
});

// Receber push do servidor (caso use Web Push no futuro)
self.addEventListener("push", (event) => {
    const data = event.data ? event.data.json() : { title: "Portal Demo", body: "Você tem novos alertas." };
    event.waitUntil(
        self.registration.showNotification(data.title || "Portal Demo", {
            body: data.body || "Toque para ver os alertas.",
            icon: "/icon.svg",
            badge: "/icon.svg",
            tag: "alerta-anchor",
            renotify: true,
            data: { url: "/" }
        })
    );
});

// Clique na notificação abre o app
self.addEventListener("notificationclick", (event) => {
    event.notification.close();
    event.waitUntil(
        clients.matchAll({ type: "window", includeUncontrolled: true }).then((clientList) => {
            for (const client of clientList) {
                if (client.url.includes(self.location.origin) && "focus" in client) {
                    return client.focus();
                }
            }
            if (clients.openWindow) return clients.openWindow("/");
        })
    );
});










