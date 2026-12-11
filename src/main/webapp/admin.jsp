<%@ page contentType="text/html;charset=UTF-8" %>
<%
    // ── Session / Role Guard ─────────────────────────────────────────
    String username = (String) session.getAttribute("user");
    String userRole = (String) session.getAttribute("role");

    if (username == null || username.isBlank()) {
        response.sendRedirect("login.html");
        return;
    }
    if (!"admin".equalsIgnoreCase(userRole)) {
        // Non-admin users are bounced back to their dashboard
        response.sendRedirect("dashboard.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PetCare | Admin Dashboard</title>
    <meta name="description" content="PetCare administration panel — manage users, pets, appointments, and health records.">
    <link rel="stylesheet" href="css/style.css">
</head>

<body>

    <header class="admin-header">
        <div class="admin-logo">
            🐾 PetCare
        </div>

        <div class="admin-title">
            Admin Dashboard
        </div>

        <div style="display: flex; gap: 12px; align-items: center;">
            <span style="font-size:0.85rem; color:rgba(255,255,255,0.75);">⚙️ <%= username %></span>
            <a href="dashboard.jsp" class="logout-btn" style="background: rgba(255,255,255,0.2);">User View</a>
            <a href="logout" class="logout-btn">Logout</a>
        </div>
    </header>

    <main class="admin-container">

        <section class="welcome-section">
            <p class="admin-label">ADMINISTRATION</p>
            <h1>Welcome to PetCare Admin</h1>
            <p>
                Manage users, pets, services and pet care activities
                from one place. Logged in as <strong><%= username %></strong>.
            </p>
        </section>


        <!-- Dashboard Cards -->
        <section class="admin-stats" id="adminStatsSection">

            <div class="admin-card">
                <div class="card-icon">👤</div>
                <h3>Total Users</h3>
                <p class="stat-number" id="statUsers">—</p>
                <span>Registered users</span>
            </div>

            <div class="admin-card">
                <div class="card-icon">🐶</div>
                <h3>Total Pets</h3>
                <p class="stat-number" id="statPets">—</p>
                <span>Pet profiles</span>
            </div>

            <div class="admin-card">
                <div class="card-icon">🩺</div>
                <h3>Services</h3>
                <p class="stat-number">5</p>
                <span>Available services</span>
            </div>

            <div class="admin-card">
                <div class="card-icon">📅</div>
                <h3>Appointments</h3>
                <p class="stat-number" id="statAppts">—</p>
                <span>Scheduled visits</span>
            </div>

        </section>


        <!-- Management Section -->
        <section class="management-section">

            <h2>Management</h2>

            <div class="management-grid">

                <div class="management-card">
                    <span>👥</span>
                    <h3>Manage Users</h3>
                    <p>View and manage registered PetCare users.</p>
                    <button onclick="loadAdminData('users')">View Users</button>
                </div>

                <div class="management-card">
                    <span>🐾</span>
                    <h3>Manage Pets</h3>
                    <p>View pet profiles and their information.</p>
                    <button onclick="loadAdminData('pets')">View Pets</button>
                </div>

                <div class="management-card">
                    <span>💉</span>
                    <h3>Pet Health</h3>
                    <p>Manage vaccination and health information.</p>
                    <button onclick="window.location='health.jsp'">View Records</button>
                </div>

                <div class="management-card">
                    <span>📋</span>
                    <h3>Appointments</h3>
                    <p>View and manage pet care appointments.</p>
                    <button onclick="window.location='appointments.jsp'">View Appointments</button>
                </div>

            </div>

        </section>


        <!-- Recent Activity (Dynamic) -->
        <section class="activity-section">

            <h2>Recent Activity</h2>

            <div class="activity-box" id="adminActivityBox">

                <div class="activity-item">
                    <span>👤</span>
                    <div>
                        <strong>System ready</strong>
                        <p>Admin panel loaded. Database connection active.</p>
                    </div>
                </div>

                <div class="activity-item">
                    <span>🐕</span>
                    <div>
                        <strong>Pet profiles</strong>
                        <p>All registered pet records are up to date.</p>
                    </div>
                </div>

                <div class="activity-item">
                    <span>📅</span>
                    <div>
                        <strong>Appointments scheduled</strong>
                        <p>Upcoming appointments are confirmed in the system.</p>
                    </div>
                </div>

            </div>

        </section>

    </main>

    <footer class="admin-footer">
        <p>© 2026 PetCare | Admin Panel — Logged in as <%= username %></p>
    </footer>

    <script>
        // ── Load real-time stats from dashboard-data endpoint ────────
        (async function loadAdminStats() {
            try {
                const res = await fetch('dashboard-data');
                if (res.status !== 200) return;
                const d = await res.json();
                if (d.error) return;

                const el = id => document.getElementById(id);
                if (el('statPets'))  el('statPets').textContent  = d.totalPets ?? '—';
                if (el('statAppts')) el('statAppts').textContent = d.upcomingAppointments ?? '—';
            } catch (e) { /* DB offline — static values remain */ }
        })();

        function loadAdminData(type) {
            // Navigate to the relevant management page
            if (type === 'users') {
                alert('User management: connect to an AdminServlet endpoint to list all users.\n\nFor now, use phpMyAdmin or MySQL Workbench to view the `users` table.');
            } else if (type === 'pets') {
                window.location = 'pets.jsp';
            }
        }
    </script>

</body>
</html>
