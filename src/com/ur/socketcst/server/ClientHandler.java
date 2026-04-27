package com.ur.socketcst.server;

import com.ur.socketcst.common.Request;
import com.ur.socketcst.common.RequestType;
import com.ur.socketcst.common.Response;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class ClientHandler implements Runnable {
    private final Socket socket;
    private final CentralDirectory directory;
    private final Consumer<String> logConsumer;
    private final Runnable disconnectCallback;

    public ClientHandler(Socket socket, CentralDirectory directory) {
        this(socket, directory, System.out::println, () -> {
        });
    }

    public ClientHandler(Socket socket, CentralDirectory directory, Consumer<String> logConsumer, Runnable disconnectCallback) {
        this.socket = socket;
        this.directory = directory;
        this.logConsumer = logConsumer;
        this.disconnectCallback = disconnectCallback;
    }

    @Override
    public void run() {
        String clientAddress = socket.getRemoteSocketAddress().toString();

        try (Socket clientSocket = socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            String incomingLine;
            while ((incomingLine = reader.readLine()) != null) {
                Response response;
                try {
                    Request request = Request.fromWireFormat(incomingLine);
                    response = handleRequest(request);
                    writer.println(response.toWireFormat());

                    if (request.getType() == RequestType.EXIT) {
                        break;
                    }
                } catch (IllegalArgumentException ex) {
                    response = Response.error(ex.getMessage());
                    writer.println(response.toWireFormat());
                }
            }
        } catch (IOException ex) {
            logConsumer.accept("Client connection error for " + clientAddress + ": " + ex.getMessage());
        } finally {
            disconnectCallback.run();
        }
    }

    private Response handleRequest(Request request) {
        return switch (request.getType()) {
            case LIST_ALL -> Response.list(directory.findAll());
            case LIST_DEPARTMENT -> {
                int departmentNumber = parseDepartment(request.getArguments());
                List<com.ur.socketcst.common.PersonRecord> matches = directory.findByDepartment(departmentNumber);
                if (matches.isEmpty()) {
                    yield Response.error("No employees/students found in department " + departmentNumber + ".");
                }
                yield Response.list(matches);
            }
            case EMAIL_BY_FULL_NAME -> {
                String firstName = getArgument(request.getArguments(), 0, "First name is required.");
                String lastName = getArgument(request.getArguments(), 1, "Last name is required.");
                yield findByFullName(firstName, lastName)
                        .map(record -> Response.value("Email address: " + record.getEmailAddress()))
                        .orElseGet(() -> Response.error("No person found with name " + firstName + " " + lastName + "."));
            }
            case EMAIL_BY_LAST_NAME_AND_DEPARTMENT -> {
                String lastName = getArgument(request.getArguments(), 0, "Last name is required.");
                int departmentNumber = parseDepartment(request.getArguments(), 1);
                yield findByLastNameAndDepartment(lastName, departmentNumber)
                        .map(record -> Response.value("Email address: " + record.getEmailAddress()))
                        .orElseGet(() -> Response.error("No person found with last name " + lastName
                                + " in department " + departmentNumber + "."));
            }
            case PHONE_BY_FULL_NAME -> {
                String firstName = getArgument(request.getArguments(), 0, "First name is required.");
                String lastName = getArgument(request.getArguments(), 1, "Last name is required.");
                yield findByFullName(firstName, lastName)
                        .map(record -> Response.value("Phone number: " + record.getPhoneNumber()))
                        .orElseGet(() -> Response.error("No person found with name " + firstName + " " + lastName + "."));
            }
            case PHONE_BY_LAST_NAME_AND_DEPARTMENT -> {
                String lastName = getArgument(request.getArguments(), 0, "Last name is required.");
                int departmentNumber = parseDepartment(request.getArguments(), 1);
                yield findByLastNameAndDepartment(lastName, departmentNumber)
                        .map(record -> Response.value("Phone number: " + record.getPhoneNumber()))
                        .orElseGet(() -> Response.error("No person found with last name " + lastName
                                + " in department " + departmentNumber + "."));
            }
            case EXIT -> Response.message("Connection closed.");
        };
    }

    private Optional<com.ur.socketcst.common.PersonRecord> findByFullName(String firstName, String lastName) {
        return directory.findByFullName(firstName, lastName);
    }

    private Optional<com.ur.socketcst.common.PersonRecord> findByLastNameAndDepartment(String lastName, int departmentNumber) {
        return directory.findByLastNameAndDepartment(lastName, departmentNumber);
    }

    private int parseDepartment(List<String> arguments) {
        return parseDepartment(arguments, 0);
    }

    private int parseDepartment(List<String> arguments, int index) {
        String departmentText = getArgument(arguments, index, "Department number is required.");
        try {
            return Integer.parseInt(departmentText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Department number must be numeric.");
        }
    }

    private String getArgument(List<String> arguments, int index, String errorMessage) {
        if (arguments.size() <= index || arguments.get(index).isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return arguments.get(index).trim();
    }
}
