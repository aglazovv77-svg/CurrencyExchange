package com.gmail.a.glazovv77.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class JsonUtil {

    private static final ObjectMapper OBJECT_MAPPER =
            new ObjectMapper();

    private JsonUtil() {
    }

    public static void writeJson(HttpServletResponse response, Object object)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
                .writeValue(response.getWriter(), object);
    }
}