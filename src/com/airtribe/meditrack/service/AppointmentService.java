package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.entity.Appointment.AppointmentStatus;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.SlotAlreadyBookedException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AppointmentService {

    private final DataStore<Appointment> store = new DataStore<>();

    public Appointment createAppointment(Patient patient, Doctor doctor, LocalDateTime dateTime)
        throws SlotAlreadyBookedException {
    // Check if this doctor already has an appointment at this exact time
    boolean conflict = store.getAll().stream()
            .anyMatch(a -> a.getDoctor().getId() == doctor.getId()
                    && a.getDateTime().equals(dateTime)
                    && a.getStatus() != AppointmentStatus.CANCELLED);

    if (conflict) {
        throw new SlotAlreadyBookedException(
                "Doctor " + doctor.getName() + " already has an appointment at " + dateTime);
    }

    int id = IdGenerator.getInstance().nextAppointmentId();
    Appointment a = new Appointment(id, patient, doctor, dateTime, AppointmentStatus.CONFIRMED);
    store.add(id, a);
    // auto-save on creation
    saveToCSV();
    return a;
}

    private Appointment createAppointmentWithId(int id, Patient patient, Doctor doctor,
                                                LocalDateTime dateTime, AppointmentStatus status) {
        Appointment a = new Appointment(id, patient, doctor, dateTime, status);
        store.add(id, a);
        return a;
    }

    public List<Appointment> getAll() {
        return store.getAll().stream().collect(Collectors.toList());
    }

    public Appointment getById(int id) throws AppointmentNotFoundException {
        Appointment a = store.get(id);
        if (a == null) {
            throw new AppointmentNotFoundException("Appointment with id " + id + " not found");
        }
        return a;
    }

    public void cancelAppointment(int id) throws AppointmentNotFoundException {
        Appointment a = getById(id);
        a.setStatus(AppointmentStatus.CANCELLED);
        // auto-save on status change
        saveToCSV();
    }

    public Bill generateBillForAppointment(int appointmentId) throws AppointmentNotFoundException {
        Appointment a = getById(appointmentId);
        double base = a.getDoctor().getConsultationFee();
        Bill bill = new Bill(IdGenerator.getInstance().nextBillId(), a, base);
        return bill.generateBill();
    }

    // Analytics: appointments per doctor using streams
    public Map<Integer, Long> appointmentCountPerDoctor() {
        return store.getAll().stream()
                .collect(Collectors.groupingBy(a -> a.getDoctor().getId(), Collectors.counting()));
    }

    // --- CSV Persistence ---
    public void saveToCSV() {
        List<String> lines = new ArrayList<>();
        // id,patientId,doctorId,dateTime,status
        for (Appointment a : store.getAll()) {
            String line = a.getId() + "," +
                    a.getPatient().getId() + "," +
                    a.getDoctor().getId() + "," +
                    DateUtil.format(a.getDateTime()) + "," +
                    a.getStatus().name();
            lines.add(line);
        }
        CSVUtil.write(Constants.APPOINTMENT_CSV, lines);
    }

    public void loadFromCSV(PatientService patientService, DoctorService doctorService) {
        List<String[]> rows = CSVUtil.read(Constants.APPOINTMENT_CSV);
        for (String[] cols : rows) {
            if (cols.length < 5) continue;
            try {
                int id = Integer.parseInt(cols[0]);
                int patientId = Integer.parseInt(cols[1]);
                int doctorId = Integer.parseInt(cols[2]);
                LocalDateTime dt = DateUtil.parse(cols[3]);
                AppointmentStatus status = AppointmentStatus.valueOf(cols[4]);

                Patient p = patientService.getById(patientId);
                Doctor d = doctorService.getById(doctorId);
                if (p == null || d == null) {
                    System.err.println("Skipping appointment " + id + " due to missing patient/doctor.");
                    continue;
                }
                createAppointmentWithId(id, p, d, dt, status);
            } catch (Exception e) {
                System.err.println("Skipping invalid appointment row: " + e.getMessage());
            }
        }
    }
    public int getMaxAppointmentId() {
    return store.keys().stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
}
}