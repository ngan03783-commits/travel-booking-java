// Travel Booking Application Client Scripts

document.addEventListener("DOMContentLoaded", function () {
    // Auto-dismiss alerts after 6 seconds
    setTimeout(function () {
        const alerts = document.querySelectorAll('.alert-dismissible');
        alerts.forEach(function (alert) {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            bsAlert.close();
        });
    }, 6000);

    // Countdown Timer for payment step (synced with server expiresAt)
    const countdownElement = document.getElementById("payment-countdown");
    if (countdownElement) {
        const attrSec = parseInt(countdownElement.getAttribute("data-remaining-seconds"), 10);
        let timeLeft = isNaN(attrSec) ? 15 * 60 : attrSec;
        const timerInterval = setInterval(function () {
            if (timeLeft <= 0) {
                clearInterval(timerInterval);
                countdownElement.innerHTML = "<span class='text-danger fw-bold'>Hết hạn giữ chỗ!</span>";
            } else {
                const minutes = Math.floor(timeLeft / 60);
                const seconds = timeLeft % 60;
                countdownElement.innerText =
                    (minutes < 10 ? "0" : "") + minutes + ":" +
                    (seconds < 10 ? "0" : "") + seconds;
                timeLeft--;
            }
        }, 1000);
    }

    // Interactive Seat Selector Handler (Air & Bus)
    const seatButtons = document.querySelectorAll(".seat-btn:not(.occupied)");
    const seatInput = document.getElementById("selectedSeatInput");
    const displaySeat = document.getElementById("displaySelectedSeat");

    if (seatButtons.length > 0 && seatInput) {
        seatButtons.forEach(button => {
            button.addEventListener("click", function () {
                seatButtons.forEach(b => {
                    b.classList.remove("selected", "btn-primary", "btn-warning");
                    if (!b.classList.contains("btn-outline-primary") && !b.classList.contains("btn-outline-dark")) {
                        b.classList.add(b.innerText.startsWith("A") || b.innerText.startsWith("B") ? "btn-outline-dark" : "btn-outline-primary");
                    }
                });
                this.classList.remove("btn-outline-primary", "btn-outline-dark");
                this.classList.add("selected", this.innerText.startsWith("A") || this.innerText.startsWith("B") ? "btn-warning" : "btn-primary");
                const code = this.getAttribute("data-seat");
                seatInput.value = code;
                if (displaySeat) {
                    displaySeat.innerText = code;
                }
            });
        });
    }

    // Dynamic Fare Calculator for Air
    const passengerTypeSelect = document.getElementById("airPassengerType");
    const baggageSelect = document.getElementById("airBaggage");
    const farePreview = document.getElementById("dynamicTotalFare");

    if (passengerTypeSelect && farePreview) {
        function updateAirFare() {
            const basePrice = parseFloat(document.getElementById("basePriceRaw").value) || 0;
            const type = passengerTypeSelect.value;
            let mult = 1.0;
            if (type === "CHILD") mult = 0.75;
            if (type === "INFANT") mult = 0.10;

            const extraKg = parseInt(baggageSelect ? baggageSelect.value : 0) || 0;
            const baggageFee = Math.ceil(extraKg / 10) * 150000;
            const airportTax = 120000;

            const total = Math.round(basePrice * mult) + airportTax + baggageFee;
            farePreview.innerText = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(total);
        }

        passengerTypeSelect.addEventListener("change", updateAirFare);
        if (baggageSelect) {
            baggageSelect.addEventListener("change", updateAirFare);
        }
        updateAirFare();
    }

    // Round-trip toggle handler (Air & Bus)
    const roundTripRadios = document.querySelectorAll('input[name="roundTrip"]');
    const returnLegSection = document.getElementById("returnLegSection");
    const returnTimeInput = document.getElementById("returnTimeInput");

    if (roundTripRadios.length > 0 && returnLegSection) {
        function syncRoundTripUI() {
            const checked = document.querySelector('input[name="roundTrip"]:checked');
            const isRoundTrip = checked && checked.value === "true";
            if (isRoundTrip) {
                returnLegSection.classList.remove("d-none");
                if (returnTimeInput) returnTimeInput.setAttribute("required", "required");
            } else {
                returnLegSection.classList.add("d-none");
                if (returnTimeInput) returnTimeInput.removeAttribute("required");
            }
        }
        roundTripRadios.forEach(r => r.addEventListener("change", syncRoundTripUI));
        syncRoundTripUI();
    }

    // Swap Departure & Arrival locations button
    const swapBtn = document.getElementById("swapLocationsBtn");
    if (swapBtn) {
        swapBtn.addEventListener("click", function () {
            const form = swapBtn.closest("form");
            if (!form) return;
            const dep = form.querySelector('[name="departure"]');
            const arr = form.querySelector('[name="arrival"]');
            if (!dep || !arr) return;
            const depVal = dep.value;
            const arrVal = arr.value;
            if (arrVal && !Array.from(dep.options).some(o => o.value === arrVal)) {
                dep.add(new Option(arrVal, arrVal));
            }
            if (depVal && !Array.from(arr.options).some(o => o.value === depVal)) {
                arr.add(new Option(depVal, depVal));
            }
            dep.value = arrVal;
            arr.value = depVal;
        });
    }

    // Submit Feedback (prevent double-click while preserving clicked button name/value)
    document.querySelectorAll('form[method="post"]:not([data-no-loading])').forEach(form => {
        form.addEventListener("submit", function (e) {
            const btn = e.submitter || form.querySelector('button[type="submit"]');
            if (btn && !btn.disabled) {
                setTimeout(() => {
                    btn.disabled = true;
                    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Đang xử lý...';
                }, 0);
            }
        });
    });
});
