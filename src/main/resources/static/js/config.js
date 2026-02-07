// ===================== API CONFIG =====================
const API_BASE_URL = "http://localhost:8081";

function getToken() {
    return localStorage.getItem("token");
}

function getAuthHeader() {
    const token = getToken();
    if (!token) return {};
    return {
        "Authorization": "Bearer " + token
    };
}

// ===================== AUTH CHECK =====================
function requireAuth() {
    if (!getToken()) {
        window.location.href = "/login.html";
    }
}

// ===================== LOGOUT =====================
function logout() {
    removeToken();
    window.location.href = "/login.html";
}
