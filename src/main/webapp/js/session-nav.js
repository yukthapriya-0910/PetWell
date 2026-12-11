/* If a signed-in user presses Back to the login or registration page, return them to the portal. */
fetch("session-state", { headers: { Accept: "application/json" } })
    .then((response) => response.ok ? response.json() : null)
    .then((state) => {
        if (!state || !state.authenticated) return;
        const destination = String(state.role).toLowerCase() === "admin" ? "admin.html" : "dashboard.jsp";
        location.replace(destination);
    })
    .catch(() => { /* Keep public pages usable if the session check is unavailable. */ });
