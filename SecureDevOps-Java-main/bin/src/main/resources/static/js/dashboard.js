/* SecureDevOps Dashboard JavaScript - Chart Initialization & Live Refresh */

let severityChart = null;
let owaspChart = null;

document.addEventListener("DOMContentLoaded", function () {
    initCharts();
    setupLiveRefresh();
});

function initCharts() {
    const severityCanvas = document.getElementById("severityChart");
    const owaspCanvas = document.getElementById("owaspChart");

    if (severityCanvas && window.severityData) {
        const ctx = severityCanvas.getContext("2d");
        severityChart = new Chart(ctx, {
            type: "doughnut",
            data: {
                labels: Object.keys(window.severityData),
                datasets: [{
                    data: Object.values(window.severityData),
                    backgroundColor: ["#DC3545", "#FD7E14", "#FFC107", "#0D6EFD"],
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: "bottom" }
                }
            }
        });
    }

    if (owaspCanvas && window.owaspData) {
        const ctx = owaspCanvas.getContext("2d");
        owaspChart = new Chart(ctx, {
            type: "bar",
            data: {
                labels: Object.keys(window.owaspData),
                datasets: [{
                    label: "Count",
                    data: Object.values(window.owaspData),
                    backgroundColor: "#3A506B",
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    y: { beginAtZero: true, ticks: { stepSize: 1 } }
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    }
}

function setupLiveRefresh() {
    setInterval(() => {
        fetch("/api/dashboard/summary")
            .then(res => res.json())
            .then(data => {
                updateElement("stat-total-projects", data.totalProjects);
                updateElement("stat-total-vulns", data.totalVulnerabilities);
                updateElement("stat-critical", data.criticalCount);
                updateElement("stat-high", data.highCount);
                updateElement("stat-medium", data.mediumCount);
                updateElement("stat-low", data.lowCount);
                updateElement("stat-resolved", data.resolvedCount);
                updateElement("stat-containers", data.runningContainers);

                if (severityChart && data.severityDistribution) {
                    severityChart.data.labels = Object.keys(data.severityDistribution);
                    severityChart.data.datasets[0].data = Object.values(data.severityDistribution);
                    severityChart.update();
                }

                if (owaspChart && data.owaspDistribution) {
                    owaspChart.data.labels = Object.keys(data.owaspDistribution);
                    owaspChart.data.datasets[0].data = Object.values(data.owaspDistribution);
                    owaspChart.update();
                }
            })
            .catch(err => console.debug("Dashboard live refresh heartbeat soft fail:", err));
    }, 15000); // 15 seconds refresh interval
}

function updateElement(id, value) {
    const el = document.getElementById(id);
    if (el) {
        el.textContent = value;
    }
}
