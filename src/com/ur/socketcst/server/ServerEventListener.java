package com.ur.socketcst.server;

public interface ServerEventListener {
    default void onLogMessage(String message) {
    }

    default void onStatusChanged(boolean running, int port) {
    }

    default void onClientCountChanged(int clientCount) {
    }
}
