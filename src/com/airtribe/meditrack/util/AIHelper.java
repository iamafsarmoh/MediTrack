package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Doctor.Specialization;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public final class AIHelper {

    private AIHelper() {}

    // Very simple rule-based specialization selection
    public static Specialization recommendSpecialization(String symptoms) {
        String s = symptoms.toLowerCase();
        if (s.contains("heart") || s.contains("chest pain")) {
            return Specialization.CARDIOLOGIST;
        } else if (s.contains("skin") || s.contains("rash") || s.contains("acne")) {
            return Specialization.DERMATOLOGIST;
        } else if (s.contains("child") || s.contains("kid") || s.contains("baby")) {
            return Specialization.PEDIATRICIAN;
        } else if (s.contains("headache") || s.contains("seizure") || s.contains("brain")) {
            return Specialization.NEUROLOGIST;
        } else {
            return Specialization.GENERAL;
        }
    }

    // Filter doctors by specialization and sort by fee (ascending)
    public static List<Doctor> recommendDoctors(List<Doctor> doctors, Specialization spec) {
        return doctors.stream()
                .filter(d -> d.getSpecialization() == spec)
                .sorted(Comparator.comparingDouble(Doctor::getConsultationFee))
                .collect(Collectors.toList());
    }

    // Auto-suggest next N appointment slots for a given doctor (very basic: next days at 10:00)
    public static List<LocalDateTime> suggestSlots(int daysFromToday, int count) {
        List<LocalDateTime> slots = new ArrayList<>();
        LocalDateTime base = LocalDateTime.now().plusDays(daysFromToday)
                .with(LocalTime.of(10, 0));
        for (int i = 0; i < count; i++) {
            slots.add(base.plusDays(i));
        }
        return slots;
    }
}