/* Service worker: the phone keeps this script and wakes it when a push arrives,
   even while KIYUM is closed. It must sit at /sw.js so it covers the whole site. */

// a push arrived: the server sends JSON {title, body, url}
self.addEventListener('push', event => {
    let msg = {};
    try { msg = event.data.json(); } catch (e) { /* empty or not JSON: use the defaults below */ }

    // iPhone cancels the subscription if a push shows nothing, so always show one
    event.waitUntil(self.registration.showNotification(msg.title || 'KIYUM', {
        body: msg.body || 'You have a reminder.',
        icon: '/icons/icon-192.png',
        data: { url: msg.url || '/' }      // kept for the tap handler
    }));
});

// the notification was tapped: use the open KIYUM window, or open a new one
self.addEventListener('notificationclick', event => {
    event.notification.close();
    const url = event.notification.data.url;
    event.waitUntil((async () => {
        const windows = await self.clients.matchAll({ type: 'window', includeUncontrolled: true });
        if (windows.length > 0) {
            await windows[0].focus();
            try { await windows[0].navigate(url); return; } catch (e) { /* fall through and open it */ }
        }
        await self.clients.openWindow(url);
    })());
});
