<#assign pageTitle="Close Account - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section">
                <div class="container">
                    <div class="edit-info-header">
                        <h1 class="edit-info-title">Close account</h1>
                        <p class="edit-info-subtitle">Close your GlowUp account. You can change your mind for 14 days.</p>
                    </div>
                </div>
            </section>
            <section class="section">
                <div class="container" style="max-width: 760px;">
                    <div class="card profile-card">
                        <div class="profile-card-header"><h2 class="profile-card-title">What happens when you close your account</h2></div>
                        <div class="card-content">
                            <p class="profile-prototype-note" role="note">Prototype preview: no account is closed.</p>
                            <ul>
                                <li>You are logged out right away and your profile and services are hidden from customers.</li>
                                <li>Your upcoming appointments are cancelled, and the other person is emailed.</li>
                                <li>Log in within <strong>14 days</strong> to reopen your account.</li>
                                <li>After 14 days, your personal details are removed and your name shows as "Deleted user." Appointment and review history is kept.</li>
                            </ul>
                            <form method="post">
                                <div class="form-group">
                                    <label for="closePassword">Confirm your password</label>
                                    <input type="password" id="closePassword" name="currentPassword" autocomplete="current-password" required>
                                </div>
                                <label class="profile-choice account-request-confirm">
                                    <input type="checkbox" name="acknowledged" required>
                                    I understand my upcoming appointments will be cancelled and my account will be permanently anonymized after 14 days.
                                </label>
                                <div class="d-flex flex-wrap gap-2 mt-3">
                                    <button type="submit" class="btn settings-btn settings-btn-danger settings-btn-sm" disabled>Close my account</button>
                                    <a href="profile.html" class="btn btn-appt-secondary">Cancel</a>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </section>
        </main>
        <footer><p class="mb-0">© 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>