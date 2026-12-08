package com.gmail.a.glazovv77.filter;

import com.gmail.a.glazovv77.dto.ErrorResponseDto;
import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class ExceptionHandlingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {

            chain.doFilter(request, response);

        } catch (ValidationException e) {

            httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.writeJson(httpResponse, new ErrorResponseDto(e.getMessage()));

        } catch (ResourceNotFoundException e) {

            httpResponse.setStatus(HttpServletResponse.SC_NOT_FOUND);
            JsonUtil.writeJson(httpResponse, new ErrorResponseDto(e.getMessage()));

        } catch (DuplicateResourceException e) {

            httpResponse.setStatus(HttpServletResponse.SC_CONFLICT);
            JsonUtil.writeJson(httpResponse, new ErrorResponseDto(e.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();

            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.writeJson(httpResponse, new ErrorResponseDto("Ошибка сервера"));
        }
    }
}