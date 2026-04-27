package com.ur.socketcst.server;

import com.ur.socketcst.common.PersonRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class CentralDirectory {
    private final List<PersonRecord> records;

    public CentralDirectory() {
        records = List.of(
                new PersonRecord(1, "Aline", "Mukamana", "0788123001", "aline.mukamana@ur.ac.rw"),
                new PersonRecord(1, "Patrick", "Nshimiyimana", "0788123002", "patrick.nshimiyimana@ur.ac.rw"),
                new PersonRecord(2, "Diane", "Uwase", "0788123003", "diane.uwase@ur.ac.rw"),
                new PersonRecord(2, "Emmanuel", "Habimana", "0788123004", "emmanuel.habimana@ur.ac.rw"),
                new PersonRecord(3, "Claude", "Niyonzima", "0788123005", "claude.niyonzima@ur.ac.rw"),
                new PersonRecord(3, "Grace", "Ingabire", "0788123006", "grace.ingabire@ur.ac.rw"),
                new PersonRecord(4, "Kevin", "Mugisha", "0788123007", "kevin.mugisha@ur.ac.rw"),
                new PersonRecord(4, "Sandrine", "Umutoni", "0788123008", "sandrine.umutoni@ur.ac.rw")
        );
    }

    public List<PersonRecord> findAll() {
        return new ArrayList<>(records);
    }

    public List<PersonRecord> findByDepartment(int departmentNumber) {
        List<PersonRecord> matches = new ArrayList<>();
        for (PersonRecord record : records) {
            if (record.getDepartmentNumber() == departmentNumber) {
                matches.add(record);
            }
        }
        return matches;
    }

    public Optional<PersonRecord> findByFullName(String firstName, String lastName) {
        for (PersonRecord record : records) {
            if (record.matchesFullName(firstName, lastName)) {
                return Optional.of(record);
            }
        }
        return Optional.empty();
    }

    public Optional<PersonRecord> findByLastNameAndDepartment(String lastName, int departmentNumber) {
        for (PersonRecord record : records) {
            if (record.matchesLastNameAndDepartment(lastName, departmentNumber)) {
                return Optional.of(record);
            }
        }
        return Optional.empty();
    }
}
