package view;

import entity.Product;
import service.ProductsService;
import util.ImageUtil;

import javax.swing.table.AbstractTableModel;
import javax.swing.*;
import java.util.List;

public class ProductsTableModel extends AbstractTableModel {
    private final ProductsService service;
    private List<Product> products;
    private List<Product> filteredProducts;
    private String currentSearchTerm = "";
    private final String[] columnNames = {"ID", "Назва товару", "Артикул",
            "Короткий опис", "Довгий опис", "Картинка"};
    private final Class<?>[] columnClasses = {Integer.class, String.class, String.class,
            String.class, String.class, ImageIcon.class};

    public ProductsTableModel(ProductsService service) {
        this.service = service;
        this.products = service.getAll();
        this.filteredProducts = products;
    }

    @Override
    public int getRowCount() {
        return filteredProducts.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnClasses[columnIndex];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Product product = filteredProducts.get(rowIndex);

        switch (columnIndex) {
            case 0: return product.getId();
            case 1: return product.getTitle();
            case 2: return product.getSku();
            case 3: return product.getShortDescription();
            case 4: return product.getLongDescription();
            case 5: return ImageUtil.loadImageIcon(product.getImageUrl(), 50, 50);
            default: return null;
        }
    }

    public Product getProductAt(int row) {
        if (row >= 0 && row < filteredProducts.size()) {
            return filteredProducts.get(row);
        }
        return null;
    }

    public void refresh() {
        this.products = service.getAll();
        applySearchFilter();
    }

    public void search(String searchTerm) {
        this.currentSearchTerm = searchTerm;
        applySearchFilter();
    }

    private void applySearchFilter() {
        if (currentSearchTerm == null || currentSearchTerm.trim().isEmpty()) {
            filteredProducts = products;
        } else {
            filteredProducts = service.search(currentSearchTerm);
        }
        fireTableDataChanged();
    }

    public int getFilteredCount() {
        return filteredProducts.size();
    }

    public int getTotalCount() {
        return products.size();
    }

    public String getCurrentSearchTerm() {
        return currentSearchTerm;
    }
}