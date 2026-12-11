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
    <title>PetCare | My Pets</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/portal.css">
</head>

<body class="portal-body" data-page="pets">

    <!-- Top Navigation -->
    <header class="portal-navbar">
        <a href="dashboard.jsp" class="portal-logo">
            <span>🐾</span> PetCare
        </a>
        <nav class="portal-nav-links">
            <a href="dashboard.jsp">Dashboard</a>
            <a href="pets.jsp" class="active">My Pets</a>
            <a href="appointments.jsp">Appointments</a>
            <a href="health.jsp">Health &amp; Vaccines</a>
            <a href="services.html">Services</a>
        </nav>
        <div class="portal-user-badge">
            <div class="portal-avatar"><%= username.substring(0, 1).toUpperCase() %></div>
            <strong style="font-size: 0.95rem;"><%= username %></strong>
            <a href="logout" class="portal-logout-btn">Logout</a>
        </div>
    </header>

    <main class="portal-container">

        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 14px;">
            <div>
                <h1 style="margin: 0; font-size: 1.8rem; color: #264653;">🐾 My Pets</h1>
                <p style="margin: 4px 0 0; color: #6b7280;">Manage your registered pet profiles, medical tags, and information.</p>
            </div>
            <button onclick="togglePetForm()" class="action-btn primary" id="toggleAddBtn">
                + Register New Pet
            </button>
        </div>

        <!-- Add Pet Form Container (Collapsible) -->
        <div id="addPetContainer" class="form-card" style="display: none; margin-bottom: 30px;">
            <h2 style="margin: 0 0 16px; font-size: 1.3rem; color: #e76f51;">➕ Register a New Pet</h2>
            <form id="petForm" >
                <div class="form-row">
                    <div class="form-group-custom">
                        <label for="petName">Pet Name *</label>
                        <input type="text" id="petName" placeholder="e.g. Luna" required>
                    </div>
                    <div class="form-group-custom">
                        <label for="petSpecies">Species *</label>
                        <select id="petSpecies" required>
                            <option value="Dog">Dog 🐶</option>
                            <option value="Cat">Cat 🐱</option>
                            <option value="Rabbit">Rabbit 🐰</option>
                            <option value="Bird">Bird 🦜</option>
                            <option value="Other">Other 🐾</option>
                        </select>
                    </div>
                    <div class="form-group-custom">
                        <label for="petBreed">Breed</label>
                        <input type="text" id="petBreed" placeholder="e.g. Beagle, Persian, etc.">
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group-custom">
                        <label for="petAge">Age (Years)</label>
                        <input type="number" id="petAge" min="0" max="30" step="0.5" placeholder="e.g. 2">
                    </div>
                    <div class="form-group-custom">
                        <label for="petGender">Gender</label>
                        <select id="petGender">
                            <option value="Male">Male</option>
                            <option value="Female">Female</option>
                        </select>
                    </div>
                    <div class="form-group-custom">
                        <label for="petWeight">Weight (kg)</label>
                        <input type="number" id="petWeight" min="0.1" max="100" step="0.1" placeholder="e.g. 14.5">
                    </div>
                </div>

                <div class="form-group-custom" style="margin-bottom: 20px;">
                    <label for="petNotes">Special Care / Allergies / Notes</label>
                    <textarea id="petNotes" rows="2" placeholder="e.g. Chicken allergy, friendly with children, microchipped."></textarea>
                </div>

                <div style="display: flex; gap: 12px;">
                    <button type="submit" class="action-btn primary">Save Pet Profile</button>
                    <button type="button" onclick="togglePetForm()" class="action-btn">Cancel</button>
                </div>
            </form>
        </div>

        <!-- Pets List Grid -->
        <div id="petsGrid" class="pet-cards-grid">
            <!-- Populated via JavaScript and local data -->
        </div>

    </main>

    <footer style="text-align: center; padding: 30px; color: #8c7a6e; font-size: 0.88rem;">
        <p>© 2026 PetCare • Every pet is family 🐾</p>
    </footer>

    <script src="js/portal.js" defer></script>
</body>
</html>

