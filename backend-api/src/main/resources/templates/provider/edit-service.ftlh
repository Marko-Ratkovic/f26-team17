<#assign pageTitle="Edit Service - GlowUp">
    <#include "/shared/head.ftlh">
        <#include "/shared/nav.ftlh">
            <section class="section">
                <div class="container" style="max-width: 700px;">
                    <div class="card rounded-4">
                        <div class="card-content">
                            <div class="card-title text-center align-items-center gap-2 mt-4">
                                <h1 class="h2">Edit service</h1>
                                <p class="text-secondary sm ">Submit a service listing for review before it appears to customers.</p>

                            </div>
                            <form class="provider-form" method="post" action="/providers/services/${service.id()}/edit" enctype="multipart/form-data">
                                <div class="alert alert-info" role="note">
                                    Edit listing keep the old version stay visible to customers and new version will replace after an admin approves them. Check your service
                                    details against the <a href="../policies/terms.html">GlowUp terms</a> before submitting.
                                </div>
                                <#if service.imagePath()?has_content>
                                    <img src="/images/services/${service.imagePath()}" alt="${service.name()}" style="width:120px;height:120px; border-radius: 5px;">
                                    <#else>
                                    <img src="/images/services/service-placeholder.svg" alt="${service.name()}" style="width:120px;height:120px; border-radius: 5px;">
                                </#if>
                                <div class="mb-3">
                                    <label for="svImg" class="form-label fw-bold">Upload service image</label>
                                    <input class="form-control" type="file" id="svImg" name="imageFile" accept="image/png,image/jpeg,image/webp">
                                    <small class="form-help">Use an image you have permission to publish. The live backend should enforce file type and size limits.</small>
                                </div>
                                <div class="mb-3">
                                    <label for="svName" class="form-label fw-bold">Service name</label>
                                    <input type="text" class="form-control" id="svName" name="name"
                                        value="${service.name()}" maxlength="80" required>
                                </div>
                                <div class="mb-3">
                                    <label for="svCategory" class="form-label fw-bold">Service category</label>
                                    <#assign current = (service.category()?string)!''>
                                    <select class="form-select" id="svCategory" name="category" required>
                                        <option value="">Select a category</option>
                                        <option value="HAIR_STYLING" <#if current="Hair Styling"> selected </#if> >Hair Styling</option>
                                        <option value="NAIL_CARE" <#if current="Nail Care"> selected </#if>>Nail Care</option>
                                        <option value="MAKEUP_ARTISTRY" <#if current="Makeup Artistry"> selected </#if>>Makeup Artistry</option>
                                        <option value="SKINCARE" <#if current="Skincare"> selected </#if>>Skincare</option>
                                        <option value="BROWS_AND_LASHES" <#if current="Brows & Lashes"> selected </#if>>Brows &amp; Lashes</option>
                                        <option value="HAIR_REMOVAL" <#if current="Hair Removal & Body Grooming"> selected </#if>>Hair Removal &amp; Body Grooming</option>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label for="svDescript" class="form-label fw-bold">Description</label>
                                    <textarea class="form-control" id="svDescript" name="description" rows="3"
                                        maxlength="1000" required>${service.description()}</textarea>
                                </div>
                                <div class="mb-3">
                                    <label for="svDuration" class="form-label fw-bold">Duration (minutes)</label>
                                    <input type="number" class="form-control" id="svDuration" name="durationMin"
                                        value="${service.durationMin()}" min="5" max="480" required>
                                </div>
                                <div class="mb-3">
                                    <label for="svPrice" class="form-label fw-bold">Price (USD)</label>
                                    <input type="number" class="form-control" id="svPrice" name="price"
                                        value="${service.price()}" min="1" step="1" required>
                                    <small class="form-help">Whole dollars. Shown to customers; no payment is taken in the app.</small>
                                </div>
                                <div class="d-flex justify-content-end align-items-center gap-2 mt-4">
                                    <button type="submit" class="btn btn-dark">Submit for review</button>
                                    <a href="/providers/manage-services" class="btn btn-outline-secondary">Cancel</a>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </section>
        <!--Footer-->
        <footer>
            <p class="mb-0">© 2026 GlowUp. All rights reserved. Connecting customers with beauty professionals.
            </p>
        </footer>
    </div>

</body>

</html>