<#assign pageTitle = "Provider Reviews - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">

        <#-- the report form; the same form is used for a review and for a reply -->
        <#macro reportForm reviewId target label>
            <details class="report-details">
                <summary>Report ${label}</summary>
                <form method="post" action="/customers/providers/${providerId?c}/reviews/${reviewId?c}/report">
                    <input type="hidden" name="target" value="${target}">
                    <label for="report-${reviewId?c}-${target}-reason">Why are you reporting this ${label}?</label>
                    <select id="report-${reviewId?c}-${target}-reason" name="reason" required>
                        <option value="" selected disabled>Choose a Reason</option>
                        <#list reasonOptions as option>
                            <option value="${option.value}">${option.label}</option>
                        </#list>
                    </select>
                    <label for="report-${reviewId?c}-${target}-details">Details <span class="report-optional">(optional)</span></label>
                    <textarea id="report-${reviewId?c}-${target}-details" name="details" rows="2" maxlength="500" placeholder="What breaks the community guidelines?"></textarea>
                    <p class="report-note">Low ratings and honest criticism are not violations. The ${label} stays visible while a moderator checks it, and the author is not told who reported it.</p>
                    <button type="submit" class="btn btn-appt-primary btn-sm">Submit Report</button>
                </form>
            </details>
        </#macro>

        <main>
            <section class="section">
                <div class="container">
                    <div class="review-header">
                        <h1 class="review-title">Reviews for ${providerName}</h1>
                        <div class="review-subtitle">Reviews from completed appointments</div>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="/customers/browse-services" class="btn btn-appt-secondary">&larr; Back to Browse Services &amp; Providers</a>
                        <a href="/customers/book/${providerId?c}" class="btn btn-appt-primary">Book Appointment</a>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container">
                    <#if success??>
                        <div class="form-success" role="status">${success}</div>
                    </#if>
                    <#if error??>
                        <div class="form-error" role="alert">${error}</div>
                    </#if>

                    <div class="review-summary-card">
                        <div class="review-summary-score">
                            <#if averageText??>
                                <strong>${averageText}</strong>
                                <span>out of 5</span>
                            <#else>
                                <strong>&ndash;</strong>
                                <span>No rating yet</span>
                            </#if>
                            <span>${reviewCount} review<#if reviewCount != 1>s</#if></span>
                        </div>
                        <dl class="review-breakdown" aria-label="Reviews by star rating">
                            <#list breakdown as row>
                                <div class="review-breakdown-row"><dt>${row.label}</dt><dd><span class="review-bar"><span style="width: ${row.percent?c}%;"></span></span><span>${row.count}</span></dd></div>
                            </#list>
                        </dl>
                    </div>
                    <p class="profile-helper mt-2">Only reviews from completed appointments are shown. Hidden reviews are not shown and do not count toward the rating.</p>
                </div>
            </section>

            <section class="section">
                <div class="container">
                    <div class="filter-card">
                        <h3 class="filter-title">Filter reviews</h3>
                        <form method="get" action="/customers/providers/${providerId?c}/reviews" class="grid grid-4">
                            <div>
                                <label for="stars-filter">Rating</label>
                                <select id="stars-filter" name="stars">
                                    <option value="">All Ratings</option>
                                    <#list [5, 4, 3, 2, 1] as star>
                                        <option value="${star?c}"<#if selectedStars == star?c> selected</#if>>${star?c} star<#if star != 1>s</#if></option>
                                    </#list>
                                </select>
                            </div>
                            <div>
                                <label for="review-sort">Sort By</label>
                                <select id="review-sort" name="sort">
                                    <option value="NEWEST"<#if selectedSort == "NEWEST"> selected</#if>>Newest</option>
                                    <option value="HIGHEST"<#if selectedSort == "HIGHEST"> selected</#if>>Highest rated</option>
                                    <option value="LOWEST"<#if selectedSort == "LOWEST"> selected</#if>>Lowest rated</option>
                                </select>
                            </div>
                            <div class="filter-btn-wrap">
                                <button type="submit" class="btn filter-apply-btn">Apply</button>
                                <a href="/customers/providers/${providerId?c}/reviews" class="btn profile-edit-btn">Clear</a>
                            </div>
                        </form>
                    </div>
                </div>
            </section>

            <section class="section">
                <div class="container">
                    <p class="profile-helper mb-3">Showing ${shownCount} of ${reviewCount} review<#if reviewCount != 1>s</#if></p>
                    <#if reviews?size == 0>
                        <p class="profile-helper">No reviews match. Try a different rating.</p>
                    </#if>

                    <#list reviews as r>
                        <article class="provider-review-card">
                            <div class="provider-review-heading">
                                <div>
                                    <h3>${r.name} <#if r.own><span class="review-own-tag">Your Review</span></#if></h3>
                                    <p>${r.service} &middot; ${r.rating}/5 stars &middot; Completed Appointment</p>
                                </div>
                                <span>${r.when}</span>
                            </div>
                            <blockquote>&ldquo;${r.comment}&rdquo;</blockquote>

                            <#if r.own>
                                <a href="/customers/appointments/${r.appointmentId?c}/review" class="btn btn-sm btn-outline-secondary review-own-link">View Your Review</a>
                            <#else>
                                <@reportForm reviewId=r.id target="REVIEW" label="review"/>
                            </#if>

                            <#if r.reply??>
                                <div class="provider-published-reply">
                                    <strong>Reply from ${providerName}</strong>
                                    <p>${r.reply}</p>
                                    <@reportForm reviewId=r.id target="REPLY" label="reply"/>
                                </div>
                            </#if>
                        </article>
                    </#list>
                </div>
            </section>
        </main>

        <footer><p class="mb-0">&copy; 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.</p></footer>
    </div>
</body>

</html>
