<#assign pageTitle = "Close Account - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section">
                <div class="container">
                    <div class="edit-info-header">
                        <h1 class="edit-info-title">Close account</h1>
                        <p class="edit-info-subtitle">Read what happens before you close your GlowUp account.</p>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container" style="max-width: 700px;">
                    <div class="card profile-card">
                        <div class="profile-card-header"><h2 class="profile-card-title">What happens when you close your account?</h2></div>
                        <div class="card-content">
                            <ul>
                                <li>You are logged out right away, and you can no longer sign in.</li>
                                <li>Your upcoming appointments and waiting requests are cancelled.</li>
                                <li>Your appointment and review history is kept.</li>
                                <li>You cannot reopen the account yourself. Only an administrator can reactivate it.</li>
                            </ul>

                            <#if error??>
                                <div class="form-error" role="alert">${error}</div>
                            </#if>

                            <form method="post" action="/customers/close-account" onsubmit="return confirm('Close your account? You will be logged out right away.');">
                                <div class="form-group">
                                    <label for="closePassword">Confirm your password</label>
                                    <input type="password" id="closePassword" name="currentPassword" autocomplete="current-password" required>
                                </div>
                                <label class="profile-choice account-request-confirm">
                                    <input type="checkbox" name="acknowledged" required>
                                    I understand that my upcoming appointments will be cancelled and that I will not be able to sign in again.
                                </label>
                                <div class="d-flex flex-wrap gap-2 mt-3">
                                    <button type="submit" class="btn settings-btn settings-btn-danger settings-btn-sm">Close My Account</button>
                                    <a href="/customers/profile" class="btn btn-appt-secondary">Cancel</a>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </section>
        </main>

        <footer><p class="mb-0">&copy; 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>