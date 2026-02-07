// ===================== UPLOAD FILE =====================
async function uploadFile() {

    // 🔐 Ensure user is authenticated
    requireAuth();

    const fileInput = document.getElementById("fileInput");
    const msg = document.getElementById("uploadMsg");

    if (!fileInput || !msg) {
        console.error("Upload elements not found in DOM");
        return;
    }

    msg.innerText = "";

    // ===================== VALIDATION =====================
    if (!fileInput.files || fileInput.files.length === 0) {
        msg.innerText = "Please select a file to upload";
        return;
    }

    const file = fileInput.files[0];

    const formData = new FormData();
    formData.append("file", file);

    try {
        const response = await fetch(`${API_BASE_URL}/files/upload`, {
            method: "POST",
            headers: getAuthHeader(), // ✅ ONLY Authorization header
            body: formData
        });

        // ===================== AUTH FAILURE =====================
        if (response.status === 401 || response.status === 403) {
            logout();
            return;
        }

        // ===================== UPLOAD FAILURE =====================
        if (!response.ok) {
            const err = await response.text();
            console.error("Upload failed:", err);
            msg.innerText = "❌ Upload failed";
            return;
        }

        // ===================== SUCCESS =====================
        msg.innerText = "✅ File uploaded successfully";
        fileInput.value = "";

        // 🔄 Refresh files + dashboard stats
        if (typeof loadFiles === "function") {
            loadFiles();
        }

        // ⏩ Switch to files tab automatically
        if (typeof showSection === "function") {
            showSection("files");
        }

    } catch (error) {
        console.error("Upload exception:", error);
        msg.innerText = "❌ Server not reachable";
    }
}
