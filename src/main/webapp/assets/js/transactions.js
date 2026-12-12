document.addEventListener('DOMContentLoaded', () => {
    const deleteModal = document.getElementById('deleteTransactionModal');
    const deleteTxIdInput = document.getElementById('deleteTransactionId');
    const deleteTxSummary = document.getElementById('deleteTransactionSummary');

    if (deleteModal && deleteTxIdInput && deleteTxSummary) {
        deleteModal.addEventListener('show.bs.modal', (event) => {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const txId = trigger.getAttribute('data-tx-id');
            const txSummary = trigger.getAttribute('data-tx-summary');
            deleteTxIdInput.value = txId || '';
            deleteTxSummary.textContent = txSummary || ('Transaction #' + txId);
        });
    }

    document.querySelectorAll('form[data-prevent-double-submit]').forEach((form) => {
        form.addEventListener('submit', () => {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                submitBtn.disabled = true;
                const loadingText = submitBtn.getAttribute('data-loading-text') || 'Processing...';
                submitBtn.innerHTML =
                    '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>' +
                    loadingText;
            }
        });
    });
});
