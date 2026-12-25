package com.pawcare.keuangan;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Layanan integrasi Payment Gateway menggunakan Midtrans Snap REST API (Sandbox).
 * Menggunakan java.net.http.HttpClient bawaan JDK 22 (tanpa library eksternal tambahan).
 *
 * Jika MIDTRANS_SERVER_KEY belum diisi, otomatis berjalan dalam Mode Simulasi Lokal
 * agar alur pembayaran tetap dapat diuji di browser.
 */
public class PaymentGatewayService {

    private final HttpClient httpClient;

    public PaymentGatewayService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public static class PaymentResult {
        private final boolean sukses;
        private final boolean modeSimulasi;
        private final String orderId;
        private final String token;
        private final String redirectUrl;
        private final String pesan;
        private final String rawResponse;

        public PaymentResult(boolean sukses, boolean modeSimulasi, String orderId,
                             String token, String redirectUrl, String pesan, String rawResponse) {
            this.sukses = sukses;
            this.modeSimulasi = modeSimulasi;
            this.orderId = orderId;
            this.token = token;
            this.redirectUrl = redirectUrl;
            this.pesan = pesan;
            this.rawResponse = rawResponse;
        }

        public boolean isSukses() { return sukses; }
        public boolean isModeSimulasi() { return modeSimulasi; }
        public String getOrderId() { return orderId; }
        public String getToken() { return token; }
        public String getRedirectUrl() { return redirectUrl; }
        public String getPesan() { return pesan; }
        public String getRawResponse() { return rawResponse; }
    }

    /**
     * Membuat transaksi pembayaran baru di Midtrans Snap API (POST /snap/v1/transactions).
     */
    public PaymentResult buatTransaksi(String orderId, BigDecimal grossAmount,
                                       String namaPelanggan, String metodePilihan) {
        if (orderId == null || orderId.isBlank()) {
            return new PaymentResult(false, true, "", "", "", "Order ID tidak boleh kosong.", "");
        }
        if (grossAmount == null || grossAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return new PaymentResult(false, true, orderId, "", "", "Nominal pembayaran harus lebih dari 0.", "");
        }

        long amountLong = grossAmount.longValue();
        String safeName = escapeJson(namaPelanggan == null || namaPelanggan.isBlank() ? "Pelanggan PawCare" : namaPelanggan);
        String enabledPaymentsJson = buildEnabledPayments(metodePilihan);

        String payload = "{"
                + "\"transaction_details\":{"
                + "\"order_id\":\"" + escapeJson(orderId) + "\","
                + "\"gross_amount\":" + amountLong
                + "},"
                + "\"customer_details\":{"
                + "\"first_name\":\"" + safeName + "\""
                + "},"
                + "\"enabled_payments\":" + enabledPaymentsJson
                + "}";

        // Jika Server Key belum dikonfigurasi, jalankan Mode Simulasi Sandbox Lokal
        if (!PaymentGatewayConfig.isLiveSandboxConfigured()) {
            String fakeToken = "SIM-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
            String fakeUrl = "https://app.sandbox.midtrans.com/snap/v2/vtweb/" + fakeToken;
            String simRaw = "{\"token\":\"" + fakeToken + "\",\"redirect_url\":\"" + fakeUrl + "\",\"mode\":\"SIMULASI_LOKAL\"}";
            return new PaymentResult(
                    true,
                    true,
                    orderId,
                    fakeToken,
                    fakeUrl,
                    "Transaksi dibuat dalam Mode Simulasi (MIDTRANS_SERVER_KEY belum diisi).",
                    simRaw
            );
        }

        try {
            String authHeader = buildBasicAuth(PaymentGatewayConfig.getServerKey());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(PaymentGatewayConfig.SNAP_API_URL))
                    .timeout(Duration.ofSeconds(20))
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("Authorization", authHeader)
                    .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String body = response.body();

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                String token = extractJsonString(body, "token");
                String redirectUrl = extractJsonString(body, "redirect_url");
                return new PaymentResult(
                        true,
                        false,
                        orderId,
                        token,
                        redirectUrl,
                        "Berhasil terhubung ke Midtrans Snap Sandbox API (HTTP " + response.statusCode() + ").",
                        body
                );
            } else {
                return new PaymentResult(
                        false,
                        false,
                        orderId,
                        "",
                        "",
                        "Midtrans menolak request (HTTP " + response.statusCode() + "). Periksa Server Key atau Order ID.",
                        body
                );
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return new PaymentResult(
                    false,
                    false,
                    orderId,
                    "",
                    "",
                    "Gagal menghubungi server Midtrans: " + e.getMessage(),
                    ""
            );
        }
    }

    /**
     * Memverifikasi signature_key dari HTTP Notification Webhook Midtrans.
     * Rumus resmi Midtrans: SHA-512(order_id + status_code + gross_amount + server_key)
     */
    public boolean verifikasiSignatureWebhook(String orderId, String statusCode,
                                              String grossAmount, String signatureKey) {
        if (!PaymentGatewayConfig.isLiveSandboxConfigured()) {
            return true;
        }
        if (orderId == null || statusCode == null || grossAmount == null || signatureKey == null) {
            return false;
        }
        String raw = orderId + statusCode + grossAmount + PaymentGatewayConfig.getServerKey();
        String expected = sha512Hex(raw);
        return expected.equalsIgnoreCase(signatureKey.trim());
    }

    private String buildEnabledPayments(String metodePilihan) {
        if ("QRIS".equalsIgnoreCase(metodePilihan)) {
            return "[\"other_qris\",\"gopay\",\"shopeepay\"]";
        } else if ("Transfer Bank".equalsIgnoreCase(metodePilihan)) {
            return "[\"bca_va\",\"bni_va\",\"bri_va\",\"permata_va\",\"echannel\"]";
        }
        return "[\"other_qris\",\"gopay\",\"bca_va\",\"bni_va\",\"bri_va\"]";
    }

    private String buildBasicAuth(String serverKey) {
        String encoded = Base64.getEncoder()
                .encodeToString((serverKey + ":").getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    public static String extractJsonString(String json, String key) {
        if (json == null || key == null) {
            return "";
        }
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String sha512Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-512 tidak tersedia.", e);
        }
    }
}
