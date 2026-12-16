// Runs when the scanner page loads
(function () {
    const app = document.getElementById('scanner-app');
    const scanUrl = app.dataset.scanUrl;
    const csrfHeader = app.dataset.csrfHeader;
    const csrfToken = app.dataset.csrfToken;

    const resultBox = document.getElementById('result');
    const checkedInEl = document.getElementById('checked-in');
    const registeredEl = document.getElementById('registered');
    const recentList = document.getElementById('recent');

    let busy = false; // ignore new scans for 2 seconds after each one

    // ---------- Send a code to the server ----------
    async function sendCode(code) {
        if (busy || !code) return;
        busy = true;
        try {
            const response = await fetch(scanUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify({ token: code })
            });
            if (!response.ok) {
                throw new Error('Server answered ' + response.status);
            }
            const data = await response.json();
            showResult(data);
        } catch (err) {
            showResult({ status: 'error', message: 'Could not check in. ' + err.message });
        } finally {
            setTimeout(() => { busy = false; }, 2000);
        }
    }

    // ---------- Show the answer ----------
    function showResult(data) {
        const styles = {
            ok:      { css: 'scan-ok',      icon: '✅', title: 'Checked in' },
            already: { css: 'scan-already', icon: '⚠️', title: 'Already scanned' },
            error:   { css: 'scan-error',   icon: '❌', title: 'Not accepted' }
        };
        const style = styles[data.status] || styles.error;

        resultBox.className = 'scan-result ' + style.css;
        resultBox.replaceChildren(
            makeDiv('scan-icon', style.icon),
            makeDiv('scan-title', data.attendeeName || style.title),
            makeDiv('scan-message', data.message)
        );

        if (data.registered > 0) {
            checkedInEl.textContent = data.checkedIn;
            registeredEl.textContent = data.registered;
        }

        if (data.status === 'ok') {
            addRecent(data.attendeeName);
            beep(880);   // high beep = good
        } else {
            beep(220);   // low beep = problem
        }
    }

    // textContent (never innerHTML) so names can't inject HTML/JavaScript
    function makeDiv(className, text) {
        const div = document.createElement('div');
        div.className = className;
        div.textContent = text;
        return div;
    }

    function addRecent(name) {
        const li = document.createElement('li');
        const nameSpan = document.createElement('span');
        nameSpan.textContent = name;
        const timeSpan = document.createElement('span');
        timeSpan.className = 'muted-small';
        timeSpan.textContent = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        li.append(nameSpan, timeSpan);
        recentList.prepend(li);
    }

    function beep(frequency) {
        try {
            const ctx = new (window.AudioContext || window.webkitAudioContext)();
            const osc = ctx.createOscillator();
            osc.frequency.value = frequency;
            osc.connect(ctx.destination);
            osc.start();
            osc.stop(ctx.currentTime + 0.15);
        } catch (e) { /* sound is optional */ }
    }

    // ---------- Camera ----------
    const scanner = new Html5Qrcode('reader');
    scanner.start(
        { facingMode: 'environment' },          // back camera on phones
        { fps: 10, qrbox: 240 },
        (decodedText) => sendCode(decodedText)  // called whenever a QR is read
    ).catch(() => {
        document.getElementById('reader').textContent =
            '📷 Camera not available. Use the code box below instead.';
    });

    // ---------- Manual code entry ----------
    document.getElementById('manual-form').addEventListener('submit', (e) => {
        e.preventDefault();                     // don't reload the page
        const input = document.getElementById('manual-code');
        sendCode(input.value);
        input.value = '';
    });
})();