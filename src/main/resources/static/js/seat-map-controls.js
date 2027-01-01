/**
 * Cini Ticket - BookMyShow-style Seat Map Zoom, Pan & Scroll Controls
 * Works uniformly across Desktop, Tablet, and Mobile for both Vendor Layout and Customer Selection.
 */
document.addEventListener('DOMContentLoaded', () => {
    const viewport = document.getElementById('seat-map-viewport');
    const matrix = document.getElementById('seat-matrix');
    if (!viewport || !matrix) return;

    const btnZoomIn = document.getElementById('btn-zoom-in');
    const btnZoomOut = document.getElementById('btn-zoom-out');
    const btnZoomFit = document.getElementById('btn-zoom-fit');
    const zoomLabel = document.getElementById('zoom-level-display');
    const btnPanLeft = document.getElementById('btn-pan-left');
    const btnPanRight = document.getElementById('btn-pan-right');

    const MIN_ZOOM = 0.25;
    const MAX_ZOOM = 1.50;
    const ZOOM_STEP = 0.12;

    // Insert category section headers/gaps and 10-column aisle walkways uniformly
    let prevTierKey = null;
    Array.from(matrix.querySelectorAll('.seat-row')).forEach((rowEl) => {
        const catName = rowEl.getAttribute('data-cat-name');
        const catPrice = rowEl.getAttribute('data-cat-price');
        const catColor = rowEl.getAttribute('data-cat-color') || '#10b981';
        if (catName) {
            const tierKey = catName.trim().toLowerCase();
            if (tierKey !== prevTierKey) {
                prevTierKey = tierKey;
                const divider = document.createElement('div');
                divider.className = 'seat-tier-divider';

                const label = document.createElement('span');
                label.className = 'seat-tier-label';

                const dot = document.createElement('span');
                dot.className = 'seat-tier-dot';
                dot.style.backgroundColor = catColor;

                label.appendChild(dot);
                label.appendChild(document.createTextNode(catPrice ? `${catName} — ₹${catPrice}` : catName));
                divider.appendChild(label);
                matrix.insertBefore(divider, rowEl);
            }
        }

        const seatEls = Array.from(rowEl.querySelectorAll('.seat-item'));
        seatEls.forEach((seatEl, idx) => {
            const colNum = parseInt(seatEl.getAttribute('data-col'), 10) || (idx + 1);
            if (colNum % 10 === 0 && idx < seatEls.length - 1) {
                seatEl.classList.add('seat-aisle-after');
            }
        });
    });

    // Measure natural width at 100% scale once (including aisle spacing)
    matrix.style.setProperty('--seat-zoom', '1');
    const baseWidth = matrix.scrollWidth;
    let currentZoom = window.innerWidth < 576 ? 0.85 : 1.0;

    function applyZoom(z) {
        currentZoom = Math.min(MAX_ZOOM, Math.max(MIN_ZOOM, Math.round(z * 100) / 100));
        matrix.style.setProperty('--seat-zoom', String(currentZoom));
        if (zoomLabel) {
            zoomLabel.textContent = Math.round(currentZoom * 100) + '%';
        }
        if (btnZoomIn) btnZoomIn.disabled = currentZoom >= MAX_ZOOM;
        if (btnZoomOut) btnZoomOut.disabled = currentZoom <= MIN_ZOOM;
        updatePanButtons();
    }

    function fitToViewport() {
        if (!baseWidth) return;
        const available = Math.max(240, viewport.clientWidth - 24);
        const ratio = available / baseWidth;
        applyZoom(Math.min(1.15, Math.max(MIN_ZOOM, ratio)));
        viewport.scrollTo({ left: 0, behavior: 'smooth' });
    }

    function updatePanButtons() {
        if (!btnPanLeft || !btnPanRight) return;
        const maxScroll = Math.max(0, viewport.scrollWidth - viewport.clientWidth);
        btnPanLeft.disabled = viewport.scrollLeft <= 2;
        btnPanRight.disabled = viewport.scrollLeft >= maxScroll - 2;
    }

    if (btnZoomIn) btnZoomIn.addEventListener('click', () => applyZoom(currentZoom + ZOOM_STEP));
    if (btnZoomOut) btnZoomOut.addEventListener('click', () => applyZoom(currentZoom - ZOOM_STEP));
    if (btnZoomFit) btnZoomFit.addEventListener('click', fitToViewport);

    if (btnPanLeft) {
        btnPanLeft.addEventListener('click', () => {
            viewport.scrollBy({ left: -Math.max(160, viewport.clientWidth * 0.45), behavior: 'smooth' });
        });
    }
    if (btnPanRight) {
        btnPanRight.addEventListener('click', () => {
            viewport.scrollBy({ left: Math.max(160, viewport.clientWidth * 0.45), behavior: 'smooth' });
        });
    }

    viewport.addEventListener('scroll', updatePanButtons, { passive: true });
    window.addEventListener('resize', updatePanButtons);

    // Ctrl + Mouse Wheel zoom inside seat viewport
    viewport.addEventListener('wheel', (e) => {
        if (e.ctrlKey || e.metaKey) {
            e.preventDefault();
            const delta = e.deltaY < 0 ? ZOOM_STEP : -ZOOM_STEP;
            applyZoom(currentZoom + delta);
        }
    }, { passive: false });

    // Subtle click-and-drag horizontal panning on desktop (preserves normal seat clicks)
    let isPointerDown = false;
    let startX = 0;
    let startScrollLeft = 0;
    let didDrag = false;

    viewport.addEventListener('mousedown', (e) => {
        if (e.button !== 0) return;
        isPointerDown = true;
        didDrag = false;
        startX = e.pageX;
        startScrollLeft = viewport.scrollLeft;
    });

    window.addEventListener('mousemove', (e) => {
        if (!isPointerDown) return;
        const dx = e.pageX - startX;
        if (Math.abs(dx) > 6) {
            didDrag = true;
            viewport.classList.add('is-panning');
            viewport.scrollLeft = startScrollLeft - dx;
        }
    });

    window.addEventListener('mouseup', () => {
        if (isPointerDown) {
            isPointerDown = false;
            viewport.classList.remove('is-panning');
        }
    });

    viewport.addEventListener('click', (e) => {
        if (didDrag) {
            e.preventDefault();
            e.stopPropagation();
            didDrag = false;
        }
    }, true);

    // Auto-fit the whole map to the screen on load (mobile too), starting at Seat 1
    fitToViewport();
    viewport.scrollLeft = 0;
    updatePanButtons();
    // Re-fit once after layout/fonts settle, in case widths changed
    requestAnimationFrame(fitToViewport);
});
