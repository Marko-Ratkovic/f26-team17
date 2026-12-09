<#assign pageTitle="My Reviews - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
            <#if provider?? && provider.accountStatus?? && provider.accountStatus().name()=="PENDING_APPROVAL">
                <main>
                    <section class="section">
                        <div class="container">
                            <div class="provider-dashboard-hero">
                                <div>
                                    <p class="provider-eyebrow">PROVIDER WORKSPACE</p>
                                    <h1>Welcome back, ${provider.name()}!</h1>
                                    <p>Your account is pending review. Please wait for approval to view additional
                                        features. You can edit your profile
                                        <a href="/providers/profile" style="color:antiquewhite">here</a> or in My
                                        Profile tab.
                                    </p>
                                </div>
                            </div>
                        </div>
                    </section>
                </main>
                <#else>
                <main>
                    <section class="section">
                        <div class="container">
                            <div class="my-appointments-header">
                                <h1 class="my-appointments-title">My Reviews</h1>
                                <p class="my-appointments-subtitle">Your recent reviews from completed appointments.</p>
                            </div>
                        </div>
                    </section>
                    <section class="appointment-list-section" id="requests"
                            aria-labelledby="requests-heading">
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
                        <h2 class="appointment-list-heading" id="requests-heading">Recent reviews
                        <#if reviewStat??>
                            <#assign count=(reviewStat.reviewCount())!'0'>
                        </#if>
                        <span>(${count})</span></h2>

                        <#if reviewStat??>
                            <#if reviewStat.reviews()??>
                                <#list reviewStat.reviews() as review>
                                    <article class="provider-review-card">
                                        <div class="provider-review-heading">
                                            <div>
                                                <h3>${review.customerName()}</h3>
                                                <p>${review.serviceName()} · ${review.rating()}/5 ⭐ · Completed appointment</p>
                                            </div><time>${review.reviewDate()}</time>
                                        </div>
                                        <blockquote>"${review.comment()}"</blockquote>
                                        <#if review.reply()??>
                                            <div class="provider-review-heading mt-2">
                                                <h3>Your public reply</h3>
                                                <time>${review.repliedAt()}</time>
                                            </div>
                                            <textarea id="reply-bill" name="reply" rows="3" maxlength="1000" readonly>${review.reply()}</textarea>
                                            <#else>
                                                <details class="report-details">
                                                    <summary>Report review</summary>
                                                    <form method="post" action="/providers/reviews/${review.id()}/report">
                                                        <label for="report-dash-bill-t-review-reason">Why are you reporting this
                                                            review?</label>
                                                        <select id="report-dash-bill-t-review-reason" name="reason" required>
                                                            <option value="" selected disabled>Choose a reason</option>
                                                            <option value="HARASSMENT">Harassment</option>
                                                            <option value="THREATS">Threats</option>
                                                            <option value="HATE_OR_EXPLICIT">Hate or explicit content</option>
                                                            <option value="PERSONAL_INFORMATION">Personal information</option>
                                                            <option value="SPAM">Spam</option>
                                                            <option value="OFF_TOPIC">Off-topic content</option>
                                                            <option value="OTHER">Other</option>
                                                        </select>
                                                        <label for="report-dash-bill-t-review-details">Details <span
                                                                class="report-optional">(required for Other)</span></label>
                                                        <textarea id="report-dash-bill-t-review-details" name="details" rows="2"
                                                            maxlength="500" placeholder="What breaks the community guidelines?"></textarea>
                                                        <p class="report-note">Low ratings and honest criticism are not violations. The
                                                            review stays visible while an admin checks it, and the author is not told who
                                                            reported it.</p>
                                                        <button type="submit" class="btn btn-appt-primary btn-sm">Submit
                                                            report</button>
                                                    </form>
                                                </details>
                                                <details class="provider-reply-details">
                                                    <summary>Reply to this review</summary>
                                                    <form method="post" action="/providers/reviews/${review.id()}/reply">
                                                        <label for="reply-bill">Your public reply</label>
                                                        <textarea id="reply-bill" name="reply" rows="3" maxlength="1000" required
                                                            placeholder="Write a respectful reply about the service."></textarea>
                                                        <p class="profile-helper">Replies are public. You can reply once and cannot edit it
                                                            later. Do not include private customer details.</p>
                                                        <button type="submit" class="btn btn-appt-primary">Submit reply</button>
                                                    </form>
                                                </details>
                                        </#if>
                                        
                                    </article>
                                </#list>
                            </#if>
                        </#if>
                    </section>
                </main>
            </#if>

            <footer>
                <p class="mb-0">© 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p>
            </footer>
        </div>
    </body>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        const reportReason = document.getElementById("report-dash-bill-t-review-reason");
        const details= document.getElementById("report-dash-bill-t-review-details");
        function detailsRequired() {
            details.required = (reportReason.value === "OTHER");
        }
        reportReason.addEventListener("change", detailsRequired);
        detailsRequired();
    </script>
</html>
        