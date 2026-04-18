import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class ReportDAO {

    private DataSource dataSource;

    public List<ReportEntry> fetchMonthlyReport(String accountId,
                                                int month, int year)
            throws SQLException {

        List<ReportEntry> entries = new ArrayList<>();

        // FIX: Wrapped all 3 resources in try-with-resources.
        // Previously conn, ps, rs were never closed — after 6 hours
        // the connection pool ran out of available connections and hung.
        // try-with-resources automatically closes in correct order:
        // ResultSet → PreparedStatement → Connection, even if exception occurs.
        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM report_entries " +
                                "WHERE account_id = ? AND MONTH(entry_date) = ? " +
                                "AND YEAR(entry_date) = ?"
                )
        ) {
            ps.setString(1, accountId);
            ps.setInt(2, month);
            ps.setInt(3, year);

            // FIX: ResultSet also wrapped in its own try-with-resources
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapRow(rs));
                }
            }
        }

        return entries;
    }

    // Stub
    class ReportEntry {}

    private ReportEntry mapRow(ResultSet rs) throws SQLException {
        // mapRow() unchanged as per constraint
        return new ReportEntry();
    }
}