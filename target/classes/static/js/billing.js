// relies on /js/auth.js (API_BASE, apiFetch, getToken, saveAuth, etc.)

function getRole() {
  const raw = localStorage.getItem("role") || "";
  return raw.replace(/^ROLE_/, ""); // "ROLE_ADMIN" -> "ADMIN"
}

// UI logic
async function loadBills() {
  const role = localStorage.getItem("role");      // "ADMIN" | "NURSE" | "DOCTOR" | "PATIENT"
  const username = localStorage.getItem("username");

  const canAdd = role === "ADMIN" || role === "NURSE";
  const canChangeStatus = role === "ADMIN" || role === "NURSE";
  const canDelete = role === "ADMIN";

  document.getElementById("addBillFormContainer")?.classList.toggle("d-none", !canAdd);

  let data;
  if (role === "PATIENT") {
    data = await apiFetch(`/api/billing/patient/${encodeURIComponent(username)}`);
  } else {
    data = await apiFetch(`/api/billing/all`);
  }

  const tbody = document.getElementById("billingTableBody");
  if (!tbody) return;

  if (!data || !data.length) {
    tbody.innerHTML = `<tr><td colspan="7" class="text-center text-muted">No bills</td></tr>`;
    return;
  }

  tbody.innerHTML = data.map(b => {
    const status = (b.status || "").toUpperCase();
    const showMarkPaid = canChangeStatus && status !== "PAID";

    const actions = [
      showMarkPaid ? `<button class="btn btn-sm btn-outline-primary" onclick="markPaid(${b.billId}, this)">Mark Paid</button>` : "",
      canDelete ? `<button class="btn btn-sm btn-danger ms-1" onclick="deleteBill(${b.billId}, this)">Delete</button>` : ""
    ].filter(Boolean).join(" ");

    return `
      <tr>
        <td>${b.billId}</td>
        <td>${b.patientUsername}</td>
        <td>${b.amount}</td>
        <td>${b.description ?? ""}</td>
        <td>${status}</td>
        <td>${b.createdAt?.replace('T',' ') ?? ''}</td>
        <td>${actions || "—"}</td>
      </tr>
    `;
  }).join("");
}

async function markPaid(id, btn) {
  if (btn) { btn.disabled = true; btn.innerText = "Updating..."; }
  await apiFetch(`/api/billing/${id}/status`, {
    method: "PUT",
    body: JSON.stringify({ status: "PAID" })
  });
  await loadBills();
}

async function deleteBill(id, btn) {
  if (!confirm("Delete this bill?")) return;
  if (btn) { btn.disabled = true; btn.innerText = "Deleting..."; }
  await apiFetch(`/api/billing/${id}`, { method: "DELETE" });
  await loadBills();
}


document.getElementById("addBillForm")?.addEventListener("submit", async (e) => {
  e.preventDefault();
  const body = {
    patientUsername: document.getElementById("patientUsername").value.trim(),
    amount: parseFloat(document.getElementById("amount").value),
    description: document.getElementById("description").value.trim(),
    status: document.getElementById("status").value
  };
  await apiFetch(`/api/billing`, { method: "POST", body: JSON.stringify(body) });
  e.target.reset();
  loadBills();
});

window.addEventListener("load", loadBills);
