package ph.butuan.smarttraffic.config;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface ConnectionProvider {
    Connection open() throws IOException, SQLException;
}
