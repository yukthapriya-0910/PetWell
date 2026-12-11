<%@ page contentType="text/html;charset=UTF-8" %>
<%
    String username = (String) session.getAttribute("user");
    if (username == null || username.isBlank()) {
        response.sendRedirect("login.html");
        return;
    }
    String userRole = (String) session.getAttribute("role");
    if (userRole == null) userRole = "Pet Parent";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PetCare | My Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/portal.css">
</head>

<body class="portal-body" data-page="dashboard">

    <!-- Top Navigation Bar -->
    <header class="portal-navbar">
        <a href="dashboard.jsp" class="portal-logo">
            <span>🐾</span> PetCare
        </a>

        <nav class="portal-nav-links">
            <a href="dashboard.jsp" class="active">Dashboard</a>
            <a href="pets.jsp">My Pets</a>
            <a href="appointments.jsp">Appointments</a>
            <a href="health.jsp">Health &amp; Vaccines</a>
            <a href="services.html">Services</a>
            <% if ("admin".equalsIgnoreCase(userRole)) { %>
                <a href="admin.html" style="color: #e76f51; font-weight: 700;">⚙️ Admin Panel</a>
            <% } %>
        </nav>

        <div class="portal-user-badge">
            <div class="portal-avatar">
                <%= username.substring(0, 1).toUpperCase() %>
            </div>
            <div>
                <strong style="font-size: 0.95rem;"><%= username %></strong>
                <div style="font-size: 0.78rem; color: #8c7a6e;"><%= userRole %></div>
            </div>
            <a href="logout" class="portal-logout-btn">Logout</a>
        </div>
    </header>

    <main class="portal-container">

        <!-- Welcome Banner -->
        <div class="welcome-banner">
            <div>
                <h1>Welcome back, <%= username %>! 🐾</h1>
                <p>Here is how your furry family members are doing today.</p>
            </div>
            <div>
                <a href="pets.jsp" class="action-btn primary" style="background: white; color: #e76f51;">
                    + Add New Pet
                </a>
            </div>
        </div>

        <!-- Quick Metrics -->
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-icon orange">🐶</div>
                <div class="stat-info">
                    <h3 id="statTotalPets">—</h3>
                    <p>Registered Pets</p>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon green">📅</div>
                <div class="stat-info">
                    <h3 id="statUpcomingAppointments">—</h3>
                    <p>Upcoming Visits</p>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon yellow">💉</div>
                <div class="stat-info">
                    <h3 id="statVaccinesDue">—</h3>
                    <p>Vaccination Reminder</p>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon purple">⭐</div>
                <div class="stat-info">
                    <h3 id="statTotalRecords">—</h3>
                    <p>Health Records</p>
                </div>
            </div>
        </div>

        <!-- Action Bar -->
        <div class="action-bar">
            <a href="pets.jsp" class="action-btn primary">
                <span>➕</span> Add a Pet
            </a>
            <a href="appointments.jsp" class="action-btn">
                <span>📅</span> Book Appointment
            </a>
            <a href="health.jsp" class="action-btn">
                <span>🩺</span> Health &amp; Vaccine Log
            </a>
            <a href="services.html" class="action-btn">
                <span>✨</span> View Care Services
            </a>
        </div>

        <!-- My Pets Section -->
        <section class="section-card">
            <div class="section-card-header">
                <h2>🐾 My Pets</h2>
                <a href="pets.jsp">Manage All Pets →</a>
            </div>
            <div class="pet-cards-grid" id="dashboardPetsGrid"><p>Loading your pets...</p></div>
        </section>

        <!-- Upcoming Appointments Section -->
        <section class="section-card">
            <div class="section-card-header">
                <h2>📅 Upcoming Appointments</h2>
                <a href="appointments.jsp">Book New Appointment →</a>
            </div>

            <div style="overflow-x: auto;">
                <table class="portal-table">
                    <thead>
                        <tr>
                            <th>Pet</th>
                            <th>Service</th>
                            <th>Veterinarian</th>
                            <th>Date &amp; Time</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody id="dashboardAppointmentsBody"><tr><td colspan="6" style="text-align:center;padding:20px">Loading your appointments...</td></tr></tbody>
                </table>
            </div>
        </section>

        <!-- Health Alert Box -->
        <div style="background: #fff8e1; border-left: 5px solid #ffa000; border-radius: 12px; padding: 20px 24px; display: flex; justify-content: space-between; align-items: center; flex-wrap: gap 16px;">
            <div>
                <strong style="color: #b78103; font-size: 1.05rem;">🔔 Vaccination Reminder:</strong>
                <p style="margin: 4px 0 0; color: #6d4c00; font-size: 0.92rem;">
                    Your saved vaccine records and due dates will appear here.
                </p>
            </div>
            <a href="health.jsp" class="action-btn" style="border-color: #ffa000; color: #b78103; background: white;">
                View Vaccine Card
            </a>
        </div>

    </main>

    <footer style="text-align: center; padding: 30px; color: #8c7a6e; font-size: 0.88rem; border-top: 1px solid #f0eae1;">
        <p>© 2026 PetCare • Dedicated to every little paw and wagging tail 🐾</p>
    </footer>

    <script src="js/portal.js" defer></script>
</body>
</html>
