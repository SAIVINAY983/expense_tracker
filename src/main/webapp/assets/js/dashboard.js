document.addEventListener('DOMContentLoaded', () => {
    const data = window.DASHBOARD_DATA;
    if (!data || typeof Chart === 'undefined') {
        return;
    }

    const palette = [
        '#2563eb', '#16a34a', '#f59e0b', '#dc2626', '#8b5cf6',
        '#06b6d4', '#ec4899', '#14b8a6', '#64748b'
    ];

    // 1. Monthly Income vs Expense Bar Chart
    const barCanvas = document.getElementById('incomeExpenseChart');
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
                        label: 'Expense',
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
                    legend: { position: 'top' }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: '#f1f5f9' }
                    },
                    x: {
                        grid: { display: false }
                    }
                }
            }
        });
    }

    // 2. Category-wise Expense Doughnut Chart
    const doughnutCanvas = document.getElementById('categoryDoughnutChart');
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
                        labels: { boxWidth: 12, padding: 14 }
                    }
                }
            }
        });
    }

    // 3. Monthly Spending Trend Line Chart
    const trendCanvas = document.getElementById('spendingTrendChart');
    if (trendCanvas && data.monthLabels.length > 0) {
        new Chart(trendCanvas, {
            type: 'line',
            data: {
                labels: data.monthLabels,
                datasets: [{
                    label: 'Monthly Spending',
                    data: data.monthlyExpense,
                    borderColor: '#2563eb',
                    backgroundColor: 'rgba(37, 99, 235, 0.12)',
                    fill: true,
                    tension: 0.35,
                    pointRadius: 4,
                    pointBackgroundColor: '#2563eb'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: '#f1f5f9' }
                    },
                    x: {
                        grid: { display: false }
                    }
                }
            }
        });
    }
});
