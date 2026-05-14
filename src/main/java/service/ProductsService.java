package service;

import entity.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductsService {
    private Connection connection;
    private final String surname;

    public ProductsService(String surname) {
        this.surname = surname;
    }

    public List<Product> getAll() {
        List<Product> products = new ArrayList<>();
        var sql = "SELECT * FROM %s".formatted(surname);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    public Optional<Product> getById(int id) {
        String sql = "SELECT * FROM %s WHERE id = ?".formatted(surname);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    public void create(Product product) {
        String sql = """
            INSERT INTO %s (title, sku, short_description, long_description, image_url)
            VALUES (?, ?, ?, ?, ?)
            """.formatted(surname);

        try (PreparedStatement pstmt = connection.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, product.getTitle());
            pstmt.setString(2, product.getSku());
            pstmt.setString(3, product.getShortDescription());
            pstmt.setString(4, product.getLongDescription());
            pstmt.setString(5, product.getImageUrl());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        product.setId(generatedKeys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new RuntimeException("Продукт з таким артикулом вже існує!");
            }
            throw new RuntimeException("Помилка створення продукту", e);
        }
    }

    public void update(Product product) {
        String sql = """
            UPDATE %s 
            SET title = ?, sku = ?, short_description = ?, 
                long_description = ?, image_url = ?
            WHERE id = ?
            """.formatted(surname);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, product.getTitle());
            pstmt.setString(2, product.getSku());
            pstmt.setString(3, product.getShortDescription());
            pstmt.setString(4, product.getLongDescription());
            pstmt.setString(5, product.getImageUrl());
            pstmt.setInt(6, product.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new RuntimeException("Продукт з таким артикулом вже існує!");
            }
            e.printStackTrace();
            throw new RuntimeException("Помилка оновлення продукту", e);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM %s WHERE id = ?".formatted(surname);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Помилка видалення продукту", e);
        }
    }

    public void initializeDatabase(String url, String username, String password) throws SQLException {
        connection = DriverManager.getConnection(url, username, password);
        createDatabaseIfNotExists();
        createTableIfNotExists();

    }

    private void createDatabaseIfNotExists() {
        var sql = "CREATE DATABASE IF NOT EXISTS `products`";
        try(Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    private void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS %s (
                id INT PRIMARY KEY AUTO_INCREMENT,
                title VARCHAR(255) NOT NULL,
                sku VARCHAR(100) NOT NULL UNIQUE,
                short_description TEXT NOT NULL,
                long_description TEXT NOT NULL,
                image_url VARCHAR(500)
            )
            """.formatted(surname);
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
            System.out.println("Таблицю успішно створено.");
        } catch (SQLException exception) {
            throw new RuntimeException("Помилка створення таблиці", exception);
        }
    }

    public List<Product> search(String searchTerm) {
        List<Product> products = new ArrayList<>();
        String sql = """
            SELECT * FROM %s 
            WHERE title LIKE ? 
            ORDER BY id
            """.formatted(surname);

        String searchPattern = "%" + searchTerm + "%";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, searchPattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setTitle(rs.getString("title"));
        product.setSku(rs.getString("sku"));
        product.setShortDescription(rs.getString("short_description"));
        product.setLongDescription(rs.getString("long_description"));
        product.setImageUrl(rs.getString("image_url"));
        return product;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("З'єднання з БД закрито");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}