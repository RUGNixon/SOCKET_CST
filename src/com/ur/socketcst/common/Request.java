package com.ur.socketcst.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Request {
    private final RequestType type;
    private final List<String> arguments;

    public Request(RequestType type, List<String> arguments) {
        this.type = type;
        this.arguments = Collections.unmodifiableList(new ArrayList<>(arguments));
    }

    public RequestType getType() {
        return type;
    }

    public List<String> getArguments() {
        return arguments;
    }

    public String toWireFormat() {
        if (arguments.isEmpty()) {
            return type.name();
        }
        return type.name() + "|" + String.join("|", arguments);
    }

    public static Request fromWireFormat(String raw) {
        String[] parts = raw.split("\\|");
        RequestType type = RequestType.valueOf(parts[0]);
        List<String> arguments = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            arguments.add(parts[i]);
        }
        return new Request(type, arguments);
    }
}
