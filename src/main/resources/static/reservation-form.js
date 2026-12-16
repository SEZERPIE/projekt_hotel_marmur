// Formularz rezerwacji: podgląd dostępności pokoju i podpowiedzi dla użytkownika.
// Dane o zajętych terminach (zmienna "occupied") przekazuje widok,
// a ostateczna weryfikacja rezerwacji i tak odbywa się po stronie serwera.
(function () {
    const room = document.getElementById('roomId');
    const guest = document.getElementById('guestId');
    const checkIn = document.getElementById('checkIn');
    const checkOut = document.getElementById('checkOut');
    const info = document.getElementById('availability');
    const newGuestFields = ['newGuestFirstName', 'newGuestLastName', 'newGuestEmail', 'newGuestPhone']
        .map(id => document.getElementById(id));

    // 2027-01-10 -> 10.01.2027 (ten sam format co na liście rezerwacji)
    function formatDate(isoDate) {
        const [year, month, day] = isoDate.split('-');
        return day + '.' + month + '.' + year;
    }

    function todayIso() {
        const now = new Date();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        const day = String(now.getDate()).padStart(2, '0');
        return now.getFullYear() + '-' + month + '-' + day;
    }

    function show(text, state) {
        info.textContent = text;
        info.className = 'availability ' + (state || '');
    }

    function update() {
        if (!room.value) {
            show('', '');
            return;
        }

        const periods = occupied[room.value] || [];
        const list = periods.length
            ? 'Zajęte terminy tego pokoju: ' + periods.map(p => formatDate(p[0]) + ' – ' + formatDate(p[1])).join(', ') + '.'
            : 'Ten pokój nie ma jeszcze rezerwacji.';

        if (!checkIn.value || !checkOut.value) {
            show(list, '');
        } else if (checkIn.value < todayIso()) {
            show(list + ' Data przyjazdu nie może być z przeszłości.', 'error');
        } else if (checkOut.value <= checkIn.value) {
            show(list + ' Data wyjazdu musi być późniejsza niż data przyjazdu.', 'error');
        } else if (periods.some(p => checkIn.value < p[1] && p[0] < checkOut.value)) {
            // Kolizja, gdy jeden pobyt zaczyna się przed końcem drugiego (dzień wyjazdu jest wolny).
            show(list + ' Wybrany termin jest zajęty.', 'error');
        } else {
            show(list + ' Wybrany termin jest wolny.', 'success');
        }
    }

    [room, checkIn, checkOut].forEach(element => element.addEventListener('change', update));

    // Wpisanie danych nowego gościa czyści wybór z listy, żeby było jasne, który gość zostanie użyty.
    newGuestFields.forEach(field => field.addEventListener('input', () => {
        if (field.value) {
            guest.value = '';
        }
    }));

    update();
})();
