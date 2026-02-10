package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Doctor.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DoctorService implements Searchable<Doctor> {

    private final DataStore<Doctor> store = new DataStore<>();

    public Doctor createDoctor(String name, int age, Specialization spec, double fee)
            throws InvalidDataException {
        int id = IdGenerator.getInstance().nextPersonId();
        Doctor d = new Doctor(id, name, age, spec, fee);
        store.add(id, d);
        // auto-save on creation
        saveToCSV();
        return d;
    }

    private Doctor createDoctorWithId(int id, String name, int age,
                                      Specialization spec, double fee) throws InvalidDataException {
        Doctor d = new Doctor(id, name, age, spec, fee);
        store.add(id, d);
        return d;
    }

    public Doctor getById(int id) {
        return store.get(id);
    }

    public List<Doctor> getAll() {
        return store.getAll().stream().collect(Collectors.toList());
    }

    public boolean deleteById(int id) {
        boolean removed = store.remove(id) != null;
        if (removed) {
            saveToCSV();
        }
        return removed;
    }

    @Override
    public List<Doctor> searchByName(String name) {
        String lower = name.toLowerCase();
        return store.getAll().stream()
                .filter(d -> d.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Doctor> searchBySpecialization(Specialization spec) {
        return store.getAll().stream()
                .filter(d -> d.getSpecialization() == spec)
                .collect(Collectors.toList());
    }

    public double averageConsultationFee() {
        return store.getAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0.0);
    }

    // --- CSV Persistence ---
    public void saveToCSV() {
        List<String> lines = new ArrayList<>();
        // id,name,age,specialization,fee
        for (Doctor d : store.getAll()) {
            String line = d.getId() + "," +
                    escape(d.getName()) + "," +
                    d.getAge() + "," +
                    d.getSpecialization().name() + "," +
                    d.getConsultationFee();
            lines.add(line);
        }
        CSVUtil.write(Constants.DOCTOR_CSV, lines);
    }

    public void loadFromCSV() {
        List<String[]> rows = CSVUtil.read(Constants.DOCTOR_CSV);
        for (String[] cols : rows) {
            if (cols.length < 5) continue;
            try {
                int id = Integer.parseInt(cols[0]);
                String name = unescape(cols[1]);
                int age = Integer.parseInt(cols[2]);
                Specialization spec = Specialization.valueOf(cols[3]);
                double fee = Double.parseDouble(cols[4]);
                createDoctorWithId(id, name, age, spec, fee);
            } catch (Exception e) {
                System.err.println("Skipping invalid doctor row: " + e.getMessage());
            }
        }
    }

    public int getMaxDoctorId() {
    return store.keys().stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
}

    private String escape(String v) {
        return v.replace(",", " ");
    }

    private String unescape(String v) {
        return v;
    }
}