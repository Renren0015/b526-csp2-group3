package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for services and service options.
 */
public class ServiceRepositoryImpl implements ServiceRepository {

    private final DbConnection dbConnection;

    public ServiceRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Service> findAllActiveServices() {
        return findServicesByArchiveStatus(false);
    }

    @Override
    public List<Service> findAllArchivedServices() {
        return findServicesByArchiveStatus(true);
    }

    private List<Service> findServicesByArchiveStatus(boolean archived) {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT id, name, base_price, base_cost, is_archived "
                + "FROM services WHERE is_archived = ? ORDER BY id";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    services.add(mapService(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list services): " + e.getMessage());
        }
        return services;
    }

    @Override
    public Service findServiceById(int id) {
        String sql = "SELECT id, name, base_price, base_cost, is_archived FROM services WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapService(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find service): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean saveService(Service service) {
        String sql = "INSERT INTO services (name, base_price, base_cost) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, service.getName());
            ps.setBigDecimal(2, service.getBasePrice());
            ps.setBigDecimal(3, service.getBaseCost());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (save service): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateService(Service service) {
        String sql = "UPDATE services SET name = ?, base_price = ?, base_cost = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, service.getName());
            ps.setBigDecimal(2, service.getBasePrice());
            ps.setBigDecimal(3, service.getBaseCost());
            ps.setInt(4, service.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update service): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveServiceById(int id) {
        return changeServiceArchiveStatus(id, true);
    }

    @Override
    public boolean restoreServiceById(int id) {
        return changeServiceArchiveStatus(id, false);
    }

    private boolean changeServiceArchiveStatus(int id, boolean archived) {
        String sql = "UPDATE services SET is_archived = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (change service archive status): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteServiceById(int id) {
        String deleteOptions = "DELETE FROM service_options WHERE service_id = ?";
        String deleteService = "DELETE FROM services WHERE id = ?";

        try (Connection conn = dbConnection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psOptions = conn.prepareStatement(deleteOptions);
                    PreparedStatement psService = conn.prepareStatement(deleteService)) {
                psOptions.setInt(1, id);
                psOptions.executeUpdate();

                psService.setInt(1, id);
                int deleted = psService.executeUpdate();

                conn.commit();
                return deleted == 1;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Repository Error (delete service): " + e.getMessage());
                System.out.println("The service or one of its options may still be used by an order.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (delete service connection): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<ServiceOption> findOptionsByServiceId(int serviceId, boolean includeArchived) {
        List<ServiceOption> options = new ArrayList<>();
        String sql = "SELECT id, service_id, option_type, name, add_price, add_cost, is_archived "
                + "FROM service_options WHERE service_id = ? "
                + (includeArchived ? "" : "AND is_archived = 0 ")
                + "ORDER BY option_type, id";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    options.add(mapOption(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list service options): " + e.getMessage());
        }
        return options;
    }

    @Override
    public List<ServiceOption> findActiveOptionsByServiceAndType(int serviceId, String optionType) {
        List<ServiceOption> options = new ArrayList<>();
        String sql = "SELECT id, service_id, option_type, name, add_price, add_cost, is_archived "
                + "FROM service_options WHERE service_id = ? AND option_type = ? "
                + "AND is_archived = 0 ORDER BY id";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ps.setString(2, optionType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    options.add(mapOption(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list typed service options): " + e.getMessage());
        }
        return options;
    }

    @Override
    public ServiceOption findOptionById(int id) {
        String sql = "SELECT id, service_id, option_type, name, add_price, add_cost, is_archived "
                + "FROM service_options WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOption(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find service option): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean saveOption(ServiceOption option) {
        String sql = "INSERT INTO service_options "
                + "(service_id, option_type, name, add_price, add_cost) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, option.getServiceId());
            ps.setString(2, option.getOptionType());
            ps.setString(3, option.getName());
            ps.setBigDecimal(4, option.getAddPrice());
            ps.setBigDecimal(5, option.getAddCost());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (save service option): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateOption(ServiceOption option) {
        String sql = "UPDATE service_options SET option_type = ?, name = ?, add_price = ?, add_cost = ? "
                + "WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, option.getOptionType());
            ps.setString(2, option.getName());
            ps.setBigDecimal(3, option.getAddPrice());
            ps.setBigDecimal(4, option.getAddCost());
            ps.setInt(5, option.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update service option): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveOptionById(int id) {
        return changeOptionArchiveStatus(id, true);
    }

    @Override
    public boolean restoreOptionById(int id) {
        return changeOptionArchiveStatus(id, false);
    }

    private boolean changeOptionArchiveStatus(int id, boolean archived) {
        String sql = "UPDATE service_options SET is_archived = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (change option archive status): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteOptionById(int id) {
        String sql = "DELETE FROM service_options WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (delete service option): " + e.getMessage());
            System.out.println("The option may still be used by an existing order.");
            return false;
        }
    }

    private Service mapService(ResultSet rs) throws SQLException {
        return new Service(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("base_price"),
                rs.getBigDecimal("base_cost"),
                rs.getBoolean("is_archived"));
    }

    private ServiceOption mapOption(ResultSet rs) throws SQLException {
        return new ServiceOption(
                rs.getInt("id"),
                rs.getInt("service_id"),
                rs.getString("option_type"),
                rs.getString("name"),
                rs.getBigDecimal("add_price"),
                rs.getBigDecimal("add_cost"),
                rs.getBoolean("is_archived"));
    }
}
