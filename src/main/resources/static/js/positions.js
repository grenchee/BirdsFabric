document.addEventListener('DOMContentLoaded', () => {

    const tableBody = document.getElementById('positionsTableBody');
    const emptyMsg = document.getElementById('positionsEmpty');
    const loading = document.getElementById('loadingPositions');

    // ============ ЗАГРУЗКА ПОЗИЦИЙ ============
    async function loadPositions() {
        if (!loading) return;
        loading.classList.remove('hidden');

        try {
            const res = await fetch('/api/order-positions', {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });

            if (res.status === 401 || res.status === 403) {
                window.location.href = '/login';
                return;
            }
            if (!res.ok) throw new Error('Ошибка загрузки позиций');

            const list = await res.json();
            renderPositions(list);
            window.positionsLoaded = true;
        } catch (e) {
            console.error(e);
            if (emptyMsg) {
                emptyMsg.textContent = 'Не удалось загрузить позиции.';
                emptyMsg.classList.remove('hidden');
            }
        } finally {
            loading.classList.add('hidden');
        }
    }

    // ============ РЕНДЕР ТАБЛИЦЫ ============
    function renderPositions(list) {
        if (!tableBody) return;
        tableBody.innerHTML = '';

        if (!list || list.length === 0) {
            if (emptyMsg) emptyMsg.classList.remove('hidden');
            return;
        }
        if (emptyMsg) emptyMsg.classList.add('hidden');

        list.forEach(p => {
            const qty = parseFloat(p.orderPositionQuantity) || 0;
            const price = parseFloat(p.orderPositionPrice) || 0;
            const total = qty * price;

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${esc(p.orderPositionName)}</td>
                <td>${esc(p.orderPositionQuantity)}</td>
                <td>${esc(p.product)}</td>
                <td>${money(price)} ₽</td>
                <td>${money(total)} ₽</td>
            `;
            tableBody.appendChild(tr);
        });
    }

    // ============ ЭКСПОРТ ДЛЯ orders.js ============
    window.loadPositions = loadPositions;
    window.positionsLoaded = false;

    // ============ ХЕЛПЕРЫ ============
    function money(v) { return Number(v || 0).toLocaleString('ru-RU'); }

    function esc(s) {
        if (s == null) return '';
        return String(s).replace(/[&<>"']/g, c => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
        }[c]));
    }
});