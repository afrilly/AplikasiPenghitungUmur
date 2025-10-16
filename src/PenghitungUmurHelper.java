import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;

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
}
