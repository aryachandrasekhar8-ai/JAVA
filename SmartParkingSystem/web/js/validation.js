/**
 * Phase 3: Web Interface and Client Interaction
 * JavaScript Validation, Interaction Handling & JSON Data Representation
 */

document.addEventListener('DOMContentLoaded', function () {
    initLoginForm();
    initRegisterForm();
    initDemoChips();
    initPasswordToggle();
    checkUrlQueryParams();
});

// ==========================================
// 1. LOGIN FORM VALIDATION & INTERACTION
// ==========================================
function initPasswordToggle() {
    const toggle = document.getElementById('togglePassword');
    const password = document.getElementById('password');
    if (!toggle || !password) return;
    toggle.addEventListener('click', function () {
        const show = password.type === 'password';
        password.type = show ? 'text' : 'password';
        toggle.textContent = show ? 'Hide' : 'Show';
        toggle.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
        toggle.setAttribute('aria-pressed', String(show));
        password.focus();
    });
}

function initLoginForm() {
    const loginForm = document.getElementById('loginForm');
    if (!loginForm) return;

    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');

    // Real-time validation on input
    if (usernameInput) {
        usernameInput.addEventListener('input', () => validateField(usernameInput, val => val.trim().length >= 3, 'Username must be at least 3 characters.'));
    }
    if (passwordInput) {
        passwordInput.addEventListener('input', () => validateField(passwordInput, val => val.length >= 6, 'Password must be at least 6 characters.'));
    }

    loginForm.addEventListener('submit', function (e) {
        let isValid = true;

        if (!validateField(usernameInput, val => val.trim().length >= 3, 'Username must be at least 3 characters.')) {
            isValid = false;
        }
        if (!validateField(passwordInput, val => val.length >= 6, 'Password must be at least 6 characters.')) {
            isValid = false;
        }

        if (!isValid) {
            e.preventDefault();
            showFormAlert('Please fix the errors above before logging in.', 'error');
        } else {
            // Optional Phase 3 JSON payload generation
            updateJsonPreview({
                username: usernameInput.value.trim(),
                password: "•••••••• (masked for security)",
                timestamp: new Date().toISOString()
            });
        }
    });
}

// ==========================================
// 2. REGISTRATION FORM VALIDATION & JSON
// ==========================================
function initRegisterForm() {
    const regForm = document.getElementById('registerForm');
    if (!regForm) return;

    const usernameInput = document.getElementById('reg_username');
    const passwordInput = document.getElementById('reg_password');
    const fullNameInput = document.getElementById('reg_fullName');
    const emailInput = document.getElementById('reg_email');
    const phoneInput = document.getElementById('reg_phone');
    const vehicleInput = document.getElementById('reg_vehicle');
    const vehicleTypeInput = document.getElementById('reg_vehicleType');

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const vehicleRegex = /^[A-Za-z0-9-]{4,16}$/;
    const phoneRegex = /^\+?[0-9]{10,13}$/;

    // Real-time validation listeners
    usernameInput.addEventListener('input', () => {
        validateField(usernameInput, v => /^[a-zA-Z0-9_]{3,20}$/.test(v.trim()), '3-20 alphanumeric characters or underscores.');
        syncJsonRepresentation();
    });

    passwordInput.addEventListener('input', () => {
        validateField(passwordInput, v => v.length >= 6, 'Password must be at least 6 characters.');
        syncJsonRepresentation();
    });

    fullNameInput.addEventListener('input', () => {
        validateField(fullNameInput, v => v.trim().length >= 2, 'Full name is required.');
        syncJsonRepresentation();
    });

    emailInput.addEventListener('input', () => {
        validateField(emailInput, v => emailRegex.test(v.trim()), 'Please enter a valid email address.');
        syncJsonRepresentation();
    });

    phoneInput.addEventListener('input', () => {
        validateField(phoneInput, v => phoneRegex.test(v.trim().replace(/[-\s]/g, '')), 'Enter 10 to 13 digits, with an optional leading +.');
        syncJsonRepresentation();
    });

    vehicleInput.addEventListener('input', () => {
        validateField(vehicleInput, v => vehicleRegex.test(v.trim()), 'Enter valid vehicle number (e.g. KA-01-AB-1234).');
        syncJsonRepresentation();
    });

    if (vehicleTypeInput) {
        vehicleTypeInput.addEventListener('change', syncJsonRepresentation);
    }

    // Function to fulfill Phase 3 requirement: "Represent user data format using JSON"
    function syncJsonRepresentation() {
        const jsonPreview = document.getElementById('jsonPreview');
        if (!jsonPreview) return;

        const userDataJson = {
            username: usernameInput.value.trim() || "sample_user",
            fullName: fullNameInput.value.trim() || "John Doe",
            email: emailInput.value.trim() || "john@example.com",
            phoneNumber: phoneInput.value.trim() || "9876543210",
            vehicleDetails: {
                plateNumber: vehicleInput.value.trim().toUpperCase() || "KA-01-XX-0000",
                type: vehicleTypeInput ? vehicleTypeInput.value : "Sedan"
            },
            role: "DRIVER",
            createdAt: new Date().toISOString()
        };

        jsonPreview.textContent = JSON.stringify(userDataJson, null, 2);
    }

    // Initial JSON payload sync
    syncJsonRepresentation();

    // Form Submission check
    regForm.addEventListener('submit', function (e) {
        let valid = true;

        if (!validateField(usernameInput, v => /^[a-zA-Z0-9_]{3,20}$/.test(v.trim()), '3-20 alphanumeric characters or underscores.')) valid = false;
        if (!validateField(passwordInput, v => v.length >= 6, 'Password must be at least 6 characters.')) valid = false;
        if (!validateField(fullNameInput, v => v.trim().length >= 2, 'Full name is required.')) valid = false;
        if (!validateField(emailInput, v => emailRegex.test(v.trim()), 'Enter a valid email address.')) valid = false;
        if (!validateField(phoneInput, v => phoneRegex.test(v.trim().replace(/[-\s]/g, '')), 'Enter 10 to 13 digits, with an optional leading +.')) valid = false;
        if (!validateField(vehicleInput, v => vehicleRegex.test(v.trim()), 'Enter valid vehicle number.')) valid = false;

        if (!valid) {
            e.preventDefault();
            showFormAlert('Please fix the validation errors before submitting.', 'error');
        }
    });
}

