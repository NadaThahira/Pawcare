package com.pawcare.keuangan;

/**
 * Konfigurasi Payment Gateway Midtrans (Sandbox).
 *
 * Cara mengaktifkan koneksi live ke Midtrans Sandbox:
 * 1. Daftar gratis di https://dashboard.sandbox.midtrans.com/
 * 2. Ambil Server Key (contoh: SB-Mid-server-xxxx) dan Client Key (contoh: SB-Mid-client-xxxx)
 *    dari menu Settings -> Access Keys.
 * 3. Set environment variable MIDTRANS_SERVER_KEY dan MIDTRANS_CLIENT_KEY,
 *    atau isi langsung pada konstanta DEFAULT_SERVER_KEY / DEFAULT_CLIENT_KEY di bawah.
 */
public class PaymentGatewayConfig {

    public static final String SNAP_API_URL = "https://app.sandbox.midtrans.com/snap/v1/transactions";
    public static final String CORE_STATUS_URL = "https://api.sandbox.midtrans.com/v2/";

    // Isi dengan key dari Midtrans Sandbox Dashboard jika tidak memakai environment variable
    private static final String DEFAULT_SERVER_KEY = "SB-Mid-server-sBCBBgZcywPUMVd9GpwWcE9V";
    private static final String DEFAULT_CLIENT_KEY = "Mid-client-qTg2FtG_zqpdE78U";

    public static String getServerKey() {
        String env = System.getenv("MIDTRANS_SERVER_KEY");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return DEFAULT_SERVER_KEY;
    }

    public static String getClientKey() {
        String env = System.getenv("MIDTRANS_CLIENT_KEY");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return DEFAULT_CLIENT_KEY;
    }

    public static boolean isLiveSandboxConfigured() {
        String key = getServerKey();
        return key != null && !key.isBlank() && !key.startsWith("ISI_");
    }
}
