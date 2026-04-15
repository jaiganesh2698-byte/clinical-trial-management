package com.ctms.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SchemaBootstrap {

    public void apply(Connection conn) throws SQLException, IOException {
        String sql = readResource("schema.sql");
        try (Statement st = conn.createStatement()) {
            for (String stmt : splitStatements(sql)) {
                if (!stmt.isBlank()) {
                    st.execute(stmt);
                }
            }
        }
    }

    private static String readResource(String name) throws IOException {
        try (InputStream in = SchemaBootstrap.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                throw new IOException("Missing classpath resource: " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Splits on semicolons that end a line (simple parser for our schema file).
     */
    private static String[] splitStatements(String sql) {
        return sql.split(";\\s*(?=\\R|$)");
    }
}
