package view;

import renderer.*;
import service.ProductsService;
import entity.Product;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.Scanner;

public class ProductsTable extends JFrame {
    private final ProductsService service;
    private ProductsTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel searchResultLabel;

    public ProductsTable(String surname) throws SQLException {
        service = new ProductsService(surname);
        service.initializeDatabase("jdbc:mysql://localhost:3310/andrey", "andrey", "andrey");
        setTitle("Продукти - Користувач: " + surname);
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeTable();
        createSearchPanel();
        createButtonPanel();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                service.close();
                System.exit(0);
            }
        });
    }

    private void initializeTable() {
        tableModel = new ProductsTableModel(service);
        table = new JTable(tableModel);
        table.setRowHeight(60);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editProduct();
                }
            }
        });

        table.getColumnModel().getColumn(5).setCellRenderer(new ImageTableCellRenderer());

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Ліва частина - поле пошуку
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(new JLabel("🔍 Пошук:"));

        searchField = new JTextField(20);
        searchField.addActionListener(_ -> performSearch());
        leftPanel.add(searchField);

        JButton searchButton = new JButton("Знайти");
        searchButton.addActionListener(_ -> performSearch());
        leftPanel.add(searchButton);

        JButton clearButton = new JButton("Очистити");
        clearButton.addActionListener(_ -> clearSearch());
        leftPanel.add(clearButton);

        // Права частина - інформація про результати
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchResultLabel = new JLabel();
        updateSearchResultLabel();
        rightPanel.add(searchResultLabel);

        searchPanel.add(leftPanel, BorderLayout.WEST);
        searchPanel.add(rightPanel, BorderLayout.EAST);

        add(searchPanel, BorderLayout.NORTH);
    }

    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        tableModel.search(searchTerm);
        updateSearchResultLabel();

        if (!searchTerm.isEmpty() && tableModel.getFilteredCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "За запитом \"" + searchTerm + "\" нічого не знайдено!",
                    "Результати пошуку",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearSearch() {
        searchField.setText("");
        tableModel.search("");
        updateSearchResultLabel();
    }

    private void updateSearchResultLabel() {
        int filteredCount = tableModel.getFilteredCount();
        int totalCount = tableModel.getTotalCount();
        String currentSearch = tableModel.getCurrentSearchTerm();

        if (currentSearch.isEmpty()) {
            searchResultLabel.setText("📊 Всього продуктів: " + totalCount);
        } else {
            searchResultLabel.setText("🔎 Знайдено: " + filteredCount + " з " + totalCount +
                    " (запит: \"" + currentSearch + "\")");
            searchResultLabel.setForeground(new Color(0, 100, 200));
        }
    }

    private void createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addButton = new JButton("➕ Додати");
        JButton editButton = new JButton("✏ Редагувати");
        JButton deleteButton = new JButton("🗑 Видалити");
        JButton refreshButton = new JButton("🔄 Оновити");

        addButton.addActionListener(_ -> addProduct());
        editButton.addActionListener(_ -> editProduct());
        deleteButton.addActionListener(_ -> deleteProduct());
        refreshButton.addActionListener(_ -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // Додаткова кнопка для розширеного пошуку (опціонально)
        JButton advancedSearchButton = new JButton("🔎 Розширений пошук");
        advancedSearchButton.addActionListener(_ -> showAdvancedSearchDialog());
        buttonPanel.add(advancedSearchButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void showAdvancedSearchDialog() {
        JDialog searchDialog = new JDialog(this, "Розширений пошук", true);
        searchDialog.setSize(400, 300);
        searchDialog.setLocationRelativeTo(this);
        searchDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Назва товару:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField(15);
        panel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Артикул:"), gbc);
        gbc.gridx = 1;
        JTextField skuField = new JTextField(15);
        panel.add(skuField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Опис:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField(15);
        panel.add(descField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton searchBtn = new JButton("Шукати");
        JButton cancelBtn = new JButton("Скасувати");

        searchBtn.addActionListener(e -> {
            String searchTerm = String.format("%s %s %s",
                    titleField.getText().trim(),
                    skuField.getText().trim(),
                    descField.getText().trim()).trim();
            searchField.setText(searchTerm);
            performSearch();
            searchDialog.dispose();
        });

        cancelBtn.addActionListener(e -> searchDialog.dispose());

        buttonPanel.add(searchBtn);
        buttonPanel.add(cancelBtn);

        searchDialog.add(panel, BorderLayout.CENTER);
        searchDialog.add(buttonPanel, BorderLayout.SOUTH);
        searchDialog.setVisible(true);
    }

    private void addProduct() {
        ProductDialog dialog = new ProductDialog(this, "Додати продукт", null);
        dialog.setVisible(true);

        Product newProduct = dialog.getProduct();
        if (newProduct != null) {
            try {
                service.create(newProduct);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Продукт успішно додано!");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, "Артикул має бути унікальний");
            }
        }
    }

    private void editProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Будь ласка, виберіть продукт для редагування!");
            return;
        }

        Product existingProduct = tableModel.getProductAt(selectedRow);
        if (existingProduct == null) return;

        ProductDialog dialog = new ProductDialog(this, "Редагувати продукт", existingProduct);
        dialog.setVisible(true);

        Product updatedProduct = dialog.getProduct();
        if (updatedProduct != null) {
            updatedProduct.setId(existingProduct.getId());
            try {
                service.update(updatedProduct);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Продукт успішно оновлено!");
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(this, "Артикул має бути унікальний");
            }
        }
    }

    private void deleteProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Будь ласка, виберіть продукт для видалення!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Ви дійсно хочете видалити цей продукт?",
                "Підтвердження видалення",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Product product = tableModel.getProductAt(selectedRow);
            if (product != null) {
                service.deleteById(product.getId());
                refreshTable();
                JOptionPane.showMessageDialog(this, "Продукт успішно видалено!");
            }
        }
    }

    private void refreshTable() {
        tableModel.refresh();
        updateSearchResultLabel();
        String currentSearch = searchField.getText().trim();
        if (!currentSearch.isEmpty()) {
            tableModel.search(currentSearch);
        }
    }

    public static void main(String[] args) {
        System.out.print("Введіть прізвище: ");
        Scanner scanner = new Scanner(System.in);
        String surname = scanner.next();
        SwingUtilities.invokeLater(() -> {
            try {
                new ProductsTable(surname).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Помилка підключення до бази даних: " + e.getMessage(),
                        "Помилка",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}