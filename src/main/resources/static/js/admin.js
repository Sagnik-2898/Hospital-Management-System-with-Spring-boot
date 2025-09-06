function getRole() {
  const raw = localStorage.getItem("role") || "";
  return raw.replace(/^ROLE_/, ""); // normalize
}

// ✅ Add admin
async function addAdmin() {
  const username = document.getElementById("newAdminUsername").value.trim();
  const password = document.getElementById("newAdminPassword").value.trim();
  const fullName = document.getElementById("newAdminFullName")?.value.trim(); // harmless even if unused

  if (!username || !password) {
    alert("❌ Username and password are required");
    return;
  }

  const res = await apiFetch(`/admin/create-admin`, {
    method: "POST",
    body: JSON.stringify({ username, password, fullName })
  });

  if (res) {
    alert("✅ Admin created successfully");
    loadUsers("/admin/users/admins");
  }
}

// ✅ Delete user
async function deleteUser(id) {
  if (!confirm("Are you sure you want to delete this user?")) return;

  await apiFetch(`/admin/delete-user/${id}`, { method: "DELETE" });
  loadUsers("/admin/users/admins");
}

// ✅ Delete billing
async function deleteBilling(id) {
  if (!confirm("Are you sure you want to delete this bill?")) return;

  await apiFetch(`/admin/delete-billing/${id}`, { method: "DELETE" });
  loadUnpaidBills();
}

// ✅ Load users
async function loadUsers(endpoint) {
  const users = await apiFetch(endpoint);
  if (!users) return;

  let html = "<table class='table table-striped'><tr><th>#</th><th>Full Name</th><th>Username</th><th>Role</th><th>Action</th></tr>";

  users.forEach((u, i) => {
    html += `<tr>
              <td>${i + 1}</td>
              <td>${u.fullName || "—"}</td>
              <td>${u.username}</td>
              <td>${u.role}</td>
              <td><button class="btn btn-sm btn-danger" onclick="deleteUser(${u.id})">Delete</button></td>
             </tr>`;
  });

  html += "</table>";
  document.getElementById("result").innerHTML = html;
}

// ✅ Load unpaid bills (admin sidebar)
async function loadUnpaidBills() {
  const bills = await apiFetch(`/api/billing/status/UNPAID`);
  if (!bills) return;

  let html =
    "<h4>Unpaid Bills</h4>" +
    "<table class='table table-striped'>" +
    "<tr><th>ID</th><th>Patient</th><th>Amount</th><th>Description</th><th>Status</th><th>Date</th><th>Action</th></tr>";

  if (!bills.length) {
    html += "<tr><td colspan='7' class='text-center text-muted'>No unpaid bills</td></tr>";
  } else {
    bills.forEach(b => {
      html += `
        <tr>
          <td>${b.billId}</td>
          <td>${b.patientUsername || "—"}</td>
          <td>${b.amount}</td>
          <td>${b.description ?? ""}</td>
          <td>${b.status}</td>
          <td>${b.createdAt?.replace('T',' ') ?? ''}</td>
          <td><button class="btn btn-sm btn-danger" onclick="deleteBilling(${b.billId})">Delete</button></td>
        </tr>`;
    });
  }

  html += "</table>";
  document.getElementById("result").innerHTML = html;
}

// ✅ Default load
window.onload = () => loadUsers("/admin/users/admins");
