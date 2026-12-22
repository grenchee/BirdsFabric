document.addEventListener('DOMContentLoaded', () => {

    const form = document.getElementById('registerForm');
    const btn = document.getElementById('registerBtn');
    const btnText = btn.querySelector('.btn-text');
    const spinner = btn.querySelector('.spinner');
    const errorDiv = document.getElementById('registerError');
    const phoneInput = document.getElementById('phone');

    // ===== МАСКА ТЕЛЕФОНА =====
    phoneInput.addEventListener('input', (e) => {
        let value = e.target.value.replace(/\D/g, '');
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
    });

    // ===== ПОМОЩНИКИ =====
    function showError(fieldId, message) {
        const span = document.getElementById(`error-${fieldId}`);
        if (span) { span.textContent = message; span.classList.add('visible'); }
        const inp = document.getElementById(fieldId);
        if (inp) inp.classList.add('invalid');
    }
    function clearErrors() {
        document.querySelectorAll('.error-msg').forEach(el => {
            el.classList.remove('visible'); el.textContent = '';
        });
        document.querySelectorAll('input').forEach(el => el.classList.remove('invalid'));
        errorDiv.textContent = '';
        errorDiv.classList.remove('visible');
    }
    function unlockButton() {
        btn.disabled = false;
        btnText.textContent = 'Зарегистрироваться';
        spinner.classList.add('hidden');
    }

    // ===== ОТПРАВКА =====
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        clearErrors();

        const userName = document.getElementById('username').value.trim();
        const userEmail = document.getElementById('email').value.trim();
        const userPhone = phoneInput.value.trim();
        const password = document.getElementById('password').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        // валидация
        let isValid = true;
        if (userName.length < 2) { showError('username', 'Имя слишком короткое'); isValid = false; }
        if (/[а-яА-ЯёЁ]/.test(userEmail)) { showError('email', 'Email не должен содержать кириллицу'); isValid = false; }
        else if (!userEmail.includes('@')) { showError('email', 'Email должен содержать @'); isValid = false; }
        const phoneDigits = userPhone.replace(/\D/g, '');
        if (phoneDigits.length !== 11) { showError('phone', 'Телефон: ровно 11 цифр'); isValid = false; }
        if (password.length < 6) { showError('password', 'Пароль минимум 6 символов'); isValid = false; }
        if (password !== confirmPassword) { showError('confirmPassword', 'Пароли не совпадают'); isValid = false; }
        if (!isValid) return;  // выход ДО блокировки — кнопку трогать не нужно

        // блокировка
        btn.disabled = true;
        btnText.textContent = 'Отправка...';
        spinner.classList.remove('hidden');

        const normalizedPhone = phoneDigits.startsWith('8') ? '7' + phoneDigits.slice(1) : phoneDigits;

        try {
            const response = await fetch('/api/registry', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
                body: JSON.stringify({
                    userName, userEmail, userPhone: normalizedPhone, password
                })
            });

            if (response.ok) {
                window.location.href = '/login?registered=true';
                return;  // finally всё равно отработает, но страница уйдёт
            }

            // ОШИБКА — читаем AuthErrorResponse
            let errorData = {};
            try { errorData = await response.json(); } catch (_) {}
            errorDiv.textContent = errorData.message;
            errorDiv.classList.add('visible');

        } catch (err) {
            console.error(err);
            errorDiv.textContent = 'Ошибка сети. Проверьте подключение.';
            errorDiv.classList.add('visible');

        } finally {
            unlockButton();  // ✅ ВСЕГДА разблокирует
        }
    });
});