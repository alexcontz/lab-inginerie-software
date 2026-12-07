package com.parking.parkinglot.common;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Parses numeric entity IDs (positive auto-generated or negative seeded) from servlet parameters. */
public final class IdParser {

    private IdParser() {
    }

    public static Long parseId(String value, HttpServletResponse response, String errorMessage) throws IOException {
        if (value != null) {
            try {
                return Long.parseLong(value.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, errorMessage);
        return null;
    }

    public static List<Long> parseIds(String[] values, HttpServletResponse response, String errorMessage) throws IOException {
        List<Long> ids = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                Long id = parseId(value, response, errorMessage);
                if (id == null) {
                    return null;
                }
                ids.add(id);
            }
        }
        return ids;
    }
}
