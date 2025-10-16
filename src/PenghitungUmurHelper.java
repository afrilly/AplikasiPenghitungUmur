import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import java.util.function.Supplier;
import javax.swing.JTextArea;
import org.json.JSONArray;
import org.json.JSONObject;

public class PenghitungUmurHelper {

    // Hitung umur (tahun, bulan, hari)
    public static String hitungUmur(Date tanggalLahir) {
        if (tanggalLahir == null) {
            return "Tanggal belum dipilih!";
        }

        LocalDate tglLahir = tanggalLahir.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate hariIni = LocalDate.now();

        if (tglLahir.isAfter(hariIni)) {
            return "Tanggal lahir tidak valid!";
        }

        Period p = Period.between(tglLahir, hariIni);

        return p.getYears() + " Tahun, " +
               p.getMonths() + " Bulan, " +
               p.getDays() + " Hari";
    }

    // Hitung ulang tahun berikutnya
    public static LocalDate ulangTahunBerikutnya(Date tanggalLahir) {
        if (tanggalLahir == null) {
            return null;
        }

        LocalDate tglLahir = tanggalLahir.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate hariIni = LocalDate.now();

        LocalDate nextBirthday = tglLahir.withYear(hariIni.getYear());
        if (!nextBirthday.isAfter(hariIni)) {
            nextBirthday = nextBirthday.plusYears(1);
        }

        return nextBirthday;
    }

    // Fungsi untuk menghitung umur
    public String hitungUmurDetail(LocalDate lahir, LocalDate sekarang) {
        java.time.Period period = java.time.Period.between(lahir, sekarang);
        return period.getYears() + " tahun, " + period.getMonths() + " bulan, " + period.getDays() + " hari";
    }

    // Menghitung ulang tahun berikutnya
    public LocalDate hariUlangTahunBerikutnya(LocalDate lahir, LocalDate sekarang) {
        LocalDate ulangTahunBerikutnya = lahir.withYear(sekarang.getYear());
        if (!ulangTahunBerikutnya.isAfter(sekarang)) {
            ulangTahunBerikutnya = ulangTahunBerikutnya.plusYears(1);
        }
        return ulangTahunBerikutnya;
    }

    // Menerjemahkan hari ke bahasa Indonesia
    public String getDayOfWeekInIndonesian(LocalDate date) {
        switch (date.getDayOfWeek()) {
            case MONDAY: return "Senin";
            case TUESDAY: return "Selasa";
            case WEDNESDAY: return "Rabu";
            case THURSDAY: return "Kamis";
            case FRIDAY: return "Jumat";
            case SATURDAY: return "Sabtu";
            case SUNDAY: return "Minggu";
            default: return "";
        }
    }

    // 🔹 Fungsi baru: Menampilkan peristiwa penting baris per baris
    public void getPeristiwaBarisPerBaris(LocalDate tanggal, JTextArea txtAreaPeristiwa, Supplier<Boolean> shouldStop) {
        try {
            if (shouldStop.get()) return;

            String urlString = "https://byabbe.se/on-this-day/" + tanggal.getMonthValue() + "/" + tanggal.getDayOfMonth() + "/events.json";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                throw new Exception("HTTP response code: " + responseCode);
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                if (shouldStop.get()) {
                    in.close();
                    conn.disconnect();
                    javax.swing.SwingUtilities.invokeLater(() -> txtAreaPeristiwa.setText("Pengambilan data dibatalkan.\n"));
                    return;
                }
                content.append(inputLine);
            }
            in.close();
            conn.disconnect();

            JSONObject json = new JSONObject(content.toString());
            JSONArray events = json.getJSONArray("events");

            for (int i = 0; i < events.length(); i++) {
                if (shouldStop.get()) {
                    javax.swing.SwingUtilities.invokeLater(() -> txtAreaPeristiwa.setText("Pengambilan data dibatalkan.\n"));
                    return;
                }

                JSONObject event = events.getJSONObject(i);
                String year = event.getString("year");
                String description = event.getString("description");
                String peristiwa = year + ": " + description;

                javax.swing.SwingUtilities.invokeLater(() -> txtAreaPeristiwa.append(peristiwa + "\n"));
            }

            if (events.length() == 0) {
                javax.swing.SwingUtilities.invokeLater(() -> txtAreaPeristiwa.setText("Tidak ada peristiwa penting pada tanggal ini."));
            }

        } catch (Exception e) {
            javax.swing.SwingUtilities.invokeLater(() -> txtAreaPeristiwa.setText("Gagal mendapatkan data peristiwa: " + e.getMessage()));
        }
    }
}


