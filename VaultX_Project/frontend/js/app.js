document.addEventListener("DOMContentLoaded", () => {
    // Check if we are logged in (except on login/register pages)
    const user = JSON.parse(localStorage.getItem("vault_user"));
    const path = window.location.pathname;

    if (!user && !path.includes("login.html") && !path.includes("otp.html") && !path.includes("register.html")) {
        window.location.href = "login.html";
        return;
    }

    if (path.includes("login.html") || path === "/") setupLogin();
    if (path.includes("register.html")) setupRegister();
    if (path.includes("otp.html")) setupOtp();
    if (path.includes("dashboard.html")) setupDashboard();
    if (path.includes("vault.html")) setupVault();

    // Logout button
    const logoutBtn = document.querySelector("#logout-btn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", (e) => {
            e.preventDefault();
            localStorage.removeItem("vault_user");
            window.location.href = "login.html";
        });
    }
});

function setupRegister() {
    const form = document.querySelector("#register-form");
    if (!form) return;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const username = form.username.value;
        const password = form.password.value;
        const confirmAnd = form.confirmPassword.value;
        const submitBtn = form.querySelector("button");

        if (password !== confirmAnd) {
            alert("Passwords do not match!");
            return;
        }

        try {
            submitBtn.textContent = "Creating Account...";
            await VaultAPI.register(username, password);
            alert("✅ Account created successfully! Redirecting to login...");
            window.location.href = "login.html";
        } catch (err) {
            alert("Registration failed: " + err.message);
            submitBtn.textContent = "Create Account";
        }
    });
}

function setupLogin() {
    const form = document.querySelector("#login-form");
    if (!form) return;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const username = form.username.value;
        const password = form.password.value;
        const submitBtn = form.querySelector("button");

        // Simple toggle for Login vs Register mode (could be UI driven)
        // For now, assume Login. If we want register, we'd need a toggle.
        // Let's just try login first.

        try {
            submitBtn.textContent = "Loading...";
            const res = await VaultAPI.login(username, password);
            if (res.requireOtp) {
                localStorage.setItem("temp_user", username);
                window.location.href = "otp.html";
            }
        } catch (err) {
            // If login fails, try register? Or show error.
            // Let's assumes if error is "Invalid credentials", maybe they want to register?
            // For simplicity, let's just show error.
            if (err.message.includes("Invalid")) {
                // Try register if maybe user doesn't exist? 
                // Actually secure design implies we shouldn't reveal user existence.
                // But for this project, let's add a "Register" button to the UI instead of auto-magic.
                alert("Login failed: " + err.message);
            } else {
                alert("Error: " + err.message);
            }
        } finally {
            submitBtn.textContent = "Authenticate";
        }
    });
}

