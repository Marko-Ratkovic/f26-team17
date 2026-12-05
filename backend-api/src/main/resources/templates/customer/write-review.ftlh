<#assign pageTitle = "Write a Review - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
        <main>
            <section class="section">
                <div class="container">
                    <div class="review-header">
                        <h1 class="review-title"><#if editing>Your Review<#else>Write a Review</#if></h1>
                        <div class="review-subtitle">${title} &middot; ${when}</div>
                    </div>
                    <a href="/customers/appointments" class="btn btn-appt-secondary">&larr; Back to My Appointments</a>
                </div>
            </section>

            <section class="section">
                <div class="container" style="max-width: 760px;">
                    <#if error??>
                        <div class="form-error" role="alert">${error}</div>
                    </#if>

                    <#if !canWrite>
                        <div class="review-form-card">
                            <p class="profile-helper">${lockedReason}</p>
                            <#if editing>
                                <h3 class="filter-title">Your Review</h3>
                                <p class="provider-rating">&#9733; ${formRating} / 5</p>
                                <p>${formComment}</p>
                                <#if reply??>
                                    <h3 class="filter-title mt-3">${providerName}&rsquo;s reply</h3>
                                    <p>${reply}</p>
                                </#if>
                            </#if>
                        </div>
                    <#else>
                        <form class="review-form-card" method="post" action="/customers/appointments/${appointmentId?c}/review">
                            <fieldset class="star-rating">
                                <legend>Your rating</legend>
                                <div class="star-rating-options">
                                    <#list 1..5 as star>
                                        <input type="radio" id="rating-${star?c}" name="rating" value="${star?c}"<#if formRating == star?c> checked</#if><#if star == 1> required</#if>><label for="rating-${star?c}" title="${star?c} star<#if star != 1>s</#if>">&#9733;<span class="visually-hidden">${star?c} star<#if star != 1>s</#if></span></label>
                                    </#list>
                                </div>
                            </fieldset>

                            <label for="review-comment" class="review-form-label">Your review</label>
                            <textarea id="review-comment" name="comment" rows="5" maxlength="1000" required placeholder="What went well, and what could be better?">${formComment}</textarea>
                            <p class="profile-helper">Up to 1,000 characters. Describe the service, and don&rsquo;t include phone numbers or other personal details.</p>

                            <ul class="review-form-rules">
                                <li>Your review is published right away on ${providerName}&rsquo;s reviews page.</li>
                                <li>You can edit it until ${providerName} replies. After that, it is locked.</li>
                                <#if !editing>
                                    <li>You have until ${writeUntil} (30 days after the appointment) to write it.</li>
                                </#if>
                            </ul>

                            <div class="d-flex flex-wrap gap-2">
                                <button type="submit" class="btn btn-appt-primary"><#if editing>Save Changes<#else>Publish Review</#if></button>
                                <a href="/customers/appointments" class="btn btn-appt-secondary">Cancel</a>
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