// ==========================================
// 3. GENERIC FIELD VALIDATION HELPER
// ==========================================
function validateField(inputElement, testFn, errorMessage) {
    if (!inputElement) return false;
    const value = inputElement.value;
    const errorContainer = document.getElementById(inputElement.id + '_error');

    if (testFn(value)) {
        inputElement.classList.remove('is-invalid');
        inputElement.classList.add('is-valid');
        if (errorContainer) {
            errorContainer.textContent = '';
            errorContainer.classList.remove('show');
        }
        return true;
    } else {
        inputElement.classList.remove('is-valid');
        inputElement.classList.add('is-invalid');
        if (errorContainer) {
            errorContainer.textContent = errorMessage;
            errorContainer.classList.add('show');
        }
        return false;
    }
}

// ==========================================
// 4. DEMO CHIP AUTO-FILL
// ==========================================
function initDemoChips() {
    const chips = document.querySelectorAll('.demo-chip');
    chips.forEach(chip => {
        chip.addEventListener('click', function () {
            const user = this.dataset.user;
            const pass = this.dataset.pass;
            const uInput = document.getElementById('username') || document.getElementById('reg_username');
            const pInput = document.getElementById('password') || document.getElementById('reg_password');

            if (uInput && pInput) {
                uInput.value = user;
                pInput.value = pass;
                uInput.dispatchEvent(new Event('input'));
                pInput.dispatchEvent(new Event('input'));

                // Flash subtle feedback
                chip.style.transform = 'scale(0.95)';
                setTimeout(() => chip.style.transform = '', 150);
            }
        });
    });
}

// ==========================================
// 5. ALERT & NOTIFICATION HANDLERS
// ==========================================
function showFormAlert(message, type = 'error') {
    let alertBox = document.getElementById('formAlert');
    if (!alertBox) {
        alertBox = document.createElement('div');
        alertBox.id = 'formAlert';
        const form = document.querySelector('form');
        if (form) form.prepend(alertBox);
    }
    alertBox.className = `alert alert-${type}`;
    alertBox.replaceChildren();
    const icon = document.createElement('span');
    icon.setAttribute('aria-hidden', 'true');
    icon.textContent = type === 'error' ? '⚠️' : (type === 'info' ? 'ℹ️' : '✅');
    const text = document.createElement('div');
    text.textContent = message;
    alertBox.append(icon, text);
}

function checkUrlQueryParams() {
    const params = new URLSearchParams(window.location.search);
    if (params.has('error')) {
        showFormAlert(params.get('error'), 'error');
    }
    if (params.has('registered')) {
        showFormAlert('Registration successful! Please sign in with your credentials.', 'success');
    }
    if (params.has('loggedOut')) {
        showFormAlert('You have been logged out securely. Your session has ended.', 'info');
    }
}

function updateJsonPreview(data) {
    const viewer = document.getElementById('jsonPreview');
    if (viewer) {
        viewer.textContent = JSON.stringify(data, null, 2);
    }
}
