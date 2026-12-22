document.addEventListener('DOMContentLoaded', async () => {
    const form = document.getElementById('profileForm');
    const loadingState = document.getElementById('loadingProfile');
    const headerUserName = document.getElementById('headerUserName');
    const headerUserEmail = document.getElementById('headerUserEmail');

    let initialData = {};

    // ============ МАСКА ТЕЛЕФОНА ============
    function applyPhoneMask(input) {
        let previousValue = '';

        input.addEventListener('input', (e) => {
            let value = e.target.value.replace(/\D/g, '');
            const isDeleting = value.length < previousValue.replace(/\D/g, '').length;

            if (isDeleting && value.length === 0) {
                e.target.value = '';
                previousValue = '';
                return;
            }

            if (value.startsWith('8')) value = '7' + value.slice(1);
            if (!value.startsWith('7') && value.length > 0) value = '7' + value;
            value = value.slice(0, 11);

            let formatted = '';
            if (value.length > 0) formatted = '+7';
            if (value.length > 1) formatted += ' (' + value.slice(1, 4);
            if (value.length >= 4) formatted += ') ' + value.slice(4, 7);
            if (value.length >= 7) formatted += '-' + value.slice(7, 9);
            if (value.length >= 9) formatted += '-' + value.slice(9, 11);

            e.target.value = formatted;
            previousValue = formatted;
        });
    }

    // ============ НОРМАЛИЗАЦИЯ ТЕЛЕФОНА ============
    function normalizePhone(phone) {
        if (!phone) return '';
        let digits = phone.replace(/\D/g, '');
        if (digits.startsWith('8')) digits = '7' + digits.slice(1);
        if (!digits.startsWith('7') && digits.length > 0) digits = '7' + digits;
        return digits.slice(0, 11);
    }

    // ============ ВАЛИДАЦИЯ EMAIL ============
    function validateEmail(email) {
        if (/[а-яА-ЯёЁ]/.test(email)) return 'Email не должен содержать кириллицу';
        if (!email.includes('@')) return 'Email должен содержать символ @';
        const parts = email.split('@');
        if (parts.length !== 2) return 'Email должен содержать ровно один @';
        if (parts[0].length === 0 || parts[1].length === 0) return 'Email должен содержать текст до и после @';
        return '';
    }

    // ============ ВАЛИДАЦИЯ ТЕЛЕФОНА ============
    function validatePhone(phone) {
        const digits = phone.replace(/\D/g, '');
        if (digits.length > 0 && digits.length !== 11) return 'Телефон должен содержать ровно 11 цифр';
        return '';
    }

    // ============ ПОКАЗАТЬ ПУСТУЮ ФОРМУ ============
    function showEmptyForm(message) {
        if (loadingState) loadingState.style.display = 'none';
        if (form) form.classList.remove('hidden');

        if (headerUserName) headerUserName.textContent = 'Новый пользователь';
        if (headerUserEmail) headerUserEmail.textContent = '';

        if (message) {
            showToast(message, false);
        }
    }

    // ============ 1. ЗАГРУЗКА ДАННЫХ ============
    async function loadProfile() {
        try {
            const response = await fetch('/api/profileLoadDaraUser', {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });

            // Если не авторизован — редирект
            if (response.status === 401 || response.status === 403) {
                window.location.href = '/login';
                return;
            }

            // Если бэк вернул ошибку (500 и т.п.) — тоже показываем пустую форму,
            // но логируем, чтобы не терять диагностику
            if (!response.ok) {
                console.warn('Бэк вернул статус', response.status, '— показываем пустую форму');
                showEmptyForm('Данные профиля пока не заполнены. Заполните форму ниже.');
                return;
            }

            // Читаем тело безопасно (может быть пустым)
            let data = null;
            try {
                const text = await response.text();
                data = text ? JSON.parse(text) : null;
            } catch (e) {
                console.warn('Тело ответа не JSON:', e);
                data = null;
            }

            // Если данных нет — показываем пустую форму
            if (!data || typeof data !== 'object') {
                showEmptyForm('Данные профиля пока не заполнены. Заполните форму ниже.');
                return;
            }

            console.log("Данные с сервера:", data);

            // Заполняем поля только если они есть в ответе
            Object.keys(data).forEach(key => {
                const input = document.getElementById(key);
                if (input && data[key] != null) {
                    input.value = data[key];
                }
            });

            // Header
            if (headerUserName) headerUserName.textContent = data.userName || 'Пользователь';
            if (headerUserEmail) headerUserEmail.textContent = data.email || '';

            // Контакты
            if (Array.isArray(data.contactsResponse) && data.contactsResponse.length > 0) {
                const list = document.getElementById('contactPersonsList');
                if (list) {
                    list.innerHTML = '';
                    data.contactsResponse.forEach(c => addContactCard(c.name, c.phone, c.email));
                }
            }

            initialData = { ...data };

            if (loadingState) loadingState.style.display = 'none';
            if (form) form.classList.remove('hidden');

        } catch (error) {
            console.error('Ошибка загрузки профиля:', error);
            // Не показываем красную ошибку — просто открываем пустую форму
            showEmptyForm('Не удалось загрузить сохранённые данные. Заполните форму заново.');
        }
    }

    // ============ ЛОГИКА КОНТАКТОВ ============
    function addContactCard(name = '', phone = '', email = '') {
        const list = document.getElementById('contactPersonsList');
        if (!list) return;

        const newCard = document.createElement('div');
        newCard.className = 'contact-card';

        newCard.innerHTML = `
            <div class="form-row">
                <div class="form-group">
                    <label>ФИО *</label>
                    <input type="text" class="contact-name" value="${escapeAttr(name)}" placeholder="Иванов Иван">
                </div>
                <div class="form-group">
                    <label>Телефон *</label>
                    <input type="tel" class="contact-phone" value="${escapeAttr(phone)}" placeholder="+7 (999) 999-99-99">
                </div>
                <div class="form-group">
                    <label>Email *</label>
                    <input type="email" class="contact-email" value="${escapeAttr(email)}" placeholder="manager@restoran.ru">
                </div>
            </div>
            <button type="button" class="remove-contact-btn">
                <i class="fas fa-trash"></i> Удалить
            </button>
        `;

        list.appendChild(newCard);

        const phoneInput = newCard.querySelector('.contact-phone');
        if (phoneInput) applyPhoneMask(phoneInput);

        const emailInput = newCard.querySelector('.contact-email');
        if (emailInput) {
            emailInput.addEventListener('blur', () => validateContactField(emailInput, 'email'));
        }
        if (phoneInput) {
            phoneInput.addEventListener('blur', () => validateContactField(phoneInput, 'phone'));
        }

        const removeBtn = newCard.querySelector('.remove-contact-btn');
        if (removeBtn) {
            removeBtn.addEventListener('click', () => newCard.remove());
        }
    }

    function escapeAttr(s) {
        if (s == null) return '';
        return String(s).replace(/"/g, '&quot;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
    }

    function validateContactField(input, type) {
        const oldError = input.parentElement.querySelector('.contact-field-error');
        if (oldError) oldError.remove();
        input.classList.remove('invalid');

        let errorMsg = '';
        if (type === 'email') errorMsg = validateEmail(input.value);
        else if (type === 'phone') errorMsg = validatePhone(input.value);

        if (errorMsg) {
            input.classList.add('invalid');
            const err = document.createElement('span');
            err.className = 'contact-field-error';
            err.style.color = 'var(--error-color)';
            err.style.fontSize = '0.85rem';
            err.style.marginTop = '4px';
            err.style.display = 'block';
            err.textContent = errorMsg;
            input.parentElement.appendChild(err);
            return false;
        }
        return true;
    }

    const addContactBtn = document.getElementById('addContactBtn');
    if (addContactBtn) {
        addContactBtn.addEventListener('click', () => {
            addContactCard();
        });
    }

    // ============ ВАЛИДАЦИЯ ОСНОВНЫХ ПОЛЕЙ ============
    const validators = {
        companyName: (val) => val.trim().length > 2 ? '' : 'Название слишком короткое',
        inn: (val) => /^\d{10}$|^\d{12}$/.test(val) ? '' : 'ИНН должен содержать 10 или 12 цифр',
        address: (val) => val.trim().length > 5 ? '' : 'Укажите полный адрес'
    };

    function validateField(input) {
        const name = input.name;
        if (validators[name]) {
            const errorMsg = validators[name](input.value);
            const errorSpan = document.getElementById(`error-${name}`);
            if (errorMsg) {
                input.classList.add('invalid');
                if (errorSpan) { errorSpan.textContent = errorMsg; errorSpan.classList.add('visible'); }
                return false;
            } else {
                input.classList.remove('invalid');
                if (errorSpan) { errorSpan.classList.remove('visible'); }
                return true;
            }
        }
        return true;
    }

    if (form) {
        form.querySelectorAll('input').forEach(input => {
            input.addEventListener('blur', () => validateField(input));
        });
    }

    // ============ СОХРАНЕНИЕ ============
    if (form) {
        form.addEventListener('submit', async (e) => {
            e.preventDefault();

            let contactsValid = true;
            document.querySelectorAll('.contact-phone').forEach(input => {
                if (!validateContactField(input, 'phone')) contactsValid = false;
            });
            document.querySelectorAll('.contact-email').forEach(input => {
                if (!validateContactField(input, 'email')) contactsValid = false;
            });

            if (!contactsValid) {
                showToast('Исправьте ошибки в контактах', true);
                return;
            }

            const saveBtn = document.getElementById('saveBtn');
            if (!saveBtn) return;

            const btnText = saveBtn.querySelector('.btn-text');
            const spinner = saveBtn.querySelector('.spinner');

            saveBtn.disabled = true;
            if (btnText) btnText.textContent = 'Сохранение...';
            if (spinner) spinner.classList.remove('hidden');

            const formData = {
                companyName: document.getElementById('companyName')?.value || '',
                inn: document.getElementById('inn')?.value || '',
                address: document.getElementById('address')?.value || '',
                contacts: []
            };

            document.querySelectorAll('.contact-card').forEach(card => {
                const name = card.querySelector('.contact-name')?.value;
                const phoneRaw = card.querySelector('.contact-phone')?.value;
                const email = card.querySelector('.contact-email')?.value;
                const phone = normalizePhone(phoneRaw);

                if (name || phone || email) {
                    formData.contacts.push({ name, phone, email });
                }
            });

            try {
                const response = await fetch('/api/profilePutDataUser', {
                    method: 'PUT',
                    credentials: 'same-origin',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json'
                    },
                    body: JSON.stringify(formData)
                });

                if (response.ok) {
                    showToast('Данные успешно сохранены!');
                    initialData = { ...formData };
                } else if (response.status === 401 || response.status === 403) {
                    window.location.href = '/login';
                } else {
                    console.error('Ошибка сохранения. Статус:', response.status);
                    showToast('Ошибка при сохранении', true);
                }
            } catch (error) {
                console.error('Ошибка сети:', error);
                showToast('Ошибка сети', true);
            } finally {
                saveBtn.disabled = false;
                if (btnText) btnText.textContent = 'Сохранить изменения';
                if (spinner) spinner.classList.add('hidden');
            }
        });
    }

    // ============ СБРОС И ВЫХОД ============
    const resetBtn = document.getElementById('resetBtn');
    if (resetBtn) {
        resetBtn.addEventListener('click', () => {
            if (confirm('Отменить несохраненные изменения?')) loadProfile();
        });
    }

    const logoutForm = document.getElementById('logoutForm');
    if (logoutForm) {
        logoutForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await fetch('/logout', { method: 'POST', credentials: 'same-origin' });
            window.location.href = '/login';
        });
    }

    // ============ TOAST ============
    function showToast(message, isError = false) {
        const toast = document.getElementById('toast');
        if (toast) {
            toast.textContent = message;
            toast.style.backgroundColor = isError ? 'var(--error-color)' : 'var(--success-color)';
            toast.classList.add('show');
            setTimeout(() => toast.classList.remove('show'), 3000);
        }
    }

    loadProfile();
});