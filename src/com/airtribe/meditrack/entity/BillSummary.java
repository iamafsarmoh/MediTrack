package com.airtribe.meditrack.entity;

public final class BillSummary {

    private final int summaryId;
    private final int appointmentId;
    private final double totalAmount;

    public BillSummary(int summaryId, int appointmentId, double totalAmount) {
        this.summaryId = summaryId;
        this.appointmentId = appointmentId;
        this.totalAmount = totalAmount;
    }

    public int getSummaryId() {
        return summaryId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        return "BillSummary{" +
                "summaryId=" + summaryId +
                ", appointmentId=" + appointmentId +
                ", totalAmount=" + totalAmount +
                '}';
    }
}