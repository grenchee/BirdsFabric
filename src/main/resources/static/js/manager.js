document.addEventListener('DOMContentLoaded', () => {

    // ============ ПЕРЕКЛЮЧЕНИЕ ВКЛАДОК ============
    const sections  = document.querySelectorAll('.content-area > div[id^="section-"]');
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

            // ✅ Заказы грузятся КАЖДЫЙ РАЗ при переходе на вкладку
            if (section === 'orders')     loadOrders();
            if (section === 'positions'  && !positionsLoaded)  loadPositions();
            if (section === 'promotions' && !discountsLoaded)  loadDiscounts();
            if (section === 'companies'  && !companiesLoaded)  loadCompanies();
        });
    });

    // ============ ДАННЫЕ МЕНЕДЖЕРА ============
    async function loadManagerInfo() {
        try {
            const res = await fetch('/api/manager/info', {
                method: 'GET', credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            if (res.ok) {
                const data = await res.json();
                const n = document.getElementById('headerManagerName');
                const e = document.getElementById('headerManagerEmail');
                if (n) n.textContent = data.name || 'Менеджер';
                if (e) e.textContent = data.email || '';
            }
        } catch (err) {
            console.error('Ошибка загрузки данных менеджера:', err);
        }
    }
    loadManagerInfo();

    // ============ ЗАКАЗЫ ============
    let ordersLoaded = false;
    let currentOrders = [];

    async function loadOrders() {
        const loading = document.getElementById('loadingOrders');
        loading?.classList.remove('hidden');
        try {
            const filterEl = document.getElementById('orderStatusFilter');
            const status = filterEl ? filterEl.value : '';

            const res = await fetch('/api/manager/orders/filter', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
                body: JSON.stringify({ status: status || null })
            });

            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки заказов');

            currentOrders = await res.json();
            renderOrders(currentOrders);
            ordersLoaded = true;
        } catch (e) {
            console.error(e);
            document.getElementById('ordersEmpty')?.classList.remove('hidden');
        } finally {
            loading?.classList.add('hidden');
        }
    }

    function renderOrders(orders) {
        const tbody = document.getElementById('ordersTableBody');
        const empty = document.getElementById('ordersEmpty');
        if (!tbody) return;
        tbody.innerHTML = '';
        if (!orders || orders.length === 0) { empty?.classList.remove('hidden'); return; }
        empty?.classList.add('hidden');

        orders.forEach(o => {
            const id = o.orderID ?? o.orderId;
            const company = o.nameCompany ?? o.companyName;

            const tr = document.createElement('tr');
            tr.dataset.orderId = id ?? '';
            tr.innerHTML = `
                <td>${id ?? '—'}</td>
                <td>${esc(company)}</td>
                <td>${formatDate(o.dateCreate)}</td>
                <td>${formatDate(o.dateDelivery)}</td>
                <td>${esc(o.adress)}</td>
                <td>
                    <span class="status-badge status-${statusClass(o.status)}">
                        ${esc(translateStatus(o.status))}
                    </span>
                </td>
                <td>${money(o.summa)} ₽</td>
                <td>
                    <button type="button" class="icon-btn view-order" data-id="${id}" title="Просмотр">
                        <i class="fas fa-eye"></i>
                    </button>
                </td>`;
            tbody.appendChild(tr);
        });
    }

    function statusClass(status) {
        switch (status) {
            case 'PROCESSED':  return 'processing';
            case 'ASSEMBLED':  return 'confirmed';
            case 'BEING_SENT': return 'confirmed';
            case 'TOGO':       return 'confirmed';
            case 'DELIVERED':  return 'done';
            case 'PAIN':       return 'cancelled';
            case 'NOPAIN':     return 'done';
            default:           return 'processing';
        }
    }

    document.getElementById('orderStatusFilter')?.addEventListener('change', () => {
        ordersLoaded = false; loadOrders();
    });

    // ============ МОДАЛКА ПРОСМОТРА ЗАКАЗА ============
    const viewModal = document.getElementById('orderViewModal');
    let viewingOrderId = null;

    document.getElementById('ordersTableBody')?.addEventListener('click', (e) => {
        const btn = e.target.closest('.view-order');
        if (!btn) return;

        const id = btn.dataset.id;
        const order = currentOrders.find(o => String(o.orderID ?? o.orderId) === String(id));
        if (!order) { showToast('Заказ не найден в данных', true); return; }

        openOrderViewModal(order);
    });

    function openOrderViewModal(o) {
        const id = o.orderID ?? o.orderId;
        viewingOrderId = id;

        document.getElementById('viewOrderIdLabel').textContent = '#' + (id ?? '');
        document.getElementById('viewCompany').textContent = (o.nameCompany ?? o.companyName) || '—';
        document.getElementById('viewDateCreate').textContent = formatDate(o.dateCreate);
        document.getElementById('viewDateDelivery').textContent = formatDate(o.dateDelivery);
        document.getElementById('viewAdress').textContent = o.adress || '—';
        document.getElementById('viewSumma').textContent = money(o.summa) + ' ₽';
        document.getElementById('viewComment').textContent = o.comment || '—';

        const statusSelect = document.getElementById('viewStatusSelect');
        statusSelect.value = o.status || 'PROCESSED';

        viewModal.classList.remove('hidden');
    }

    function closeOrderViewModal() {
        viewModal.classList.add('hidden');
        viewingOrderId = null;
    }

    document.getElementById('orderViewModalClose')?.addEventListener('click', closeOrderViewModal);
    document.getElementById('orderViewCancelBtn')?.addEventListener('click', closeOrderViewModal);
    viewModal?.addEventListener('click', e => { if (e.target === viewModal) closeOrderViewModal(); });

    document.getElementById('orderViewSaveBtn')?.addEventListener('click', async () => {
        if (viewingOrderId == null) return;

        const btn = document.getElementById('orderViewSaveBtn');
        const text = btn.querySelector('.btn-text');
        const spin = btn.querySelector('.spinner');
        const newStatus = document.getElementById('viewStatusSelect').value;

        btn.disabled = true;
        text.textContent = 'Сохранение...';
        spin.classList.remove('hidden');

        try {
            const res = await fetch('/api/manager/orders/status', {
                method: 'PUT',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    orderId: viewingOrderId,
                    status: newStatus
                })
            });

            if (res.ok) {
                showToast('Статус обновлён');
                closeOrderViewModal();
                ordersLoaded = false;
                await loadOrders();
            } else if (res.status === 401 || res.status === 403) {
                window.location.href = '/login';
            } else {
                showToast('Ошибка обновления статуса', true);
            }
        } catch (err) {
            console.error(err);
            showToast('Ошибка сети', true);
        } finally {
            btn.disabled = false;
            text.textContent = 'Сохранить статус';
            spin.classList.add('hidden');
        }
    });

    // ============ ПОЗИЦИИ ============
    let positionsLoaded = false;

    async function loadPositions() {
        const loading = document.getElementById('loadingPositions');
        loading?.classList.remove('hidden');
        try {
            const res = await fetch('/api/manager/positions', {
                method: 'GET', credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки позиций');
            renderPositions(await res.json());
            positionsLoaded = true;
        } catch (e) {
            console.error(e);
            document.getElementById('positionsEmpty')?.classList.remove('hidden');
        } finally {
            loading?.classList.add('hidden');
        }
    }

    function renderPositions(list) {
        const tbody = document.getElementById('positionsTableBody');
        const empty = document.getElementById('positionsEmpty');
        if (!tbody) return;
        tbody.innerHTML = '';
        if (!list || list.length === 0) { empty?.classList.remove('hidden'); return; }
        empty?.classList.add('hidden');

        list.forEach(p => {
            const qty   = parseFloat(p.orderPositionQuantity) || 0;
            const price = parseFloat(p.orderPositionPrice) || 0;
            const total = p.orderPositionSumma != null
                ? parseFloat(p.orderPositionSumma)
                : qty * price;

            const tr = document.createElement('tr');
            tr.dataset.positionId = p.orderPositionId ?? '';
            tr.innerHTML = `
                <td class="pos-name">${esc(p.orderPositionName)}</td>
                <td>${esc(p.orderPositionQuantity)}</td>
                <td>${esc(p.product)}</td>
                <td>${money(price)} ₽</td>
                <td class="pos-total">${money(total)} ₽</td>
                <td class="pos-actions">
                    <button type="button" class="icon-btn edit-pos" title="Изменить"><i class="fas fa-pen"></i></button>
                    <button type="button" class="icon-btn delete-pos" title="Удалить"><i class="fas fa-trash"></i></button>
                </td>`;
            tbody.appendChild(tr);
        });
    }

    const posModal    = document.getElementById('positionModal');
    const posForm     = document.getElementById('positionForm');
    const posIdField  = document.getElementById('positionIdField');
    const posTitle    = document.getElementById('positionModalTitle');

    function openPositionModal(p) {
        if (!posModal || !posForm) return;
        posForm.reset();
        posForm.querySelectorAll('.invalid').forEach(el => el.classList.remove('invalid'));
        const qErr = document.getElementById('error-quantity');
        const pErr = document.getElementById('error-price');
        if (qErr) qErr.textContent = '';
        if (pErr) pErr.textContent = '';

        if (p) {
            posTitle.innerHTML = '<i class="fas fa-pen"></i> Редактировать позицию';
            posIdField.value = p.orderPositionId ?? '';
            posForm.orderPositionName.value     = p.orderPositionName || '';
            posForm.orderPositionQuantity.value = p.orderPositionQuantity || '';
            posForm.product.value               = p.product || '';
            posForm.orderPositionPrice.value    = p.orderPositionPrice ?? '';
        } else {
            posTitle.innerHTML = '<i class="fas fa-box"></i> Новая позиция';
            posIdField.value = '';
        }
        posModal.classList.remove('hidden');
    }

    function closePositionModal() {
        posModal?.classList.add('hidden');
        posForm?.reset();
    }

    document.getElementById('createPositionBtn')?.addEventListener('click', () => openPositionModal(null));
    document.getElementById('positionModalClose')?.addEventListener('click', closePositionModal);
    document.getElementById('positionCancelBtn')?.addEventListener('click', closePositionModal);
    posModal?.addEventListener('click', e => { if (e.target === posModal) closePositionModal(); });

    posForm?.addEventListener('submit', async (e) => {
        e.preventDefault();

        const qtyInput = posForm.orderPositionQuantity;
        const priceInput = posForm.orderPositionPrice;
        const qtyError = document.getElementById('error-quantity');
        const priceError = document.getElementById('error-price');
        let isValid = true;

        qtyInput.classList.remove('invalid');
        priceInput.classList.remove('invalid');
        if (qtyError) qtyError.textContent = '';
        if (priceError) priceError.textContent = '';

        const qty = parseFloat(qtyInput.value);
        if (!qtyInput.value.trim()) {
            qtyInput.classList.add('invalid');
            if (qtyError) qtyError.textContent = 'Количество обязательно';
            isValid = false;
        } else if (isNaN(qty) || qty <= 0) {
            qtyInput.classList.add('invalid');
            if (qtyError) qtyError.textContent = 'Количество должно быть больше 0';
            isValid = false;
        }

        const price = parseFloat(priceInput.value);
        if (!priceInput.value.trim()) {
            priceInput.classList.add('invalid');
            if (priceError) priceError.textContent = 'Цена обязательна';
            isValid = false;
        } else if (isNaN(price) || price <= 0) {
            priceInput.classList.add('invalid');
            if (priceError) priceError.textContent = 'Цена должна быть больше 0';
            isValid = false;
        }

        if (!isValid) {
            showToast('Исправьте ошибки в форме', true);
            return;
        }

        const btn = document.getElementById('positionSubmitBtn');
        const text = btn?.querySelector('.btn-text');
        const spin = btn?.querySelector('.spinner');
        const id = posIdField.value;

        const payload = {
            orderPositionName: posForm.orderPositionName.value,
            orderPositionQuantity: posForm.orderPositionQuantity.value,
            product: posForm.product.value,
            orderPositionPrice: parseFloat(posForm.orderPositionPrice.value) || 0
        };
        if (id) payload.orderPositionId = parseInt(id, 10);

        if (btn) btn.disabled = true;
        if (text) text.textContent = 'Сохранение...';
        if (spin) spin.classList.remove('hidden');

        try {
            const res = await fetch(id ? `/api/manager/positions/${id}` : '/api/manager/positions', {
                method: id ? 'PUT' : 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (res.ok) {
                const responseData = await res.json();

                if (responseData.orderPositionResponeList &&
                    Array.isArray(responseData.orderPositionResponeList)) {
                    renderPositions(responseData.orderPositionResponeList);
                    positionsLoaded = true;
                } else {
                    positionsLoaded = false;
                    await loadPositions();
                }

                closePositionModal();

                if (responseData.logBager && responseData.logBager.trim() !== '') {
                    showToast('⚠️ ' + responseData.logBager, true);
                } else {
                    showToast(id ? 'Позиция обновлена' : 'Позиция добавлена');
                }
            } else if (res.status === 401 || res.status === 403) {
                window.location.href = '/login';
            } else {
                let errorMsg = 'Ошибка сохранения';
                try {
                    const errData = await res.json();
                    if (errData.message) errorMsg = errData.message;
                    if (errData.details && errData.details.length > 0) {
                        errorMsg = errData.details.join('; ');
                    }
                } catch (_) {}
                showToast(errorMsg, true);
            }
        } catch (err) {
            console.error(err);
            showToast('Ошибка сети', true);
        } finally {
            if (btn) btn.disabled = false;
            if (text) text.textContent = 'Сохранить';
            if (spin) spin.classList.add('hidden');
        }
    });

    document.getElementById('positionsTableBody')?.addEventListener('click', async (e) => {
        const row = e.target.closest('tr');
        if (!row) return;
        const id = row.dataset.positionId;

        if (e.target.closest('.edit-pos')) {
            const c = row.querySelectorAll('td');
            openPositionModal({
                orderPositionId: id ? parseInt(id, 10) : null,
                orderPositionName: c[0].textContent.trim(),
                orderPositionQuantity: c[1].textContent.trim(),
                product: c[2].textContent.trim(),
                orderPositionPrice: parseFloat(c[3].textContent.replace(/[^\d.,]/g, '').replace(',', '.')) || 0
            });
        }
        if (e.target.closest('.delete-pos')) {
            if (!id || !confirm('Удалить позицию?')) return;
            const res = await fetch(`/api/manager/positions/${id}`, {
                method: 'DELETE', credentials: 'same-origin'
            });
            if (res.ok) { showToast('Позиция удалена'); positionsLoaded = false; await loadPositions(); }
            else showToast('Ошибка удаления', true);
        }
    });

    // ============ СКИДКИ ============
    let discountsLoaded = false;
    let currentDiscounts = [];
    let selectedDiscountPositionIds = [];

    async function loadDiscounts() {
        const loading = document.getElementById('loadingDiscounts');
        loading?.classList.remove('hidden');
        try {
            const res = await fetch('/api/manager/discounts', {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки скидок');

            currentDiscounts = await res.json();
            renderDiscounts(currentDiscounts);
            discountsLoaded = true;
        } catch (e) {
            console.error(e);
            document.getElementById('discountsEmpty')?.classList.remove('hidden');
        } finally {
            loading?.classList.add('hidden');
        }
    }

    function renderDiscounts(list) {
        const tbody = document.getElementById('discountsTableBody');
        const empty = document.getElementById('discountsEmpty');
        if (!tbody) return;
        tbody.innerHTML = '';
        if (!list || list.length === 0) { empty?.classList.remove('hidden'); return; }
        empty?.classList.add('hidden');

        list.forEach(d => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${esc(d.discountName)}</td>
                <td>${d.discountPercentage}%</td>
                <td>${formatDate(d.discountStartDate)}</td>
                <td>${formatDate(d.discountEndDate)}</td>
                <td>
                    <span class="status-badge">
                        ${esc(d.discountStatus)}
                    </span>
                </td>
                <td>
                    <button type="button" class="icon-btn view-discount"
                            data-id="${d.discountId}"
                            data-name="${esc(d.discountName)}"
                            title="Просмотр">
                        <i class="fas fa-eye"></i>
                    </button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    }

    // ============ МОДАЛКА ПРОСМОТРА СКИДКИ ============
    const discountViewModal = document.getElementById('discountViewModal');

    document.getElementById('discountsTableBody')?.addEventListener('click', (e) => {
        const btn = e.target.closest('.view-discount');
        if (!btn) return;

        const discountId = btn.dataset.id;
        if (!discountId) { showToast('ID скидки не найден', true); return; }

        openDiscountViewModal(discountId);
    });

    async function openDiscountViewModal(discountId) {
        const listEl = document.getElementById('viewDiscountPositionsList');
        const noPosEl = document.getElementById('viewDiscountNoPositions');
        const loadingEl = document.getElementById('viewDiscountPositionsLoading');

        listEl.innerHTML = '';
        noPosEl.classList.add('hidden');
        loadingEl.classList.remove('hidden');
        discountViewModal.classList.remove('hidden');

        try {
            const res = await fetch('/api/manager/discounts/positions', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
                body: JSON.stringify({ discountId: parseInt(discountId, 10) })
            });

            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки позиций скидки');

            const positions = await res.json();

            if (!positions || positions.length === 0) {
                noPosEl.classList.remove('hidden');
            } else {
                noPosEl.classList.add('hidden');
                positions.forEach(pos => {
                    const item = document.createElement('div');
                    item.className = 'position-checkbox-item';
                    item.innerHTML = `
                        <div class="position-checkbox-content">
                            <div>
                                <div class="position-checkbox-name">${esc(pos.orderPositionName)}</div>
                                <div class="position-checkbox-details">
                                    ${esc(pos.orderPositionQuantity)} ${esc(pos.product)}
                                </div>
                            </div>
                            <div class="position-checkbox-price">${money(pos.orderPositionPrice)} ₽</div>
                        </div>
                    `;
                    listEl.appendChild(item);
                });
            }
        } catch (err) {
            console.error(err);
            noPosEl.textContent = 'Не удалось загрузить позиции.';
            noPosEl.classList.remove('hidden');
        } finally {
            loadingEl.classList.add('hidden');
        }
    }

    function closeDiscountViewModal() {
        discountViewModal?.classList.add('hidden');
    }

    document.getElementById('discountViewModalClose')?.addEventListener('click', closeDiscountViewModal);
    document.getElementById('discountViewCancelBtn')?.addEventListener('click', closeDiscountViewModal);
    discountViewModal?.addEventListener('click', e => { if (e.target === discountViewModal) closeDiscountViewModal(); });

    // ============ МОДАЛКА СОЗДАНИЯ СКИДКИ ============
    const discountModal = document.getElementById('discountModal');
    const discountForm  = document.getElementById('discountForm');

    function openDiscountModal() {
        if (!discountModal || !discountForm) return;
        discountForm.reset();
        selectedDiscountPositionIds = [];

        document.querySelectorAll('.discount-position-item').forEach(item => {
            item.classList.remove('selected');
            const cb = item.querySelector('input[type="checkbox"]');
            if (cb) cb.checked = false;
        });
        const oldCount = document.querySelector('.selected-discount-count');
        if (oldCount) oldCount.remove();

        discountModal.classList.remove('hidden');
        loadAvailableDiscountPositions();
    }

    function closeDiscountModal() {
        discountModal?.classList.add('hidden');
        discountForm?.reset();
        selectedDiscountPositionIds = [];
    }

    document.getElementById('createDiscountBtn')?.addEventListener('click', openDiscountModal);
    document.getElementById('discountModalClose')?.addEventListener('click', closeDiscountModal);
    document.getElementById('discountCancelBtn')?.addEventListener('click', closeDiscountModal);
    discountModal?.addEventListener('click', e => { if (e.target === discountModal) closeDiscountModal(); });

    async function loadAvailableDiscountPositions() {
        const loadingEl = document.getElementById('loadingDiscountPositions');
        const listEl = document.getElementById('availableDiscountPositionsList');
        const noMsg = document.getElementById('noDiscountPositionsMsg');

        loadingEl.classList.remove('hidden');
        listEl.innerHTML = '';
        noMsg.classList.add('hidden');

        try {
            const res = await fetch('/api/manager/positions', {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });

            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки позиций');

            const positions = await res.json();

            if (!positions || positions.length === 0) {
                noMsg.classList.remove('hidden');
                return;
            }

            renderAvailableDiscountPositions(positions);
        } catch (e) {
            console.error(e);
            noMsg.textContent = 'Не удалось загрузить позиции.';
            noMsg.classList.remove('hidden');
        } finally {
            loadingEl.classList.add('hidden');
        }
    }

    function renderAvailableDiscountPositions(positions) {
        const listEl = document.getElementById('availableDiscountPositionsList');
        listEl.innerHTML = '';

        positions.forEach(pos => {
            const item = document.createElement('label');
            item.className = 'discount-position-item';
            item.dataset.positionId = pos.orderPositionId;

            const price = parseFloat(pos.orderPositionPrice) || 0;

            item.innerHTML = `
                <input type="checkbox" name="discountPositionIds" value="${pos.orderPositionId}">
                <div class="discount-position-content">
                    <div>
                        <div class="discount-position-name">${esc(pos.orderPositionName)}</div>
                        <div class="discount-position-details">
                            ${esc(pos.orderPositionQuantity)} ${esc(pos.product)}
                        </div>
                    </div>
                    <div class="discount-position-price">${money(price)} ₽ / ${esc(pos.product)}</div>
                </div>
            `;

            const checkbox = item.querySelector('input[type="checkbox"]');

            checkbox.addEventListener('change', () => {
                const id = parseInt(checkbox.value, 10);

                if (checkbox.checked) {
                    if (!selectedDiscountPositionIds.includes(id)) {
                        selectedDiscountPositionIds.push(id);
                    }
                    item.classList.add('selected');
                } else {
                    selectedDiscountPositionIds = selectedDiscountPositionIds.filter(posId => posId !== id);
                    item.classList.remove('selected');
                }

                updateSelectedDiscountCount();
            });

            item.addEventListener('click', (e) => {
                if (e.target.tagName !== 'INPUT') {
                    checkbox.checked = !checkbox.checked;
                    checkbox.dispatchEvent(new Event('change'));
                }
            });

            listEl.appendChild(item);
        });

        updateSelectedDiscountCount();
    }

    function updateSelectedDiscountCount() {
        const oldCount = document.querySelector('.selected-discount-count');
        if (oldCount) oldCount.remove();

        if (selectedDiscountPositionIds.length > 0) {
            const countEl = document.createElement('div');
            countEl.className = 'selected-discount-count';
            countEl.textContent = `Выбрано позиций: ${selectedDiscountPositionIds.length}`;
            document.getElementById('availableDiscountPositionsList').after(countEl);
        }
    }

    discountForm?.addEventListener('submit', async (e) => {
        e.preventDefault();

        if (selectedDiscountPositionIds.length === 0) {
            showToast('Выберите хотя бы одну позицию', true);
            return;
        }

        const btn = document.getElementById('discountSubmitBtn');
        const text = btn?.querySelector('.btn-text');
        const spin = btn?.querySelector('.spinner');

        const formData = new FormData(discountForm);

        const payload = {
            discountName: formData.get('discountName'),
            discountPercentage: parseInt(formData.get('discountPercentage'), 10),
            discountStartDate: formData.get('discountStartDate'),
            discountEndDate: formData.get('discountEndDate'),
            discountOrderPositionList: selectedDiscountPositionIds
        };

        btn.disabled = true;
        text.textContent = 'Создание...';
        spin.classList.remove('hidden');

        try {
            const res = await fetch('/api/manager/discounts', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (res.ok) {
                closeDiscountModal();
                showToast('Скидка создана!');
                discountsLoaded = false;
                await loadDiscounts();
            } else if (res.status === 401 || res.status === 403) {
                window.location.href = '/login';
            } else {
                let errorMsg = 'Ошибка создания скидки';
                try {
                    const errData = await res.json();
                    if (errData.message) errorMsg = errData.message;
                } catch (_) {}
                showToast(errorMsg, true);
            }
        } catch (err) {
            console.error(err);
            showToast('Ошибка сети', true);
        } finally {
            btn.disabled = false;
            text.textContent = 'Создать скидку';
            spin.classList.add('hidden');
        }
    });

    // ============ КОМПАНИИ ============
    let companiesLoaded = false;

    async function loadCompanies() {
        const loading = document.getElementById('loadingCompanies');
        loading?.classList.remove('hidden');
        try {
            const searchEl = document.getElementById('companySearch');
            const search = searchEl ? searchEl.value : '';
            const url = '/api/manager/companies' + (search ? '?search=' + encodeURIComponent(search) : '');
            const res = await fetch(url, {
                method: 'GET', credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки компаний');
            renderCompanies(await res.json());
            companiesLoaded = true;
        } catch (e) {
            console.error(e);
            document.getElementById('companiesEmpty')?.classList.remove('hidden');
        } finally {
            loading?.classList.add('hidden');
        }
    }

    function renderCompanies(list) {
        const tbody = document.getElementById('companiesTableBody');
        const empty = document.getElementById('companiesEmpty');
        if (!tbody) return;
        tbody.innerHTML = '';
        if (!list || list.length === 0) { empty?.classList.remove('hidden'); return; }
        empty?.classList.add('hidden');

        list.forEach(c => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${c.companyId ?? '—'}</td>
                <td>${esc(c.companyName)}</td>
                <td>${esc(c.companyEnn)}</td>
                <td>${esc(c.companyAdress)}</td>
                <td>
                    <div class="company-actions">
                        <button type="button" class="btn-small btn-contacts" data-company-id="${c.companyId}" data-company-name="${esc(c.companyName)}">
                            <i class="fas fa-address-book"></i> Контакты
                        </button>
                        <button type="button" class="btn-small btn-orders" data-company-id="${c.companyId}" data-company-name="${esc(c.companyName)}">
                            <i class="fas fa-clipboard-list"></i> Заказы
                        </button>
                    </div>
                </td>`;
            tbody.appendChild(tr);
        });

        tbody.querySelectorAll('.btn-contacts').forEach(btn => {
            btn.addEventListener('click', () => {
                const companyId = btn.dataset.companyId;
                const companyName = btn.dataset.companyName;
                openCompanyContactsModal(companyId, companyName);
            });
        });

        tbody.querySelectorAll('.btn-orders').forEach(btn => {
            btn.addEventListener('click', () => {
                const companyId = btn.dataset.companyId;
                const companyName = btn.dataset.companyName;
                openCompanyOrdersModal(companyId, companyName);
            });
        });
    }

    let companySearchTimeout;
    document.getElementById('companySearch')?.addEventListener('input', () => {
        clearTimeout(companySearchTimeout);
        companySearchTimeout = setTimeout(() => { companiesLoaded = false; loadCompanies(); }, 400);
    });

    // ============ МОДАЛКА КОНТАКТОВ КОМПАНИИ ============
    const contactsModal = document.getElementById('companyContactsModal');
    let currentContactsCompanyId = null;

    async function openCompanyContactsModal(companyId, companyName) {
        if (!contactsModal) return;
        currentContactsCompanyId = companyId;

        document.getElementById('contactsCompanyName').textContent = companyName ? `(${companyName})` : '';
        document.getElementById('contactsList').innerHTML = '';
        document.getElementById('contactsEmpty').classList.add('hidden');

        const loading = document.getElementById('contactsLoading');
        loading?.classList.remove('hidden');
        contactsModal.classList.remove('hidden');

        try {
            const res = await fetch('/api/manager/companies/contacts', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
                body: JSON.stringify({ companyId: parseInt(companyId, 10) })
            });

            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки контактов');

            const contacts = await res.json();
            renderCompanyContacts(contacts);
        } catch (e) {
            console.error(e);
            document.getElementById('contactsEmpty').textContent = 'Не удалось загрузить контакты.';
            document.getElementById('contactsEmpty').classList.remove('hidden');
        } finally {
            loading?.classList.add('hidden');
        }
    }

    function renderCompanyContacts(contacts) {
        const listEl = document.getElementById('contactsList');
        const emptyEl = document.getElementById('contactsEmpty');

        if (!contacts || contacts.length === 0) {
            emptyEl.classList.remove('hidden');
            return;
        }
        emptyEl.classList.add('hidden');

        listEl.innerHTML = contacts.map(c => `
            <div class="contact-card-modal">
                <div class="contact-name">${esc(c.name || c.companyContactPersonName || '—')}</div>
                <div class="contact-details">
                    <div><i class="fas fa-phone"></i> ${esc(c.phone || c.companyContactPersonPhone || '—')}</div>
                    <div><i class="fas fa-envelope"></i> ${esc(c.email || c.companyContactPersonEmail || '—')}</div>
                </div>
            </div>
        `).join('');
    }

    function closeContactsModal() {
        contactsModal?.classList.add('hidden');
        currentContactsCompanyId = null;
    }

    document.getElementById('contactsModalClose')?.addEventListener('click', closeContactsModal);
    document.getElementById('contactsModalCancelBtn')?.addEventListener('click', closeContactsModal);
    contactsModal?.addEventListener('click', e => { if (e.target === contactsModal) closeContactsModal(); });

    // ============ МОДАЛКА ЗАКАЗОВ КОМПАНИИ ============
    const ordersModal = document.getElementById('companyOrdersModal');
    let currentOrdersCompanyId = null;

    async function openCompanyOrdersModal(companyId, companyName) {
        if (!ordersModal) return;
        currentOrdersCompanyId = companyId;

        document.getElementById('ordersCompanyName').textContent = companyName ? `(${companyName})` : '';
        document.getElementById('companyOrdersTableBody').innerHTML = '';
        document.getElementById('companyOrdersEmpty').classList.add('hidden');

        const loading = document.getElementById('ordersLoading');
        loading?.classList.remove('hidden');
        ordersModal.classList.remove('hidden');

        try {
            const res = await fetch('/api/manager/companies/orders', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
                body: JSON.stringify({ companyId: parseInt(companyId, 10) })
            });

            if (res.status === 401 || res.status === 403) { window.location.href = '/login'; return; }
            if (!res.ok) throw new Error('Ошибка загрузки заказов');

            const orders = await res.json();
            renderCompanyOrders(orders);
        } catch (e) {
            console.error(e);
            document.getElementById('companyOrdersEmpty').textContent = 'Не удалось загрузить заказы.';
            document.getElementById('companyOrdersEmpty').classList.remove('hidden');
        } finally {
            loading?.classList.add('hidden');
        }
    }

    function renderCompanyOrders(orders) {
        const tbody = document.getElementById('companyOrdersTableBody');
        const emptyEl = document.getElementById('companyOrdersEmpty');

        if (!orders || orders.length === 0) {
            emptyEl.classList.remove('hidden');
            return;
        }
        emptyEl.classList.add('hidden');

        tbody.innerHTML = orders.map(o => `
            <tr>
                <td>${o.orderID ?? o.orderId ?? '—'}</td>
                <td>${formatDate(o.dateCreate)}</td>
                <td>${formatDate(o.dateDelivery)}</td>
                <td>${esc(o.adress)}</td>
                <td>
                    <span class="status-badge status-${statusClass(o.status)}">
                        ${esc(translateStatus(o.status))}
                    </span>
                </td>
                <td>${money(o.summa)} ₽</td>
            </tr>
        `).join('');
    }

    function closeOrdersModal() {
        ordersModal?.classList.add('hidden');
        currentOrdersCompanyId = null;
    }

    document.getElementById('ordersModalClose')?.addEventListener('click', closeOrdersModal);
    document.getElementById('ordersModalCancelBtn')?.addEventListener('click', closeOrdersModal);
    ordersModal?.addEventListener('click', e => { if (e.target === ordersModal) closeOrdersModal(); });

    // ============ АВТОЗАГРУЗКА ЗАКАЗОВ ПРИ ОТКРЫТИИ СТРАНИЦЫ ============
    loadOrders();

    // ============ ХЕЛПЕРЫ ============
    function money(v) { return Number(v || 0).toLocaleString('ru-RU'); }
    function formatDate(d) { if (!d) return '—'; return new Date(d).toLocaleDateString('ru-RU'); }
    function esc(s) {
        if (s == null) return '';
        return String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
    }
    function showToast(message, isError = false) {
        const toast = document.getElementById('toast');
        if (!toast) return;
        toast.textContent = message;
        toast.style.backgroundColor = isError ? 'var(--error-color)' : 'var(--success-color)';
        toast.classList.add('show');
        setTimeout(() => toast.classList.remove('show'), 3000);
    }

    const STATUS_LABELS = {
        'PROCESSED':  'В обработке',
        'ASSEMBLED':  'Собран',
        'BEING_SENT': 'Отправляется',
        'TOGO':       'В пути',
        'DELIVERED':  'Доставлен',
        'PAIN':       'С проблемой',
        'NOPAIN':     'Без проблем'
    };

    function translateStatus(status) {
        return STATUS_LABELS[status] ?? status ?? '—';
    }
});