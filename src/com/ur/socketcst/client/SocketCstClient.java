package com.ur.socketcst.client;

import com.ur.socketcst.common.PersonRecord;
import com.ur.socketcst.common.Response;
import com.ur.socketcst.common.ResponseType;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public final class SocketCstClient {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 5050;

    private SocketCstClient() {
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;

        try (DirectoryClientConnection connection = new DirectoryClientConnection(host, port);
             Scanner scanner = new Scanner(System.in)) {
            connection.connect();
            System.out.println("Connected to server " + host + ":" + port);
            printFullDirectory(connection);
            runMenu(scanner, connection);
        } catch (IOException ex) {
            System.out.println("Unable to connect to server: " + ex.getMessage());
        }
    }

    private static void printFullDirectory(DirectoryClientConnection connection) throws IOException {
        System.out.println();
        System.out.println("Full list of available employees/students:");
        displayResponse(connection.requestAll());
    }

    private static void runMenu(Scanner scanner, DirectoryClientConnection connection) throws IOException {
        boolean running = true;

        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();

            try {
                switch (option) {
                    case "1" -> displayResponse(connection.requestAll());
                    case "2" -> displayResponse(connection.requestEmailByFullName(
                            readInput(scanner, "First name: "),
                            readInput(scanner, "Last name: ")));
                    case "3" -> displayResponse(connection.requestEmailByLastNameAndDepartment(
                            readInput(scanner, "Last name: "),
                            Integer.parseInt(readInput(scanner, "Department number: "))));
                    case "4" -> displayResponse(connection.requestPhoneByFullName(
                            readInput(scanner, "First name: "),
                            readInput(scanner, "Last name: ")));
                    case "5" -> displayResponse(connection.requestPhoneByLastNameAndDepartment(
                            readInput(scanner, "Last name: "),
                            Integer.parseInt(readInput(scanner, "Department number: "))));
                    case "6" -> displayResponse(connection.requestDepartment(
                            Integer.parseInt(readInput(scanner, "Department number: "))));
                    case "7" -> {
                        connection.disconnect();
                        System.out.println("Connection closed.");
                        running = false;
                    }
                    default -> System.out.println("Invalid menu option. Please choose between 1 and 7.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("Department number must be numeric.");
            }
        }
    }

    private static void displayResponse(Response response) {
        if (response.getType() == ResponseType.LIST) {
            printRecords(response.getRecords());
            return;
        }

        if (response.getType() == ResponseType.ERROR) {
            System.out.println("Error: " + response.getPayload());
            return;
        }

        System.out.println(response.getPayload());
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Choose a request:");
        System.out.println("1. View all employees/students");
        System.out.println("2. Request email by first name and last name");
        System.out.println("3. Request email by last name and department number");
        System.out.println("4. Request phone number by first name and last name");
        System.out.println("5. Request phone number by last name and department number");
        System.out.println("6. View all employees/students in a department");
        System.out.println("7. Exit");
        System.out.print("Option: ");
    }

    private static void printRecords(List<PersonRecord> records) {
        if (records.isEmpty()) {
            System.out.println("No records available.");
            return;
        }

        for (PersonRecord record : records) {
            System.out.println(record.toDisplayString());
        }
    }

    private static String readInput(Scanner scanner, String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }
}
