// relies on /js/auth.js (apiFetch, logout, getToken, etc.)

// Sidebar action: list patients
async function loadNursePatients() {
  const patients = await apiFetch(`/nurse/patients`);
  const result = document.getElementById("result");
  if (!result) return;

  if (!patients || !patients.length) {
    result.innerHTML = `<div class="card-body text-center text-muted">No patients</div>`;
    return;
  }

  let html = `
    <div class="card">
      <div class="card-header bg-secondary text-white">All Patients</div>
      <div class="card-body p-0">
        <table class="table table-striped mb-0">
          <thead><tr>
            <th>#</th><th>Full Name</th><th>Username</th>
          </tr></thead>
          <tbody>
  `;
  patients.forEach((p, i) => {
    html += `
      <tr>
        <td>${i + 1}</td>
        <td>${p.fullName || "—"}</td>
        <td>${p.username || "—"}</td>
      </tr>`;
  });
  html += `
          </tbody>
        </table>
      </div>
    </div>`;
  result.innerHTML = html;
}

// Sidebar action: my profile (view + edit)
async function loadNurseProfile() {
  const username = localStorage.getItem("username");
  const data = await apiFetch(`/nurse/profile/${encodeURIComponent(username)}`);
  const result = document.getElementById("result");
  if (!result) return;

  // Expected fields from NurseResponse: id, fullName, department, shift, username
  const html = `
    <div class="card">
      <div class="card-header bg-secondary text-white">My Profile</div>
      <div class="card-body">
        <form id="nurseProfileForm" class="p-1">
          <div class="mb-3">
            <label class="form-label">Username</label>
            <input class="form-control" value="${data.username || ''}" disabled />
          </div>
          <div class="mb-3">
            <label class="form-label">Full Name</label>
            <input id="n_fullName" class="form-control" value="${data.fullName || ''}" />
          </div>
          <div class="mb-3">
            <label class="form-label">Department</label>
            <input id="n_department" class="form-control" value="${data.department || ''}" />
          </div>
          <div class="mb-3">
            <label class="form-label">Shift</label>
            <input id="n_shift" class="form-control" value="${data.shift || ''}" />
          </div>
          <div class="d-grid">
            <button type="button" class="btn btn-primary" onclick="updateNurseProfile(${data.id})">Save Changes</button>
          </div>
        </form>
      </div>
    </div>
  `;
  result.innerHTML = html;
}

async function updateNurseProfile(id) {
  const fullNameEl = document.getElementById("n_fullName");
  const deptEl = document.getElementById("n_department");
  const shiftEl = document.getElementById("n_shift");

  if (!fullNameEl || !deptEl || !shiftEl) {
    alert("Form not ready. Please reload the page.");
    return;
  }

  const body = {
    fullName: fullNameEl.value.trim(),
    department: deptEl.value.trim(),
    shift: shiftEl.value.trim()
  };

  const updated = await apiFetch(`/nurse/profile/${id}`, {
    method: "PUT",
    body: JSON.stringify(body)
  });

  if (updated) {
    alert("Profile updated ✅");
    loadNurseProfile();
  }
}

// Optional: default content on load
document.addEventListener("DOMContentLoaded", () => {
  const result = document.getElementById("result");
  if (result) {
    result.innerHTML = `<div class="card-body text-center text-muted">Select a menu option</div>`;
  }
});
