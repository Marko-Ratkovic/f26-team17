**Project Name:** GlowUp \
**Version:** 1.0 \
**Date:** 2026-12-2 \  
**Purpose:** Requirements test plan for the GlowUp application

## Actors
- Provider P: Nail Technicians, Barbers, or Makeup Artists.
- Customer C: User seeking hair, nail or makeup services
- Service S: Service offered by a Provider

## Use Cases
#### 1. Customer: US‑CUST‑001 — Register & manage profile
1. Customer C1 logs in for the first time and creates a profile.
2. C1 edits their profile to add preferences.
3. C1 exits.

#### 2. 
1.
2. 

#### 6. Provider: US-5 — Create and update profile
1. Provider P1 creates a profile with credentials.
2. P1 updates their profile to add personal or business information and availability.
3. P1's profile has **PENDING** status and have to wait until admin **APPROVED** then they can manage services, bookings, and reviews.
4. P1 logs out.

#### 7. Provider: US-6 — Manage services
1. Provider P1 logs in and P1's account status is **ACTIVE**.
2. P1 navigates to My Services page.
3. P1 creates a new service or update existing service S1 with service's details (picture, name, category, description, duration and price).
4. P1 submit and wait for admin review the service before it can be listed public. 

#### 8. Provider: US-7 — Manage appointments
1. Provider P1 logs in and P1's account status is **ACTIVE**.
2. P1 navigates to My Appoinments page.
3. P1 confirm or decline (with a reason) for requested appointment, or cancel (with a reason) for confirmed appoinments.

#### 8. Provider: US-8 — Reply to reviews
1. Provider P1 logs in and P1's account status is **ACTIVE**.
2. P1 navigates to reviews page.
3. P1 selects review R1 and responds to it.

## CROSS-CUTTING TEST SCENARIOS (Non-Functional Requirements)

### Performance Requirements

**Scenario P1: Discover page response time < 1.5 seconds**
- **Setup:** Server under typical load
- **Steps:**
  1. Measure response time for "Browse" page load with 5 active providers, 10+ services
  2. Repeat 10 times
- **Expected Outcome:** 95% of requests ≤ 1.5 seconds

**Scenario P2:**
- **Setup:** 
- **Steps:**
  1. x
  2. y
- **Expected Outcome:** 

### Security & Privacy Requirements

**Scenario S1:**
- **Setup:** 
- **Steps:**
  1. x
  2. y
- **Expected Outcome:** 

**Scenario S2:**
- **Setup:** 
- **Steps:**
  1. x
  2. y
- **Expected Outcome:**

### Usability Requirements

**Scenario U1:**
- **Setup:** 
- **Steps:**
  1. x
  2. y
- **Expected Outcome:** 

**Scenario U2:**
- **Setup:** 
- **Steps:**
  1. x
  2. y
- **Expected Outcome:** 