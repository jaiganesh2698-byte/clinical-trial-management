package com.ctms.repository;

import com.ctms.db.DataSourceFactory;
import com.ctms.model.Investigator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InvestigatorRepository {

    private final DataSourceFactory dataSource;

    public InvestigatorRepository(DataSourceFactory dataSource) {
        this.dataSource = dataSource;
    }

    public long insert(Investigator inv) throws SQLException {
        String sql = "INSERT INTO investigator (site_id, full_name, email) VALUES (?, ?, ?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, inv.siteId());
            ps.setString(2, inv.fullName());
            ps.setString(3, inv.email());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("No generated key for investigator insert");
    }

    public List<Investigator> findBySiteId(long siteId) throws SQLException {
        String sql = "SELECT id, site_id, full_name, email FROM investigator WHERE site_id = ? ORDER BY id";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, siteId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Investigator> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Investigator(
                            rs.getLong("id"),
                            rs.getLong("site_id"),
                            rs.getString("full_name"),
                            rs.getString("email")
                    ));
                }
                return list;
            }
        }
    }
}
