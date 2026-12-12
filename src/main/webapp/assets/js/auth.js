document.addEventListener('DOMContentLoaded', () => {
    // Show / hide password toggles
    document.querySelectorAll('[data-toggle-password]').forEach((btn) => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-toggle-password');
            const input = document.getElementById(targetId);
            if (!input) return;

            const isPassword = input.type === 'password';
            input.type = isPassword ? 'text' : 'password';
            const icon = btn.querySelector('i');
            if (icon) {
                icon.className = isPassword ? 'bi bi-eye-slash' : 'bi bi-eye';
            }
            btn.setAttribute('aria-label', isPassword ? 'Hide password' : 'Show password');
        });
    });

    // Registration password strength meter
    const regPassword = document.getElementById('password');
    const strengthFill = document.getElementById('passwordStrengthFill');
    const strengthText = document.getElementById('passwordStrengthText');

    if (regPassword && strengthFill && strengthText) {
        regPassword.addEventListener('input', () => {
            const val = regPassword.value;
            let score = 0;
            if (val.length >= 8) score++;
            if (/[A-Z]/.test(val)) score++;
            if (/[a-z]/.test(val)) score++;
            if (/\d/.test(val)) score++;
            if (/[^A-Za-z0-9]/.test(val)) score++;

            const pct = (score / 5) * 100;
            strengthFill.style.width = pct + '%';

            if (!val) {
                strengthFill.style.backgroundColor = '#e2e8f0';
                strengthText.textContent = 'Min 8 chars with uppercase, lowercase, number, and symbol.';
                strengthText.className = 'form-text text-muted';
            } else if (score <= 2) {
                strengthFill.style.backgroundColor = '#dc2626';
                strengthText.textContent = 'Weak password';
                strengthText.className = 'form-text text-danger';
            } else if (score <= 4) {
                strengthFill.style.backgroundColor = '#f59e0b';
                strengthText.textContent = 'Moderate password (include all 4 character types)';
                strengthText.className = 'form-text text-warning';
            } else {
                strengthFill.style.backgroundColor = '#16a34a';
                strengthText.textContent = 'Strong password';
                strengthText.className = 'form-text text-success';
            }
        });
    }

    // Loading state on auth form submit
    document.querySelectorAll('form[data-auth-form]').forEach((form) => {
        form.addEventListener('submit', () => {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                submitBtn.disabled = true;
                const label = submitBtn.getAttribute('data-loading-text') || 'Please wait...';
                submitBtn.innerHTML =
                    '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>' +
                    label;
            }
        });
    });
});
