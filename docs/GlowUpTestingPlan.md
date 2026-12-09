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

#### 5. Provider: US-5 — Create and update profile
1. Provider P1 creates a profile with credentials.
2. P1 updates their profile to add personal or business information and availability.
3. P1's profile has **PENDING** status and have to wait until admin **APPROVED** then they can manage services, bookings, and reviews.
4. P1 logs out.

#### 6. Provider: US-6 — Manage services
1. Provider P1 logs in and P1's account status is **ACTIVE**.
2. P1 navigates to My Services page.
3. P1 creates a new service or update existing service S1 with service's details (picture, name, category, description, duration and price).
4. P1 submit and wait for admin review the service before it can be listed public. 

#### 7. Provider: US-7 — Manage appointments
1. Provider P1 logs in and P1's account status is **ACTIVE**.
2. P1 navigates to My Appoinments page.
3. P1 confirm or decline (with a reason) for requested appointment, or cancel (with a reason) for confirmed appoinments.

#### 8. Provider: US-8 — Reply to reviews
1. P1 logs in and opens the Reviews page.
2. P1 selects review R1 and replies once. The reply cannot be edited.

## CROSS-CUTTING TEST SCENARIOS (Non-Functional Requirements)

### Performance Requirements

**Scenario P1: Discover page response time < 2 seconds**
- **Setup:** Server under typical load
- **Steps:**
  1. Measure response time for "Browse" page load with 5 active providers, 10+ services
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
