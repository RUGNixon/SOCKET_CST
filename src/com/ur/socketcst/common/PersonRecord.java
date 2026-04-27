package com.ur.socketcst.common;

public final class PersonRecord {
    private final int departmentNumber;
    private final String firstName;
    private final String lastName;
    private final String phoneNumber;
    private final String emailAddress;

    public PersonRecord(int departmentNumber, String firstName, String lastName,
                        String phoneNumber, String emailAddress) {
        this.departmentNumber = departmentNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
    }

    public int getDepartmentNumber() {
        return departmentNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public boolean matchesFullName(String firstName, String lastName) {
        return this.firstName.equalsIgnoreCase(firstName.trim())
                && this.lastName.equalsIgnoreCase(lastName.trim());
    }

    public boolean matchesLastNameAndDepartment(String lastName, int departmentNumber) {
        return this.lastName.equalsIgnoreCase(lastName.trim())
                && this.departmentNumber == departmentNumber;
    }

    public String toWireFormat() {
        return departmentNumber + "," + firstName + "," + lastName + "," + phoneNumber + "," + emailAddress;
    }

    public static PersonRecord fromWireFormat(String encoded) {
        String[] parts = encoded.split(",", 5);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid record received from server.");
        }
        return new PersonRecord(
                Integer.parseInt(parts[0]),
                parts[1],
                parts[2],
                parts[3],
                parts[4]
        );
    }

    public String toDisplayString() {
        return String.format("Dept %d | %s %s | Phone: %s | Email: %s",
                departmentNumber, firstName, lastName, phoneNumber, emailAddress);
    }
}
