

const API_BASE = "http://localhost:8080";

function getToken() {
  return localStorage.getItem("jwtToken");
}

function logout() {
  localStorage.clear();
  window.location.href = "/login.html";
}

async function apiFetch(url, options = {}) {
  const token = getToken();
  if (!token) {
    alert("You must log in first ❌");
    window.location.href = "/login.html";
    return;
  }

  const res = await fetch(API_BASE + url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      "Authorization": "Bearer " + token,
      ...(options.headers || {})
    }
  });

  if (res.status === 403) {
    alert("Access Denied ❌");
    return [];
  }

  return res.json();
}