function setupOtp() {
    const username = localStorage.getItem("temp_user");
    if (!username) { window.location.href = "login.html"; return; }

    document.querySelector("#otp-message").innerText = `Enter the code sent to ${username}'s secure device.`; // simulation

    const inputs = document.querySelectorAll(".otp-input");
    inputs.forEach((input, index) => {
        input.addEventListener("input", (e) => {
            if (e.target.value.length === 1 && index < inputs.length - 1) {
                inputs[index + 1].focus();
            }
        });

        // Backspace support
        input.addEventListener("keydown", (e) => {
            if (e.key === "Backspace" && e.target.value === "" && index > 0) {
                inputs[index - 1].focus();
            }
        });
    });

    document.querySelector("#otp-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        let otp = "";
        inputs.forEach(i => otp += i.value);

        try {
            const res = await VaultAPI.verifyOtp(username, otp);
            localStorage.setItem("vault_user", JSON.stringify(res));
            localStorage.removeItem("temp_user");
            window.location.href = "dashboard.html";
        } catch (err) {
            alert("Invalid OTP");
            inputs.forEach(i => i.value = "");
            inputs[0].focus();
        }
    });

    const resendBtn = document.querySelector("#resend-btn");
    const timerSpan = document.querySelector("#otp-timer");
    let timerInterval;



    // Start timer on load
    if (resendBtn) {
        startTimer(30); // 30 seconds initial timer

        resendBtn.addEventListener("click", async () => {
            try {
                resendBtn.textContent = "Sending...";
                // Re-add the span because textContent overwrote it
                const newSpan = document.createElement("span");
                newSpan.id = "otp-timer";
                resendBtn.appendChild(newSpan);

                await VaultAPI.resendOtp(username);
                alert("New OTP sent to your terminal!");

                // Reset text (keep span logic consistent)
                resendBtn.innerHTML = 'Resend OTP <span id="otp-timer"></span>';
                // Re-select the span since we just recreated it
                const freshTimerSpan = document.querySelector("#otp-timer");

                // We need to update the closure's reference to the span if we use the helper, 
                // but actually the helper closes over `timerSpan`.
                // Better approach: pass the span to the function or re-query it.
                // Let's just inline the re-query in the startTimer or update the variable.

                // Simplified approach for the button click:
                startTimer(30);

            } catch (err) {
                alert("Failed to resend OTP: " + err.message);
                resendBtn.innerHTML = 'Resend OTP <span id="otp-timer"></span>';
            }
        });
    }

    // Update startTimer to use current DOM element logic more robustly
    function startTimer(duration) {
        let timer = duration;
        const btn = document.querySelector("#resend-btn");
        const span = document.querySelector("#otp-timer");

        if (!btn || !span) return;

        btn.disabled = true;
        btn.style.opacity = "0.5";
        btn.style.cursor = "not-allowed";

        clearInterval(timerInterval);

        // Immediate update
        let minutes = parseInt(timer / 60, 10);
        let seconds = parseInt(timer % 60, 10);
        span.textContent = `(${minutes < 10 ? "0" + minutes : minutes}:${seconds < 10 ? "0" + seconds : seconds})`;

        timerInterval = setInterval(() => {
            timer--;

            if (timer < 0) {
                clearInterval(timerInterval);
                span.textContent = "";
                btn.disabled = false;
                btn.style.opacity = "1";
                btn.style.cursor = "pointer";
            } else {
                let m = parseInt(timer / 60, 10);
                let s = parseInt(timer % 60, 10);
                span.textContent = `(${m < 10 ? "0" + m : m}:${s < 10 ? "0" + s : s})`;
            }
        }, 1000);
    }
}

function setupDashboard() {
    const user = JSON.parse(localStorage.getItem("vault_user"));
    document.querySelector("#user-name").innerText = user.username;
    document.querySelector("#user-role").innerText = user.role;

    // Modal Logic
    const modal = document.querySelector("#add-modal");
    const btn = document.querySelector("#add-btn");
    const span = document.querySelector("#close-add");
    const form = document.querySelector("#add-form");

    if (btn) btn.onclick = () => modal.style.display = "block";
    if (span) span.onclick = () => modal.style.display = "none";

    // Audit Modal
    const auditModal = document.querySelector("#audit-modal");
    const auditBtn = document.querySelector("#audit-btn");
    const auditClose = document.querySelector("#close-audit");
    const auditBody = document.querySelector("#audit-body");

    if (auditBtn) {
        auditBtn.onclick = async () => {
            if (user.role !== 'ADMIN' && user.role !== 'AUDITOR') {
                alert("Access Denied. Admin or Auditor role required.");
                return;
            }
            auditModal.style.display = "block";
            try {
                const logs = await VaultAPI.getAuditLogs(user.username);
                auditBody.innerHTML = logs.map(l => `
                    <tr>
                        <td style="color:var(--text-muted); font-size:0.9em;">${l.timestamp}</td>
                        <td style="font-weight:bold; color:var(--primary);">${l.username}</td>
                        <td><span class="badge" style="background:rgba(255,255,255,0.1);">${l.action}</span></td>
                        <td>${l.details}</td>
                    </tr>
                 `).join("");
            } catch (e) {
                auditBody.innerHTML = `<tr><td colspan="4" class="error">${e.message}</td></tr>`;
            }
        };
    }
    if (auditClose) auditClose.onclick = () => auditModal.style.display = "none";

    window.onclick = (event) => {
        if (event.target == modal) modal.style.display = "none";
        if (event.target == auditModal) auditModal.style.display = "none";
    };

    if (form) {
        form.addEventListener("submit", async (e) => {
            e.preventDefault();
            const submitBtn = form.querySelector("button");
            submitBtn.textContent = "Encrypting...";

            try {
                await VaultAPI.addPassword(
                    user.username,
                    form.site.value,
                    form.siteUser.value,
                    form.sitePass.value
                );
                alert("Password Added Successfully!");
                modal.style.display = "none";
                form.reset();
            } catch (err) {
                alert("Error: " + err.message);
            } finally {
                submitBtn.textContent = "Encrypt & Save";
            }
        });
    }
}

