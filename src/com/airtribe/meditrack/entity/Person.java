package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

public abstract class Person extends MedicalEntity {

    private String name;
    private int age;

    public Person(int id, String name, int age) throws InvalidDataException {
        super(id);
        setName(name);
        setAge(age);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidDataException {
        Validator.validateNonEmpty(name, "Name");
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidDataException {
        Validator.validatePositive(age, "Age");
        this.age = age;
    }

    @Override
    public Person clone() throws CloneNotSupportedException {
        return (Person) super.clone(); // fields are primitive / String (immutable)
    }

    @Override
    public String toString() {
        return "Person{" + "id=" + getId() + ", name='" + name + "', age=" + age + "}";
    }
}