package com.airtribe.meditrack;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Doctor.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.SlotAlreadyBookedException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final PatientService patientService = new PatientService();
    private static final DoctorService doctorService = new DoctorService();
    private static final AppointmentService appointmentService = new AppointmentService();

    public static void main(String[] args) {
        

        loadAllData();

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = sc.nextLine();
            try {
                switch (choice) {
                    case "1":
                        createPatient(sc);
                        break;
                    case "2":
                        createDoctor(sc);
                        break;
                    case "3":
                        createAppointment(sc);
                        break;
                    case "4":
                        listAppointments();
                        break;
                    case "5":
                        cancelAppointment(sc);
                        break;
                    case "6":
                        generateBill(sc);
                        break;
                    case "7":
                        searchPatient(sc);
                        break;
                    case "8":
                        searchDoctor(sc);
                        break;
                    case "9":
                        showAnalytics();
                        break;
                    case "10":
                        showAllPatients();
                        break;
                    case "11":
                        showAllDoctors();
                        break;
                    case "12":
                        aiRecommendDoctor(sc);  // AI feature
                        break;
                    case "13":
                        saveAllData();          // save to CSV
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        sc.close();
        System.out.println("Exiting MediTrack.");
    }

    private static void printMenu() {
        System.out.println("\n--- MediTrack Menu ---");
        System.out.println("1. Add Patient");
        System.out.println("2. Add Doctor");
        System.out.println("3. Create Appointment");
        System.out.println("4. List Appointments");
        System.out.println("5. Cancel Appointment");
        System.out.println("6. Generate Bill");
        System.out.println("7. Search Patient");
        System.out.println("8. Search Doctor");
        System.out.println("9. Show Analytics (Streams)");
        System.out.println("10. Show All Patients");
        System.out.println("11. Show All Doctors");
        System.out.println("12. AI: Recommend Doctor & Suggest Slots");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }
    private static void createPatient(Scanner sc) throws InvalidDataException {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter age: ");
        int age = Integer.parseInt(sc.nextLine());
        System.out.print("Enter contact: ");
        String contact = sc.nextLine();
        Patient p = patientService.createPatient(name, age, contact);
        System.out.println("Created: " + p);
    }

    private static void createDoctor(Scanner sc) throws InvalidDataException {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter age: ");
        int age = Integer.parseInt(sc.nextLine());
        System.out.println("Choose specialization: ");
        for (Specialization s : Specialization.values()) {
            System.out.println("- " + s.name());
        }
        String specStr = sc.nextLine().toUpperCase();
        Specialization spec = Specialization.valueOf(specStr);
        System.out.print("Enter consultation fee: ");
        double fee = Double.parseDouble(sc.nextLine());

        Doctor d = doctorService.createDoctor(name, age, spec, fee);
        System.out.println("Created: " + d);
    }

    private static void createAppointment(Scanner sc) throws Exception {
    System.out.print("Enter patient id: ");
    int pid = Integer.parseInt(sc.nextLine());
    Patient p = patientService.getById(pid);
    if (p == null) {
        System.out.println("Patient not found.");
        return;
    }

    System.out.print("Enter doctor id: ");
    int did = Integer.parseInt(sc.nextLine());
    Doctor d = doctorService.getById(did);
    if (d == null) {
        System.out.println("Doctor not found.");
        return;
    }

    System.out.print("Enter date-time (yyyy-MM-dd HH:mm): ");
    String dtStr = sc.nextLine();
    LocalDateTime dt = DateUtil.parse(dtStr);

    try {
        Appointment a = appointmentService.createAppointment(p, d, dt);
        System.out.println("Created: " + a);
    } catch (SlotAlreadyBookedException e) {
        System.out.println("Cannot create appointment: " + e.getMessage());
    }
}

    private static void listAppointments() {
        List<Appointment> list = appointmentService.getAll();
        if (list.isEmpty()) {
            System.out.println("No appointments.");
        } else {
            list.forEach(System.out::println);
        }
    }

    private static void cancelAppointment(Scanner sc) throws AppointmentNotFoundException {
        System.out.print("Enter appointment id: ");
        int id = Integer.parseInt(sc.nextLine());
        appointmentService.cancelAppointment(id);
        System.out.println("Appointment cancelled.");
    }

    private static void generateBill(Scanner sc) throws AppointmentNotFoundException {
        System.out.print("Enter appointment id: ");
        int id = Integer.parseInt(sc.nextLine());
        Bill bill = appointmentService.generateBillForAppointment(id);
        System.out.println("Bill: " + bill);
        System.out.println("Summary: " + bill.toSummary());
    }

    private static void searchPatient(Scanner sc) {
        System.out.print("Search by: 1.Id  2.Name  3.Age : ");
        String c = sc.nextLine();
        switch (c) {
            case "1":
                System.out.print("Enter id: ");
                int id = Integer.parseInt(sc.nextLine());
                Patient p = patientService.searchPatient(id);
                System.out.println(p == null ? "Not found" : p);
                break;
            case "2":
                System.out.print("Enter name: ");
                String name = sc.nextLine();
                patientService.printSearchResults(patientService.searchPatient(name));
                break;
            case "3":
                System.out.print("Enter age: ");
                int age = Integer.parseInt(sc.nextLine());
                patientService.printSearchResults(patientService.searchPatientByAge(age));
                break;
            default:
                System.out.println("Invalid choice");
        }
    }

    private static void searchDoctor(Scanner sc) {
        System.out.print("Search by: 1.Name  2.Specialization : ");
        String c = sc.nextLine();
        switch (c) {
            case "1":
                System.out.print("Enter name: ");
                String name = sc.nextLine();
                doctorService.printSearchResults(doctorService.searchByName(name));
                break;
            case "2":
                System.out.println("Enter specialization: ");
                for (Specialization s : Specialization.values()) {
                    System.out.println("- " + s.name());
                }
                String specStr = sc.nextLine().toUpperCase();
                Specialization spec = Specialization.valueOf(specStr);
                doctorService.printSearchResults(doctorService.searchBySpecialization(spec));
                break;
            default:
                System.out.println("Invalid choice");
        }
    }

    // Streams-based analytics
    private static void showAnalytics() {
        double avgFee = doctorService.averageConsultationFee();
        System.out.println("Average consultation fee: " + avgFee);

        Map<Integer, Long> countPerDoctor = appointmentService.appointmentCountPerDoctor();
        System.out.println("Appointments per Doctor (doctorId=count): " + countPerDoctor);
    }

    private static void showAllPatients() {
        List<Patient> patients = patientService.getAll();
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
        } else {
            System.out.println("--- All Patients ---");
            patients.forEach(System.out::println);
        }
    }

    private static void showAllDoctors() {
        List<Doctor> doctors = doctorService.getAll();
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
        } else {
            System.out.println("--- All Doctors ---");
            doctors.forEach(System.out::println);
        }
    }

    // AI Feature: recommend doctor + suggest slots
    private static void aiRecommendDoctor(Scanner sc) {
        System.out.print("Describe your symptoms: ");
        String symptoms = sc.nextLine();

        Specialization spec = AIHelper.recommendSpecialization(symptoms);
        System.out.println("Recommended specialization: " + spec);

        List<Doctor> doctors = doctorService.searchBySpecialization(spec);
        if (doctors.isEmpty()) {
            System.out.println("No doctors available for specialization: " + spec);
            return;
        }

        List<Doctor> recommended = AIHelper.recommendDoctors(doctors, spec);
        System.out.println("Recommended doctors (sorted by lowest fee):");
        recommended.forEach(System.out::println);

        System.out.println("Suggested upcoming slots (next 3 days at 10:00):");
        AIHelper.suggestSlots(1, 3).forEach(dt -> System.out.println(" - " + dt));
    }

    // CSV persistence wrappers
    private static void saveAllData() {
        patientService.saveToCSV();
        doctorService.saveToCSV();
        appointmentService.saveToCSV();
        System.out.println("Data saved to CSV files.");
    }

   private static void loadAllData() {
    System.out.println("Loading data from CSV...");
    patientService.loadFromCSV();
    doctorService.loadFromCSV();
    appointmentService.loadFromCSV(patientService, doctorService);

    // --- Sync IdGenerator with loaded data ---
    int maxPatientId = patientService.getMaxPatientId();
    int maxDoctorId = doctorService.getMaxDoctorId();
    int maxPersonId = Math.max(maxPatientId, maxDoctorId);

    int maxAppointmentId = appointmentService.getMaxAppointmentId();

    IdGenerator idGen = IdGenerator.getInstance();
    if (maxPersonId > 0) {
        idGen.setPersonIdCounter(maxPersonId);
    }
    if (maxAppointmentId > 0) {
        idGen.setAppointmentIdCounter(maxAppointmentId);
    }
    // Optional: if you ever persist bills and want to sync billId, do it here similarly.

    System.out.println("Data loaded. IdGenerator synced: " +
            "personId starts from " + maxPersonId +
            ", appointmentId starts from " + maxAppointmentId);
}

    
}