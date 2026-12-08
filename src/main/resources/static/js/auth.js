/**
 * Handles password visibility toggle and registration submission.
 */
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-toggle-password]').forEach(btn => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-toggle-password');
            const input = document.getElementById(targetId);
            const icon = btn.querySelector('i');
            if (!input) return;

            if (input.type === 'password') {
                input.type = 'text';
                if (icon) icon.className = 'bi bi-eye-slash';
            } else {
                input.type = 'password';
                if (icon) icon.className = 'bi bi-eye';
            }
        });
    });

    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const alertBox = document.getElementById('registerAlert');
            alertBox.innerHTML = '';

            const name = document.getElementById('name').value.trim();
            const email = document.getElementById('email').value.trim();
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;

            if (name.length < 2) {
                showAlert('registerAlert', 'Please enter your full name (at least 2 characters).');
                return;
            }
            if (!email || !email.includes('@')) {
                showAlert('registerAlert', 'Please enter a valid email address.');
                return;
            }
            if (password.length < 6) {
                showAlert('registerAlert', 'Password must be at least 6 characters long.');
                return;
            }
            if (password !== confirmPassword) {
                showAlert('registerAlert', 'Passwords do not match.');
                return;
            }

            const submitBtn = document.getElementById('registerSubmitBtn');
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Creating account...';

            try {
                await apiRequest('/api/auth/register', {
                    method: 'POST',
                    body: JSON.stringify({ name, email, password })
                });
                window.location.href = '/login?registered=true';
            } catch (err) {
                showAlert('registerAlert', err.message || 'Registration failed.');
                submitBtn.disabled = false;
                submitBtn.innerHTML = 'Create Account';
            }
        });
    }

    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', (e) => {
            const email = document.getElementById('email').value.trim();
            const password = document.getElementById('password').value;
            if (!email || !password) {
                e.preventDefault();
                showAlert('loginClientAlert', 'Please enter both email and password.');
            }
        });
    }
});
