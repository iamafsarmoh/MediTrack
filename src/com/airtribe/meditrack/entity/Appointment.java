package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;

public class Appointment extends MedicalEntity implements Cloneable {

    public enum AppointmentStatus {
        PENDING, CONFIRMED, CANCELLED
    }

    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;
    private AppointmentStatus status;

    public Appointment(int id, Patient patient, Doctor doctor,
                       LocalDateTime dateTime, AppointmentStatus status) {
        super(id);
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
        this.status = status;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    @Override
    public Appointment clone() throws CloneNotSupportedException {
        Appointment cloned = (Appointment) super.clone();
        // deep copy patient and doctor
        cloned.patient = patient.clone();
        cloned.doctor = doctor.clone();
        // LocalDateTime is immutable, safe to reuse
        return cloned;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + getId() +
                ", patient=" + patient.getName() +
                ", doctor=" + doctor.getName() +
                ", dateTime=" + dateTime +
                ", status=" + status +
                '}';
    }
}