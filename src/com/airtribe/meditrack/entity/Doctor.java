package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person {

    public enum Specialization {
        GENERAL, CARDIOLOGIST, DERMATOLOGIST, PEDIATRICIAN, NEUROLOGIST
    }

    private Specialization specialization;
    private double consultationFee;

    public Doctor(int id, String name, int age, Specialization specialization, double fee)
            throws InvalidDataException {
        super(id, name, age);
        setSpecialization(specialization);
        setConsultationFee(fee);
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) throws InvalidDataException {
        Validator.validateNonNegative(consultationFee, "Consultation fee");
        this.consultationFee = consultationFee;
    }

    @Override
    public Doctor clone() throws CloneNotSupportedException {
        return (Doctor) super.clone();
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", age=" + getAge() +
                ", specialization=" + specialization +
                ", fee=" + consultationFee +
                '}';
    }
}