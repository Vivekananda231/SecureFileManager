requireAuth();

let page = 0;
const size = 10;

async function loadLogs() {

    const username = document.getElementById("filterUser").value;
    const action = document.getElementById("filterAction").value;

    let url = `/admin/audit?page=${page}&size=${size}`;
    if (username) url += `&username=${username}`;
    if (action) url += `&action=${action}`;

    const res = await fetch(url, {
        headers: getAuthHeader()
    });

    if (!res.ok) {
        alert("Access denied or error loading logs");
        return;
    }

    const data = await res.json();

    const table = document.getElementById("auditTable");
    table.innerHTML = "";

    data.content.forEach(log => {
        table.innerHTML += `
            <tr>
                <td>${log.username}</td>
                <td>${log.action}</td>
                <td>${log.details}</td>
                <td>${log.timestamp.replace("T", " ")}</td>
            </tr>
        `;
    });

    document.getElementById("pageInfo").innerText =
        `Page ${data.number + 1} of ${data.totalPages}`;
}

function nextPage() {
    page++;
    loadLogs();
}

function prevPage() {
    if (page > 0) {
        page--;
        loadLogs();
    }
}

loadLogs();
