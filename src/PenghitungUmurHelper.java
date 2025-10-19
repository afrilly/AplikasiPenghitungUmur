import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JTextArea;
import org.json.JSONArray;
import org.json.JSONObject;

public class PenghitungUmurHelper {

    // === Hitung Umur ===
    public static String hitungUmur(Date tanggalLahir) {
        if (tanggalLahir == null) return "Tanggal belum dipilih!";
        LocalDate tglLahir = tanggalLahir.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate hariIni = LocalDate.now();
        if (tglLahir.isAfter(hariIni)) return "Tanggal lahir tidak valid!";
        Period p = Period.between(tglLahir, hariIni);
        return p.getYears() + " Tahun, " + p.getMonths() + " Bulan, " + p.getDays() + " Hari";
    }

    // === Ulang Tahun Berikutnya ===
    public static LocalDate ulangTahunBerikutnya(Date tanggalLahir) {
        if (tanggalLahir == null) return null;
        LocalDate tglLahir = tanggalLahir.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate hariIni = LocalDate.now();
        LocalDate next = tglLahir.withYear(hariIni.getYear());
        if (!next.isAfter(hariIni)) next = next.plusYears(1);
        return next;
    }

    // === Ambil Peristiwa dan Terjemahkan (Versi Cepat) ===
   public void getPeristiwaCepat(LocalDate tanggalLahir, javax.swing.JTextArea txtAreaPeristiwa) {
    new Thread(() -> {
        try {
            // Panggil API untuk ambil data peristiwa
            String apiUrl = "https://history.muffinlabs.com/date/" +
                    tanggalLahir.getMonthValue() + "/" + tanggalLahir.getDayOfMonth();

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) response.append(inputLine);
            in.close();
            conn.disconnect();

            JSONObject json = new JSONObject(response.toString());
            JSONObject data = json.getJSONObject("data");
            JSONArray events = data.getJSONArray("Events");

            StringBuilder hasil = new StringBuilder("📅 Peristiwa penting pada tanggal ini:\n\n");

            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.getJSONObject(i);
                String year = event.optString("year", "????");
                String description = event.optString("text", "(tanpa deskripsi)");

                // ✅ TERJEMAHKAN KE BAHASA INDONESIA
                String translated = translateToIndonesian(description);

                hasil.append("• ").append(year).append(": ").append(translated).append("\n");
            }

            // Tampilkan hasil ke text area
            javax.swing.SwingUtilities.invokeLater(() -> txtAreaPeristiwa.setText(hasil.toString()));

        } catch (Exception e) {
            javax.swing.SwingUtilities.invokeLater(() -> 
                txtAreaPeristiwa.setText("⚠️ Gagal mengambil data peristiwa: " + e.getMessage())
            );
        }
    }).start();
}


    // === Fungsi Terjemahan Otomatis ke Bahasa Indonesia ===
    private String translateToIndonesian(String text) {
    try {
        // Pastikan teks diencode dengan benar agar tidak error di URL
        String encodedText = java.net.URLEncoder.encode(text, "UTF-8");
        String apiUrl = "https://api.mymemory.translated.net/get?q=" + encodedText + "&langpair=en|id";

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(4000); // batas waktu 4 detik
        conn.setReadTimeout(4000);

        // Baca hasil respons
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();
        conn.disconnect();

        // Parsing JSON hasil dari API MyMemory
        JSONObject json = new JSONObject(response.toString());

        // Cek apakah sukses
        if (json.has("responseData")) {
            JSONObject data = json.getJSONObject("responseData");
            String translated = data.optString("translatedText", "");

            // Jika hasilnya kosong, fallback ke teks asli
            if (translated == null || translated.isEmpty()) {
                return text;
            }

            return translated; // ✅ hasil terjemahan benar
        } else {
            return text; // fallback kalau format JSON tidak sesuai
        }

    } catch (Exception e) {
        // Jika ada error (misal koneksi lambat), tampilkan teks asli
        return text;
    }
}

    }
