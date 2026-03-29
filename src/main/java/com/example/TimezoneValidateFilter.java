package com.example;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.ZoneId;
import java.time.ZoneOffset;

@WebFilter("/time")
public class TimezoneValidateFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String timezoneParam = req.getParameter("timezone");

        if (timezoneParam != null && !timezoneParam.isBlank()) {
            if (!isValidTimezone(timezoneParam)) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.setContentType("text/html; charset=UTF-8");

                PrintWriter out = resp.getWriter();
                out.println("<html>");
                out.println("<head><title>Error</title></head>");
                out.println("<body>");
                out.println("<h1>Invalid timezone</h1>");
                out.println("</body>");
                out.println("</html>");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isValidTimezone(String timezone) {
        try {
            if ("UTC".equals(timezone)) {
                return true;
            }

            if (timezone.startsWith("UTC")) {
                String offset = timezone.substring(3);
                ZoneOffset.of(offset);
                return true;
            }

            ZoneId.of(timezone);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}