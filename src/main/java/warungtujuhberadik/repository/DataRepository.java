package warungtujuhberadik.repository;

import java.io.IOException;
import warungtujuhberadik.model.DatabaseData;

public interface DataRepository {
    DatabaseData muatData() throws IOException, ClassNotFoundException;
    void simpanData(DatabaseData data) throws IOException;
}
