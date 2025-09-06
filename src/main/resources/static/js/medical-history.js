// ✅ Setup
// const API_BASE = "http://localhost:8080";
const token = localStorage.getItem("jwtToken");
let role = localStorage.getItem("role");
if (role && role.startsWith("ROLE_")) role = role.substring(5);
const username = localStorage.getItem("username");

// ✅ Fetch wrapper
async function apiFetch(url, options = {}) {
  const res = await fetch(API_BASE + url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      "Authorization": "Bearer " + token,
      ...(options.headers || {})
    }
  });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

// ✅ Load histories on page load
document.addEventListener("DOMContentLoaded", () => {
  if (role === "PATIENT") {
    loadHistories(`/api/medical-history/patient/${username}`);
  } else if (["DOCTOR", "NURSE", "ADMIN"].includes(role)) {
    document.getElementById("addFormSection").classList.remove("d-none");
    loadHistories(`/api/medical-history/all`);
  }

  // Hooks
  document.getElementById("searchBtn")?.addEventListener("click", searchHistories);
  document.getElementById("addHistoryForm")?.addEventListener("submit", addHistory);
});

// ======================================================
// SEARCH
// ======================================================
async function searchHistories() {
  const uname = document.getElementById("searchUsername").value.trim();
  const illness = document.getElementById("searchIllness").value.trim();
  const date = document.getElementById("searchDate").value;

  let url;
  if (uname) url = `/api/medical-history/search/username/${uname}`;
  else if (illness) url = `/api/medical-history/search/illness/${illness}`;
  else if (date) url = `/api/medical-history/search/date/${date}`;
  else url = role === "PATIENT"
    ? `/api/medical-history/patient/${username}`
    : `/api/medical-history/all`;

  loadHistories(url);
}

// ======================================================
// LOAD & RENDER TABLE
// ======================================================
async function loadHistories(url) {
  try {
    const data = await apiFetch(url);
    renderTable(data);
  } catch (err) {
    renderMessage("❌ " + err.message);
  }
}

function renderTable(histories) {
  const tbody = document.getElementById("historyTableBody");
  tbody.innerHTML = "";

  if (!histories || histories.length === 0) {
    renderMessage("No records found");
    return;
  }

  histories.forEach(h => {
    const createdAt = h.createdAt ? new Date(h.createdAt).toLocaleDateString() : "-";
    const row = `
      <tr>
        <td>${h.historyId}</td>
        <td>${h.patientUsername}</td>
        <td>${h.illness}</td>
        <td>${h.allergies || "-"}</td>
        <td>${h.medications || "-"}</td>
        <td>${h.notes || "-"}</td>
        <td>${createdAt}</td>
        <td>
          ${(role === "DOCTOR" || role === "NURSE" || role === "ADMIN")
            ? `<button class="btn btn-sm btn-danger" onclick="deleteHistory(${h.historyId})">🗑 Delete</button>`
            : "-"}
        </td>
      </tr>`;
    tbody.insertAdjacentHTML("beforeend", row);
  });
}

function renderMessage(msg) {
  document.getElementById("historyTableBody").innerHTML =
    `<tr><td colspan="8" class="text-center text-muted">${msg}</td></tr>`;
}

// ======================================================
// ADD & DELETE
// ======================================================
async function addHistory(e) {
  e.preventDefault();
  const payload = {
    patientUsername: document.getElementById("patientUsername").value.trim(),
    illness: document.getElementById("illness").value.trim(),
    allergies: document.getElementById("allergies").value.trim(),
    medications: document.getElementById("medications").value.trim(),
    notes: document.getElementById("notes").value.trim()
  };

  try {
    await apiFetch("/api/medical-history", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    alert("✅ Record added successfully");
    e.target.reset();
    loadHistories(`/api/medical-history/all`);
  } catch (err) {
    alert("❌ Failed to add record: " + err.message);
  }
}

async function deleteHistory(id) {
  if (!confirm("Are you sure you want to delete this record?")) return;
  try {
    await apiFetch(`/api/medical-history/${id}`, { method: "DELETE" });
    alert("🗑 Record deleted");
    loadHistories(`/api/medical-history/all`);
  } catch (err) {
    alert("❌ Delete failed: " + err.message);
  }
}
