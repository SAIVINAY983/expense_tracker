document.addEventListener('DOMContentLoaded', () => {
    const periodSelect = document.getElementById('period');
    const customDateFields = document.querySelectorAll('.custom-date-field');
    const filterForm = document.getElementById('reportFilterForm');

    if (periodSelect) {
        const toggleCustomDates = () => {
            const isCustom = periodSelect.value === 'custom';
            customDateFields.forEach((el) => {
                el.style.display = isCustom ? '' : 'none';
            });
        };
        toggleCustomDates();

        periodSelect.addEventListener('change', () => {
            toggleCustomDates();
            if (periodSelect.value !== 'custom' && filterForm) {
                filterForm.submit();
            }
        });
    }

    const data = window.REPORTS_DATA;
    if (!data || typeof Chart === 'undefined') {
        return;
    }

    const formatRupees = (val) =>
        '₹' + Number(val || 0).toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

    const currencyTooltip = {
        callbacks: {
            label: (ctx) => {
                const label = ctx.dataset.label || ctx.label || '';
                const raw = ctx.parsed && typeof ctx.parsed === 'object' ? ctx.parsed.y : ctx.parsed;
                return (label ? label + ': ' : '') + formatRupees(raw);
            }
        }
    };

    const rupeeScaleY = {
        beginAtZero: true,
        grid: { color: '#f1f5f9' },
        ticks: {
            callback: (val) => '₹' + Number(val).toLocaleString('en-IN')
        }
    };

    const palette = [
        '#2563eb', '#16a34a', '#f59e0b', '#dc2626', '#8b5cf6',
        '#06b6d4', '#ec4899', '#14b8a6', '#64748b'
    ];

    // B. Monthly Income vs Expense Bar Chart
    const barCanvas = document.getElementById('reportsBarChart');
    if (barCanvas && data.monthLabels.length > 0) {
        new Chart(barCanvas, {
            type: 'bar',
            data: {
                labels: data.monthLabels,
                datasets: [
                    {
                        label: 'Income',
                        data: data.monthlyIncome,
                        backgroundColor: 'rgba(22, 163, 74, 0.85)',
                        borderRadius: 6
                    },
                    {
                        label: 'Expenses',
                        data: data.monthlyExpense,
                        backgroundColor: 'rgba(220, 38, 38, 0.85)',
                        borderRadius: 6
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'top' },
                    tooltip: currencyTooltip
                },
                scales: {
                    y: rupeeScaleY,
                    x: { grid: { display: false } }
                }
            }
        });
    }

    // C. Category-wise Expense Doughnut Chart
    const doughnutCanvas = document.getElementById('reportsCategoryChart');
    if (doughnutCanvas && data.categoryLabels.length > 0) {
        new Chart(doughnutCanvas, {
            type: 'doughnut',
            data: {
                labels: data.categoryLabels,
                datasets: [{
                    data: data.categoryAmounts,
                    backgroundColor: palette.slice(0, data.categoryLabels.length),
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '64%',
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { boxWidth: 12, padding: 12 }
                    },
                    tooltip: currencyTooltip
                }
            }
        });
    }

    // D. Income vs Expense vs Net Savings Trend Line Chart
    const trendCanvas = document.getElementById('reportsTrendChart');
    if (trendCanvas && data.monthLabels.length > 0) {
        new Chart(trendCanvas, {
            type: 'line',
            data: {
                labels: data.monthLabels,
                datasets: [
                    {
                        label: 'Income',
                        data: data.monthlyIncome,
                        borderColor: '#16a34a',
                        backgroundColor: 'rgba(22, 163, 74, 0.08)',
                        tension: 0.3,
                        pointRadius: 4
                    },
                    {
                        label: 'Expenses',
                        data: data.monthlyExpense,
                        borderColor: '#dc2626',
                        backgroundColor: 'rgba(220, 38, 38, 0.08)',
                        tension: 0.3,
                        pointRadius: 4
                    },
                    {
                        label: 'Net Savings',
                        data: data.monthlySavings,
                        borderColor: '#2563eb',
                        backgroundColor: 'rgba(37, 99, 235, 0.12)',
                        fill: true,
                        tension: 0.3,
                        pointRadius: 4
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'top' },
                    tooltip: currencyTooltip
                },
                scales: {
                    y: rupeeScaleY,
                    x: { grid: { display: false } }
                }
            }
        });
    }
});
