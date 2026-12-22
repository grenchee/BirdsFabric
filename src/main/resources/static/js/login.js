document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const btn = document.getElementById('loginBtn');
    const btnText = btn.querySelector('.btn-text');
    const spinner = btn.querySelector('.spinner');
    const errorDiv = document.getElementById('loginError');

    const email = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    btn.disabled = true;
    btnText.textContent = 'Вход...';
    spinner.classList.remove('hidden');
    errorDiv.textContent = '';

    try {
        const response = await fetch('/api/logining', {
            method: 'POST',
            headers: {
                // Отправляем как обычную HTML-форму, которую ждет Spring Security
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: new URLSearchParams({
                'username': email, // <--- Запятая здесь
                'password': password
            }),
            credentials: 'same-origin'
        });

        if (response.ok || response.redirected) {
            // Spring Security сам создаст сессию и перенаправит
            window.location.href = '/';
        } else {
            errorDiv.textContent = 'Неверный логин или пароль';
            errorDiv.classList.add('visible');
        }
    } catch (error) {
        console.error(error);
        errorDiv.textContent = 'Ошибка сети. Проверьте подключение.';
        errorDiv.classList.add('visible');
    } finally {
        btn.disabled = false;
        btnText.textContent = 'Войти';
        spinner.classList.add('hidden');
    }
});