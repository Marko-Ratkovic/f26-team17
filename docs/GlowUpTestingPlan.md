**Project Name:** GlowUp \
**Version:** 1.0 \
**Date:** 2026-12-2   
**Purpose:** Requirements test plan for the GlowUp application

## Actors
- Provider P: Nail Technicians, Barbers, or Makeup Artists.
- Customer C: User seeking hair, nail or makeup services.
- Admin A: Approves providers and services and moderates reported content.
- Service S: Service offered by a Provider.
- Review R: A customer's rating and comment about an eligible completed appointment.

## Use Cases

#### 1. Provider: US-5 — Create and update profile
1. Provider P1 registers with credentials, business details, address and opening hours.
2. P1 updates the profile (business information, photo, availability).
3. P1's account has **PENDING_APPROVAL** status until Admin A1 approves it. Until then P1 cannot manage services, bookings or reviews.
4. A1 approves P1; the status becomes **ACTIVE**. P1 logs out.

#### 2. Provider: US-6 — Manage services
1. P1 logs in (status **ACTIVE**) and opens the My Services page.
2. P1 creates service S1 (picture, name, category, description, duration, price) and submits it.
3. S1 stays hidden from the public until A1 approves it. A1 approves S1.
4. P1 edits S1; the edit goes back to review while the approved version stays visible.

#### 3. Customer: US-1 — Register and manage profile
1. Customer C1 registers (name, email, password, optional phone) and is logged in.
2. C1 edits contact information, then adds allergy and sensitivity notes (status KNOWN requires details).
3. C1 changes the password, logs out and logs back in with the new password.

#### 4. Customer: US-2 — Browse services and save providers
1. C1 opens Browse Services & Providers and sees P1 with S1, the provider photo, rating and price.
2. C1 filters by category, city, day, time of day, keyword and minimum rating, and sorts by newest, top rated and most reviewed.
3. C1 saves P1, finds P1 under saved providers on the profile page, then removes P1.

#### 5. Customer: US-3 — Request an appointment
1. C1 presses Book appointment on P1's card, chooses S1, and picks a future date and start time inside P1's opening hours.
2. C1 sends the request and sees it under Upcoming on My Appointments with status **REQUESTED**.

#### 6. Provider: US-7 — Manage appointments
1. P1 logs in and opens the My Appointments page.
2. P1 confirms the request, or declines it with a reason, or cancels a confirmed appointment with a reason.
3. C1 sees the new status. C1 can cancel a REQUESTED or CONFIRMED appointment.
4. C1 asks for a new time for a confirmed appointment. P1 accepts (the old appointment becomes **RESCHEDULED**) or declines (the old one stays confirmed).

#### 7. Customer: US-4 — Write and report reviews
1. After an appointment is **COMPLETED**, C1 writes a review (1 to 5 stars and a comment). It is published at once.
2. C1 edits the review until P1 replies. C1 views P1's reviews page and filters by rating.
3. C1 reports another customer's review or P1's reply, choosing a reason.

#### 8. Provider: US-8 — Reply to reviews
1. P1 logs in and opens the Reviews page.
2. P1 selects review R1 and replies once. The reply cannot be edited.

## CROSS-CUTTING TEST SCENARIOS (Non-Functional Requirements)

### Performance Requirements

**Scenario P1: Discover page response time < 2 seconds**
- **Setup:** Server under typical load
- **Steps:**
  1. Measure response time for "Browse" page load with 3 active providers, 10+ services
  2. Repeat 10 times
- **Expected Outcome:** 95% of requests ≤ 2 seconds

**Scenario P2:**
- **Setup:** Provider profile details load < 1.5 seconds
- **Steps:**
  1. Measure response time for loading a provider with 5 active services, 5+ services
  2. Repeat 10 times
- **Expected Outcome:** 95% of requests ≤ 1.5 seconds

### Security & Privacy Requirements

**Scenario S1: Passwords are stored hashed**
- **Setup:** C1 is registered.
- **Steps:**
  1. Open the user_accounts table and read C1's password column.
  2. Search every page and JSON response for the plain password.
- **Expected Outcome:** The stored value is a BCrypt hash and the plain password never appears.

**Scenario S2: Pages require the right login**
- **Setup:** C1 and P1 logged in.
- **Steps:**
  1. Logged out, open /customers/profile and /customers/appointments.
  2. As a provider, open /customers/dashboard.
  3. As C1, open another customer's appointment address (change the id).
- **Expected Outcome:** Each attempt is refused with a clear message (log in, wrong role, or appointment not found). No other customer's data is shown.

**Scenario S3: Safety notes are private**
- **Setup:** C1 has KNOWN allergy notes and a confirmed appointment with P1.
- **Steps:**
  1. Check that P1 can read the notes only for C1's confirmed appointment.
  2. Check that other providers, other customers and public pages never show them.
- **Expected Outcome:** The notes are visible only to the provider of a confirmed appointment.

**Scenario S4: User text is escaped**
- **Setup:** C1 has a completed appointment.
- **Steps:**
  1. Write a review whose comment is `<script>alert(1)</script>`.
  2. View the review on the provider's reviews page.
- **Expected Outcome:** The text is shown as plain text and no script runs.

### Usability Requirements

**Scenario U1: Clear form errors**
- **Setup:** Registration, booking and review forms.
- **Steps:**
  1. Submit each form with invalid input (mismatched passwords, past booking time, no star rating).
  2. Read the message and check the other fields.
- **Expected Outcome:** A plain-language message appears above the form, and the other typed values are kept.

**Scenario U2: Navigation and small screens**
- **Setup:** C1 logged in, browser width set to 375 px.
- **Steps:**
  1. From the Dashboard, reach Browse, My Appointments, My Profile, and write a review.
  2. Use Browse and the booking page at 375 px width.
- **Expected Outcome:** Every task takes 3 clicks or fewer, nothing scrolls sideways, and all buttons stay usable.

**Scenario U3: Basic accessibility**
- **Setup:** Browse page with provider photos.
- **Steps:**
  1. Check that every provider photo has alt text.
  2. Complete a booking using only the keyboard (Tab, Enter, arrow keys).
- **Expected Outcome:** Photos have alt text, form fields have labels, and the booking can be completed without a mouse.

**Scenario U4: Approved provider creates a new service within 3 minutes**
- **Setup:** Provider account has been approved by an admin prior to testing with a facilitator observing the process.
- **Steps:**
  1. Approved provider logs in and navigates to their service dashboard.
  2. Provider selects "Add a service" and enters service details (image, name, category, description, price, duration in minutes).
  3. Provider submit service and wait for admin's approval.
  4. Record the time taken from login to submit a new service.
- **Expected Outcome:** 
  - Time to submit a new service is ≤ 3 minutes, and the service appears on the provider's service list with status of waiting for admin review.
