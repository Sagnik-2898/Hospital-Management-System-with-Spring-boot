# Hospital Management System - User & Role Management

## 🚀 Branch: feature/user-role-management-jwt
This branch contains the implementation of:
- User & Role Management
- JWT Authentication & Authorization
- Admin-only features (Add/Delete Admins, Manage Users)
- Dashboards for Admin, Doctor, Nurse, and Patient

---

## 🔑 Default Admin User
We are seeding a new users table through `src/main/resources/data.sql`.
We will be creating first admin using "StartupAdminInitializer.java".
After creation delete the "StartupAdminInitializer.java" mandatorily.

Default login credentials:
- Username: admin
- Password: admin123

---

## ▶️ How to Run
1. Clone this branch:
   ```
   git checkout feature/user-role-management-jwt
   ```
2. Run the application (Spring Boot).
3. Open `http://localhost:8080/login.html` in the browser.
4. Log in using the default admin user:
   ```
   username: admin
   password: admin123
   ```
5. From the **Admin Dashboard**, you can:
   - Add new Admins
   - Delete existing Admins
   - View Doctors, Nurses, Patients

---

## 📌 Notes for Developers
- `data.sql` seeds the first users table only.
- After logging in with the default admin, **create your own Admin account** for testing.  
- Do NOT remove the default admin seeding unless you add a Seeder class or another mechanism.  
- After the first admin is created please delete the "StartupAdminInitializer.java" file.
- Security is role-based:
  - `/admin/**` → only Admin
  - `/doctor/**` → only Doctor
  - `/nurse/**` → only Nurse
  - `/patient/**` → only Patient

---

## 🛠️ Tech Stack
- Java 17
- Spring Boot 3
- Spring Security 6 (JWT)
- MySQL
- Bootstrap (Frontend)
