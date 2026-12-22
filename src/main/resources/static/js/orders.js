document.addEventListener('DOMContentLoaded', () => {

    const tableBody = document.getElementById('ordersTableBody');
    const emptyMsg = document.getElementById('ordersEmpty');
    const loading = document.getElementById('loadingOrders');
    const modal = document.getElementById('orderModal');
    const orderForm = document.getElementById('orderForm');

    let ordersLoaded = false;
    let selectedPositionIds = []; // ✅ ЕДИНСТВЕННЫЙ массив выбранных позиций

    // ============ ПЕРЕКЛЮЧЕНИЕ ВКЛАДОК ============
    const sections = document.querySelectorAll('.content-area > div[id^="section-"]');
    const menuItems = document.querySelectorAll('.nav-menu li[id^="menu-"]');

    document.querySelectorAll('.nav-menu a[data-section]').forEach(link => {
        link.addEventListener('click', () => {
            const section = link.getAttribute('data-section');

            sections.forEach(s => s.classList.add('hidden'));
            menuItems.forEach(m => m.classList.remove('active'));

            const target = document.getElementById('section-' + section);
            if (target) target.classList.remove('hidden');

            const menu = document.getElementById('menu-' + section);
            if (menu) menu.classList.add('active');

            if (section === 'orders' && !ordersLoaded) loadOrders();
            if (section === 'positions' && window.loadPositions && !window.positionsLoaded) {
                window.loadPositions();
            }
        });
    });

    // ============ GET /api/orders ============
    async function loadOrders() {
        loading.classList.remove('hidden');
        try {
            const response = await fetch('/api/orders', {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });

            if (response.status === 401 || response.status === 403) {
                window.location.href = '/login';
                return;
            }
            if (!response.ok) throw new Error('Ошибка загрузки заказов');

            const orders = await response.json();
            renderOrders(orders);
            ordersLoaded = true;
        } catch (e) {
            console.error(e);
            emptyMsg.textContent = 'Не удалось загрузить заказы.';
            emptyMsg.classList.remove('hidden');
        } finally {
            loading.classList.add('hidden');
        }
    }

    function renderOrders(orders) {
        tableBody.innerHTML = '';

        if (!orders || orders.length === 0) {
            emptyMsg.classList.remove('hidden');
            return;
        }
        emptyMsg.classList.add('hidden');

        orders.forEach(order => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${escapeHtml(order.nameCompany)}</td>
                <td>${formatDate(order.dateCreate)}</td>
                <td>${formatDate(order.dateDelivery)}</td>
                <td>${escapeHtml(order.adress)}</td>
                <td><span class="status-badge status-${statusClass(order.status)}">${escapeHtml(order.status)}</span></td>
                <td>${formatMoney(order.summa)} ₽</td>
                <td>${escapeHtml(order.comment || '—')}</td>
            `;
            tableBody.appendChild(tr);
        });
    }

    function statusClass(status) {
        switch (status) {
            case 'Доставлен': return 'done';
            case 'Подтвержден': return 'confirmed';
            default: return 'processing';
        }
    }

    function formatDate(d) {
        if (!d) return '—';
        return new Date(d).toLocaleDateString('ru-RU');
    }

    function formatMoney(m) {
        return Number(m).toLocaleString('ru-RU');
    }

    function escapeHtml(str) {
        if (str == null) return '';
        return String(str).replace(/[&<>"']/g, s => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
        }[s]));
    }

    // ============ ОТКРЫТИЕ МОДАЛКИ ============
    document.getElementById('createOrderBtn')?.addEventListener('click', async () => {
        modal.classList.remove('hidden');
        orderForm.reset();
        selectedPositionIds = []; // ✅ Сброс

        document.querySelectorAll('.position-checkbox-item').forEach(item => {
            item.classList.remove('selected');
            const cb = item.querySelector('input[type="checkbox"]');
            if (cb) cb.checked = false;
        });
        const oldCount = document.querySelector('.selected-count');
        if (oldCount) oldCount.remove();

        await loadAvailablePositions();
    });

    function closeModal() {
        modal.classList.add('hidden');
        orderForm.reset();
        selectedPositionIds = []; // ✅ Сброс

        document.querySelectorAll('.position-checkbox-item').forEach(item => {
            item.classList.remove('selected');
            const cb = item.querySelector('input[type="checkbox"]');
            if (cb) cb.checked = false;
        });
        const oldCount = document.querySelector('.selected-count');
        if (oldCount) oldCount.remove();
    }

    document.getElementById('orderModalClose')?.addEventListener('click', closeModal);
    document.getElementById('orderCancelBtn')?.addEventListener('click', closeModal);
    modal?.addEventListener('click', (e) => {
        if (e.target === modal) closeModal();
    });

    // ============ ЗАГРУЗКА ПОЗИЦИЙ ДЛЯ ВЫБОРА ============
    async function loadAvailablePositions() {
        const loadingEl = document.getElementById('loadingOrderPositions');
        const listEl = document.getElementById('availablePositionsList');
        const noMsg = document.getElementById('noPositionsMsg');

        loadingEl.classList.remove('hidden');
        listEl.innerHTML = '';
        noMsg.classList.add('hidden');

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

            const positions = await res.json();

            if (!positions || positions.length === 0) {
                noMsg.classList.remove('hidden');
                return;
            }

            renderAvailablePositions(positions);
        } catch (e) {
            console.error(e);
            noMsg.textContent = 'Не удалось загрузить позиции.';
            noMsg.classList.remove('hidden');
        } finally {
            loadingEl.classList.add('hidden');
        }
    }

    function renderAvailablePositions(positions) {
        const listEl = document.getElementById('availablePositionsList');
        listEl.innerHTML = '';

        positions.forEach(pos => {
            const item = document.createElement('label');
            item.className = 'position-checkbox-item';
            item.dataset.positionId = pos.orderPositionId;

            const price = parseFloat(pos.orderPositionPrice) || 0;

            item.innerHTML = `
                <input type="checkbox" name="positionIds" value="${pos.orderPositionId}">
                <div class="position-checkbox-content">
                    <div>
                        <div class="position-checkbox-name">${escapeHtml(pos.orderPositionName)}</div>
                        <div class="position-checkbox-details">
                            ${escapeHtml(pos.orderPositionQuantity)} ${escapeHtml(pos.product)}
                        </div>
                    </div>
                    <div class="position-checkbox-price">${formatMoney(price)} ₽ / ${escapeHtml(pos.product)}</div>
                </div>
            `;

            const checkbox = item.querySelector('input[type="checkbox"]');

            checkbox.addEventListener('change', () => {
                const id = parseInt(checkbox.value, 10);

                if (checkbox.checked) {
                    if (!selectedPositionIds.includes(id)) {
                        selectedPositionIds.push(id);
                    }
                    item.classList.add('selected');
                } else {
                    selectedPositionIds = selectedPositionIds.filter(posId => posId !== id);
                    item.classList.remove('selected');
                }

                updateSelectedCount();
            });

            item.addEventListener('click', (e) => {
                if (e.target.tagName !== 'INPUT') {
                    checkbox.checked = !checkbox.checked;
                    checkbox.dispatchEvent(new Event('change'));
                }
            });

            listEl.appendChild(item);
        });

        updateSelectedCount();
    }

    function updateSelectedCount() {
        const oldCount = document.querySelector('.selected-count');
        if (oldCount) oldCount.remove();

        if (selectedPositionIds.length > 0) {
            const countEl = document.createElement('div');
            countEl.className = 'selected-count';
            countEl.textContent = `Выбрано позиций: ${selectedPositionIds.length}`;
            document.getElementById('availablePositionsList').after(countEl);
        }
    }

    // ============ POST /api/orders/create ============
    orderForm?.addEventListener('submit', async (e) => {
        e.preventDefault();

        // ✅ Используем selectedPositionIds (а не selectedOrderPositionIds)
        if (selectedPositionIds.length === 0) {
            showToast('Выберите хотя бы одну позицию', true);
            return;
        }

        const btn = document.getElementById('orderSubmitBtn');
        const text = btn?.querySelector('.btn-text');
        const spin = btn?.querySelector('.spinner');

        const formData = new FormData(orderForm);

        const payload = {
            dateDelivery: formData.get('dateDelivery'),
            adress: formData.get('adress'),
            comment: formData.get('comment') || '',
            orderPositionIdListRequest: selectedPositionIds // ✅ правильный массив
        };

        btn.disabled = true;
        text.textContent = 'Обработка...';
        spin.classList.remove('hidden');

        try {
            const res = await fetch('/api/orders/create', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (res.status === 401 || res.status === 403) {
                window.location.href = '/login';
                return;
            }

            if (!res.ok) {
                const errData = await res.json().catch(() => ({}));
                showToast(errData.message || 'Ошибка создания заказа', true);
                return;
            }

            const orderOformData = await res.json();
            sessionStorage.setItem('orderOformData', JSON.stringify(orderOformData));
            window.location.href = '/orderOform';

        } catch (err) {
            console.error(err);
            showToast('Ошибка сети', true);
        } finally {
            btn.disabled = false;
            text.textContent = 'Создать заказ';
            spin.classList.add('hidden');
        }
    });

    // ============ TOAST ============
    window.showToast = function (message, isError = false) {
        const toast = document.getElementById('toast');
        if (toast) {
            toast.textContent = message;
            toast.style.backgroundColor = isError ? 'var(--error-color)' : 'var(--success-color)';
            toast.classList.add('show');
            setTimeout(() => toast.classList.remove('show'), 3000);
        }
    };
});