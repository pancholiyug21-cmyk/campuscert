// Home page hero slideshow.
// - changes slide every 6 seconds
// - arrows, dots, pause/play button, swipe on phones, ← → keys
// - pauses while the mouse is over it or keyboard focus is inside it
// - does not move by itself when the device asks for reduced motion
(function () {
    const root = document.querySelector('[data-slider]');
    if (!root) return;

    const slides = Array.from(root.querySelectorAll('.pp-slide'));
    const dots = Array.from(root.querySelectorAll('[data-dot]'));
    const live = root.querySelector('[data-slides]');
    const prevBtn = root.querySelector('[data-prev]');
    const nextBtn = root.querySelector('[data-next]');
    const pauseBtn = root.querySelector('[data-pause]');
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    const DELAY = 6000;

    let current = 0;
    let timer = null;
    let paused = reduceMotion.matches;   // never auto-play for reduced motion
    let hovering = false;

    function show(index) {
        current = (index + slides.length) % slides.length;
        slides.forEach(function (slide, i) {
            const active = i === current;
            slide.classList.toggle('is-active', active);
            slide.inert = !active;                       // hidden slides can't be tabbed into
            slide.setAttribute('aria-hidden', String(!active));
        });
        dots.forEach(function (dot, i) {
            dot.setAttribute('aria-current', i === current ? 'true' : 'false');
        });
    }

    function stop() {
        clearInterval(timer);
        timer = null;
    }

    function start() {
        stop();
        if (paused || hovering) return;
        timer = setInterval(function () { show(current + 1); }, DELAY);
    }

    function updatePauseButton() {
        root.classList.toggle('is-paused', paused);
        pauseBtn.setAttribute('aria-label', paused ? 'Play slideshow' : 'Pause slideshow');
        // Screen readers announce slide changes only when the user is in control
        live.setAttribute('aria-live', paused ? 'polite' : 'off');
    }

    prevBtn.addEventListener('click', function () { show(current - 1); start(); });
    nextBtn.addEventListener('click', function () { show(current + 1); start(); });
    dots.forEach(function (dot, i) {
        dot.addEventListener('click', function () { show(i); start(); });
    });
    pauseBtn.addEventListener('click', function () {
        paused = !paused;
        updatePauseButton();
        start();
    });

    // Pause while the mouse is over the hero or focus is inside it
    root.addEventListener('mouseenter', function () { hovering = true; stop(); });
    root.addEventListener('mouseleave', function () { hovering = false; start(); });
    root.addEventListener('focusin', function () { hovering = true; stop(); });
    root.addEventListener('focusout', function (e) {
        if (!root.contains(e.relatedTarget)) { hovering = false; start(); }
    });

    // Arrow keys when focus is inside the slideshow
    root.addEventListener('keydown', function (e) {
        if (e.key === 'ArrowLeft') { show(current - 1); }
        if (e.key === 'ArrowRight') { show(current + 1); }
    });

    // Swipe on touch screens
    let touchX = null;
    root.addEventListener('touchstart', function (e) { touchX = e.touches[0].clientX; }, { passive: true });
    root.addEventListener('touchend', function (e) {
        if (touchX === null) return;
        const dx = e.changedTouches[0].clientX - touchX;
        if (Math.abs(dx) > 50) { show(current + (dx < 0 ? 1 : -1)); start(); }
        touchX = null;
    });

    // If the reduced-motion setting changes while the page is open
    reduceMotion.addEventListener('change', function () {
        paused = reduceMotion.matches;
        updatePauseButton();
        start();
    });

    root.classList.add('is-ready');   // shows the controls
    show(0);
    updatePauseButton();
    start();
})();