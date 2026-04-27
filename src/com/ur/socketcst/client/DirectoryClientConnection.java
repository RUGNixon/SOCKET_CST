package com.ur.socketcst.client;

import com.ur.socketcst.common.Request;
import com.ur.socketcst.common.RequestType;
import com.ur.socketcst.common.Response;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class DirectoryClientConnection implements Closeable {
    private final String host;
    private final int port;

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    public DirectoryClientConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public synchronized void connect() throws IOException {
        if (isConnected()) {
            return;
        }

        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    public synchronized boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public synchronized Response requestAll() throws IOException {
        return sendRequest(new Request(RequestType.LIST_ALL, List.of()));
    }

    public synchronized Response requestDepartment(int departmentNumber) throws IOException {
        return sendRequest(new Request(RequestType.LIST_DEPARTMENT, List.of(String.valueOf(departmentNumber))));
    }

    public synchronized Response requestEmailByFullName(String firstName, String lastName) throws IOException {
        return sendRequest(new Request(RequestType.EMAIL_BY_FULL_NAME, List.of(firstName, lastName)));
    }

    public synchronized Response requestEmailByLastNameAndDepartment(String lastName, int departmentNumber) throws IOException {
        return sendRequest(new Request(RequestType.EMAIL_BY_LAST_NAME_AND_DEPARTMENT,
                List.of(lastName, String.valueOf(departmentNumber))));
    }

    public synchronized Response requestPhoneByFullName(String firstName, String lastName) throws IOException {
        return sendRequest(new Request(RequestType.PHONE_BY_FULL_NAME, List.of(firstName, lastName)));
    }

    public synchronized Response requestPhoneByLastNameAndDepartment(String lastName, int departmentNumber) throws IOException {
        return sendRequest(new Request(RequestType.PHONE_BY_LAST_NAME_AND_DEPARTMENT,
                List.of(lastName, String.valueOf(departmentNumber))));
    }

    public synchronized Response sendRequest(Request request) throws IOException {
        ensureConnected();
        writer.println(request.toWireFormat());

        String serverResponse = reader.readLine();
        if (serverResponse == null) {
            closeResources();
            throw new IOException("Server closed the connection.");
        }
        return Response.fromWireFormat(serverResponse);
    }

    public synchronized void disconnect() {
        if (writer != null) {
            writer.println(new Request(RequestType.EXIT, List.of()).toWireFormat());
        }
        closeResources();
    }

    @Override
    public synchronized void close() {
        disconnect();
    }

    private void ensureConnected() throws IOException {
        if (!isConnected()) {
            throw new IOException("Not connected to the server.");
        }
    }

    private void closeResources() {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException ignored) {
                // Ignore close exception while shutting down the connection.
            }
        }

        if (writer != null) {
            writer.close();
        }

        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Ignore close exception while shutting down the connection.
            }
        }

        socket = null;
        reader = null;
        writer = null;
    }
}
