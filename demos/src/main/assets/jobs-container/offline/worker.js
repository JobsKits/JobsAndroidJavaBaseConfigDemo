const cacheName = 'jobs-java-container-offline-v1';
const note = new URL('note.txt', self.registration.scope).href;
self.addEventListener('install', event => {
  event.waitUntil(caches.open(cacheName).then(cache => cache.add(note)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', event => {
  event.waitUntil(self.clients.claim());
});
self.addEventListener('fetch', event => {
  if (event.request.method !== 'GET' || event.request.url !== note) return;
  event.respondWith(caches.match(event.request, { cacheName }).then(response => response || fetch(event.request)));
});
