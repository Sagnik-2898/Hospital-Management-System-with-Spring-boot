const API_BASE = "http://localhost:8080";
const token = localStorage.getItem("jwtToken");

// 🔹 Load current profile
async function loadProfile() {
  try {
    const res = await fetch(`${API_BASE}/api/users/me`, {
      headers: { "Authorization": "Bearer " + token }
    });

    if (!res.ok) throw new Error("Failed to load profile");
    const user = await res.json();

    document.getElementById("profileInfo").innerHTML = `
      <p><strong>Username:</strong> ${user.username}</p>
      <p><strong>Role:</strong> ${user.role}</p>
    `;
  } catch (err) {
    document.getElementById("profileInfo").innerHTML =
      `<span class="text-danger">❌ ${err.message}</span>`;
  }
}

// 🔹 Update password
document.getElementById("updatePasswordForm")?.addEventListener("submit", async (e) => {
  e.preventDefault();

  const newPassword = document.getElementById("newPassword").value.trim();
  const confirmPassword = document.getElementById("confirmPassword").value.trim();

  if (newPassword !== confirmPassword) {
    document.getElementById("message").innerHTML =
      `<div class="alert alert-danger">❌ Passwords do not match</div>`;
    return;
  }

  try {
    const res = await fetch(`${API_BASE}/api/users/update-password`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "Authorization": "Bearer " + token
      },
      body: JSON.stringify({ newPassword })
    });

    if (res.ok) {
      document.getElementById("message").innerHTML =
        `<div class="alert alert-success">✅ Password updated successfully</div>`;
      e.target.reset();
    } else {
      document.getElementById("message").innerHTML =
        `<div class="alert alert-danger">❌ Failed to update password</div>`;
    }
  } catch (err) {
    document.getElementById("message").innerHTML =
      `<div class="alert alert-danger">❌ ${err.message}</div>`;
  }
});

// Auto-load profile on page load
document.addEventListener("DOMContentLoaded", loadProfile);
