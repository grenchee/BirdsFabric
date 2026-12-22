document.addEventListener('DOMContentLoaded', () => {
    const loadingOform = document.getElementById('loadingOform');
    const noOformData = document.getElementById('noOformData');
    const orderOformContent = document.getElementById('orderOformContent');
    const confirmBtn = document.getElementById('confirmOformBtn');
    const btnText = confirmBtn.querySelector('.btn-text');
    const spinner = confirmBtn.querySelector('.spinner');

    let orderData = null;

    // ============ ЗАГРУЗКА ДАННЫХ ИЗ sessionStorage ============
    function loadOrderData() {
        const saved = sessionStorage.getItem('orderOformData');
        if (!saved) {
            loadingOform.classList.add('hidden');
            noOformData.classList.remove('hidden');
            return;
        }

        try {
            orderData = JSON.parse(saved);
        } catch (e) {
            console.error('Ошибка парсинга данных заказа:', e);
            loadingOform.classList.add('hidden');
            noOformData.classList.remove('hidden');
            return;
        }

        renderOrderData(orderData);
    }

    // ============ РЕНДЕР ДАННЫХ ============
    function renderOrderData(data) {
        // Доставка
        document.getElementById('oformDateDelivery').textContent = data.dateDelivery || '—';
        document.getElementById('oformAdress').textContent = data.adress || '—';

        const commentEl = document.getElementById('oformComment');
        const commentBlock = document.getElementById('oformCommentBlock');
        if (data.comment && data.comment.trim()) {
            commentEl.textContent = data.comment;
            commentBlock.classList.remove('hidden');
        } else {
            commentBlock.classList.add('hidden');
        }

        // Позиции
        const tbody = document.getElementById('oformPositionsBody');
        tbody.innerHTML = '';

        let totalSumma = 0;
        let totalDiscount = 0;

        const positions = data.orderPositionWithDiscountResponses || [];
        positions.forEach(pos => {
            const price = parseFloat(pos.orderPositionPrice) || 0;
            const summa = parseFloat(pos.orderPositionSumma) || 0;
            const discount = parseFloat(pos.fullDiscount) || 0;
            const summaWithDiscount = parseFloat(pos.summaWithDiscount) || summa;

            totalSumma += summa;
            totalDiscount += (summa - summaWithDiscount);

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${esc(pos.orderPositionName)}</td>
                <td>${esc(pos.orderPositionQuantity)}</td>
                <td>${esc(pos.product)}</td>
                <td>${money(price)} ₽</td>
                <td>${discount > 0 ? '<span class="discount-badge">-' + discount + '%</span>' : '—'}</td>
                <td class="pos-total">${money(summaWithDiscount)} ₽</td>
            `;
            tbody.appendChild(tr);
        });

        document.getElementById('totalSumma').textContent = money(totalSumma) + ' ₽';
        document.getElementById('totalDiscount').textContent = money(totalDiscount) + ' ₽';
        document.getElementById('finalSumma').textContent = money(totalSumma - totalDiscount) + ' ₽';

        loadingOform.classList.add('hidden');
        orderOformContent.classList.remove('hidden');
    }

    // ============ ПОДТВЕРЖДЕНИЕ ЗАКАЗА ============
    confirmBtn.addEventListener('click', async () => {
        if (!orderData) return;

        if (!confirm('Подтвердить оформление заказа?')) return;

        // ✅ Исправлено: btn → confirmBtn
        confirmBtn.disabled = true;
        btnText.textContent = 'Подтверждение...';
        spinner.classList.remove('hidden');

        try {
            const positions = orderData.orderPositionWithDiscountResponses || [];

            // Только ID позиций (List<Integer>)
            const positionIds = positions.map(pos => parseInt(pos.orderPositionId, 10));

            // Считаем итоговую сумму к оплате
            let finalSumma = 0;
            positions.forEach(pos => {
                finalSumma += parseFloat(pos.summaWithDiscount) || parseFloat(pos.orderPositionSumma) || 0;
            });

            // ✅ Собираем OrderOformRequest
            const payload = {
                orderSumma: finalSumma,
                dateDelivery: orderData.dateDelivery,
                adress: orderData.adress,
                comment: orderData.comment || '',
                orderPositionWithDiscountResponses: positionIds
            };

            const res = await fetch('/api/orders/confirm', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (res.ok) {
                showToast('Заказ успешно оформлен!');
                sessionStorage.removeItem('orderOformData');
                setTimeout(() => {
                    window.location.href = '/';
                }, 1500);
            } else if (res.status === 401 || res.status === 403) {
                window.location.href = '/login';
            } else {
                const errData = await res.json().catch(() => ({}));
                showToast(errData.message || 'Ошибка подтверждения', true);
            }
        } catch (err) {
            console.error(err);
            showToast('Ошибка сети', true);
        } finally {
            // ✅ Исправлено: btn → confirmBtn
            confirmBtn.disabled = false;
            btnText.textContent = 'Подтвердить заказ';
            spinner.classList.add('hidden');
        }
    });

    // ============ ОТМЕНА ============
    document.getElementById('cancelOformBtn')?.addEventListener('click', () => {
        if (confirm('Отменить оформление заказа?')) {
            sessionStorage.removeItem('orderOformData');
            window.location.href = '/profile';
        }
    });

    // ============ ХЕЛПЕРЫ ============
    function money(v) { return Number(v || 0).toLocaleString('ru-RU'); }

    function esc(s) {
        if (s == null) return '';
        return String(s).replace(/[&<>"']/g, c => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
        }[c]));
    }

    function showToast(message, isError = false) {
        const toast = document.getElementById('toast');
        if (!toast) return;
        toast.textContent = message;
        toast.style.backgroundColor = isError ? 'var(--error-color)' : 'var(--success-color)';
        toast.classList.add('show');
        setTimeout(() => toast.classList.remove('show'), 3000);
    }

    // ============ СТАРТ ============
    loadOrderData();
});