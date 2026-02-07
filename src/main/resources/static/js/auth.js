// ================= TOKEN HELPERS =================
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

function requireAuth() {
    if (!getToken()) {
        window.location.href = "/login.html";
    }
}

function logout() {
    localStorage.removeItem("token");
    window.location.href = "/login.html";
}

// ================= LOGIN =================
async function login() {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value.trim();
    const error = document.getElementById("error");

    error.innerText = "";

    if (!username || !password) {
        error.innerText = "Username and password required";
        return;
    }

    try {
        const response = await fetch("/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            error.innerText = "Invalid username or password";
            return;
        }

        // backend returns RAW token string
        const token = await response.text();
        localStorage.setItem("token", token);

        window.location.href = "/dashboard.html";

    } catch (e) {
        error.innerText = "Server not reachable";
    }
}

// ================= REGISTER (FIXED) =================
async function register() {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value.trim();
    const error = document.getElementById("error");

    error.innerText = "";

    if (!username || !password) {
        error.innerText = "Username and password required";
        return;
    }

    try {
        const response = await fetch("/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            //  show backend error (like "Username already exists")
            const msg = await response.text();
            error.innerText = msg || "Registration failed";
            return;
        }

        alert(" Registration successful. Please login.");
        window.location.href = "/login.html";

    } catch (e) {
        error.innerText = "Server not reachable";
    }
}
