package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final IdGenerator INSTANCE = new IdGenerator();

    private final AtomicInteger personId = new AtomicInteger(1000);
    private final AtomicInteger appointmentId = new AtomicInteger(2000);
    private final AtomicInteger billId = new AtomicInteger(3000);

    private IdGenerator() {}

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public int nextPersonId() {
        return personId.incrementAndGet();
    }

    public int nextAppointmentId() {
        return appointmentId.incrementAndGet();
    }

    public int nextBillId() {
        return billId.incrementAndGet();
    }

     public void setPersonIdCounter(int currentMaxPersonId) {
        personId.set(currentMaxPersonId);
    }

    public void setAppointmentIdCounter(int currentMaxAppointmentId) {
        appointmentId.set(currentMaxAppointmentId);
    }

    public void setBillIdCounter(int currentMaxBillId) {
        billId.set(currentMaxBillId);
    }
}