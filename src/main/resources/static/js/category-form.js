/**
 * Shared Category Form Controller (Color Sync, Live Preview, Preset Pills & Edit Mode)
 */
const inputCatName = document.getElementById('inputCatName');
const inputCatPrice = document.getElementById('inputCatPrice');
const inputCatOrder = document.getElementById('inputCatOrder');
const inputCatColor = document.getElementById('inputCatColor');
const inputCatColorText = document.getElementById('inputCatColorText');
const colorCodeDisplay = document.getElementById('colorCodeDisplay');
const previewBadge = document.getElementById('previewBadge');
const previewSeat = document.getElementById('previewSeat');
const formTitle = document.getElementById('formTitle');
const formSubtitle = document.getElementById('formSubtitle');
const submitBtn = document.getElementById('submitBtn');
const cancelEditBtn = document.getElementById('cancelEditBtn');

function syncColor(val) {
    if (!val) return;
    if (!val.startsWith('#')) val = '#' + val;
    if (inputCatColor) inputCatColor.value = val;
    if (inputCatColorText) inputCatColorText.value = val;
    if (colorCodeDisplay) colorCodeDisplay.textContent = val;
    updateLivePreview();
}

function syncColorFromText(val) {
    if (!val) return;
    if (!val.startsWith('#')) val = '#' + val;
    if (colorCodeDisplay) colorCodeDisplay.textContent = val;
    if (/^#[0-9A-Fa-f]{6}$/.test(val)) {
        if (inputCatColor) inputCatColor.value = val;
        updateLivePreview();
    }
}

function updateLivePreview() {
    if (!inputCatName || !inputCatPrice || !inputCatColor || !previewBadge || !previewSeat) return;
    const name = inputCatName.value.trim() || 'Tier Name';
    const price = inputCatPrice.value ? '₹' + parseFloat(inputCatPrice.value).toFixed(2) : '₹0.00';
    const color = inputCatColor.value || '#f59e0b';

    previewBadge.textContent = `${name} • ${price}`;
    previewBadge.style.backgroundColor = color;
    previewSeat.style.borderColor = color;
    previewSeat.style.boxShadow = `0 0 8px ${color}55`;
}

function quickSetName(name, color, price, order) {
    if (inputCatName) inputCatName.value = name;
    if (inputCatPrice) inputCatPrice.value = price;
    if (inputCatOrder) inputCatOrder.value = order;
    syncColor(color);
}

function editCategoryFromRow(btn) {
    const name = btn.getAttribute('data-name');
    const price = btn.getAttribute('data-price');
    const order = btn.getAttribute('data-order');
    const color = btn.getAttribute('data-color') || '#f59e0b';

    if (inputCatName) inputCatName.value = name;
    if (inputCatPrice) inputCatPrice.value = price;
    if (inputCatOrder) inputCatOrder.value = order;
    syncColor(color);

    if (formTitle) formTitle.innerHTML = `<i class="bi bi-pencil-square text-primary me-2"></i>Edit '${name}' Tier`;
    if (formSubtitle) formSubtitle.textContent = `Update the price, display order, or seat color for '${name}'.`;
    if (submitBtn) {
        submitBtn.innerHTML = `<i class="bi bi-check-circle-fill me-1"></i> Update '${name}' Tier`;
        submitBtn.className = "btn btn-primary w-100 py-2 rounded-pill fw-bold shadow-sm";
    }
    if (cancelEditBtn) cancelEditBtn.classList.remove('d-none');

    if (inputCatPrice) inputCatPrice.focus();
}

function resetForm(defaultOrder) {
    if (inputCatName) inputCatName.value = '';
    if (inputCatPrice) inputCatPrice.value = '';
    if (inputCatOrder) inputCatOrder.value = defaultOrder || '5';
    syncColor('#f59e0b');

    if (formTitle) formTitle.textContent = "Add Custom Tier";
    if (formSubtitle) formSubtitle.textContent = "Add or update seating tiers like Gold, Silver, Platinum, Balcony, Recliner, etc.";
    if (submitBtn) {
        submitBtn.innerHTML = `<i class="bi bi-save me-1"></i> Save Category Tier`;
        submitBtn.className = "btn btn-danger w-100 py-2 rounded-pill fw-bold shadow-sm";
    }
    if (cancelEditBtn) cancelEditBtn.classList.add('d-none');
}

document.addEventListener('DOMContentLoaded', () => {
    if (inputCatColor) {
        syncColor(inputCatColor.value || '#f59e0b');
    }
});
