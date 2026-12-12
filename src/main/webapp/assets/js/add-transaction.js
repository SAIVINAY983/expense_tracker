document.addEventListener('DOMContentLoaded', () => {
    const typeRadios = document.querySelectorAll('input[name="transactionType"]');
    const categorySelect = document.getElementById('categoryId');
    const form = document.querySelector('form[data-transaction-form]');

    if (!categorySelect || typeRadios.length === 0) {
        return;
    }

    const allOptions = Array.from(categorySelect.querySelectorAll('option[data-type]'));

    function filterCategories(preserveSelection) {
        const checked = document.querySelector('input[name="transactionType"]:checked');
        const activeType = checked ? checked.value : 'EXPENSE';
        const currentValue = preserveSelection ? categorySelect.value : '';

        let hasMatchingSelected = false;

        allOptions.forEach((opt) => {
            const matches = opt.getAttribute('data-type') === activeType;
            opt.hidden = !matches;
            opt.disabled = !matches;
            if (matches && opt.value === currentValue) {
                hasMatchingSelected = true;
            }
        });

        if (!hasMatchingSelected) {
            categorySelect.value = '';
        }
    }

    typeRadios.forEach((radio) => {
        radio.addEventListener('change', () => filterCategories(false));
    });

    // Initial filter on page load (preserve server-selected category on validation error)
    filterCategories(true);

    if (form) {
        form.addEventListener('submit', () => {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.innerHTML =
                    '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Saving...';
            }
        });
    }
});
