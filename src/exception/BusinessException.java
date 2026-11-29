package exception;

/**
 * Custom exception untuk pelanggaran aturan bisnis / validasi.
 * Dilempar oleh lapisan service, ditangkap oleh view untuk ditampilkan ke pengguna.
 * Bersifat checked agar pemanggil wajib menanganinya.
 */
public class BusinessException extends Exception {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }

    // Overloading: membungkus penyebab asli (mis. SQLException dari DAO)
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
