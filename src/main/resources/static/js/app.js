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

    // Countdown Timer for payment step (15 minutes)
    const countdownElement = document.getElementById("payment-countdown");
    if (countdownElement) {
        let timeLeft = 15 * 60; // 15 minutes in seconds
        const timerInterval = setInterval(function () {
            if (timeLeft <= 0) {
                clearInterval(timerInterval);
                countdownElement.innerHTML = "<span class='text-danger fw-bold'>Hết hạn thanh toán!</span>";
                alert("Đã hết 15 phút giữ chỗ! Vui lòng đặt lại vé.");
                window.location.reload();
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

    // Bus Seat Selector Handler
    const seatButtons = document.querySelectorAll(".seat-btn:not(.occupied)");
    const seatInput = document.getElementById("selectedSeatInput");
    const displaySeat = document.getElementById("displaySelectedSeat");

    if (seatButtons.length > 0 && seatInput) {
        seatButtons.forEach(button => {
            button.addEventListener("click", function () {
                seatButtons.forEach(b => b.classList.remove("selected"));
                this.classList.add("selected");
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
});
