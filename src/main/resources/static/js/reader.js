/* Shows a book's PDF one page at a time and saves the page you're on. */

// PDF.js from a CDN; "legacy" is the build for a wider range of browsers
const PDFJS = 'https://cdn.jsdelivr.net/npm/pdfjs-dist@4.10.38';
const byId = id => document.getElementById('reader-' + id);

const reader = document.getElementById('reader');
const status = byId('status');
const canvas = byId('page');
const numberBox = byId('number');

let pdf;                // the open document
let current = 1;        // the page on screen
let drawing = null;     // the draw in progress, so a fast tap can cancel it
let saveTimer = null;   // set while a page is waiting to be saved

// draws one page, sized for the screen
async function show(number) {
    // keep the number between 1 and the last page
    current = Math.min(Math.max(number, 1), pdf.numPages);
    const wanted = current;

    numberBox.value = current;
    byId('progress').value = current * 100 / pdf.numPages;
    byId('prev').disabled = current === 1;
    byId('next').disabled = current === pdf.numPages;
    saveSoon();

    const page = await pdf.getPage(wanted);
    // a canvas can only hold one draw at a time: stop the old one and wait for it
    while (drawing) {
        drawing.cancel();
        await drawing.promise.catch(() => {});
    }
    // another page was asked for while this one was loading
    if (wanted !== current) return;

    // use the screen's real pixels, or text looks blurry on an iPhone
    const width = reader.clientWidth * (window.devicePixelRatio || 1);
    const viewport = page.getViewport({ scale: width / page.getViewport({ scale: 1 }).width });
    canvas.width = viewport.width;
    canvas.height = viewport.height;

    const task = drawing = page.render({ canvasContext: canvas.getContext('2d'), viewport });
    try {
        await task.promise;
    } catch (e) {
        // being cancelled is normal; anything else is a real error
        if (e.name !== 'RenderingCancelledException') throw e;
    } finally {
        drawing = null;
    }
}

// waits half a second, so flicking through pages saves only the last one
function saveSoon() {
    clearTimeout(saveTimer);
    saveTimer = setTimeout(save, 500);
}

async function save() {
    clearTimeout(saveTimer);
    saveTimer = null;
    try {
        const response = await fetch(reader.dataset.save, {
            method: 'POST',
            keepalive: true,        // finishes even if the app is being closed
            headers: {
                // Spring Security rejects a POST without this token (403)
                [document.querySelector('meta[name="_csrf_header"]').content]:
                    document.querySelector('meta[name="_csrf"]').content
            },
            // names must match @RequestParam int page, int totalPages
            body: new URLSearchParams({ page: current, totalPages: pdf.numPages })
        });
        // a redirect means the login expired
        if (!response.ok || response.redirected) throw new Error('server answered ' + response.status);
        status.textContent = '';
    } catch (e) {
        status.textContent = 'Page not saved: ' + e.message;
    }
}

// turns to a page and goes back to its top
function turnTo(number) {
    window.scrollTo(0, 0);
    show(number).catch(fail);
}

function fail(e) {
    status.textContent = 'Could not show the PDF: ' + e.message;
}

try {
    const pdfjs = await import(PDFJS + '/legacy/build/pdf.min.mjs');
    // the worker reads the PDF in the background, so the page doesn't freeze
    pdfjs.GlobalWorkerOptions.workerSrc = PDFJS + '/legacy/build/pdf.worker.min.mjs';

    pdf = await pdfjs.getDocument({
        url: reader.dataset.file,
        // for PDFs that don't include their own fonts
        standardFontDataUrl: PDFJS + '/standard_fonts/'
    }).promise;

    byId('total').textContent = pdf.numPages;
    numberBox.max = pdf.numPages;
    numberBox.disabled = false;
    status.textContent = '';

    byId('prev').addEventListener('click', () => turnTo(current - 1));
    byId('next').addEventListener('click', () => turnTo(current + 1));
    // an empty or invalid number stays on the current page
    numberBox.addEventListener('change', () => turnTo(parseInt(numberBox.value, 10) || current));

    // leaving the app before the half second is up: save now
    document.addEventListener('visibilitychange', () => {
        if (document.hidden && saveTimer) save();
    });

    // start where you stopped
    await show(Number(reader.dataset.page) || 1);
} catch (e) {
    fail(e);
}
