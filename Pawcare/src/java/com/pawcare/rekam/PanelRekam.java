package com.pawcare.rekam;

import com.pawcare.booking.DokterHewan;
import com.pawcare.booking.Staf;
import com.pawcare.hewan.Hewan;
import com.pawcare.hewan.HewanService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/* Alur: cari hewan -> pilih hewan -> lihat identitas hewan, pemilik, dan riwayat
 * -> tambah catatan pemeriksaan (petugas: dokter hewan) atau catatan grooming.
 */
public class PanelRekam extends JPanel {

    private static final String TIPE_PEMERIKSAAN = "Pemeriksaan";
    private static final String TIPE_GROOMING = "Grooming";

    private final RekamKesehatanService rekamService;
    private final HewanService hewanService;
    private final List<Staf> daftarStaf;

    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<Hewan> cmbHewan = new JComboBox<>();
    private final JLabel lblIdentitas = new JLabel("Belum ada hewan dipilih.");
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Tipe", "Petugas", "Ringkasan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{TIPE_PEMERIKSAAN, TIPE_GROOMING});
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<Staf> cmbPetugas = new JComboBox<>();
    private final JTextField txtKeterangan = new JTextField(20);
    private final JTextField txtDiagnosis = new JTextField(15);
    private final JTextField txtResep = new JTextField(15);
    private final JTextField txtBerat = new JTextField(6);
    private final JTextField txtKondisiKulit = new JTextField(15);
    private final JCheckBox chkKutu = new JCheckBox("Ada kutu");
    private final JPanel panelPemeriksaan = new JPanel(new GridLayout(0, 2, 5, 5));
    private final JPanel panelGrooming = new JPanel(new GridLayout(0, 2, 5, 5));

    public PanelRekam(RekamKesehatanService rekamService, HewanService hewanService, List<Staf> daftarStaf) {
        this.rekamService = rekamService;
        this.hewanService = hewanService;
        this.daftarStaf = daftarStaf;
        bangunTampilan();
        muatPetugas();
    }

    private void bangunTampilan() {
        setLayout(new BorderLayout(8, 8));

        // Atas: cari hewan + identitas hewan dan pemilik
        JPanel atas = new JPanel(new BorderLayout());
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari Hewan");
        baris1.add(new JLabel("Nama/ID hewan:"));
        baris1.add(txtCari);
        baris1.add(btnCari);
        baris1.add(cmbHewan);
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris2.add(lblIdentitas);
        atas.add(baris1, BorderLayout.NORTH);
        atas.add(baris2, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        // Tengah: tabel riwayat
        add(new JScrollPane(new JTable(modelTabel)), BorderLayout.CENTER);

        // Bawah: form tambah catatan
        panelPemeriksaan.add(new JLabel("Diagnosis:"));
        panelPemeriksaan.add(txtDiagnosis);
        panelPemeriksaan.add(new JLabel("Resep:"));
        panelPemeriksaan.add(txtResep);
        panelPemeriksaan.add(new JLabel("Berat (kg):"));
        panelPemeriksaan.add(txtBerat);

        panelGrooming.add(new JLabel("Kondisi kulit:"));
        panelGrooming.add(txtKondisiKulit);
        panelGrooming.add(new JLabel(""));
        panelGrooming.add(chkKutu);
        panelGrooming.setVisible(false);

        JPanel umum = new JPanel(new GridLayout(0, 2, 5, 5));
        umum.add(new JLabel("Tipe catatan:"));
        umum.add(cmbTipe);
        umum.add(new JLabel("Tanggal (yyyy-MM-dd):"));
        umum.add(txtTanggal);
        umum.add(new JLabel("Petugas:"));
        umum.add(cmbPetugas);
        umum.add(new JLabel("Keterangan:"));
        umum.add(txtKeterangan);

        JButton btnSimpan = new JButton("Simpan Catatan");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createTitledBorder("Tambah catatan"));
        form.add(umum);
        form.add(panelPemeriksaan);
        form.add(panelGrooming);
        form.add(btnSimpan);
        add(form, BorderLayout.SOUTH);

        // Aksi
        btnCari.addActionListener(e -> cariHewan());
        cmbHewan.addActionListener(e -> tampilkanRiwayat());
        cmbTipe.addActionListener(e -> {
            boolean pemeriksaan = TIPE_PEMERIKSAAN.equals(cmbTipe.getSelectedItem());
            panelPemeriksaan.setVisible(pemeriksaan);
            panelGrooming.setVisible(!pemeriksaan);
            muatPetugas();
            revalidate();
        });
        btnSimpan.addActionListener(e -> simpanCatatan());
    }

    /**
     * Catatan pemeriksaan hanya boleh dibuat dokter hewan, jadi daftar petugas
     * difilter. Catatan grooming boleh dibuat petugas mana pun (Groomer/DokterHewan).
     */
    private void muatPetugas() {
        boolean pemeriksaan = TIPE_PEMERIKSAAN.equals(cmbTipe.getSelectedItem());
        cmbPetugas.removeAllItems();
        for (Staf s : daftarStaf) {
            if (!pemeriksaan || s instanceof DokterHewan) {
                cmbPetugas.addItem(s);
            }
        }
    }

    private void cariHewan() {
        cmbHewan.removeAllItems();
        try {
            List<Hewan> hasil = hewanService.cariHewan(txtCari.getText().trim());
            for (Hewan h : hasil) {
                cmbHewan.addItem(h);
            }
            if (hasil.isEmpty()) {
                modelTabel.setRowCount(0);
                lblIdentitas.setText("Belum ada hewan dipilih.");
                JOptionPane.showMessageDialog(this, "Hewan tidak ditemukan.");
            }
        } catch (SQLException ex) {
            modelTabel.setRowCount(0);
            lblIdentitas.setText("Belum ada hewan dipilih.");
            JOptionPane.showMessageDialog(this, "Gagal mencari hewan: " + ex.getMessage());
        }
    }

    private void tampilkanRiwayat() {
        modelTabel.setRowCount(0);
        Hewan hewan = (Hewan) cmbHewan.getSelectedItem();
        if (hewan == null) {
            return;
        }
        lblIdentitas.setText("Hewan: " + hewan.getId() + " - " + hewan.getNama()
                + " (" + hewan.getJenis() + ")  |  Pemilik: " + hewan.getPemilik().getId()
                + " - " + hewan.getPemilik().getNama() + " (" + hewan.getPemilik().getNoHp() + ")");
        for (CatatanMedis c : rekamService.getRiwayat(hewan)) {
            modelTabel.addRow(new Object[]{
                c.getId(), c.getTanggal(), c.getTipe(), c.getPetugas().getNama(), c.ringkasan()
            });
        }
    }

    private void simpanCatatan() {
        Hewan hewan = (Hewan) cmbHewan.getSelectedItem();
        Staf petugas = (Staf) cmbPetugas.getSelectedItem();
        if (hewan == null) {
            pesan("Pilih hewan terlebih dahulu.");
            return;
        }
        if (petugas == null) {
            pesan("Pilih petugas pencatat terlebih dahulu.");
            return;
        }
        try {
            LocalDate tanggal = LocalDate.parse(txtTanggal.getText().trim());
            String id = buatIdCatatan();
            String ket = txtKeterangan.getText();
            CatatanMedis catatan;
            if (TIPE_PEMERIKSAAN.equals(cmbTipe.getSelectedItem())) {
                double berat = Double.parseDouble(txtBerat.getText().trim().replace(',', '.'));
                catatan = new CatatanPemeriksaan(id, tanggal, ket, petugas,
                        txtDiagnosis.getText(), txtResep.getText(), berat);
            } else {
                catatan = new CatatanGrooming(id, tanggal, ket, petugas,
                        txtKondisiKulit.getText(), chkKutu.isSelected());
            }
            rekamService.tambahCatatan(hewan, catatan);
            tampilkanRiwayat();
            bersihkanForm();
        } catch (DateTimeParseException ex) {
            pesan("Format tanggal harus yyyy-MM-dd, contoh 2026-11-30.");
        } catch (NumberFormatException ex) {
            pesan("Berat harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            pesan(ex.getMessage());
        }
    }

    /** ID unik untuk catatan baru, misalnya C3F9A1B2. */
    private String buatIdCatatan() {
        return "C" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void bersihkanForm() {
        txtKeterangan.setText("");
        txtDiagnosis.setText("");
        txtResep.setText("");
        txtBerat.setText("");
        txtKondisiKulit.setText("");
        chkKutu.setSelected(false);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }
}
