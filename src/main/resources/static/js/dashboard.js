// ===================== INIT =====================
function initDashboard() {
    requireAuth();                 // 🔐 must run first
    showSection("dashboard");      // default view
    loadFiles();
}

document.addEventListener("DOMContentLoaded", initDashboard);

// ===================== SECTION SWITCH =====================
function showSection(id) {
    document.querySelectorAll(".section")
        .forEach(sec => sec.classList.remove("visible"));

    const target = document.getElementById(id);
    if (target) target.classList.add("visible");
}

// ===================== LOAD FILES =====================
async function loadFiles() {

    const tableBody = document.getElementById("fileTable"); // tbody
    const totalFilesEl = document.getElementById("totalFiles");

    if (!tableBody) {
        console.error("fileTable tbody not found");
        return;
    }

    tableBody.innerHTML = "";

    try {
        const response = await fetch(`${API_BASE_URL}/files`, {
            headers: getAuthHeader()
        });

        if (response.status === 401 || response.status === 403) {
            logout();
            return;
        }

        if (!response.ok) {
            throw new Error("Failed to load files");
        }

        const files = await response.json();

        // Empty state
        if (files.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="4" style="text-align:center; opacity:0.6;">
                        No files uploaded yet
                    </td>
                </tr>
            `;
        }

        // Render rows
        files.forEach(file => {
            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${file.originalName}</td>
                <td>${(file.fileSize / 1024).toFixed(2)} KB</td>
                <td>${file.uploadedAt ?? "-"}</td>
                <td>
                    <button onclick="downloadFile(${file.id})">⬇ Download</button>
                    <button onclick="deleteFile(${file.id})">🗑 Delete</button>
                </td>
            `;

            tableBody.appendChild(row);
        });

        if (totalFilesEl) {
            totalFilesEl.innerText = files.length;
        }

    } catch (err) {
        console.error("Load files error:", err);
        alert("Unable to load files");
    }
}

// ===================== DOWNLOAD =====================
async function downloadFile(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/files/${id}/download`, {
            headers: getAuthHeader()
        });

        if (response.status === 401 || response.status === 403) {
            logout();
            return;
        }

        if (!response.ok) throw new Error();

        const blob = await response.blob();
        const url = URL.createObjectURL(blob);

        const a = document.createElement("a");
        a.href = url;
        a.download = "file";
        a.click();

        URL.revokeObjectURL(url);

    } catch {
        alert("Download failed");
    }
}

// ===================== DELETE =====================
async function deleteFile(id) {

    if (!confirm("Delete this file?")) return;

    try {
        const response = await fetch(`${API_BASE_URL}/files/${id}`, {
            method: "DELETE",
            headers: getAuthHeader()
        });

        if (response.status === 401 || response.status === 403) {
            logout();
            return;
        }

        if (!response.ok) throw new Error();

        loadFiles();

    } catch {
        alert("Delete failed");
    }
}
