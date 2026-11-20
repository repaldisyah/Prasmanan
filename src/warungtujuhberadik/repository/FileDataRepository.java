package warungtujuhberadik.repository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import warungtujuhberadik.config.DataAwal;
import warungtujuhberadik.model.DatabaseData;

public final class FileDataRepository implements DataRepository {
    private final Path lokasiFile;
    private DatabaseData cache;

    public FileDataRepository(Path lokasiFile) {
        this.lokasiFile = Objects.requireNonNull(lokasiFile, "Lokasi file wajib diisi.");
    }

    @Override
    public synchronized DatabaseData muatData() throws IOException, ClassNotFoundException {
        if (cache != null) return cache;
        if (Files.notExists(lokasiFile)) {
            cache = DataAwal.buat();
            simpanData(cache);
            return cache;
        }
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(lokasiFile))) {
            Object data = input.readObject();
            if (!(data instanceof DatabaseData databaseData)) {
                throw new IOException("Format data tidak dikenali.");
            }
            cache = databaseData;
            return cache;
        }
    }

    @Override
    public synchronized void simpanData(DatabaseData data) throws IOException {
        Objects.requireNonNull(data, "Data tidak boleh null.");
        Path induk = lokasiFile.toAbsolutePath().getParent();
        if (induk != null) Files.createDirectories(induk);
        Path sementara = lokasiFile.resolveSibling(lokasiFile.getFileName() + ".tmp");
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(sementara))) {
                output.writeObject(data);
                output.flush();
            }
            try {
                Files.move(sementara, lokasiFile, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(sementara, lokasiFile, StandardCopyOption.REPLACE_EXISTING);
            }
            cache = data;
        } finally {
            Files.deleteIfExists(sementara);
        }
    }
}
