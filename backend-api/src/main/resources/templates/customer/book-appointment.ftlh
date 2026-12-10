<#assign pageTitle = "Book Appointment - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section">
                <div class="container">
                    <div class="book-appointment-header">
                        <h1 class="book-appointment-title">Request an Appointment with ${provider.name()}</h1>
                        <div class="book-appointment-subtitle">${provider.city()}, ${provider.state()}</div>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container" style="max-width: 760px;">
                    <#if error??>
                        <div class="form-error" role="alert">${error}</div>
                    </#if>
                    <form method="post" action="/customers/book/${provider.providerId()?c}" class="booking-form">
                        <div class="filter-card">
                            <h3 class="filter-title">1. Choose a service</h3>
                            <fieldset class="booking-services">
                                <legend class="visually-hidden">Service</legend>
                                <#list provider.services() as service>
                                    <label class="booking-service-option">
                                        <input type="radio" name="serviceId" value="${service.id()?c}"<#if selectedServiceId == service.id()> checked</#if>>
                                        <#assign servicePhoto = (service.imagePath())!"">
                                        <#if servicePhoto?has_content>
                                            <img src="/images/services/${servicePhoto}" alt="${service.name()}"
                                                onerror="this.style.display='none';"
                                                style="width:56px;height:56px;object-fit:cover;border-radius:8px;margin-right:12px;">
                                        <#else>
                                            <img src="/images/services/service-placeholder.svg" alt="${service.name()}"
                                                onerror="this.style.display='none';"
                                                style="width:56px;height:56px;object-fit:cover;border-radius:8px;margin-right:12px;">
                                        </#if>
                                        <span class="booking-service-body">
                                            <span class="booking-service-name">${service.name()}</span>
                                            <span class="booking-service-meta">${service.durationMin()} min &middot; <span class="text-accent">$${service.price()?string("0")}</span></span>
                                        </span>
                                    </label>
                                </#list>
                            </fieldset>
                        </div>

                        <div class="filter-card">
                            <h3 class="filter-title">2. Choose a day and start time</h3>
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
                                    <label for="booking-date">Date</label>
                                    <input type="date" id="booking-date" name="date" value="${formDate}" min="${minDate}" required>
                                </div>
                                <div>
                                    <label for="booking-start">Start time</label>
                                    <input type="time" id="booking-start" name="startTime" value="${formTime}" step="900" required>
                                </div>
                            </div>
                            <p class="profile-helper mt-3 mb-0">Start times are in 15-minute steps. The whole
                                service has to finish before the provider closes, and it cannot overlap a booking the provider has already confirmed.</p>
                        </div>

                        <div class="filter-card">
                            <h3 class="filter-title">3. Send your request</h3>
                            <p class="profile-helper">This sends a <strong>request</strong>, not a booking. The
                                provider confirms or declines it. Nothing is reserved until it is confirmed. Payment is made in person.</p>
                            <div class="d-flex flex-wrap gap-2">
                                <button type="submit" class="btn btn-appt-primary">Send Request</button>
                                <a href="/customers/browse-services" class="btn btn-appt-secondary">Back to browse</a>
                            </div>
                        </div>
                    </form>
                </div>
            </section>
        </main>

        <footer><p class="mb-0">&copy; 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>