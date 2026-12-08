package ph.butuan.smarttraffic.config;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConnectionCheck {
    private DatabaseConnectionCheck() {
    }

    public static void main(String[] args) throws IOException, SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (!connection.isValid(5)) {
                throw new SQLException("The MySQL connection did not pass the validity check.");
            }
            System.out.println("MySQL connection successful.");
        }
    }
}
