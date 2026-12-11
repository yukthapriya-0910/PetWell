<%@ page contentType="text/html;charset=UTF-8" %>
<%
    String username = (String) session.getAttribute("user");
    if (username == null || username.isBlank()) {
        response.sendRedirect("login.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PetCare | Health &amp; Vaccination Pass</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/portal.css">
</head>

<body class="portal-body" data-page="health">

    <!-- Top Navigation -->
    <header class="portal-navbar">
        <a href="dashboard.jsp" class="portal-logo">
            <span>🐾</span> PetCare
        </a>
        <nav class="portal-nav-links">
            <a href="dashboard.jsp">Dashboard</a>
            <a href="pets.jsp">My Pets</a>
            <a href="appointments.jsp">Appointments</a>
            <a href="health.jsp" class="active">Health &amp; Vaccines</a>
            <a href="services.html">Services</a>
        </nav>
        <div class="portal-user-badge">
            <div class="portal-avatar"><%= username.substring(0, 1).toUpperCase() %></div>
            <strong style="font-size: 0.95rem;"><%= username %></strong>
            <a href="logout" class="portal-logout-btn">Logout</a>
        </div>
    </header>

    <main class="portal-container">

        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 26px; flex-wrap: wrap; gap: 14px;">
            <div>
                <h1 style="margin: 0; font-size: 1.8rem; color: #264653;">🩺 Health &amp; Vaccination Records</h1>
                <p style="margin: 4px 0 0; color: #6b7280;">Certified medical timeline, core vaccine cards, and wellness metrics.</p>
            </div>
            <a href="appointments.jsp" class="action-btn primary">
                + Schedule Booster Shot
            </a>
        </div>

        <section class="section-card">
            <div class="section-card-header"><h2>➕ Add a Health or Vaccine Record</h2></div>
            <form id="healthRecordForm">
                <div class="form-row">
                    <div class="form-group-custom"><label for="recordPet">Pet *</label><select id="recordPet" required><option value="">Loading your pets...</option></select></div>
                    <div class="form-group-custom"><label for="recordTreatment">Treatment / Vaccine *</label><input id="recordTreatment" required placeholder="e.g. Rabies booster"></div>
                    <div class="form-group-custom"><label for="recordCategory">Category *</label><select id="recordCategory" required><option>Vaccine</option><option>Medication</option><option>Checkup</option><option>Treatment</option></select></div>
                </div>
                <div class="form-row">
                    <div class="form-group-custom"><label for="recordDate">Date given *</label><input id="recordDate" type="date" required></div>
                    <div class="form-group-custom"><label for="recordNextDue">Next due date</label><input id="recordNextDue" type="date"></div>
                    <div class="form-group-custom"><label for="recordBatch">Batch number</label><input id="recordBatch" placeholder="Optional"></div>
                </div>
                <div class="form-group-custom"><label for="recordNotes">Notes</label><textarea id="recordNotes" rows="2" placeholder="Notes from the vet"></textarea></div>
                <button class="action-btn primary" type="submit">Save Health Record</button>
            </form>
        </section>
        <!-- Vaccination Tracker Card -->
        <section class="section-card">
            <div class="section-card-header">
                <h2>💉 Core Vaccination Card</h2>
                <span class="badge-pill badge-green">Digital Certificate Valid</span>
            </div>

            <div style="overflow-x: auto;">
                <table class="portal-table">
                    <thead>
                        <tr>
                            <th>Pet</th>
                            <th>Vaccine / Treatment</th>
                            <th>Date Administered</th>
                            <th>Next Due Date</th>
                            <th>Batch No.</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody id="healthRecordsBody"><tr><td colspan="6" style="text-align:center;padding:20px">Loading your health records...</td></tr></tbody>
                </table>
            </div>
        </section>

        <!-- Recent notes are rendered from this user's database records. -->
        <section class="section-card">
            <div class="section-card-header"><h2>📋 Clinical Notes</h2><span>From your saved records</span></div>
            <div id="healthNotes"><p>Loading notes...</p></div>
        </section>
        <!-- Nutrition & Dietary Guidelines -->
        <div class="stats-grid">
            <div class="stat-card" style="align-items: flex-start;">
                <div class="stat-icon orange">🥗</div>
                <div class="stat-info">
                    <h3 style="font-size: 1.15rem;">Diet &amp; Nutrition Plan</h3>
                    <p>High-protein balanced kibble, fresh filtered water daily, omega-3 supplement for coat gloss.</p>
                </div>
            </div>

            <div class="stat-card" style="align-items: flex-start;">
                <div class="stat-icon green">🏃</div>
                <div class="stat-info">
                    <h3 style="font-size: 1.15rem;">Daily Exercise Target</h3>
                    <p>Dogs: 45-60 min daily walks &amp; playtime. Cats: 20 min laser/feather wand interactive sessions.</p>
                </div>
            </div>
        </div>

    </main>

    <footer style="text-align: center; padding: 30px; color: #8c7a6e; font-size: 0.88rem;">
        <p>© 2026 PetCare • Promoting lifetime health and vitality for pets 🐾</p>
    </footer>

    <script src="js/portal.js" defer></script>
</body>
</html>

