const puppeteer = require('puppeteer');

(async () => {
    try {
        const browser = await puppeteer.launch();
        const page = await browser.newPage();
        page.on('console', msg => {
            if (msg.type() === 'error') {
                console.log('BROWSER_ERROR:', msg.text());
            }
        });
        page.on('pageerror', err => {
            console.log('PAGE_ERROR:', err.message);
        });
        await page.goto('http://localhost:4200', { waitUntil: 'networkidle0', timeout: 10000 });
        await browser.close();
    } catch (e) {
        console.error('SCRIPT_ERROR:', e);
    }
})();
