package com.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    private TemplateEngine templateEngine;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    @Override
    public void init() {
        ServletContextTemplateResolver resolver =
                new ServletContextTemplateResolver(getServletContext());
        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String timezone = resolveTimezone(req);

        if (req.getParameter("timezone") != null && !req.getParameter("timezone").isBlank()) {
            Cookie cookie = new Cookie("lastTimezone", timezone);
            cookie.setMaxAge(60 * 60 * 24 * 30);
            cookie.setPath("/");
            resp.addCookie(cookie);
        }

        ZonedDateTime now = ZonedDateTime.now(TimezoneUtil.parseTimezone(timezone));
        String formattedTime = now.format(FORMATTER);

        resp.setContentType("text/html; charset=UTF-8");

        WebContext context = new WebContext(req, resp, getServletContext(), req.getLocale());
        context.setVariable("time", formattedTime);
        context.setVariable("timezone", timezone);

        templateEngine.process("time", context, resp.getWriter());
    }

    private String resolveTimezone(HttpServletRequest req) {
        String timezoneParam = req.getParameter("timezone");

        if (timezoneParam != null && !timezoneParam.isBlank()) {
            return timezoneParam;
        }

        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("lastTimezone".equals(cookie.getName())
                        && cookie.getValue() != null
                        && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }

        return "UTC";
    }
}