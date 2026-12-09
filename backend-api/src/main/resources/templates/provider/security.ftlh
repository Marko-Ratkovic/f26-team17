<#assign pageTitle="Security - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section"><div class="container"><div class="edit-info-header"><h1 class="edit-info-title">Password &amp; sign-in security</h1><p class="edit-info-subtitle">Manage the password used to sign in to GlowUp.</p></div></div></section>
            <#if success??>
                <div class="alert alert-dismissible fade show container mt-3 d-flex align-items-center justify-content-between" role="alert" style="color:#51cf66; background:rgba(81,207,102,0.12); border:1px solid #51cf66; border-radius:8px; padding:12px 16px; margin-bottom:16px;">
                    <div>${success}</div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close" style="padding-bottom: 16px;"></button>
                </div>
            </#if>
            <#if error??>
                <div class="alert alert-dismissible fade show container mt-3 d-flex align-items-center justify-content-between" role="alert" style="color:#ff8a8a; background:rgba(255,80,80,0.12); border:1px solid #ff8a8a; border-radius:8px; padding:12px 16px; margin-bottom:16px;">
                    <div>${error}</div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close" style="padding-bottom: 16px;"></button>
                </div>
            </#if>
            <section class="section"><div class="container" style="max-width: 620px;"><div class="card profile-card">
                <div class="profile-card-header"><h2 class="profile-card-title">Change password</h2></div>
                <div class="card-content">
                    <p class="profile-privacy-callout">A real password change should verify your current password, validate the new password on the server, and store only a secure password hash. GlowUp should never display or email your existing password.</p>
                    <form method="post" action="/providers/change-password">
                        <div class="form-group"><label for="currentPassword">Current password</label><input type="password" id="currentPassword" name="currentPassword" autocomplete="current-password" required></div>
                        <div class="form-group"><label for="newPassword">New password</label><input type="password" id="newPassword" name="newPassword" autocomplete="new-password" minlength="8" required><small class="form-help">Use at least 8 characters. The backend should block common or compromised passwords.</small></div>
                        <div class="form-group"><label for="confirmPassword">Confirm new password</label><input type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password" minlength="8" required></div>
                        <div class="d-flex flex-wrap gap-2"><button type="submit" class="btn settings-btn settings-btn-sm" style="border-radius: 12px;">Update password</button><a href="/providers/profile" class="btn btn-appt-secondary">Cancel</a></div>
                    </form>
                    <p class="profile-helper mt-3 mb-0">Forgot your password? Use the password-reset link on the sign-in page.</p>
                </div>
            </div></div></section>
        </main>
        <footer><p class="mb-0">© 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

<script>
    const password = document.getElementById("newPassword");
    const confirmPassword = document.getElementById("confirmPassword");

    function validatePasswords() {
    if (confirmPassword.value !== password.value) {
        confirmPassword.setCustomValidity("Passwords do not match.");
    } else {
        confirmPassword.setCustomValidity("");
    }
    }
    password.addEventListener("input", validatePasswords);
    confirmPassword.addEventListener("input", validatePasswords);
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</html>