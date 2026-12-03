package com.gmail.a.glazovv77.util;

import com.gmail.a.glazovv77.dto.ErrorResponseDto;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ErrorUtil {

    public static void sendError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JsonUtil.OBJECT_MAPPER.writeValue(
                response.getWriter(),
                new ErrorResponseDto(message)
        );
    }
}
