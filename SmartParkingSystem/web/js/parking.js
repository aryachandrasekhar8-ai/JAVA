/**
 * Smart Parking System - Interactive Slot Grid & Modal Interactions
 */

document.addEventListener('DOMContentLoaded', function () {
    initSlotFilters();
    initBookingModal();
    initDurationTimers();
});

// ==========================================
// 1. FILTERING (BY FLOOR & ZONE & STATUS)
// ==========================================
function initSlotFilters() {
    const tabButtons = document.querySelectorAll('.tab-btn');
    const slotCards = document.querySelectorAll('.slot-card');

    tabButtons.forEach(btn => {
        btn.addEventListener('click', function () {
            tabButtons.forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            const filter = this.dataset.filter; // 'all', 'floor-1', 'floor-2', 'floor-3', 'ev', 'available'

            slotCards.forEach(card => {
                let show = false;
                const floor = card.dataset.floor;
                const isEv = card.dataset.ev === 'true';
                const isVacant = card.classList.contains('vacant');

                if (filter === 'all') {
                    show = true;
                } else if (filter === 'floor-1' && floor === '1') {
                    show = true;
                } else if (filter === 'floor-2' && floor === '2') {
                    show = true;
                } else if (filter === 'floor-3' && floor === '3') {
                    show = true;
                } else if (filter === 'ev' && isEv) {
                    show = true;
                } else if (filter === 'available' && isVacant) {
                    show = true;
                }

                card.style.display = show ? 'flex' : 'none';
            });
        });
    });
}

// ==========================================
// 2. BOOKING MODAL
// ==========================================
function initBookingModal() {
    const modal = document.getElementById('bookingModal');
    if (!modal) return;

    const closeBtn = document.getElementById('closeModal');
    const cancelBtn = document.getElementById('cancelBooking');
    const slotInput = document.getElementById('modal_spotId');
    const spotDisplay = document.getElementById('modal_spotDisplay');
    const rateDisplay = document.getElementById('modal_rateDisplay');

    // Slot click triggers modal if slot is vacant
    document.querySelectorAll('.slot-card.vacant').forEach(card => {
        card.addEventListener('click', function () {
            const spotId = this.dataset.id;
            const rate = this.dataset.rate;
            const type = this.dataset.type;

            if (slotInput) slotInput.value = spotId;
            if (spotDisplay) spotDisplay.textContent = `${spotId} (${type})`;
            if (rateDisplay) rateDisplay.textContent = `₹${rate}/hour`;

            modal.classList.add('active');
        });
    });

    function closeModal() {
        modal.classList.remove('active');
    }

    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);

    modal.addEventListener('click', function (e) {
        if (e.target === modal) {
            closeModal();
        }
    });
}

// ==========================================
// 3. LIVE TICKET DURATION TIMERS
// ==========================================
function initDurationTimers() {
    const timerElements = document.querySelectorAll('.live-timer');
    if (timerElements.length === 0) return;

    function updateTimers() {
        const now = new Date();
        timerElements.forEach(el => {
            const entryStr = el.dataset.entry;
            if (!entryStr) return;

            // entry format: yyyy-MM-dd HH:mm:ss
            const entryDate = new Date(entryStr.replace(' ', 'T'));
            const diffMs = now - entryDate;
            if (diffMs > 0) {
                const totalMinutes = Math.floor(diffMs / (1000 * 60));
                const hours = Math.floor(totalMinutes / 60);
                const mins = totalMinutes % 60;
                const secs = Math.floor((diffMs / 1000) % 60);
                el.textContent = `${hours}h ${mins}m ${secs}s`;
            }
        });
    }

    updateTimers();
    setInterval(updateTimers, 1000);
}
