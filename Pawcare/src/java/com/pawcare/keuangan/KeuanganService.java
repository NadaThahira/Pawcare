/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.keuangan;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;
import java.time.LocalDateTime;
/**
 *
 * @author Jie
 */

public class KeuanganService {

    private final Connection connection;

    public KeuanganService(Connection connection) {
        this.connection = connection;
    }

    // Menyimpan invoice ke database
    public boolean simpanInvoice(Invoice invoice)
            throws SQLException {

        String sql = "INSERT INTO invoice "
                + "(id_invoice, nomor_invoice, id_pemilik, "
                + "tanggal_invoice, total_tagihan, status_pembayaran) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setString(1, invoice.getIdInvoice());
            ps.setString(2, invoice.getNomorInvoice());
            ps.setString(3, invoice.getIdPemilik());
            ps.setDate(4, Date.valueOf(invoice.getTanggalInvoice()));
            ps.setBigDecimal(5, invoice.getTotalTagihan());
            ps.setString(
                6,
                invoice.getStatusPembayaran().getNilaiDatabase()
            );

            return ps.executeUpdate() > 0;
        }
    }

    // Mencari invoice berdasarkan ID
    public Invoice cariInvoice(String idInvoice)
            throws SQLException {

        String sql = "SELECT * FROM invoice WHERE id_invoice = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setString(1, idInvoice);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Invoice invoice = new Invoice(
                        rs.getString("id_invoice"),
                        rs.getString("nomor_invoice"),
                        rs.getString("id_pemilik"),
                        rs.getDate("tanggal_invoice").toLocalDate(),
                        rs.getBigDecimal("total_tagihan")
                    );

                    invoice.setStatusPembayaran(
                        StatusInvoice.fromDatabase(
                            rs.getString("status_pembayaran")
                        )
                    );

                    return invoice;
                }
            }
        }

        return null;
    }

    // Menyimpan pembayaran dan memperbarui status invoice
    public boolean simpanPembayaran(Pembayaran pembayaran)
            throws SQLException {

        String cekInvoice = "SELECT total_tagihan, status_pembayaran "
                + "FROM invoice WHERE id_invoice = ? FOR UPDATE";

        String insertPembayaran = "INSERT INTO pembayaran "
                + "(id_pembayaran, id_invoice, tanggal_bayar, "
                + "metode_pembayaran, jumlah_bayar, referensi_pembayaran) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        String updateInvoice = "UPDATE invoice "
                + "SET status_pembayaran = 'Lunas' "
                + "WHERE id_invoice = ?";

        boolean autoCommitAwal = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);

            BigDecimal totalTagihan;
            String status;

            try (PreparedStatement ps =
                    connection.prepareStatement(cekInvoice)) {

                ps.setString(1, pembayaran.getIdInvoice());

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        connection.rollback();
                        return false;
                    }

                    totalTagihan = rs.getBigDecimal("total_tagihan");
                    status = rs.getString("status_pembayaran");
                }
            }

            if (!"Belum Lunas".equals(status)
                    || pembayaran.getJumlahBayar() == null
                    || pembayaran.getJumlahBayar().compareTo(totalTagihan) != 0) {

                connection.rollback();
                return false;
            }

            try (PreparedStatement ps =
                    connection.prepareStatement(insertPembayaran)) {

                ps.setString(1, pembayaran.getIdPembayaran());
                ps.setString(2, pembayaran.getIdInvoice());
                ps.setTimestamp(
                    3,
                    Timestamp.valueOf(pembayaran.getTanggalBayar())
                );
                ps.setString(4, pembayaran.getMetodePembayaran());
                ps.setBigDecimal(5, pembayaran.getJumlahBayar());
                ps.setString(
                    6,
                    pembayaran.getReferensiPembayaran()
                );

                ps.executeUpdate();
            }

            try (PreparedStatement ps =
                    connection.prepareStatement(updateInvoice)) {

                ps.setString(1, pembayaran.getIdInvoice());
                ps.executeUpdate();
            }

            connection.commit();
            return true;

        } catch (SQLException e) {

            connection.rollback();
            throw e;

        } finally {

            connection.setAutoCommit(autoCommitAwal);
        }
    }

    // Mengambil laporan dari view v_laporan_transaksi
    public List<LaporanTransaksi> ambilLaporan(
            LocalDate tanggalMulai,
            LocalDate tanggalAkhir) throws SQLException {

        List<LaporanTransaksi> daftar = new ArrayList<>();

        String sql = "SELECT * FROM v_laporan_transaksi "
                + "WHERE tanggal_invoice BETWEEN ? AND ? "
                + "ORDER BY tanggal_invoice DESC";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tanggalMulai));
            ps.setDate(2, Date.valueOf(tanggalAkhir));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp tanggalBayarDB =
                            rs.getTimestamp("tanggal_bayar");

                    LocalDateTime tanggalBayar =
                            tanggalBayarDB == null
                            ? null
                            : tanggalBayarDB.toLocalDateTime();

                    LaporanTransaksi laporan =
                        new LaporanTransaksi(
                            rs.getString("id_invoice"),
                            rs.getString("nomor_invoice"),
                            rs.getDate("tanggal_invoice").toLocalDate(),
                            rs.getString("id_pemilik"),
                            rs.getString("nama_pemilik"),
                            rs.getBigDecimal("total_tagihan"),
                            rs.getString("status_pembayaran"),
                            rs.getString("metode_pembayaran"),
                            tanggalBayar,
                            rs.getBigDecimal("jumlah_bayar")
                        );

                    daftar.add(laporan);
                }
            }
        }

        return daftar;
    }

    // Menghitung total pendapatan invoice yang sudah lunas
    public BigDecimal hitungTotalPendapatan(
            LocalDate tanggalMulai,
            LocalDate tanggalAkhir) throws SQLException {

        String sql = "SELECT COALESCE(SUM(total_tagihan), 0) "
                + "AS total_pendapatan "
                + "FROM invoice "
                + "WHERE status_pembayaran = 'Lunas' "
                + "AND tanggal_invoice BETWEEN ? AND ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tanggalMulai));
            ps.setDate(2, Date.valueOf(tanggalAkhir));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("total_pendapatan");
                }
            }
        }

        return BigDecimal.ZERO;
    }
}