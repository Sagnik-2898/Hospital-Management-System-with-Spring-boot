const API_BASE = "http://localhost:8080";

// ✅ Save token + user info
function saveAuth(token, username, role) {
  localStorage.setItem("jwtToken", token);
  localStorage.setItem("username", username);
  localStorage.setItem("role", role);
}

// ✅ Get token
function getToken() {
  return localStorage.getItem("jwtToken");
}

// ✅ Logout
function logout() {
  localStorage.clear();
  window.location.href = "/login";
}

// ✅ Generic API fetch with JWT
async function apiFetch(url, options = {}) {
  const token = getToken();
  try {
    const res = await fetch(API_BASE + url, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        "Authorization": "Bearer " + token,
        ...(options.headers || {})
      }
    });

    if (res.status === 401) {
      alert("Session expired, please login again ⚠️");
      logout();
      return null;
    }

    if (res.status === 403) {
      alert("Access denied ❌");
      return null;
    }

    if (!res.ok) {
      const text = await res.text();
      throw new Error(text || `Request failed with status ${res.status}`);
    }

    return res.json();
  } catch (err) {
    console.error("API error:", err);
    alert("Error communicating with server ❌");
    return null;
  }
}

// ✅ Handle login form
const loginForm = document.getElementById("loginForm");
if (loginForm) {
  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value.trim();

    try {
      const res = await fetch(`${API_BASE}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password })
      });

      const data = await res.json();

      if (res.ok && data.token) {
        saveAuth(data.token, data.username, data.role);

        // ✅ Redirect by role
        switch (data.role) {
          case "ADMIN": 
            window.location.href = "/admin-dashboard";
            break;
          case "DOCTOR": 
            window.location.href = "/doctor-dashboard";
            break;
          case "NURSE": 
            window.location.href = "/nurse-dashboard";
            break;
          case "PATIENT": 
          default: 
            window.location.href = "/patient-dashboard";
            break;
        }
      } else {
        alert(data.message || "Login failed ❌");
      }
    } catch (err) {
      console.error("Login error:", err);
      alert("Unable to login. Please try again later ❌");
    }
  });
}
