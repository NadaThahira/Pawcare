package com.pawcare.rekam;

import com.pawcare.hewan.Hewan;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Mengelola rekam kesehatan seluruh hewan (key = id hewan). */
public class RekamKesehatanService implements Serializable {

    private static final long serialVersionUID = 1L;

    private Map<String, RekamKesehatan> daftarRekam;

    public RekamKesehatanService() {
        this.daftarRekam = new HashMap<>();
    }

    /** Ambil rekam milik hewan; dibuat baru jika belum ada (komposisi). */
    public RekamKesehatan getRekam(Hewan hewan) {
        if (hewan == null) {
            throw new IllegalArgumentException("Hewan wajib diisi.");
        }
        return daftarRekam.computeIfAbsent(hewan.getId(),
                idHewan -> new RekamKesehatan("RK-" + idHewan, hewan));
    }

    public void tambahCatatan(Hewan hewan, CatatanMedis catatan) {
        getRekam(hewan).tambahCatatan(catatan);
    }

    public List<CatatanMedis> getRiwayat(Hewan hewan) {
        RekamKesehatan rekam = (hewan == null) ? null : daftarRekam.get(hewan.getId());
        if (rekam == null) {
            return Collections.unmodifiableList(new ArrayList<>());
        }
        return rekam.getRiwayat();
    }

    /** Dipakai HewanService sebelum menghapus hewan/pemilik. */
    public boolean adaRiwayat(String idHewan) {
        RekamKesehatan rekam = daftarRekam.get(idHewan);
        return rekam != null && !rekam.getRiwayat().isEmpty();
    }
}
