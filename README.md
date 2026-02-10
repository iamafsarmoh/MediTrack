# MediTrack — Clinic & Appointment Management System

MediTrack is a modular, console-based Clinic & Appointment Management System built using **Core Java**.  
It demonstrates object-oriented design, collections, exceptions, file I/O (CSV), basic AI-like logic, and Java 8 streams.

---

## Table of Contents

1. [Features](#features)  
2. [Tech Stack & Concepts](#tech-stack--concepts)  
3. [Project Structure](#project-structure)  
4. [Setup & Running](#setup--running)  
    - [Compile](#compile)  
    - [Run without CSV load](#run-without-csv-load)  
    - [Run with `--loadData` (CSV persistence)](#run-with--loaddata-csv-persistence)  
4. [Usage Guide](#usage-guide)  
    - [Menu Options](#menu-options)  
    - [Sample Runs](#sample-runs)  
5. [Data Persistence (CSV)](#data-persistence-csv)  
6. [AI Feature: Doctor Recommendation](#ai-feature-doctor-recommendation)  
7. [Streams & Analytics](#streams--analytics)  
8. [Testing](#testing)  
9. [Documentation](#documentation)  

---

## Features

- **Patients & Doctors**
  - Add, view, search, and list all patients
  - Add, view, search, and list all doctors
  - Specializations handled via Enum

- **Appointments**
  - Create, view, and cancel appointments
  - Appointment status via Enum: `PENDING`, `CONFIRMED`, `CANCELLED`
  - Prevent double-booking: same doctor cannot have another appointment at the same date-time
  - Appointments stored and loaded via CSV

- **Billing**
  - Generate bill for an appointment (`Bill` class)
  - Apply configurable tax rate from `Constants`
  - Immutable `BillSummary` object

- **Persistence (CSV)**
  - Patients, Doctors, Appointments saved to CSV files:
    - `patients.csv`
    - `doctors.csv`
    - `appointments.csv`
  - Uses `try-with-resources` and `String.split(",")`
  - New objects automatically saved on creation/cancellation
  - Data loaded at startup when using `--loadData` argument

- **AI Feature**
  - Simple rule-based doctor recommendation based on symptoms
  - Auto-suggest next appointment slots

- **Streams & Lambdas**
  - Filter doctors by specialization
  - Compute average consultation fee
  - Analytics: number of appointments per doctor

---

## Tech Stack & Concepts

- **Language**: Java 8+ (Core Java, no external libraries)
- **OOP**: encapsulation, inheritance, polymorphism, abstraction
- **Advanced OOP**:
  - `Cloneable` for deep/shallow copy (e.g., Patient, Appointment)
  - Immutable class (`BillSummary`)
  - Enums (`Specialization`, `AppointmentStatus`)
- **Collections**: `ArrayList`, `HashMap`, custom generic `DataStore<T>`
- **Exceptions**: custom exceptions (`InvalidDataException`, `AppointmentNotFoundException`, `SlotAlreadyBookedException`)
- **File I/O**: CSV read/write via `CSVUtil` with `try-with-resources`
- **Design Patterns**:
  - Singleton: `IdGenerator`
  - Strategy-like behavior in billing (extensible)
- **Java 8**:
  - Streams & lambdas for search and analytics

---

## Project Structure

```text
src/main/java/com/airtribe/meditrack/
├── Main.java
├── constants/
│   └── Constants.java
├── entity/
│   ├── MedicalEntity.java
│   ├── Person.java
│   ├── Doctor.java
│   ├── Patient.java
│   ├── Appointment.java
│   ├── Bill.java
│   └── BillSummary.java
├── service/
│   ├── DoctorService.java
│   ├── PatientService.java
│   └── AppointmentService.java
├── util/
│   ├── Validator.java
│   ├── DateUtil.java
│   ├── CSVUtil.java
│   ├── IdGenerator.java
│   ├── DataStore.java
│   └── AIHelper.java
├── exception/
│   ├── AppointmentNotFoundException.java
│   ├── InvalidDataException.java
│   └── SlotAlreadyBookedException.java
├── interface/
│   ├── Searchable.java
│   └── Payable.java
└── test/
    └── TestRunner.java

docs/
├── JVM_Report.md
├── Setup_Instructions.md
└── Design_Decisions.md