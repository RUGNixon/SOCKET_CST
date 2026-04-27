package com.ur.socketcst.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Response {
    private final ResponseType type;
    private final String payload;
    private final List<PersonRecord> records;

    private Response(ResponseType type, String payload, List<PersonRecord> records) {
        this.type = type;
        this.payload = payload;
        this.records = Collections.unmodifiableList(new ArrayList<>(records));
    }

    public static Response list(List<PersonRecord> records) {
        return new Response(ResponseType.LIST, "", records);
    }

    public static Response value(String value) {
        return new Response(ResponseType.VALUE, value, List.of());
    }

    public static Response message(String message) {
        return new Response(ResponseType.MESSAGE, message, List.of());
    }

    public static Response error(String message) {
        return new Response(ResponseType.ERROR, message, List.of());
    }

    public ResponseType getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public List<PersonRecord> getRecords() {
        return records;
    }

    public String toWireFormat() {
        if (type == ResponseType.LIST) {
            StringBuilder builder = new StringBuilder(type.name());
            builder.append("|");
            for (int i = 0; i < records.size(); i++) {
                if (i > 0) {
                    builder.append("~");
                }
                builder.append(records.get(i).toWireFormat());
            }
            return builder.toString();
        }
        return type.name() + "|" + payload;
    }

    public static Response fromWireFormat(String raw) {
        String[] headAndBody = raw.split("\\|", 2);
        ResponseType type = ResponseType.valueOf(headAndBody[0]);
        String body = headAndBody.length > 1 ? headAndBody[1] : "";

        if (type == ResponseType.LIST) {
            if (body.isBlank()) {
                return Response.list(List.of());
            }
            String[] encodedRecords = body.split("~");
            List<PersonRecord> records = new ArrayList<>();
            for (String encodedRecord : encodedRecords) {
                records.add(PersonRecord.fromWireFormat(encodedRecord));
            }
            return Response.list(records);
        }

        if (type == ResponseType.VALUE) {
            return Response.value(body);
        }
        if (type == ResponseType.MESSAGE) {
            return Response.message(body);
        }
        return Response.error(body);
    }
}
