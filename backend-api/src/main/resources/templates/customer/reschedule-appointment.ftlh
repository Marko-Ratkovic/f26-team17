<#assign pageTitle = "Request a New Time - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section">
                <div class="container">
                    <div class="my-appointments-header">
                        <h1 class="my-appointments-title">Request a new time</h1>
                        <div class="my-appointments-subtitle">${title}</div>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container" style="max-width: 760px;">
                    <#if error??>
                        <div class="form-error" role="alert">${error}</div>
                    </#if>

                    <div class="filter-card">
                        <h3 class="filter-title">Your current appointment</h3>
                        <p class="profile-helper mb-0">${currentTime} &middot; ${minutes} minutes</p>
                    </div>

                    <#if pending>
                        <div class="filter-card">
                            <p class="profile-helper">You already asked for a new time for this appointment. Wait for the provider to answer it, or cancel that request on the My Appointments page.</p>
                            <a href="/customers/appointments" class="btn btn-appt-secondary">Back to My Appointments</a>
                        </div>
                    <#elseif !canReschedule>
                        <div class="filter-card">
                            <p class="profile-helper">Only upcoming confirmed appointments can be moved to a new time.</p>
                            <a href="/customers/appointments" class="btn btn-appt-secondary">Back to My Appointments</a>
                        </div>
                    <#else>
                        <form method="post" action="/customers/appointments/${appointmentId?c}/reschedule" class="booking-form">
                            <div class="filter-card">
                                <h3 class="filter-title">Choose a new day and start time</h3>
                                <#if hours?size == 0>
                                    <p class="profile-helper">This provider has not set opening hours yet.</p>
                                <#else>
                                    <p class="profile-helper">Open hours:</p>
                                    <ul class="profile-helper">
                                        <#list hours as day>
                                            <li><strong>${day.day}</strong>: ${day.time}</li>
                                        </#list>
                                    </ul>
                                </#if>
                                <div class="grid grid-2 booking-time-grid">
                                    <div>
                                        <label for="reschedule-date">Date</label>
                                        <input type="date" id="reschedule-date" name="date" value="${formDate}" min="${minDate}" required>
                                    </div>
                                    <div>
                                        <label for="reschedule-start">Start time</label>
                                        <input type="time" id="reschedule-start" name="startTime" value="${formTime}" step="900" required>
                                    </div>
                                </div>
                                <p class="profile-helper mt-3 mb-0">Start times are in 15-minute steps. The whole appointment has to finish before the provider closes.</p>
                            </div>

                            <div class="filter-card">
                                <p class="profile-helper">This sends a <strong>request</strong> for a new time. <strong>Your current appointment stays confirmed</strong> until the provider accepts the new time. If they decline, nothing changes.</p>
                                <div class="d-flex flex-wrap gap-2">
                                    <button type="submit" class="btn btn-appt-primary">Request new time</button>
                                    <a href="/customers/appointments" class="btn btn-appt-secondary">Back to My Appointments</a>
                                </div>
                            </div>
                        </form>
                    </#if>
                </div>
            </section>
        </main>

        <footer><p class="mb-0">&copy; 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>
