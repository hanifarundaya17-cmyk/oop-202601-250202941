package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Penangan pengecualian terpusat untuk seluruh REST controller agar setiap kesalahan
 * dikembalikan dalam format JSON seragam {@link KesalahanApi}.
 *
 * <p>Ringkasan pemetaan status HTTP:
 * <ul>
 *   <li>{@link AsetTidakDitemukanException}, {@link PeminjamanTidakDitemukanException} &rarr; {@code 404 Not Found}</li>
 *   <li>{@link AsetSudahAdaException}, {@link PeminjamanBentrokException}, {@link KuotaHabisException},
 *       {@link StatusTidakSahException} &rarr; {@code 409 Conflict}</li>
 *   <li>{@link MethodArgumentNotValidException}, {@link IllegalArgumentException} &rarr; {@code 400 Bad Request}</li>
 *   <li>{@link DataAksesException} &rarr; {@code 500 Internal Server Error}</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(AsetTidakDitemukanException e) {
        KesalahanApi body = new KesalahanApi(HttpStatus.NOT_FOUND.value(), e.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> tanganiSudahAda(AsetSudahAdaException e) {
        KesalahanApi body = new KesalahanApi(HttpStatus.CONFLICT.value(), e.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            String pesan = fieldError.getDefaultMessage() == null ? "Tidak valid" : fieldError.getDefaultMessage();
            kesalahan.merge(fieldError.getField(), pesan, (lama, baru) -> lama + "; " + baru);
        }
        KesalahanApi body = new KesalahanApi(HttpStatus.BAD_REQUEST.value(), "Validasi permintaan gagal", kesalahan);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> tanganiArgumenTidakValid(IllegalArgumentException e) {
        KesalahanApi body = new KesalahanApi(HttpStatus.BAD_REQUEST.value(), e.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(PeminjamanTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tanganiPeminjamanTidakDitemukan(PeminjamanTidakDitemukanException e) {
        KesalahanApi body = new KesalahanApi(HttpStatus.NOT_FOUND.value(), e.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler({
        PeminjamanBentrokException.class,
        KuotaHabisException.class,
        StatusTidakSahException.class
    })
    public ResponseEntity<KesalahanApi> tanganiKonflikPeminjaman(RuntimeException e) {
        KesalahanApi body = new KesalahanApi(HttpStatus.CONFLICT.value(), e.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> tanganiDataAkses(DataAksesException e) {
        KesalahanApi body = new KesalahanApi(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
