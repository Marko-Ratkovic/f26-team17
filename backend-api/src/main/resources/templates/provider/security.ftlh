<#assign pageTitle="Security - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section"><div class="container"><div class="edit-info-header"><h1 class="edit-info-title">Password &amp; sign-in security</h1><p class="edit-info-subtitle">Manage the password used to sign in to GlowUp.</p></div></div></section>
            <section class="section"><div class="container" style="max-width: 620px;"><div class="card profile-card">
                <div class="profile-card-header"><h2 class="profile-card-title">Change password</h2></div>
                <div class="card-content">
                    <p class="profile-prototype-note" role="note">Prototype preview: this form is not connected to authentication and does not change your password.</p>
                    <p class="profile-privacy-callout">A real password change should verify your current password, validate the new password on the server, and store only a secure password hash. GlowUp should never display or email your existing password.</p>
                    <form method="post" action="">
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

</html>