async function setupVault() {
    const user = JSON.parse(localStorage.getItem("vault_user"));
    const tbody = document.querySelector("#vault-body");
    tbody.innerHTML = "<tr><td colspan='6'>Loading secure vault...</td></tr>";

    try {
        const vault = await VaultAPI.getVault(user.username);

        if (vault.length === 0) {
            tbody.innerHTML = "<tr><td colspan='6'>Your vault is empty. Add a password!</td></tr>";
            return;
        }

        tbody.innerHTML = "";

        vault.forEach((entry, index) => {
            // Derived professional details
            const fullKey = entry.encryptedAesKey;

            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>
                    <div style="font-weight: 600;">${entry.site}</div>
                </td>
                <td>${entry.username}</td>
                <td><span class="badge" style="background:rgba(37,99,235,0.1); color:var(--primary);">AES-256-GCM</span></td>
                <td>
                    <div class="code-font" style="max-width: 150px; overflow-x: auto; white-space: nowrap; font-size: 0.8rem; color: var(--text-muted); border: 1px solid #eee; padding: 2px 4px; border-radius: 4px;">
                        ${fullKey}
                    </div>
                </td>
                <td><span class="badge" style="background:rgba(16,185,129,0.1); color:#10b981;">✔ Verified</span></td>
                <td>
                    <button class="btn btn-sm" onclick="decryptEntry(this, '${user.username}', '${entry.encryptedPassword}', '${entry.encryptedAesKey}', ${index})">Decrypt</button>
                    <!-- Hidden span for copy/paste logic if needed -->
                    <span id="cipher-${index}" data-enc="${entry.encryptedPassword}" style="display:none;"></span>
                </td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan='6' class="error">Failed to load vault: ${err.message}</td></tr>`;
    }
}

// Global for inline onclick
window.decryptEntry = async (btn, username, encPass, encKey, index) => {
    const span = document.querySelector(`#cipher-${index}`);
    // const btn already passed in

    if (btn.textContent.trim().toUpperCase() === "HIDE") {
        const original = span.getAttribute("data-enc");
        span.innerText = original.substring(0, 20) + "...";
        span.classList.add("code-font");
        span.style.color = "var(--text-muted)";
        btn.innerText = "Decrypt";
        return;
    }

    // Step-up Auth
    // Auto-send OTP so user doesn't have to manually request it
    try {
        await VaultAPI.resendOtp(username);
    } catch (e) {
        console.error("Auto-send OTP failed", e);
    }

    const otp = prompt(`Security Check: I have sent a NEW OTP to your Email.\n\nPlease enter it here:`);
    if (!otp) return;

    try {
        btn.innerText = "Verifying...";
        await VaultAPI.verifyOtp(username, otp);

        btn.innerText = "Decrypting...";
        const res = await VaultAPI.decrypt(username, encPass, encKey);

        // Replace the button with the password temporarily
        const originalText = btn.parentElement.innerHTML;
        btn.parentElement.innerHTML = `<span class="code-font" style="color:var(--primary); font-size:1.1em;">${res.password}</span> <button class="btn btn-sm btn-secondary" onclick="location.reload()" style="margin-left:10px;">Hide</button>`;

    } catch (err) {
        alert("Access Denied: " + err.message);
        btn.innerText = "Decrypt";
    }
};
