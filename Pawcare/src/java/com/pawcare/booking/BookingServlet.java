package com.pawcare.booking;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet controller untuk Modul B (Layanan & Booking).
 * Menggunakan jakarta.servlet.* sesuai konfigurasi Tomcat 10.1 (j2ee.platform=10-web).
 * Akses di browser: http://localhost:8080/Pawcare/booking
 */
@WebServlet(name = "BookingServlet", urlPatterns = {"/booking"})
public class BookingServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filterTanggal = request.getParameter("tanggal");
        try {
            bookingDAO.seedDataContohJikaKosong();
            request.setAttribute("daftarHewan", bookingDAO.getDaftarHewan());
            request.setAttribute("daftarLayanan", bookingDAO.getDaftarLayanan());
            request.setAttribute("daftarBooking", bookingDAO.getDaftarBooking(filterTanggal));
            request.setAttribute("filterTanggal", filterTanggal != null ? filterTanggal : "");
        } catch (Exception e) {
            request.setAttribute("pesanError", "Gagal terhubung ke database pawcare_db: " + e.getMessage());
        }
        request.getRequestDispatcher("/booking.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String aksi = request.getParameter("aksi");

        try {
            if ("tambah".equals(aksi)) {
                String idHewan = request.getParameter("id_hewan");
                String idLayanan = request.getParameter("id_layanan");
                LocalDate tanggal = LocalDate.parse(request.getParameter("tanggal_booking"));
                String jamStr = request.getParameter("jam_booking");
                LocalTime jam = (jamStr != null && !jamStr.isBlank()) ? LocalTime.parse(jamStr) : LocalTime.of(9, 0);
                int jumlah = Integer.parseInt(request.getParameter("jumlah"));
                String petugas = request.getParameter("petugas");
                String catatan = request.getParameter("catatan");

                String idBaru = bookingDAO.tambahBooking(idHewan, idLayanan, tanggal, jam, jumlah, petugas, catatan);
                request.setAttribute("pesanSukses", "Booking " + idBaru + " berhasil disimpan ke database pawcare_db.");
            } else if ("ubahStatus".equals(aksi)) {
                String idBooking = request.getParameter("id_booking");
                StatusBooking statusBaru = StatusBooking.valueOf(request.getParameter("status_baru"));
                bookingDAO.ubahStatus(idBooking, statusBaru);
                request.setAttribute("pesanSukses", "Status booking " + idBooking + " diperbarui menjadi " + statusBaru + ".");
            }
        } catch (Exception e) {
            request.setAttribute("pesanError", "Gagal memproses: " + e.getMessage());
        }

        doGet(request, response);
    }
}
