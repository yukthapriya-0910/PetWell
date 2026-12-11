/* PetCare portal: one signed-in session and database-backed records across pages. */
(() => {
    const page = document.body.dataset.page;
    const icons = { Dog: "🐕", Cat: "🐈", Rabbit: "🐇", Bird: "🦜", Other: "🐾" };
    const $ = (id) => document.getElementById(id);
    const esc = (value) => String(value ?? "").replace(/[&<>"']/g, (ch) => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[ch]);

    async function request(url, method = "GET", data = null) {
        const options = { method, headers: { "Accept": "application/json" } };
        if (data) {
            options.headers["Content-Type"] = "application/x-www-form-urlencoded;charset=UTF-8";
            options.body = new URLSearchParams(data).toString();
        }
        const response = await fetch(url, options);
        const result = await response.json();
        if (!response.ok || result.success === false) throw new Error(result.error || `Request failed (${response.status})`);
        return result;
    }

    function showMessage(message, isError = false) {
        let box = $("portalMessage");
        if (!box) {
            box = document.createElement("div");
            box.id = "portalMessage";
            box.setAttribute("role", "status");
            box.style.cssText = "margin:16px 0;padding:12px 16px;border-radius:12px;";
            const main = document.querySelector("main");
            if (main) main.prepend(box);
        }
        box.textContent = message;
        box.style.background = isError ? "#ffebee" : "#e8f5e9";
        box.style.color = isError ? "#b42318" : "#216e39";
        box.style.display = "block";
    }

    const loadPets = () => request("pets-data");
    const loadAppointments = () => request("appointments-data");
    const loadHealth = () => request("health-data");

    async function renderPets() {
        const grid = $("petsGrid");
        if (!grid) return;
        try {
            const pets = await loadPets();
            if (!pets.length) {
                grid.innerHTML = '<div class="section-card" style="grid-column:1/-1;text-align:center;padding:32px">No pets registered yet. Use “Register New Pet” to add your first pet.</div>';
                return;
            }
            grid.innerHTML = pets.map((pet) => `
                <article class="pet-item-card" style="flex-direction:column">
                    <div style="display:flex;gap:16px;width:100%;align-items:center">
                        <div class="pet-avatar">${icons[pet.species] || "🐾"}</div>
                        <div style="flex:1">
                            <div style="display:flex;justify-content:space-between;gap:8px;align-items:center">
                                <h3 style="margin:0;color:#264653">${esc(pet.name)}</h3>
                                <span class="badge-pill badge-green">${esc(pet.status || "Healthy")}</span>
                            </div>
                            <p style="margin:5px 0 0;color:#6b7280">${esc(pet.breed || pet.species)} • ${esc(pet.gender || "Unknown")} • ${esc(pet.age || "Age not entered")}</p>
                        </div>
                    </div>
                    <div style="width:100%;margin:14px 0;color:#4a5568">
                        <div><strong>Weight:</strong> ${pet.weight ? `${esc(pet.weight)} kg` : "Not entered"}</div>
                        <div style="margin-top:4px"><strong>Notes:</strong> ${esc(pet.notes || "No notes")}</div>
                    </div>
					<div style="display:flex;flex-wrap:wrap;gap:8px;width:100%;margin-top:auto;box-sizing:border-box">
                        <a class="action-btn" href="appointments.jsp?petId=${encodeURIComponent(pet.id)}">📅 Book visit</a>
                        <a class="action-btn" href="health.jsp">🩺 Health record</a>
                        <button class="action-btn" type="button" data-delete-pet="${pet.id}" style="color:#b42318">Remove</button>
                    </div>
                </article>`).join("");
            grid.querySelectorAll("[data-delete-pet]").forEach((button) => button.addEventListener("click", async () => {
                if (!confirm("Remove this pet and its linked appointments and health records?")) return;
                try { await request(`pets-data?petId=${encodeURIComponent(button.dataset.deletePet)}`, "DELETE"); await renderPets(); showMessage("Pet profile removed."); }
                catch (error) { showMessage(error.message, true); }
            }));
        } catch (error) { showMessage(error.message, true); }
    }

    function setupPetForm() {
        const form = $("petForm");
        if (!form) return;
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            const data = {
                name: $("petName").value.trim(), species: $("petSpecies").value,
                breed: $("petBreed").value.trim(), age: $("petAge").value,
                gender: $("petGender").value, weight: $("petWeight").value,
                notes: $("petNotes").value.trim()
            };
            try {
                await request("pets-data", "POST", data);
                form.reset();
                const container = $("addPetContainer"); if (container) container.style.display = "none";
                await renderPets();
                showMessage(`${data.name} was saved to your account.`);
            } catch (error) { showMessage(error.message, true); }
        });
    }

    async function fillPetOptions(select, selectedId = "") {
        if (!select) return [];
        const pets = await loadPets();
        select.innerHTML = pets.length ? '<option value="">Choose your pet</option>' : '<option value="">Add a pet first</option>';
        pets.forEach((pet) => {
            const option = document.createElement("option");
            option.value = pet.id; option.textContent = `${pet.name} (${pet.species})`;
            if (String(pet.id) === String(selectedId)) option.selected = true;
            select.appendChild(option);
        });
        return pets;
    }

    async function renderAppointments() {
        const body = $("appointmentsTableBody"); if (!body) return;
        try {
            const items = await loadAppointments();
            if (!items.length) { body.innerHTML = '<tr><td colspan="7" style="text-align:center;padding:24px">No appointments yet. Book one using the form above.</td></tr>'; return; }
            body.innerHTML = items.map((item) => `<tr>
                <td><strong>${icons[item.species] || "🐾"} ${esc(item.pet)}</strong></td>
                <td>${esc(item.service)}</td><td>${esc(item.doctor || "Clinic team")}</td>
                <td>${esc(item.date)} • ${esc(item.time)}</td>
                <td><span class="badge-pill ${item.status === "Cancelled" ? "badge-orange" : "badge-green"}">${esc(item.status)}</span></td>
                <td>${esc(item.notes || "—")}</td>
                <td>${item.status !== "Cancelled" ? `<button type="button" class="action-btn" data-cancel-appt="${item.id}">Cancel</button>` : "—"}</td>
            </tr>`).join("");
            body.querySelectorAll("[data-cancel-appt]").forEach((button) => button.addEventListener("click", async () => {
                if (!confirm("Cancel this appointment?")) return;
                try { await request(`appointments-data?appointmentId=${encodeURIComponent(button.dataset.cancelAppt)}`, "DELETE"); await renderAppointments(); showMessage("Appointment cancelled."); }
                catch (error) { showMessage(error.message, true); }
            }));
        } catch (error) { showMessage(error.message, true); }
    }

    async function setupAppointmentForm() {
        const form = $("appointmentForm"); if (!form) return;
        const dateField = $("apptDate");
        if (dateField) { dateField.min = new Date().toISOString().slice(0, 10); if (!dateField.value) dateField.value = dateField.min; }
        const petSelect = $("apptPet");
        try {
            const requestedPet = new URLSearchParams(location.search).get("petId") || "";
            const pets = await fillPetOptions(petSelect, requestedPet);
            if (!pets.length) showMessage("Register a pet before booking an appointment.");
        } catch (error) { showMessage(error.message, true); }
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            const date = $("apptDate").value;
            try {
                await request("appointments-data", "POST", {
                    petId: petSelect.value, service: $("apptService").value,
                    doctor: $("apptDoctor").value, date, time: $("apptTime").value,
                    notes: $("apptNotes").value.trim()
                });
                $("apptNotes").value = "";
                await renderAppointments();
                showMessage("Appointment booked and added to your dashboard.");
            } catch (error) { showMessage(error.message, true); }
        });
    }

    async function renderHealth() {
        const body = $("healthRecordsBody"); if (!body) return;
        try {
            const items = await loadHealth();
            if (!items.length) {
                body.innerHTML = '<tr><td colspan="6" style="text-align:center;padding:24px">No health records yet. Add a vaccination or treatment record below.</td></tr>';
                const notes = $("healthNotes"); if (notes) notes.innerHTML = "<p>No clinical notes have been added yet.</p>";
                return;
            }
            body.innerHTML = items.map((item) => `<tr>
                <td><strong>${icons[item.species] || "🐾"} ${esc(item.pet)}</strong></td>
                <td>${esc(item.treatment)} <small>(${esc(item.category)})</small></td>
                <td>${esc(item.administered)}</td><td>${esc(item.nextDue || "Not scheduled")}</td>
                <td>${esc(item.batch || "—")}</td><td><span class="badge-pill badge-green">${esc(item.status)}</span></td>
            </tr>`).join("");
            const notes = $("healthNotes");
            if (notes) {
                const withNotes = items.filter((item) => item.notes);
                notes.innerHTML = withNotes.length ? withNotes.map((item) => `<article style="border-left:4px solid #2a9d8f;padding:14px 18px;margin:12px 0;background:#fff;border-radius:8px"><strong>${icons[item.species] || "🐾"} ${esc(item.pet)} • ${esc(item.treatment)}</strong><small style="display:block;margin-top:4px;color:#6b7280">${esc(item.administered)}</small><p style="margin:8px 0 0;color:#4a5568">${esc(item.notes)}</p></article>`).join("") : "<p>No clinical notes have been added yet.</p>";
            }
        } catch (error) { showMessage(error.message, true); }
    }

    async function setupHealthForm() {
        const form = $("healthRecordForm"); if (!form) return;
        const date = $("recordDate"); if (date) date.max = new Date().toISOString().slice(0, 10);
        try { await fillPetOptions($("recordPet")); } catch (error) { showMessage(error.message, true); }
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            try {
                await request("health-data", "POST", {
                    petId: $("recordPet").value, treatment: $("recordTreatment").value.trim(),
                    category: $("recordCategory").value, date: $("recordDate").value,
                    nextDue: $("recordNextDue").value, batch: $("recordBatch").value.trim(),
                    notes: $("recordNotes").value.trim()
                });
                form.reset(); await renderHealth(); showMessage("Health record saved to your account.");
            } catch (error) { showMessage(error.message, true); }
        });
    }

    async function renderDashboard() {
        try {
            const [pets, appointments, records] = await Promise.all([loadPets(), loadAppointments(), loadHealth()]);
            const petCount = $("statTotalPets"); if (petCount) petCount.textContent = pets.length;
            const upcoming = appointments.filter((item) => item.status !== "Cancelled" && new Date(item.date) >= new Date(new Date().toDateString()));
            const apptCount = $("statUpcomingAppointments"); if (apptCount) apptCount.textContent = upcoming.length;
            const due = records.filter((item) => item.nextDue && new Date(item.nextDue) <= new Date(Date.now() + 30 * 86400000)).length;
            const dueCount = $("statVaccinesDue"); if (dueCount) dueCount.textContent = due;
            const recordCount = $("statTotalRecords"); if (recordCount) recordCount.textContent = records.length;
            const petGrid = $("dashboardPetsGrid");
            if (petGrid) petGrid.innerHTML = pets.length ? pets.slice(0, 4).map((pet) => `<article class="pet-item-card"><div class="pet-avatar">${icons[pet.species] || "🐾"}</div><div class="pet-details"><h4>${esc(pet.name)}</h4><p>${esc(pet.breed || pet.species)} • ${esc(pet.age || "Age not entered")} • ${esc(pet.gender || "Unknown")}</p><span class="badge-pill badge-green">${esc(pet.status || "Healthy")}</span></div></article>`).join("") : '<p>No pets registered yet. <a href="pets.jsp">Add your first pet</a>.</p>';
            const rows = $("dashboardAppointmentsBody");
            if (rows) rows.innerHTML = upcoming.length ? upcoming.slice(0, 5).map((item) => `<tr><td><strong>${icons[item.species] || "🐾"} ${esc(item.pet)}</strong></td><td>${esc(item.service)}</td><td>${esc(item.doctor || "Clinic team")}</td><td>${esc(item.date)} • ${esc(item.time)}</td><td><span class="badge-pill badge-green">${esc(item.status)}</span></td><td><a href="appointments.jsp">View</a></td></tr>`).join("") : '<tr><td colspan="6" style="text-align:center;padding:20px">No upcoming appointments. <a href="appointments.jsp">Book one</a>.</td></tr>';
        } catch (error) { showMessage(error.message, true); }
    }

    window.togglePetForm = () => {
        const container = $("addPetContainer"), button = $("toggleAddBtn");
        if (!container) return;
        const open = container.style.display === "none" || !container.style.display;
        container.style.display = open ? "block" : "none";
        if (button) button.textContent = open ? "✕ Close Form" : "+ Register New Pet";
    };

    if (page === "pets") { setupPetForm(); renderPets(); }
    if (page === "appointments") { setupAppointmentForm(); renderAppointments(); }
    if (page === "health") { setupHealthForm(); renderHealth(); }
    if (page === "dashboard") renderDashboard();
})();
