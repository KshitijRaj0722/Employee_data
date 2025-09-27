package com.example.jdbc;

import java.sql.*;

public class InsertEmployees {
    // Change these to match your MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/Connect_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "example_user";
    private static final String PASS = "kv@070322";

    public static void main(String[] args) {
        String createTableSql = """
            CREATE TABLE IF NOT EXISTS employees (
              empcode INT PRIMARY KEY,
              empname VARCHAR(100),
              empage INT,
              esalary INT
            )
            """;

        String insertSql = "INSERT INTO employees (empcode, empname, empage, esalary) VALUES (?, ?, ?, ?)";

        // Data from the screenshot
        Object[][] employees = new Object[][] {
                {101, "Jenny",   25, 10000},
                {102, "Jacky",   30, 20000},
                {103, "Joe",     20, 40000},
                {104, "John",    40, 80000},
                {105, "Shameer", 25, 90000}
        };

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(false);

            // Ensure table exists
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(createTableSql);
            }

            // Batch insert
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                for (Object[] e : employees) {
                    ps.setInt(1, (Integer) e[0]);
                    ps.setString(2, (String) e[1]);
                    ps.setInt(3, (Integer) e[2]);
                    ps.setInt(4, (Integer) e[3]);
                    ps.addBatch();
                }

                int[] results = ps.executeBatch();
                conn.commit();
                System.out.println("Inserted rows (batch size): " + results.length);
            } catch (BatchUpdateException bue) {
                conn.rollback();
                System.err.println("Batch failed, rolled back.");
                bue.printStackTrace();
            }

            // Read back and print
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM employees ORDER BY empcode")) {
                System.out.println("empcode | empname | empage | esalary");
                while (rs.next()) {
                    System.out.printf("%7d | %-7s | %6d | %7d%n",
                            rs.getInt("empcode"),
                            rs.getString("empname"),
                            rs.getInt("empage"),
                            rs.getInt("esalary"));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}

