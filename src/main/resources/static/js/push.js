/* Runs the "Enable reminders" button on the Today page. */
(async () => {
    const button = document.getElementById('enable-push');
    const status = document.getElementById('push-status');
    if (!button) return;

    // on iPhone, push only exists inside the installed app, not in a Safari tab
    if (!('serviceWorker' in navigator) || !('PushManager' in window)) return;

    // sends the subscription to PushController
    async function save(subscription) {
        const { endpoint, keys } = subscription.toJSON();
        const response = await fetch('/push/subscribe', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                // Spring Security rejects a POST without this token (403)
                [document.querySelector('meta[name="_csrf_header"]').content]:
                    document.querySelector('meta[name="_csrf"]').content
            },
            body: JSON.stringify({ endpoint, p256dh: keys.p256dh, auth: keys.auth })
        });
        // a redirect means the login expired and we got the login page instead
        if (!response.ok || response.redirected) throw new Error('Server answered ' + response.status);
    }

    try {
        await navigator.serviceWorker.register('/sw.js');
        const registration = await navigator.serviceWorker.ready;

        // already enabled: refresh the saved row and keep the button hidden
        const existing = await registration.pushManager.getSubscription();
        if (existing) { await save(existing); return; }

        button.hidden = false;
        button.addEventListener('click', async () => {
            button.disabled = true;
            try {
                // must come straight from the tap, or iPhone ignores it
                if (await Notification.requestPermission() !== 'granted') {
                    status.textContent = 'Notifications are blocked. Turn them on in Settings → Notifications → KIYUM.';
                    return;
                }
                const key = await (await fetch('/push/key')).text();
                await save(await registration.pushManager.subscribe({
                    userVisibleOnly: true,          // promise: every push shows a notification
                    applicationServerKey: key.trim()
                }));
                button.hidden = true;
                status.textContent = 'Reminders are on.';
            } catch (e) {
                status.textContent = 'Could not enable reminders: ' + e.message;
            } finally {
                button.disabled = false;
            }
        });
    } catch (e) {
        status.textContent = 'Reminders are not working: ' + e.message;
    }
})();
