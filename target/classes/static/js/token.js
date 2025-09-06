function checkRole(requiredRole) {
  const role = localStorage.getItem("role");
  const token = localStorage.getItem("token");

  if (!token || role !== requiredRole) {
    alert("Access denied. Please login as " + requiredRole);
    window.location.href = "login.html";
  }
}
