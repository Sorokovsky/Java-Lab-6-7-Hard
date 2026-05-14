package view;

import entity.Product;

import javax.swing.*;
import java.awt.*;
import java.io.File;

class ProductDialog extends JDialog {
    private JTextField titleField;
    private JTextField skuField;
    private JTextArea shortDescArea;
    private JTextArea longDescArea;
    private JTextField imageUrlField;
    private JLabel imagePreviewLabel;
    private Product resultProduct;
    private String selectedImagePath;

    public ProductDialog(JFrame parent, String title, Product product) {
        super(parent, title, true);
        setSize(550, 750);
        setLocationRelativeTo(parent);
        createForm(product);
        setVisible(true);
    }

    private void createForm(Product product) {
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        // Назва товару
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel titleLabel = new JLabel("Назва товару:*");
        titleLabel.setForeground(Color.RED);
        formPanel.add(titleLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        titleField = new JTextField(20);
        formPanel.add(titleField, gbc);

        // Артикул
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel skuLabel = new JLabel("Артикул:*");
        skuLabel.setForeground(Color.RED);
        formPanel.add(skuLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        skuField = new JTextField(20);
        formPanel.add(skuField, gbc);

        // Короткий опис
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel shortDescLabel = new JLabel("Короткий опис:*");
        shortDescLabel.setForeground(Color.RED);
        formPanel.add(shortDescLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        shortDescArea = new JTextArea(3, 20);
        shortDescArea.setLineWrap(true);
        shortDescArea.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(shortDescArea), gbc);

        // Довгий опис
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel longDescLabel = new JLabel("Довгий опис:*");
        longDescLabel.setForeground(Color.RED);
        formPanel.add(longDescLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        longDescArea = new JTextArea(5, 20);
        longDescArea.setLineWrap(true);
        longDescArea.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(longDescArea), gbc);

        // Картинка
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Картинка:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        JPanel imagePanel = new JPanel(new BorderLayout(5, 5));
        imageUrlField = new JTextField(15);
        imageUrlField.setEditable(false);
        JButton browseButton = new JButton("Обрати файл...");
        browseButton.addActionListener(e -> chooseImageFile());

        imagePanel.add(imageUrlField, BorderLayout.CENTER);
        imagePanel.add(browseButton, BorderLayout.EAST);
        formPanel.add(imagePanel, gbc);

        // Попередній перегляд
        gbc.gridx = 1; gbc.gridy = 5;
        imagePreviewLabel = new JLabel();
        imagePreviewLabel.setPreferredSize(new Dimension(150, 150));
        imagePreviewLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imagePreviewLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.add(imagePreviewLabel, BorderLayout.CENTER);
        previewPanel.setBorder(BorderFactory.createTitledBorder("Попередній перегляд"));
        formPanel.add(previewPanel, gbc);

        // Кнопка очищення
        gbc.gridx = 1; gbc.gridy = 6;
        JButton clearImageButton = new JButton("Очистити картинку");
        clearImageButton.addActionListener(e -> clearImage());
        formPanel.add(clearImageButton, gbc);

        // Підказка
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        JLabel hintLabel = new JLabel("* - обов'язкові поля");
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        formPanel.add(hintLabel, gbc);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Зберегти");
        JButton cancelButton = new JButton("Скасувати");

        saveButton.addActionListener(e -> saveProduct());
        cancelButton.addActionListener(e -> {
            resultProduct = null;
            dispose();
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Заповнюємо дані при редагуванні
        if (product != null) {
            titleField.setText(product.getTitle());
            skuField.setText(product.getSku());
            shortDescArea.setText(product.getShortDescription());
            longDescArea.setText(product.getLongDescription());
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                imageUrlField.setText(product.getImageUrl());
                loadImagePreview(product.getImageUrl());
            }
        }
    }

    private void chooseImageFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Виберіть картинку");

        javax.swing.filechooser.FileNameExtensionFilter filter =
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "Зображення (JPG, PNG, GIF, BMP)",
                        "jpg", "jpeg", "png", "gif", "bmp");
        fileChooser.setFileFilter(filter);

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedImagePath = selectedFile.getAbsolutePath();
            imageUrlField.setText(selectedImagePath);
            loadImagePreview(selectedImagePath);
        }
    }

    private void loadImagePreview(String imagePath) {
        try {
            ImageIcon originalIcon = new ImageIcon(imagePath);
            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            imagePreviewLabel.setIcon(new ImageIcon(scaledImage));
            imagePreviewLabel.setText("");
        } catch (Exception e) {
            imagePreviewLabel.setIcon(null);
            imagePreviewLabel.setText("Не вдалося завантажити");
        }
    }

    private void clearImage() {
        selectedImagePath = null;
        imageUrlField.setText("");
        imagePreviewLabel.setIcon(null);
        imagePreviewLabel.setText("Немає зображення");
    }

    private void saveProduct() {
        String title = titleField.getText().trim();
        String sku = skuField.getText().trim();
        String shortDescription = shortDescArea.getText().trim();
        String longDescription = longDescArea.getText().trim();

        StringBuilder errors = new StringBuilder();

        if (title.isEmpty()) {
            errors.append("• Назва товару\n");
            titleField.setBackground(new Color(255, 200, 200));
        } else {
            titleField.setBackground(Color.WHITE);
        }

        if (sku.isEmpty()) {
            errors.append("• Артикул\n");
            skuField.setBackground(new Color(255, 200, 200));
        } else {
            skuField.setBackground(Color.WHITE);
        }

        if (shortDescription.isEmpty()) {
            errors.append("• Короткий опис\n");
            shortDescArea.setBackground(new Color(255, 200, 200));
        } else {
            shortDescArea.setBackground(Color.WHITE);
        }

        if (longDescription.isEmpty()) {
            errors.append("• Довгий опис\n");
            longDescArea.setBackground(new Color(255, 200, 200));
        } else {
            longDescArea.setBackground(Color.WHITE);
        }

        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this,
                    "Будь ласка, заповніть наступні обов'язкові поля:\n" + errors,
                    "Помилка валідації",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        resultProduct = new Product();
        resultProduct.setTitle(title);
        resultProduct.setSku(sku);
        resultProduct.setShortDescription(shortDescription);
        resultProduct.setLongDescription(longDescription);

        if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
            resultProduct.setImageUrl(selectedImagePath);
        } else if (imageUrlField.getText() != null && !imageUrlField.getText().isEmpty()) {
            resultProduct.setImageUrl(imageUrlField.getText());
        }

        dispose();
    }

    public Product getProduct() {
        return resultProduct;
    }
}