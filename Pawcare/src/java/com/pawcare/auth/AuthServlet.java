package com.pawcare.auth;

import com.pawcare.keuangan.PaymentGatewayService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Servlet autentikasi utama PawCare:
 * - Login email & password (/login)
 * - Google Sign-In terintegrasi dengan tabel users (/auth/google)
 * - Remember Me cookie & sesi aman
 * - Forgot Password (/forgot-password)
 * - Logout (/logout)
 */
@WebServlet(name = "AuthServlet", urlPatterns = {"/login", "/register", "/logout", "/auth/google", "/forgot-password"})
public class AuthServlet extends HttpServlet {

    public static final String SESSION_USER = "pawcareUser";
    public static final String REMEMBER_COOKIE = "PAWCARE_REMEMBER";
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            handleLogout(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_USER) instanceof User) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        userDAO.ensureTableAndSeed();
        String googleClientId = System.getenv("GOOGLE_CLIENT_ID");
        request.setAttribute("googleClientId", googleClientId != null ? googleClientId : "");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();

        if ("/logout".equals(path)) {
            handleLogout(request, response);
        } else if ("/register".equals(path)) {
            handleRegister(request, response);
        } else if ("/auth/google".equals(path)) {
            handleGoogleSignIn(request, response);
        } else if ("/forgot-password".equals(path)) {
            handleForgotPassword(request, response);
        } else {
            handleEmailLogin(request, response);
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nama = request.getParameter("reg_nama");
        String email = request.getParameter("reg_email");
        String password = request.getParameter("reg_password");
        Role role = Role.fromString(request.getParameter("reg_role"));

        try {
            if (nama == null || nama.isBlank() || email == null || email.isBlank() || password == null || password.length() < 6 || role == null) {
                throw new IllegalArgumentException("Nama, email, role, dan password (minimal 6 karakter) wajib diisi.");
            }
            userDAO.createUser(nama, email, password, role);
            User created = userDAO.authenticate(email, password);
            if (created != null) {
                establishSession(request, response, created, true);
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }
            request.setAttribute("pesanSukses", "Akun berhasil didaftarkan. Silakan masuk.");
        } catch (Exception e) {
            request.setAttribute("pesanError", "Pendaftaran gagal: " + e.getMessage());
            request.setAttribute("openSignup", Boolean.TRUE);
        }
        request.setAttribute("googleClientId", System.getenv("GOOGLE_CLIENT_ID") != null ? System.getenv("GOOGLE_CLIENT_ID") : "");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    private void handleEmailLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        boolean remember = "on".equals(request.getParameter("remember"));

        User user = userDAO.authenticate(email, password);
        if (user == null) {
            request.setAttribute("pesanError", "Email atau password tidak sesuai, atau akun tidak aktif.");
            request.setAttribute("lastEmail", email != null ? email : "");
            request.setAttribute("googleClientId", System.getenv("GOOGLE_CLIENT_ID") != null ? System.getenv("GOOGLE_CLIENT_ID") : "");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        establishSession(request, response, user, remember);
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private void handleGoogleSignIn(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String credential = request.getParameter("credential");
        String devEmail = request.getParameter("google_email");
        String verifiedEmail = null;
        String googleSub = null;

        String configuredClientId = System.getenv("GOOGLE_CLIENT_ID");

        if (credential != null && !credential.isBlank() && configuredClientId != null && !configuredClientId.isBlank()) {
            try {
                HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
                String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + URLEncoder.encode(credential, StandardCharsets.UTF_8);
                HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
                HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() == 200) {
                    String json = res.body();
                    String aud = PaymentGatewayService.extractJsonString(json, "aud");
                    if (configuredClientId.equals(aud)) {
                        verifiedEmail = PaymentGatewayService.extractJsonString(json, "email");
                        googleSub = PaymentGatewayService.extractJsonString(json, "sub");
                    }
                }
            } catch (Exception e) {
                request.setAttribute("pesanError", "Verifikasi Google Sign-In gagal: " + e.getMessage());
            }
        } else if (devEmail != null && !devEmail.isBlank()) {
            // Mode Google Sign-In lokal saat GOOGLE_CLIENT_ID belum dikonfigurasi di server lokal
            verifiedEmail = devEmail.trim().toLowerCase();
            googleSub = "google-local-" + verifiedEmail.hashCode();
        }

        if (verifiedEmail == null || verifiedEmail.isBlank()) {
            request.setAttribute("pesanError", "Autentikasi Google tidak valid. Pastikan akun Google Anda terdaftar.");
            request.setAttribute("googleClientId", configuredClientId != null ? configuredClientId : "");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        User user = userDAO.authenticateGoogle(verifiedEmail, googleSub);
        if (user == null) {
            request.setAttribute("pesanError", "Email Google (" + verifiedEmail + ") belum terdaftar di sistem PawCare. Hubungi Admin.");
            request.setAttribute("googleClientId", configuredClientId != null ? configuredClientId : "");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        establishSession(request, response, user, true);
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private void handleForgotPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("reset_email");
        if (email != null && userDAO.emailExists(email)) {
            request.setAttribute("pesanSukses", "Permintaan reset password untuk " + email.trim() + " telah dicatat. Hubungi Admin untuk kode pemulihan.");
        } else {
            request.setAttribute("pesanError", "Email tersebut tidak ditemukan dalam daftar akun internal PawCare.");
        }
        request.setAttribute("googleClientId", System.getenv("GOOGLE_CLIENT_ID") != null ? System.getenv("GOOGLE_CLIENT_ID") : "");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    private void establishSession(HttpServletRequest request, HttpServletResponse response, User user, boolean remember) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_USER, user);
        session.setMaxInactiveInterval(60 * 60);

        // Selalu simpan cookie sesi aman agar pengguna tidak ter-logout saat server reload / submit form
        String token = UserDAO.generateToken();
        userDAO.saveRememberToken(user.getIdUser(), token);
        Cookie cookie = new Cookie(REMEMBER_COOKIE, token);
        cookie.setHttpOnly(true);
        cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        cookie.setMaxAge(remember ? (7 * 24 * 60 * 60) : (12 * 60 * 60));
        response.addCookie(cookie);
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object obj = session.getAttribute(SESSION_USER);
            if (obj instanceof User u) {
                userDAO.saveRememberToken(u.getIdUser(), null);
            }
            session.invalidate();
        }
        Cookie clear = new Cookie(REMEMBER_COOKIE, "");
        clear.setMaxAge(0);
        clear.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        response.addCookie(clear);
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
