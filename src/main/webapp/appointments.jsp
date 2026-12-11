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
    <title>PetCare | Book Appointments</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/portal.css">
</head>

<body class="portal-body" data-page="appointments">

    <!-- Top Navigation -->
    <header class="portal-navbar">
        <a href="dashboard.jsp" class="portal-logo">
            <span>🐾</span> PetCare
        </a>
        <nav class="portal-nav-links">
            <a href="dashboard.jsp">Dashboard</a>
            <a href="pets.jsp">My Pets</a>
            <a href="appointments.jsp" class="active">Appointments</a>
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

        <div style="margin-bottom: 28px;">
            <h1 style="margin: 0; font-size: 1.8rem; color: #264653;">📅 Pet Care Appointments</h1>
            <p style="margin: 4px 0 0; color: #6b7280;">Schedule clinical checkups, vaccination visits, and spa grooming sessions.</p>
        </div>

        <!-- Booking Form Card -->
        <div class="form-card" style="margin-bottom: 34px;">
            <h2 style="margin: 0 0 18px; font-size: 1.3rem; color: #e76f51;">📝 Schedule a New Visit</h2>

            <form id="appointmentForm" >
                <div class="form-row">
                    <div class="form-group-custom">
                        <label for="apptPet">Select Pet *</label>
                        <select id="apptPet" required><option value="">Loading your pets...</option></select>
                    </div>

                    <div class="form-group-custom">
                        <label for="apptService">Service Required *</label>
                        <select id="apptService" required>
                            <option value="Routine Health Checkup">Routine Health Checkup • $35</option>
                            <option value="Vaccination & Booster">Vaccination &amp; Booster • $30</option>
                            <option value="Full Spa & Grooming">Full Spa &amp; Grooming • $45</option>
                            <option value="Dental Cleaning">Dental Cleaning • $50</option>
                            <option value="Pet Boarding Daycare">Pet Boarding Daycare • $55/day</option>
                            <option value="Urgent Clinical Consult">Urgent Clinical Consult • $60</option>
                        </select>
                    </div>

                    <div class="form-group-custom">
                        <label for="apptDoctor">Veterinarian / Specialist</label>
                        <select id="apptDoctor">
                            <option value="Dr. Sarah Jenkins (DVM)">Dr. Sarah Jenkins (Primary DVM)</option>
                            <option value="Dr. Michael Lee (Surgeon)">Dr. Michael Lee (Surgical Specialist)</option>
                            <option value="Dr. Emily Clark (Feline Care)">Dr. Emily Clark (Feline Care)</option>
                            <option value="Alex Rivera (Grooming Lead)">Alex Rivera (Master Groomer)</option>
                        </select>
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group-custom">
                        <label for="apptDate">Preferred Date *</label>
                        <input type="date" id="apptDate" required>
                    </div>

                    <div class="form-group-custom">
                        <label for="apptTime">Preferred Time Slot *</label>
                        <select id="apptTime" required>
                            <option value="09:00 AM">09:00 AM (Morning)</option>
                            <option value="10:30 AM">10:30 AM (Morning)</option>
                            <option value="02:00 PM">02:00 PM (Afternoon)</option>
                            <option value="04:30 PM">04:30 PM (Evening)</option>
                        </select>
                    </div>

                    <div class="form-group-custom">
                        <label for="apptNotes">Symptoms or Special Requests</label>
                        <input type="text" id="apptNotes" placeholder="e.g. Ear scratching, annual booster, nail clipping">
                    </div>
                </div>

                <button type="submit" class="action-btn primary" style="padding: 12px 28px; font-size: 1rem;">
                    Confirm &amp; Book Appointment →
                </button>
            </form>
        </div>

        <!-- Appointments List -->
        <section class="section-card">
            <div class="section-card-header">
                <h2>📋 My Booked Appointments</h2>
                <span style="font-size: 0.88rem; color: #6b7280;">Real-time clinic schedule</span>
            </div>

            <div style="overflow-x: auto;">
                <table class="portal-table">
                    <thead>
                        <tr>
                            <th>Pet</th>
                            <th>Service</th>
                            <th>Doctor / Specialist</th>
                            <th>Date &amp; Time</th>
                            <th>Status</th>
                            <th>Notes</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody id="appointmentsTableBody">
                        <!-- Rendered dynamically -->
                    </tbody>
                </table>
            </div>
        </section>

        <!-- Emergency Banner -->
        <div style="background: #ffebee; border-left: 5px solid #d32f2f; border-radius: 12px; padding: 20px 24px; margin-top: 24px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 14px;">
            <div>
                <strong style="color: #c62828; font-size: 1.05rem;">🚨 24/7 Emergency Pet Hospital Hotline</strong>
                <p style="margin: 4px 0 0; color: #5f1010; font-size: 0.92rem;">
                    Need urgent medical attention? Call our emergency line directly at <strong>+1 (800) 555-PAWS (7297)</strong>.
                </p>
            </div>
            <a href="tel:18005557297" class="action-btn" style="background: #d32f2f; color: white; border: none;">
                📞 Call Emergency
            </a>
        </div>

    </main>

    <footer style="text-align: center; padding: 30px; color: #8c7a6e; font-size: 0.88rem;">
        <p>© 2026 PetCare • Caring for your companions with love 🐾</p>
    </footer>

    <script src="js/portal.js" defer></script>
</body>
</html>

