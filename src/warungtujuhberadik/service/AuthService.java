package warungtujuhberadik.service;

import java.util.Arrays;
import java.util.Objects;
import warungtujuhberadik.model.DatabaseData;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.repository.DataRepository;
import warungtujuhberadik.util.PasswordUtil;

public final class AuthService {
    private final DataRepository repository;

    public AuthService(DataRepository repository) { this.repository = Objects.requireNonNull(repository); }

    public Pengguna login(String username, char[] password) {
        try {
            DatabaseData data = data();
            String namaPengguna = username == null ? "" : username.trim();
            for (Pengguna pengguna : data.getPengguna()) {
                if (pengguna.getUsername().equals(namaPengguna)
                        && PasswordUtil.verifikasi(password == null ? new char[0] : password,
                                pengguna.getPasswordHash())) {
                    return pengguna;
                }
            }
            throw new IllegalArgumentException("Username atau password salah.");
        } finally {
            if (password != null) Arrays.fill(password, '\0');
        }
    }

    public String cariNamaPengguna(String idUser) {
        return data().getPengguna().stream().filter(p -> p.getIdUser().equals(idUser))
                .map(Pengguna::getNama).findFirst().orElse("");
    }

    private DatabaseData data() {
        try { return repository.muatData(); }
        catch (Exception e) { throw new IllegalStateException("Data pengguna tidak dapat dimuat.", e); }
    }
}
