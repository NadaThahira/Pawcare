package com.pawcare.auth;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filter keamanan RBAC untuk memastikan autentikasi sesi dan pembatasan akses
 * berbasis role (ADMIN, KASIR, GROOMER) di level backend.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String ctx = request.getContextPath();
        String path = request.getRequestURI().substring(ctx.length());

        if (isPublicPath(path)) {
            chain.doFilter(req, res);
            return;
        }

        User user = resolveSessionUser(request);
        if (user == null) {
            response.sendRedirect(ctx + "/login");
            return;
        }

        if (!isAuthorized(user.getRole(), path)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("blockedPath", path);
            request.getRequestDispatcher("/403.jsp").forward(request, response);
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/login")
                || path.equals("/login.jsp")
                || path.equals("/register")
                || path.equals("/logout")
                || path.equals("/auth/google")
                || path.equals("/forgot-password")
                || path.equals("/api/payment/webhook")
                || path.equals("/pawcare-ui.html")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/assets/");
    }

    private User resolveSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(AuthServlet.SESSION_USER) instanceof User u) {
            return u;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (AuthServlet.REMEMBER_COOKIE.equals(c.getName())) {
                    User remembered = userDAO.findByRememberToken(c.getValue());
                    if (remembered != null) {
                        request.getSession(true).setAttribute(AuthServlet.SESSION_USER, remembered);
                        return remembered;
                    }
                }
            }
        }
        return null;
    }

    private boolean isAuthorized(Role role, String path) {
        if (role == Role.ADMIN) {
            return true;
        }
        if (path.equals("/") || path.equals("/index.jsp") || path.equals("/dashboard") || path.equals("/403.jsp")) {
            return true;
        }
        if (role == Role.KASIR) {
            return path.startsWith("/panelHewan.jsp")
                    || path.startsWith("/booking")
                    || path.startsWith("/etalase")
                    || path.startsWith("/pembayaran");
        }
        if (role == Role.GROOMER) {
            return path.startsWith("/grooming")
                    || path.startsWith("/booking");
        }
        if (role == Role.DOKTER) {
            return path.startsWith("/dokter")
                    || path.startsWith("/rekam")
                    || path.startsWith("/booking");
        }
        return false;
    }
}
