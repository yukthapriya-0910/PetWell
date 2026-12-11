/* =========================================
   PETCARE INTERACTIVE 3D EFFECTS
========================================= */

const petCard = document.querySelector(".pet-card");

if (petCard) {

    petCard.addEventListener("mousemove", function(event) {

        const rect = petCard.getBoundingClientRect();

        const mouseX = event.clientX - rect.left;
        const mouseY = event.clientY - rect.top;

        const centerX = rect.width / 2;
        const centerY = rect.height / 2;

        const rotateY =
            ((mouseX - centerX) / centerX) * 10;

        const rotateX =
            ((mouseY - centerY) / centerY) * -10;

        petCard.style.animation = "none";

        petCard.style.transform =
            `rotateX(${rotateX}deg)
             rotateY(${rotateY}deg)
             translateZ(20px)
             scale(1.03)`;
    });


    petCard.addEventListener("mouseleave", function() {

        petCard.style.transform =
            "rotateX(0deg) rotateY(0deg) translateZ(0) scale(1)";

        petCard.style.animation =
            "floatingCard 5s ease-in-out infinite";
    });

}


/* =========================================
   MOUSE GLOW
========================================= */

const mouseGlow = document.createElement("div");

mouseGlow.classList.add("mouse-glow");

document.body.appendChild(mouseGlow);


document.addEventListener("mousemove", function(event) {

    mouseGlow.style.left = event.clientX + "px";
    mouseGlow.style.top = event.clientY + "px";

});
/* =========================================
   3D FEATURE CARD TILT
========================================= */

const featureCards = document.querySelectorAll(".feature-card");

featureCards.forEach(card => {

    card.addEventListener("mousemove", function(event) {

        const rect = card.getBoundingClientRect();

        const x = event.clientX - rect.left;
        const y = event.clientY - rect.top;

        const centerX = rect.width / 2;
        const centerY = rect.height / 2;

        const rotateX =
            ((y - centerY) / centerY) * -6;

        const rotateY =
            ((x - centerX) / centerX) * 6;

        card.style.transform =
            `perspective(900px)
             rotateX(${rotateX}deg)
             rotateY(${rotateY}deg)
             translateY(-8px)
             scale(1.02)`;
    });


    card.addEventListener("mouseleave", function() {

        card.style.transform =
            "perspective(900px) rotateX(0deg) rotateY(0deg) translateY(0) scale(1)";
    });

});
/* =========================================
   BUTTON RIPPLE EFFECT
========================================= */

const buttons = document.querySelectorAll(
    ".primary-button, .secondary-button, .nav-button, .cta-button"
);

buttons.forEach(button => {

    button.addEventListener("click", function(event) {

        const ripple = document.createElement("span");

        ripple.classList.add("button-ripple");

        const rect = button.getBoundingClientRect();

        const size = Math.max(
            rect.width,
            rect.height
        );

        ripple.style.width = size + "px";
        ripple.style.height = size + "px";

        ripple.style.left =
            (event.clientX - rect.left - size / 2) + "px";

        ripple.style.top =
            (event.clientY - rect.top - size / 2) + "px";

        button.appendChild(ripple);

        setTimeout(() => {
            ripple.remove();
        }, 600);

    });

});
/* =========================================
   SCROLL REVEAL
========================================= */

const revealElements =
    document.querySelectorAll(".reveal");


function revealOnScroll() {

    revealElements.forEach(element => {

        const elementTop =
            element.getBoundingClientRect().top;

        const windowHeight =
            window.innerHeight;

        if (elementTop < windowHeight - 100) {

            element.classList.add("active");

        }

    });

}


window.addEventListener(
    "scroll",
    revealOnScroll
);


/* Run once when page loads */

revealOnScroll();
/* =========================================
   PET CARD LIGHT INTERACTION
========================================= */

const shine = document.querySelector(".card-shine");

if (petCard && shine) {

    petCard.addEventListener("mousemove", function(event) {

        const rect = petCard.getBoundingClientRect();

        const mouseX = event.clientX - rect.left;

        const percentage =
            mouseX / rect.width;

        shine.style.left =
            (-180 + percentage * 400) + "px";

    });


    petCard.addEventListener("mouseleave", function() {

        shine.style.left = "-250px";

    });

}
/* =========================================
   PETCARE REGISTRATION
========================================= */

const registerForm = document.getElementById("registerForm");

const passwordInput = document.getElementById("password");
const togglePassword = document.getElementById("togglePassword");


/* -----------------------------------------
   SHOW / HIDE PASSWORD
----------------------------------------- */

if (togglePassword && passwordInput) {

    togglePassword.addEventListener("click", function () {

        if (passwordInput.type === "password") {

            passwordInput.type = "text";
            togglePassword.textContent = "🙈";

        } else {

            passwordInput.type = "password";
            togglePassword.textContent = "👁";

        }

    });

}


/* -----------------------------------------
   REGISTRATION VALIDATION
----------------------------------------- */

if (registerForm) {

    registerForm.addEventListener("submit", function (event) {

        


        const name =
            document.getElementById("name").value.trim();

        const username =
            document.getElementById("username").value.trim();

        const email =
            document.getElementById("email").value.trim();

        const password =
            document.getElementById("password").value.trim();


        let valid = true;


        /* Clear previous errors */

        document.getElementById("nameError").textContent = "";
        document.getElementById("usernameError").textContent = "";
        document.getElementById("emailError").textContent = "";
        document.getElementById("passwordError").textContent = "";


        /* NAME */

        if (name === "") {

            document.getElementById("nameError").textContent =
                "Please enter your full name.";

            valid = false;

        }


        /* USERNAME */

        if (username === "") {

            document.getElementById("usernameError").textContent =
                "Please choose a username.";

            valid = false;

        } else if (username.length < 4) {

            document.getElementById("usernameError").textContent =
                "Username must contain at least 4 characters.";

            valid = false;

        }


        /* EMAIL */

        const emailPattern =
            /^[^\s@]+@[^\s@]+\.[^\s@]+$/;


        if (email === "") {

            document.getElementById("emailError").textContent =
                "Please enter your email address.";

            valid = false;

        } else if (!emailPattern.test(email)) {

            document.getElementById("emailError").textContent =
                "Please enter a valid email address.";

            valid = false;

        }


        /* PASSWORD */

        if (password === "") {

            document.getElementById("passwordError").textContent =
                "Please create a password.";

            valid = false;

        } else if (password.length < 6) {

            document.getElementById("passwordError").textContent =
                "Password must contain at least 6 characters.";

            valid = false;

        }


        /* FORM SUBMIT VALIDATION */
        if (!valid) {
            event.preventDefault();
            return false;
        }
        // Valid form: submit to backend (do not reset fields)
    });

}
/* =========================================
   LOGIN PASSWORD VISIBILITY
========================================= */

const loginPassword =
    document.getElementById("loginPassword");

const loginTogglePassword =
    document.getElementById("loginTogglePassword");


if (loginTogglePassword && loginPassword) {

    loginTogglePassword.addEventListener(
        "click",
        function () {

            if (loginPassword.type === "password") {

                loginPassword.type = "text";

                loginTogglePassword.textContent =
                    "🙈";

            } else {

                loginPassword.type = "password";

                loginTogglePassword.textContent =
                    "👁";

            }

        }
    );

}
