package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;

public class Patient extends Person implements Cloneable {

    private String contactNumber;

    public Patient(int id, String name, int age, String contactNumber) throws InvalidDataException {
        super(id, name, age);
        this.contactNumber = contactNumber;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    @Override
    public Patient clone() throws CloneNotSupportedException {
        // deep copy not necessary now (no nested mutable objects), but method present
        return (Patient) super.clone();
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", age=" + getAge() +
                ", contactNumber='" + contactNumber + '\'' +
                '}';
    }
}