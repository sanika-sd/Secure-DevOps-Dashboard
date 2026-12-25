/* SecureDevOps Project Detail JavaScript - Auto Refresh & Scan Trigger Actions */

document.addEventListener("DOMContentLoaded", function () {
    const projectIdEl = document.getElementById("projectIdHolder");
    if (!projectIdEl) return;

    const projectId = projectIdEl.value;

    // Refresh telemetry every 15 seconds automatically
    setInterval(() => {
        refreshProjectData(projectId);
    }, 15000);

    const refreshBtn = document.getElementById("btnManualRefresh");
    if (refreshBtn) {
        refreshBtn.addEventListener("click", () => {
            const icon = refreshBtn.querySelector("i");
            if (icon) icon.classList.add("spin-animation");
            refreshProjectData(projectId);
            setTimeout(() => {
                if (icon) icon.classList.remove("spin-animation");
            }, 1000);
        });
    }
});

function refreshProjectData(projectId) {
    fetch(`/api/projects/${projectId}/summary`)
        .then(res => {
            if (!res.ok) throw new Error("Network response was not ok");
            return res.json();
        })
        .then(summary => {
            updateText("proj-critical-count", summary.criticalCount);
            updateText("proj-high-count", summary.highCount);
            updateText("proj-medium-count", summary.mediumCount);
            updateText("proj-low-count", summary.lowCount);
            updateText("proj-resolved-count", summary.resolvedCount);
            updateText("proj-open-count", summary.openCount);
            updateText("proj-total-vulns", summary.totalFindings);
        })
        .catch(err => console.debug("Project detail telemetry refresh heartbeat soft fail:", err));
}

function triggerScan(projectId, toolType) {
    const statusBox = document.getElementById("scanStatusNotification");
    const toolDisplayName = toolType.toUpperCase();

    if (statusBox) {
        statusBox.innerHTML = `
            <div class="alert alert-info d-flex align-items-center shadow-sm" role="alert">
                <div class="spinner-border spinner-border-sm me-2 text-primary" role="status"></div>
                <div>Executing real-time <strong>${toolDisplayName}</strong> security analysis for project repository...</div>
            </div>`;
    }

    fetch(`/api/projects/${projectId}/sync/${toolType.toLowerCase()}`, {
        method: "POST"
    })
    .then(res => {
        if (!res.ok) throw new Error("HTTP " + res.status);
        return res.json();
    })
    .then(data => {
        if (statusBox) {
            statusBox.innerHTML = `
                <div class="alert alert-success d-flex align-items-center shadow-sm" role="alert">
                    <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                    <div>Real-time <strong>${toolDisplayName}</strong> scan completed successfully! Total findings: <strong>${data.totalFindings || 0}</strong>. Reloading telemetry...</div>
                </div>`;
        }
        setTimeout(() => location.reload(), 1200);
    })
    .catch(err => {
        if (statusBox) {
            statusBox.innerHTML = `
                <div class="alert alert-danger d-flex align-items-center shadow-sm" role="alert">
                    <i class="bi bi-exclamation-octagon-fill me-2 fs-5"></i>
                    <div>Scan execution failed: ${err.message}. Please check connection settings.</div>
                </div>`;
        }
    });
}

function updateText(id, text) {
    const el = document.getElementById(id);
    if (el) el.textContent = text;
}
