import { api } from '/js/api.js';
import { initLayout } from '/js/ui.js';

initLayout('admin');

const form = document.getElementById('login-form');
const errorBox = document.getElementById('login-error');
const submitBtn = document.getElementById('login-submit');

async function redirectIfAuthenticated() {
    try {
        await api.me();
        window.location.replace('/admin.html');
    } catch {
        // Stay on login page
    }
}

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    errorBox.hidden = true;
    submitBtn.disabled = true;
    submitBtn.textContent = 'Signing in...';

    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;

    try {
        await api.login(username, password);
        window.location.replace('/admin.html');
    } catch (error) {
        errorBox.textContent = error.message || 'Invalid username or password.';
        errorBox.hidden = false;
        submitBtn.disabled = false;
        submitBtn.textContent = 'Sign In to Dashboard';
    }
});

redirectIfAuthenticated();
