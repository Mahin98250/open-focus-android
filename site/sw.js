const CACHE_NAME = "open-focus-web-v9";
const CORE_ASSETS = [
  "./",
  "./index.html",
  "./styles.css",
  "./app.js",
  "./manifest.webmanifest",
  "./icon.svg", "./icon-192.png", "./icon-512.png",
  "./assets/brands/instagram.svg",
  "./assets/brands/snapchat.svg",
  "./assets/brands/youtube.svg",
  "./assets/brands/facebook.svg",
  "./assets/brands/tiktok.svg",
  "./assets/brands/x.svg",
  "./assets/brands/reddit.svg",
  "./assets/brands/discord.svg",
  "./assets/brands/netflix.svg",
  "./assets/brands/pinterest.svg"
];

self.addEventListener("install", event => {
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then(cache => cache.addAll(CORE_ASSETS))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener("activate", event => {
  event.waitUntil(
    caches.keys()
      .then(names => Promise.all(names.filter(name => name.startsWith("open-focus-") && name !== CACHE_NAME).map(name => caches.delete(name))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", event => {
  const request = event.request;
  if (request.method !== "GET" || new URL(request.url).origin !== self.location.origin) return;
  if (!request.url.startsWith(self.registration.scope)) return;
  event.respondWith(caches.open(CACHE_NAME).then(async cache => {
    const cached = await cache.match(request, {ignoreSearch:true});
    if (cached) return cached;
    try { return await fetch(request); }
    catch (error) {
      if(request.mode === "navigate") return cache.match("./index.html");
      throw error;
    }
  }));
});
