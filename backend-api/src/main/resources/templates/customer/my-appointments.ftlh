<#assign pageTitle = "My Appointments - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        
        <#-- one appointment card; the same card is used in all three lists (upcoming, completed, cancelled) -->
        <#macro appointmentCard a>
            <div class="customer-appt-item">
                <h3 class="customer-appt-title">${a.title}</h3>
                <span class="customer-appt-status-badge<#if a.requested> customer-appt-status-requested</#if>">${a.status}</span>

                <div class="row g-2 mt-3">
                    <div class="col-md-6">
                        <div><span class="fw-bold">Date &amp; Time:</span> <span class="text-muted">${a.when}</span></div>
                    </div>
                    <div class="col-md-6">
                        <div><span class="fw-bold">Duration:</span> <span class="text-muted">${a.minutes} minutes</span></div>
                        <div class="mt-2"><span class="fw-bold">Price:</span> <span class="text-accent">$${a.price?string("0")}</span></div>
                    </div>
                </div>

                <#if a.note??>
                    <p class="profile-helper mt-3 mb-0">${a.note}</p>
                </#if>
                <#if a.canCancel || a.canReschedule || a.canReview || a.hasReview>
                    <div class="d-flex flex-wrap gap-2 mt-3">
                        <#if a.canReschedule>
                            <a href="/customers/appointments/${a.id?c}/reschedule" class="btn btn-appt-secondary">Request a New Time</a>
                        </#if>
                        <#if a.canReview>
                            <a href="/customers/appointments/${a.id?c}/review" class="btn btn-appt-primary">Write a Review</a>
                        </#if>
                        <#if a.hasReview>
                            <a href="/customers/appointments/${a.id?c}/review" class="btn btn-appt-secondary">View or Edit Your Review</a>
                        </#if>
                        <#if a.canCancel>
                            <form method="post" action="/customers/appointments/${a.id?c}/cancel" onsubmit="return confirm('Cancel this appointment?');">
                                <button type="submit" class="btn btn-outline-danger">${a.cancelText}</button>
                            </form>
                        </#if>
                    </div>
                </#if>
            </div>
        </#macro>
        
        <main>
            <section class="section">
                <div class="container">
                    <div class="my-appointments-header">
                        <h1 class="my-appointments-title">My Appointments</h1>
                        <div class="my-appointments-subtitle">Review your requests and your upcoming, completed, cancelled, declined, and expired appointments</div>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container">
                    <#if success??>
                        <div class="form-success" role="status">${success}</div>
                    </#if>

                    <nav class="appt-tabs mb-4" aria-label="Jump to appointment status">
                        <a class="nav-link" href="#upcoming">Upcoming <span>(${upcoming?size})</span></a>
                        <a class="nav-link" href="#completed">Completed <span>(${completed?size})</span></a>
                        <a class="nav-link" href="#closed">Cancelled, Declined, &amp; Expired <span>(${closed?size})</span></a>
                    </nav>

                    <section class="appointment-list-section" id="upcoming" aria-labelledby="upcoming-heading">
                        <h2 class="appointment-list-heading" id="upcoming-heading">Upcoming appointments <span>(${upcoming?size})</span></h2>
                        <p class="appointment-demo-note">Requests wait for the provider to confirm. Nothing is reserved until a request is confirmed.</p>
                        <#if upcoming?size == 0>
                            <p class="profile-helper">You have no upcoming appointments. <a href="/customers/browse-services">Browse providers</a> to request one.</p>
                        </#if>
                        <#list upcoming as a>
                            <@appointmentCard a=a/>
                        </#list>
                    </section>

                    <section class="appointment-list-section" id="completed" aria-labelledby="completed-heading">
                        <h2 class="appointment-list-heading" id="completed-heading">Completed Appointments <span>(${completed?size})</span></h2>
                        <#if completed?size == 0>
                            <p class="profile-helper">You have no completed appointments yet.</p>
                        </#if>
                        <#list completed as a>
                            <@appointmentCard a=a/>
                        </#list>
                    </section>

                    <section class="appointment-list-section" id="closed" aria-labelledby="closed-heading">
                        <h2 class="appointment-list-heading" id="closed-heading">Cancelled, Declined, &amp; Expired <span>(${closed?size})</span></h2>
                        <#if closed?size == 0>
                            <p class="profile-helper">You have no cancelled, declined, or expired appointments.</p>
                        </#if>
                        <#list closed as a>
                            <@appointmentCard a=a/>
                        </#list>
                    </section>
                </div>
            </section>
        </main>

        <footer><p class="mb-0">&copy; 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>