package com.ur.socketcst.server;

public final class SocketCstServer {
    private static final int DEFAULT_PORT = 5050;

    private SocketCstServer() {
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        SocketCstServerService serverService = new SocketCstServerService(new CentralDirectory(), new ServerEventListener() {
            @Override
            public void onLogMessage(String message) {
                System.out.println(message);
            }
        });

        try {
            serverService.start(port);
            Runtime.getRuntime().addShutdownHook(new Thread(serverService::stop));
        } catch (Exception ex) {
            System.out.println("Server error: " + ex.getMessage());
        }
    }
}
