package com.gmail.a.glazovv77.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.experimental.UtilityClass;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@UtilityClass
public final class JsonUtil {

    private static final ObjectMapper OBJECT_MAPPER =
            new ObjectMapper();

    public static void writeJson(HttpServletResponse response, Object object)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
                .writeValue(response.getWriter(), object);
    }
}