package com.airtribe.meditrack.entity;

public abstract class MedicalEntity implements Cloneable {
    private int id;

    public MedicalEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    protected void setId(int id) { // protected: allow subclasses to adjust if needed
        this.id = id;
    }

    @Override
    public MedicalEntity clone() throws CloneNotSupportedException {
        return (MedicalEntity) super.clone();
    }

    @Override
    public String toString() {
        return "id=" + id;
    }
}