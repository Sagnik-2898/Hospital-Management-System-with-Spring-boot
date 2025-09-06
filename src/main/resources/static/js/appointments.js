// relies on /js/auth.js (API_BASE, apiFetch, getToken, saveAuth, logout)
// Updated: shows only allowed actions per role and calls role-aware endpoint. Uses server-provided canPatientCancel.

async function initAppointmentsPage() {
  const role = localStorage.getItem("role");      // "ADMIN" | "PATIENT" | "DOCTOR" | "NURSE"
  const username = localStorage.getItem("username");

  const isAdmin = role === "ADMIN";
  const isPatient = role === "PATIENT";
  const isDoctor = role === "DOCTOR";
  const isNurse = role === "NURSE";

  // Show booking form only for Admin/Patient
  const bookCard = document.getElementById("bookFormCard");
  const patientGroup = document.getElementById("patientGroup");
  if (isAdmin || isPatient) {
    bookCard?.classList.remove("d-none");
    if (isAdmin) {
      if (patientGroup) patientGroup.style.display = "";
    } else {
      if (patientGroup) patientGroup.style.display = "none";
      const patientUsernameInput = document.getElementById("patientUsername");
      if (patientUsernameInput) patientUsernameInput.value = username;
    }
  } else {
    bookCard?.classList.add("d-none");
  }

  // Admin-only quick viewer
  const adminViewer = document.getElementById("adminViewerCard");
  if (isAdmin) adminViewer?.classList.remove("d-none");
  else adminViewer?.classList.add("d-none");

  // Load initial table by role
  if (isPatient) {
    await loadAppointmentsFor(username); // patient sees own
  } else if (isDoctor) {
    await loadDoctorSchedule(username);  // doctor sees own schedule
  } else if (isAdmin || isNurse) {
    // Admin and Nurse see the FULL table
    await loadAllAppointments();
  } else {
    await loadAllAppointments();
  }

  // booking form submit
  document.getElementById("bookForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();

    let patientUsername = document.getElementById("patientUsername")?.value?.trim();
    if (isPatient) patientUsername = localStorage.getItem("username");

    const doctorUsername = document.getElementById("doctorUsername").value.trim();
    const appointmentDateTime = document.getElementById("appointmentDateTime").value;
    const notes = document.getElementById("notes").value.trim();

    if (!patientUsername || !doctorUsername || !appointmentDateTime) {
      alert("Please fill all required fields.");
      return;
    }

    await apiFetch(`/api/appointments`, {
      method: "POST",
      body: JSON.stringify({
        patientUsername,
        doctorUsername,
        appointmentDateTime, // matches @JsonFormat("yyyy-MM-dd'T'HH:mm")
        notes
      })
    });

    // reload list after booking
    if (isPatient) {
      await loadAppointmentsFor(localStorage.getItem("username"));
    } else if (isAdmin) {
      const target = document.getElementById("adminViewPatient").value.trim();
      if (target) await loadAppointmentsFor(target);
      else await loadAllAppointments();
    }

    e.target.reset();
  });
}

// --------- Loading functions ---------
async function loadAllAppointments() {
  const data = await apiFetch(`/api/appointments`);
  renderAppointmentsTable(data, { role: localStorage.getItem("role"), reload: loadAllAppointments });
}

async function loadAppointmentsForPatient() {
  const uname = document.getElementById("adminViewPatient").value.trim();
  if (!uname) return alert("Enter a patient username.");
  await loadAppointmentsFor(uname);
}

async function loadAppointmentsFor(username) {
  const data = await apiFetch(`/api/appointments/patient/${encodeURIComponent(username)}`);
  renderAppointmentsTable(data, { role: localStorage.getItem("role"), reload: () => loadAppointmentsFor(username), allowCancel: true, currentUser: localStorage.getItem("username") });
}

async function loadDoctorSchedule(username) {
  const data = await apiFetch(`/api/appointments/doctor/${encodeURIComponent(username)}`);
  renderAppointmentsTable(data, { role: localStorage.getItem("role"), reload: () => loadDoctorSchedule(username), allowCancel: false });
}

// --------- UI Renderer ---------
function renderAppointmentsTable(data, { role, reload, allowCancel = false, currentUser = null }) {
  const tbody = document.getElementById("appointmentsTableBody");
  if (!tbody) return;

  if (!data || !data.length) {
    tbody.innerHTML = `<tr><td colspan="7" class="text-center text-muted">No appointments</td></tr>`;
    return;
  }

  tbody.innerHTML = data.map(a => {
    const dt = (a.appointmentDateTime || '').toString().replace('T',' ');
    const status = a.status || '';

    const parts = [];

    // Use server-provided flag if present; fallback to client-side check
    const serverAllowsCancel = typeof a.canPatientCancel !== 'undefined' ? a.canPatientCancel : false;

    // PATIENT: allow cancel for own appointments (prefer server's canPatientCancel)
    if ((serverAllowsCancel || (allowCancel && currentUser && currentUser === a.patientUsername && status !== 'CANCELLED' && status !== 'COMPLETED'))) {
      parts.push(`<button class="btn btn-sm btn-danger me-1" onclick="cancelAppt(${a.id})">Cancel</button>`);
    }

    // DOCTOR: if viewing a REQUESTED appointment, doctor may Approve or Cancel (only from REQUESTED)
    if (role === "DOCTOR" && status === 'REQUESTED') {
      parts.push(`<button class="btn btn-sm btn-success me-1" onclick="changeStatus(${a.id},'APPROVED')">Approve</button>`);
      parts.push(`<button class="btn btn-sm btn-outline-danger me-1" onclick="changeStatus(${a.id},'CANCELLED')">Cancel</button>`);
    }

    // ADMIN:
    // - Cancel any appointment (unless already cancelled/completed)
    // - Mark Done (COMPLETED) only when status == APPROVED
    if (role === "ADMIN") {
      if (status !== 'CANCELLED' && status !== 'COMPLETED') {
        parts.push(`<button class="btn btn-sm btn-outline-danger me-1" onclick="changeStatus(${a.id},'CANCELLED')">Cancel</button>`);
      }
      if (status === 'APPROVED') {
        parts.push(`<button class="btn btn-sm btn-primary me-1" onclick="changeStatus(${a.id},'COMPLETED')">Mark Done</button>`);
      }
    }

    const actionsHtml = parts.length ? parts.join('') : '—';

    return `
      <tr>
        <td>${a.id}</td>
        <td>${a.patientUsername}</td>
        <td>${a.doctorUsername}</td>
        <td>${dt}</td>
        <td>${status}</td>
        <td>${a.notes ?? ""}</td>
        <td>${actionsHtml}</td>
      </tr>`;
  }).join("");

  // keep a reference to reload function
  window.__apptReloadFn = reload;
}

// --------- Action helpers ---------
async function changeStatus(id, newStatus) {
  if (!confirm(`Change status to "${newStatus}"?`)) return;
  // PUT /api/appointments/{id}/status?status=NEWSTATUS
  const res = await apiFetch(`/api/appointments/${id}/status?status=${encodeURIComponent(newStatus)}`, { method: "PUT" });
  if (res) {
    if (typeof window.__apptReloadFn === "function") await window.__apptReloadFn();
  }
}

async function cancelAppt(id) {
  if (!confirm("Cancel this appointment?")) return;
  await apiFetch(`/api/appointments/${id}`, { method: "DELETE" });
  if (typeof window.__apptReloadFn === "function") {
    await window.__apptReloadFn();
  }
}

// init
window.addEventListener("load", initAppointmentsPage);
