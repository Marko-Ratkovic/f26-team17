<#assign pageTitle="Provider Services - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <#if provider?? && provider.accountStatus?? && provider.accountStatus().name() == "PENDING_APPROVAL">
            <main>
                <section class="section">
                    <div class="container">
                        <div class="provider-dashboard-hero">
                            <div>
                                <p class="provider-eyebrow">PROVIDER WORKSPACE</p>
                                <h1>Welcome back, ${provider.name()}!</h1>
                                <p>Your account is pending review. Please wait for approval to view additional features. You can edit your profile 
                                    <a href="/providers/profile" style="color:antiquewhite">here</a> or in My Profile tab.</p>
                            </div>
                        </div>
                    </div>
                </section>
            </main>
        <#else>
            <main>
                <section class="section">
                    <div class="container">
                        <div class="provider-content-heading provider-services-heading d-flex align-items-center">
                            <div><h1>Manage services</h1><p>Review listing status and keep published details accurate.</p></div>
                            <a href="/providers/new-service" class="btn btn-appt-primary">Add a service</a>
                        </div>
                        <div class="profile-privacy-callout"><strong>Review rule:</strong> New listings and edited listing versions stay hidden until approved. A prior approved version is not silently changed by an unreviewed edit.</div>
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
                        <div class="row g-3 provider-service-grid">
                            <#list services as service>
                                <div class="col-lg-6">
                                    <article class="card provider-service-card h-100">
                                            <#if service.imagePath()?has_content>
                                                <img src="/images/services/${service.imagePath()}" alt="${service.name()}" class="provider-service-image">
                                            <#else>
                                                <img src="/images/services/service-placeholder.svg" alt="${service.name()}" class="provider-service-image">
                                            </#if>
                                            <div class="card-body d-flex flex-column">
                                                <div class="provider-service-title">
                                                    <div>
                                                        <h2>${service.name()} <#if service.parentServiceId()??> (Edited version) </#if> </h2>
                                                        <span class="provider-listing-status is-<#if service.status()=="APPROVED">approved<#else>pending</#if>">${service.status()?lower_case?cap_first} · <#if service.isVisible()>visible<#else>hidden</#if></span>
                                                    </div><p>$${service.price()?c}</p>
                                                </div>
                                                    <p>${service.description()}</p>
                                                        <#if service.status() == "CHANGES_REQUESTED" && !service.isVisible()>
                                                            <div class="provider-review-reason"><strong>Admin feedback</strong><p>${service.reviewNote()!''}</p></div>
                                                        </#if>
                                                        <dl class="provider-service-meta">
                                                            <div>
                                                                <dt>Category</dt><dd>${service.category()}</dd>
                                                            </div>
                                                            <div>
                                                                <dt>Duration</dt><dd>${service.durationMin()} minutes</dd>
                                                            </div>
                                                            <#if service.status() == "PENDING" && !service.isVisible()>    
                                                                <div>
                                                                    <dt>Submitted at</dt><dd>${service.updatedAt()}</dd>
                                                                </div>
                                                            </#if>
                                                        </dl>
                                                        <#if service.status() == "APPROVED" && service.isVisible()>
                                                            <#assign confirmMsg = "Archiving this service will hide it from your public profile and permanently delete its pending edit waiting for admin review. Continue?">
                                                            <div class="d-flex flex-wrap gap-2 mt-auto align-items-center">
                                                                <form action="/providers/edit-service/${service.id()}">
                                                                    <button class="btn btn-appt-primary" type="submit"> Edit listing</button>
                                                                </form>
                                                                <form action="/providers/services/${service.id()}/archive" method="post">
                                                                    <button class="btn btn-appt-cancel" type="submit" onclick="return confirm('${confirmMsg?js_string}');" style="border-radius: var(--border-radius)">Archive</button>
                                                                </form>
                                                            </div>
                                                            <#elseif service.status() == "PENDING" && !service.isVisible()>    
                                                                <div class="mt-auto">
                                                                    <button class="btn btn-outline-secondary" type="button" disabled>Awaiting admin review</button>
                                                                </div>
                                                                
                                                            <#elseif service.status() == "CHANGES_REQUESTED" && !service.isVisible()>
                                                                <div class="mt-auto">
                                                                    <a href="/providers/edit-service/${service.id()}" class="btn btn-appt-primary">Revise and resubmit</a>
                                                                </div>
                                                            <#elseif service.status() == "ARCHIVED" && !service.isVisible()>
                                                                <div class="mt-auto">
                                                                    <form action="/providers/services/${service.id()}/active" method="post">
                                                                        <button class="btn btn-outline-success" type="submit" style="border-radius: var(--border-radius)">Active service</button>
                                                                    </form>       
                                                                </div>
                                                            </#if>
                                            </div>
                                    </article>
                                </div>
                            </#list>
                        </div>
                    </div>
                </section>
            </main>
        </#if>
        <footer><p class="mb-0">© 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>


</html>