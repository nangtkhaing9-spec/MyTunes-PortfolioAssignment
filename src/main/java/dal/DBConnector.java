package dal;

import java.sql.Connection;
import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.microsoft.sqlserver.jdbc.SQLServerException;



public class DBConnector {
    private final SQLServerDataSource ds;

    public DBConnector()
    {
        ds = new SQLServerDataSource();
        ds.setServerName("10.176.111.34");
        ds.setDatabaseName("CS2026b_e_19_MT");
        ds.setPortNumber(1433);
        ds.setUser("CS2026b_e_19");
        ds.setPassword("CS2026bE19#26");
        ds.setTrustServerCertificate(true);
    }

    public Connection getConnection() throws SQLServerException
    {
        return ds.getConnection();
    }
}
