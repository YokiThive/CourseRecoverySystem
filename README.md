# Course Recovery System

A Java Swing desktop application for managing student recovery plans, eligibility checks, academic performance reporting, and administrative user/student management.

This project was originally developed as coursework and is being published in a mostly original form, with a small cleanup pass to make it easier to run on another machine.

## Features

- Login flow with role-based navigation
- Forgot password flow with email integration
- Student management
- User management
- Student eligibility checking
- Course recovery plan creation and PDF generation
- Academic performance report generation and PDF export

## Tech Stack

- Java Swing
- Maven
- iText PDF
- Jakarta Mail

## Requirements

- JDK 25
- Maven

The current `pom.xml` targets Java `25`, so your local JDK should match that version.

## Run

1. Clone the repository.
2. Open the project in your IDE.
3. Let Maven download dependencies.
4. Run `CRS.java`.

You can also build from the terminal:

```powershell
mvn package
```

## Data And Resources

- Editable data files are stored under `src/main/data`
- Packaged resources are stored under `src/main/resources`

## Email Setup

Email is optional for local testing.

If you want email-related features to work, create a local `.env` file and provide SMTP credentials. I used Mailtrap sandbox which is a good option for testing.

## Note On Console Output

Some console output in the login and forgot-password flow has been intentionally kept from the original assignment workflow. This was part of demonstrating that the flow worked during coursework, so it has not been fully removed in this published version.

## Notes

- The included user accounts are fake demo accounts.
- Student data in this repository is intended for project/demo use.
- This project is published as an academic portfolio piece, so the focus is on preserving the coursework implementation while making it usable for others.
