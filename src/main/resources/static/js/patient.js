// ✅ Load doctors (fullName + specialization + username)
async function loadDoctors() {
  const doctors = await apiFetch("/patient/doctors");
  let html = "<h4>Available Doctors</h4><ul class='list-group'>";
  doctors.forEach(d => { 
    html += `<li class='list-group-item'>
               ${d.fullName || "Unnamed"} - ${d.specialization || "N/A"}
               <small class="text-muted">(${d.username || "no-username"})</small>
             </li>`; 
  });
  html += "</ul>";
  document.getElementById("result").innerHTML = html;
}

// ✅ Book appointment form
function bookAppointmentForm() {
  let html = `
    <h4>Book Appointment</h4>
    <form id="appointmentForm" class="p-3">
      <div class="mb-3">
        <label class="form-label">Doctor Username</label>
        <input id="doctorUsername" class="form-control" placeholder="doctor1">
      </div>
      <div class="mb-3">
        <label class="form-label">Date & Time</label>
        <input id="appointmentDate" type="datetime-local" class="form-control">
      </div>
      <button type="button" class="btn btn-success" onclick="bookAppointment()">Book</button>
    </form>`;
  document.getElementById("result").innerHTML = html;
}

async function bookAppointment() {
  const doctorUsername = document.getElementById("doctorUsername").value;
  const appointmentDate = document.getElementById("appointmentDate").value;
  const patientUsername = localStorage.getItem("username");

  const res = await apiFetch(`/appointments/book/${patientUsername}/${doctorUsername}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ appointmentDate })
  });

  if (res.id) {
    alert("Appointment booked ✅");
    loadAppointments();
  } else {
    alert("Error booking appointment ❌");
  }
}

// ✅ Load patient appointments
async function loadAppointments() {
  const patientUsername = localStorage.getItem("username");
  const profile = await apiFetch(`/patient/profile/${patientUsername}`);
  const appointments = profile.appointments || [];

  let html = "<h4>My Appointments</h4><ul class='list-group'>";
  appointments.forEach(a => {
    html += `<li class='list-group-item'>
              ${a.doctor?.fullName || "Unnamed"} (${a.doctor?.specialization || "N/A"})
              <small class="text-muted">(${a.doctor?.username || "no-username"})</small>
              - ${a.appointmentDate} (${a.status})
             </li>`;
  });
  html += "</ul>";
  document.getElementById("result").innerHTML = html;
}

// ✅ Load bills
async function loadBills() {
  const username = localStorage.getItem("username");
  const bills = await apiFetch(`/billing/my/${username}`);
  let html = "<h4>My Bills</h4><table class='table table-striped'><tr><th>ID</th><th>Amount</th><th>Status</th><th>Action</th></tr>";
  bills.forEach(b => {
    html += `<tr><td>${b.id}</td><td>${b.amount}</td><td>${b.status}</td>
             <td>${b.status === 'UNPAID' ? `<button class='btn btn-sm btn-success' onclick="payBill(${b.id})">Pay</button>` : '—'}</td></tr>`;
  });
  html += "</table>";
  document.getElementById("result").innerHTML = html;
}

async function payBill(id) {
  await apiFetch(`/billing/pay/${id}`, { method: "PUT" });
  alert("Bill paid ✅");
  loadBills();
}

// ✅ Profile update
async function loadProfile() {
  const username = localStorage.getItem("username");
  const profile = await apiFetch(`/patient/profile/${username}`);
  let html = `
    <h4>My Profile</h4>
    <form id="profileForm" class="p-3">
      <div class="mb-3"><label>Full Name</label><input id="fullName" class="form-control" value="${profile.fullName || ''}"></div>
      <div class="mb-3"><label>Age</label><input id="age" type="number" class="form-control" value="${profile.age || ''}"></div>
      <div class="mb-3"><label>Gender</label><input id="gender" class="form-control" value="${profile.gender || ''}"></div>
      <div class="mb-3"><label>Address</label><input id="address" class="form-control" value="${profile.address || ''}"></div>
      <div class="mb-3"><label>Contact</label><input id="contact" class="form-control" value="${profile.contact || ''}"></div>
      <button type="button" class="btn btn-primary" onclick="updateProfile(${profile.id})">Update</button>
    </form>`;
  document.getElementById("result").innerHTML = html;
}

async function updateProfile(id) {
  const updated = {
    fullName: document.getElementById("fullName").value,
    age: document.getElementById("age").value,
    gender: document.getElementById("gender").value,
    address: document.getElementById("address").value,
    contact: document.getElementById("contact").value
  };
  await apiFetch(`/patient/profile/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(updated)
  });
  alert("Profile updated ✅");
  loadProfile();
}
