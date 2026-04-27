package com.ur.socketcst.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class SocketCstServerService {
    private final CentralDirectory directory;
    private final ServerEventListener eventListener;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger connectedClients = new AtomicInteger(0);

    private ServerSocket serverSocket;
    private ExecutorService executorService;
    private Thread acceptThread;
    private int port;

    public SocketCstServerService() {
        this(new CentralDirectory(), new ServerEventListener() {
        });
    }

    public SocketCstServerService(CentralDirectory directory, ServerEventListener eventListener) {
        this.directory = directory;
        this.eventListener = eventListener;
    }

    public synchronized void start(int requestedPort) throws IOException {
        if (running.get()) {
            throw new IllegalStateException("Server is already running.");
        }

        serverSocket = new ServerSocket(requestedPort);
        executorService = Executors.newCachedThreadPool();
        port = serverSocket.getLocalPort();
        connectedClients.set(0);
        running.set(true);

        eventListener.onStatusChanged(true, port);
        eventListener.onClientCountChanged(0);
        log("Socket_CST server is running on port " + port + ".");

        acceptThread = new Thread(this::acceptLoop, "socket-cst-accept-thread");
        acceptThread.start();
    }

    public synchronized void stop() {
        if (!running.getAndSet(false)) {
            return;
        }

        closeServerSocket();

        if (executorService != null) {
            executorService.shutdownNow();
            executorService = null;
        }

        connectedClients.set(0);
        eventListener.onClientCountChanged(0);
        eventListener.onStatusChanged(false, port);
        log("Server stopped.");
    }

    public boolean isRunning() {
        return running.get();
    }

    public int getConnectedClients() {
        return connectedClients.get();
    }

    public int getPort() {
        return port;
    }

    private void acceptLoop() {
        while (running.get()) {
            try {
                Socket clientSocket = serverSocket.accept();
                String clientAddress = String.valueOf(clientSocket.getRemoteSocketAddress());

                int activeClients = connectedClients.incrementAndGet();
                eventListener.onClientCountChanged(activeClients);
                log("Client connected: " + clientAddress);

                executorService.submit(new ClientHandler(
                        clientSocket,
                        directory,
                        this::log,
                        () -> onClientDisconnected(clientAddress)
                ));
            } catch (RejectedExecutionException ex) {
                log("Server worker pool rejected a client: " + ex.getMessage());
            } catch (IOException ex) {
                if (running.get()) {
                    log("Server error: " + ex.getMessage());
                    stop();
                }
            }
        }
    }

    private void onClientDisconnected(String clientAddress) {
        int activeClients = connectedClients.updateAndGet(current -> Math.max(0, current - 1));
        eventListener.onClientCountChanged(activeClients);
        log("Client disconnected: " + clientAddress);
    }

    private void closeServerSocket() {
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
                // Ignore close exception during shutdown.
            } finally {
                serverSocket = null;
            }
        }
    }

    private void log(String message) {
        eventListener.onLogMessage(message);
    }
}
