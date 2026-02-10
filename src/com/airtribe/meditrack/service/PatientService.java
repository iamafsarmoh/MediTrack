package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PatientService implements Searchable<Patient> {

    private final DataStore<Patient> store = new DataStore<>();

    public Patient createPatient(String name, int age, String contact) throws InvalidDataException {
        int id = IdGenerator.getInstance().nextPersonId();
        Patient p = new Patient(id, name, age, contact);
        store.add(id, p);
        // auto-save on creation
        saveToCSV();
        return p;
    }

    // For loading from CSV with known id (no new ID)
    private Patient createPatientWithId(int id, String name, int age, String contact) throws InvalidDataException {
        Patient p = new Patient(id, name, age, contact);
        store.add(id, p);
        return p;
    }

    public Patient getById(int id) {
        return store.get(id);
    }

    public boolean deleteById(int id) {
        boolean removed = store.remove(id) != null;
        if (removed) {
            saveToCSV();
        }
        return removed;
    }

    public List<Patient> getAll() {
        return store.getAll().stream().collect(Collectors.toList());
    }

    // Overloaded search
    public Patient searchPatient(int id) {
        return store.get(id);
    }

    public List<Patient> searchPatient(String name) {
        return searchByName(name);
    }

    public List<Patient> searchPatientByAge(int age) {
        return store.getAll().stream()
                .filter(p -> p.getAge() == age)
                .collect(Collectors.toList());
    }

    @Override
    public List<Patient> searchByName(String name) {
        String lower = name.toLowerCase();
        return store.getAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    // --- CSV Persistence ---
    public void saveToCSV() {
        List<String> lines = new ArrayList<>();
        // id,name,age,contact
        for (Patient p : store.getAll()) {
            String line = p.getId() + "," +
                    escape(p.getName()) + "," +
                    p.getAge() + "," +
                    escape(p.getContactNumber());
            lines.add(line);
        }
        CSVUtil.write(Constants.PATIENT_CSV, lines);
    }

    public void loadFromCSV() {
        List<String[]> rows = CSVUtil.read(Constants.PATIENT_CSV);
        for (String[] cols : rows) {
            if (cols.length < 4) continue;
            try {
                int id = Integer.parseInt(cols[0]);
                String name = unescape(cols[1]);
                int age = Integer.parseInt(cols[2]);
                String contact = unescape(cols[3]);
                createPatientWithId(id, name, age, contact);
            } catch (Exception e) {
                System.err.println("Skipping invalid patient row: " + e.getMessage());
            }
        }
    }
    public int getMaxPatientId() {
    return store.keys().stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
}

    private String escape(String v) {
        return v.replace(",", " "); // simple escape
    }

    private String unescape(String v) {
        return v;
    }
}