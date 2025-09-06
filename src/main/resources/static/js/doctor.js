// relies on /js/auth.js for apiFetch(), logout(), etc.

async function loadPatients() {
  const patients = await apiFetch(`/doctor/patients`);
  let html = "<h4>My Patients</h4><table class='table table-striped'><tr><th>#</th><th>Full Name</th><th>Username</th></tr>";
  patients.forEach((p, i) => {
    html += `<tr>
      <td>${i + 1}</td>
      <td>${p.fullName || "—"}</td>
      <td>${p.username || "—"}</td>
    </tr>`;
  });
  html += "</table>";
  document.getElementById("result").innerHTML = html;
}

async function loadDoctorProfile() {
  const data = await apiFetch(`/doctor/me`);
  if (!data) return;

  const html = `
    <h4>My Profile</h4>
    <form id="doctorProfileForm" class="p-3">
      <div class="mb-3">
        <label class="form-label">Username</label>
        <input class="form-control" value="${data.username || ''}" disabled />
      </div>
      <div class="mb-3">
        <label class="form-label">Full Name</label>
        <input id="docFullName" class="form-control" value="${data.fullName || ''}" />
      </div>
      <div class="mb-3">
        <label class="form-label">Specialization</label>
        <input id="docSpecialization" class="form-control" value="${data.specialization || ''}" />
      </div>
      <div class="mb-3">
        <label class="form-label">Contact</label>
        <input id="docContact" class="form-control" value="${data.contact || ''}" />
      </div>
      <div class="mb-3">
        <label class="form-label">Availability</label>
        <input id="docAvailability" class="form-control" value="${data.availability || ''}" />
      </div>
      <button type="button" class="btn btn-primary" onclick="updateDoctorProfile()">Save Changes</button>
    </form>
  `;
  document.getElementById("result").innerHTML = html;
}

async function updateDoctorProfile() {
  const body = {
    fullName: document.getElementById("docFullName").value.trim(),
    specialization: document.getElementById("docSpecialization").value.trim(),
    contact: document.getElementById("docContact").value.trim(),
    availability: document.getElementById("docAvailability").value.trim()
  };

  const updated = await apiFetch(`/doctor/me`, {
    method: "PUT",
    body: JSON.stringify(body)
  });

  if (updated) {
    alert("Profile updated ✅");
    loadDoctorProfile();
  }
}
