package com.ctms.repository;

import com.ctms.db.DataSourceFactory;
import com.ctms.model.Site;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SiteRepository {

    private final DataSourceFactory dataSource;

    public SiteRepository(DataSourceFactory dataSource) {
        this.dataSource = dataSource;
    }

    public long insert(Site site) throws SQLException {
        String sql = "INSERT INTO site (trial_id, name, country) VALUES (?, ?, ?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, site.trialId());
            ps.setString(2, site.name());
            ps.setString(3, site.country());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("No generated key for site insert");
    }

    public List<Site> findByTrialId(long trialId) throws SQLException {
        String sql = "SELECT id, trial_id, name, country FROM site WHERE trial_id = ? ORDER BY id";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, trialId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Site> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public Optional<Site> findById(long id) throws SQLException {
        String sql = "SELECT id, trial_id, name, country FROM site WHERE id = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    private static Site map(ResultSet rs) throws SQLException {
        return new Site(
                rs.getLong("id"),
                rs.getLong("trial_id"),
                rs.getString("name"),
                rs.getString("country")
        );
    }
}
