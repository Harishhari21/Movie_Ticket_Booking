/**
 * Cini Ticket - Interactive Seat Selector Engine
 */
document.addEventListener('DOMContentLoaded', () => {
    const seatElements = document.querySelectorAll('.seat-item.seat-available');
    const selectedCountEl = document.getElementById('selected-seats-count');
    const selectedListEl = document.getElementById('selected-seats-list');
    const totalPriceEl = document.getElementById('total-price-display');
    const proceedBtn = document.getElementById('btn-proceed-booking');
    const seatInputsContainer = document.getElementById('selected-seat-inputs');

    let selectedSeats = new Map(); // id -> { number, category, price }

    seatElements.forEach(seat => {
        seat.addEventListener('click', () => {
            const seatId = seat.getAttribute('data-seat-id');
            const seatNumber = seat.getAttribute('data-seat-number');
            const category = seat.getAttribute('data-category');
            const price = parseFloat(seat.getAttribute('data-price'));

            if (selectedSeats.has(seatId)) {
                // Deselect
                selectedSeats.delete(seatId);
                seat.classList.remove('seat-selected');
            } else {
                // Limit to maximum 10 seats per booking
                if (selectedSeats.size >= 10) {
                    alert('You can select a maximum of 10 seats per transaction.');
                    return;
                }
                // Select
                selectedSeats.set(seatId, { number: seatNumber, category: category, price: price });
                seat.classList.add('seat-selected');
            }

            updateSummary();
        });
    });

    function updateSummary() {
        const count = selectedSeats.size;
        selectedCountEl.textContent = count;

        let total = 0;
        let badgesHtml = '';
        seatInputsContainer.innerHTML = '';

        if (count === 0) {
            selectedListEl.innerHTML = '<span class="text-muted small">No seats selected yet</span>';
            proceedBtn.disabled = true;
            totalPriceEl.textContent = '₹0.00';
            return;
        }

        selectedSeats.forEach((item, id) => {
            total += item.price;
            badgesHtml += `<span class="badge bg-primary me-1 mb-1">${item.number} (${item.category} - ₹${item.price.toFixed(2)})</span>`;

            // Hidden input for form submission
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'selectedSeatIds';
            input.value = id;
            seatInputsContainer.appendChild(input);
        });

        selectedListEl.innerHTML = badgesHtml;
        totalPriceEl.textContent = '₹' + total.toFixed(2);
        proceedBtn.disabled = false;
    }
});
