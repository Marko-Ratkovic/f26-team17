# GlowUp - Book beauty & grooming pros you can trust.
## Title
> GlowUp

## Team Members
> Marko Ratkovic

> Alisena Nasirali

> Hana Lenh


## Description
GlowUp is a software that connects customers who needs theirs hairs, nails or makeup services with professional nail technicians, barbers, and makeup artists.

## App Functions
1. Customer:
    1. **Create/modify customer profile** - Register and manage a personal
       profile with contact info and beauty/grooming preferences
       (allergy and sensitivity notes, saved providers).
    2. **View available services** - Browse nail technicians, barbers, and makeup
       artists by category, city, day and time of day, and rating; sort by top rated, most reviewed, or newest
    3. **Request an appointment** - Choose an approved service and available
       time slot, submit a booking request for provider confirmation, and view
       appointment history. Payment processing is out of scope for this project.
    4. **Write reviews for completed appointments** - Submit one review per
       completed appointment; reviews publish immediately, and users can report
       reviews or provider replies that violate community guidelines.
   5. **Reschedule an appointment** - Request a new time for a confirmed appointment; the provider accepts or declines. Confirmations and changes are sent by email.
2. Provider (Nail technicians, barbers, makeup artist):
    1. **Create/modify provider profile** - Register as a provider and showcase certifications, experience, address, and weekly availability.
    2. **Manage services** - Submit accurate service details, images, pricing, and duration for admin review; new listings appear to customers only after approval; also provider can archive/active a service.
    3. **Manage customer's booking** -  Manage customer's booking slot (confirm, decline requested or cancel confirmed appointment), include view customer's information with confirmed appointments.
    4. **Reply and report review** - Respond professionally to customer feedback; public review can also be reported with reason for policy violations.
3. SysAdmin: (the user with the admin role if applicable):
    1. **Manage user access** - Approve, suspend, or reinstate customer and provider accounts, and maintain an audit log of access-related actions.
    2. **Review service listings** - Review new provider listings before publication, approve compliant listings, or request specific changes; reject prohibited listings and record decisions.
    3. **Moderate reported content** - Review reports on customer reviews and
       provider replies, keep compliant content visible, hide policy-violating
       content, and record moderation decisions.
    4. **View usage statistics** - Monitor appointment activity, provider activity, service-review volume, and user growth while tracking admin actions and audit records for reporting and accountability.

## Tech Stack

| Area | Technology |
|------|------------|
| Language | Java 25 |
| Framework | Spring Boot (Web, Data JPA, Validation) |
| Database | PostgreSQL on [Neon](https:/neon.com) |
| Build | Maven |

Generate a starter project at [start.spring.io](https://start.spring.io) with : **Spring Web, Spring Data JPA, Validation, PostgreSQL Driver**.

## Architecture

The app uses four layers. Each layer talks only to the one below it. 

```
Browser -- UiController -- FreeMarker templates (HTML)
                  |
JSON client -- Controller
                  |
               Service
                  |
             Repository (JPA)
                  |
        Entity / PostgreSQL (Neon)
```

### Project Structure

```
src/main/java/com/csc340/glowup
    config
    controller
    dto
    entity
    enums
    mvc/
        AppController.java
        BookingFormSupport.java
        CustomerAccountUiController.java
        CustomerAppointmentUiController.java
        CustomerProviderReviewsUiController.java
        CustomerReviewUiController.java
        CustomerUiController.java
        ProviderUiController.java
        UiExceptionHandler.java
        UiSession.java
    repository
    service
    GlowupApplication.java
src/main/resources/
    application.properties
    templates/                 
        customer
        provider
        public
        shared
        about.ftlh
    static
        images
        login.css
        policies.css
        register.css
        styles.css
      
```
