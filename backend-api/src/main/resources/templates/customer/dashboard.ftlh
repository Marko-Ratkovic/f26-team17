<#assign pageTitle = "Dashboard - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">

        <#-- a short appointment card without buttons used on the dashboard -->
        <#macro dashboardCard a>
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
            </div>
        </#macro>

        <main>
            <section class="section">
                <div class="container">
                    <div class="customer-dashboard-header">
                        <h1 class="customer-dashboard-title">Welcome Back<#if firstName?has_content>, ${firstName}</#if>!</h1>
                        <div class="customer-dashboard-subtitle">Track your upcoming appointments</div>
                    </div>

                    <div class="dashboard-grid">
                        <div class="row g-3">
                            <div class="col-lg-4 col-md-6">
                                <a href="/customers/profile#your-providers" class="card h-100 p-3 stat-card customer-stat-card">
                                    <div class="stat-card-title mb-4">Providers You&rsquo;ve Booked</div>
                                    <div class="fs-1 mt-auto stat-card-content fw-bold">${providerCount}</div>
                                    <span class="customer-stat-link-label">View Provider History <span aria-hidden="true">&rarr;</span></span>
                                </a>
                            </div>
                            <div class="col-lg-4 col-md-6">
                                <a href="/customers/appointments#completed" class="card h-100 p-3 stat-card customer-stat-card">
                                    <div class="stat-card-title mb-4">Appointments Completed</div>
                                    <div class="fs-1 mt-auto stat-card-content fw-bold">${completedCount}</div>
                                    <span class="customer-stat-link-label">View Completed Appointments <span aria-hidden="true">&rarr;</span></span>
                                </a>
                            </div>
                             <div class="col-lg-4 col-md-6">
                                <a href="/customers/appointments#upcoming" class="card h-100 p-3 stat-card customer-stat-card">
                                    <div class="stat-card-title mb-4">Upcoming Appointments</div>
                                    <div class="fs-1 mt-auto stat-card-content fw-bold">${upcomingCount}</div>
                                    <span class="customer-stat-link-label">View Upcoming Appointments <span aria-hidden="true">&rarr;</span></span>
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3 py-2 mb-3">
                        <div>
                            <h2 class="fw-bold mb-1">Upcoming Appointments</h2>
                            <p class="text-muted mb-0">Your next three visits and requests.</p>
                        </div>
                        <a href="/customers/appointments#upcoming" class="btn btn-appt-secondary">View All Appointments</a>
                    </div>

                    <#if nextAppointments?size == 0>
                        <p class="profile-helper">You have no upcoming appointments. <a href="/customers/browse-services">Browse providers</a> to request one.</p>
                    </#if>
                    <#list nextAppointments as a>
                        <@dashboardCard a=a/>
                    </#list>
                </div>
            </section>

            <section class="section section-light">
                <div class="container">
                    <h2 class="quick-actions-title">Quick Actions</h2>
                    <div class="grid grid-3">
                        <a href="/customers/browse-services" class="quick-action-card">
                            <h3 class="quick-action-title">Browse Services</h3>
                            <p class="quick-action-text">Find and book new services based on your needs</p>
                        </a>
                        <a href="/customers/appointments" class="quick-action-card">
                            <h3 class="quick-action-title">Appointment History</h3>
                            <p class="quick-action-text">View all past and upcoming appointments</p>
                        </a>
                        <a href="/customers/profile" class="quick-action-card">
                            <h3 class="quick-action-title">My Profile</h3>
                            <p class="quick-action-text">Update your profile, safety notes, and saved providers</p>
                        </a>
                    </div>
                </div>
            </section>
        </main>

        <footer><p class="mb-0">&copy; 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>