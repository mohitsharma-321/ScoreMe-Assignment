package com.company;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Task4 {

    private DataSource dataSource;

    public List<ReportEntry> fetchMonthlyReport(String accountId, int month, int year)
            throws SQLException {

        // FIX: Used try-with-resources so Connection, PreparedStatement, and ResultSet
        //      are ALL closed automatically when the block exits even if an exception is
        //      thrown midway.  Original code returned without closing any of them,
        //      causing connection pool exhaustion after sustained load.

        try (Connection conn = dataSource.getConnection();                        // FIX: auto-closed
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM report_entries " +
                             "WHERE account_id = ? AND MONTH(entry_date) = ? " +
                             "AND YEAR(entry_date) = ?");                                 // FIX: auto-closed
             ResultSet rs = executeQuery(ps, accountId, month, year)) {           // FIX: auto-closed

            List<ReportEntry> entries = new ArrayList<>();
            while (rs.next()) {
                entries.add(mapRow(rs));
            }
            return entries;
        }
        // conn, ps, rs are closed here automatically by try-with-resources
    }

    //Helper to set parameter and execute
    private ResultSet executeQuery(PreparedStatement ps, String accountId,
                                   int month, int year) throws SQLException {
        ps.setString(1, accountId);
        ps.setInt(2, month);
        ps.setInt(3, year);
        return ps.executeQuery();
    }

    // Written to compile code successfully
    private ReportEntry mapRow(ResultSet rs) throws SQLException {
        return new ReportEntry(); // production logic unchanged
    }

    static class ReportEntry {}

}
