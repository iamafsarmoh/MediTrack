package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.util.IdGenerator;

public class Bill extends MedicalEntity implements Payable {

    private Appointment appointment;
    private double baseAmount;
    private double taxAmount;
    private double totalAmount;

    public Bill(int id, Appointment appointment, double baseAmount) {
        super(id);
        this.appointment = appointment;
        this.baseAmount = baseAmount;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public Bill generateBill() {
        this.taxAmount = baseAmount * Constants.TAX_RATE;
        this.totalAmount = baseAmount + taxAmount;
        return this;
    }

    public BillSummary toSummary() {
        return new BillSummary(
                IdGenerator.getInstance().nextBillId(),
                appointment.getId(),
                totalAmount
        );
    }

    @Override
    public String toString() {
        return "Bill{" +
                "id=" + getId() +
                ", appointmentId=" + appointment.getId() +
                ", base=" + baseAmount +
                ", tax=" + taxAmount +
                ", total=" + totalAmount +
                '}';
    }
}