package util;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;

public class ImageUtil {

    public static ImageIcon loadImageIcon(String imageUrl, int width, int height) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return createPlaceholderImage(width, height);
        }

        try {
            if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                URL url = new URL(imageUrl);
                ImageIcon originalIcon = new ImageIcon(url);
                Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            } else {
                ImageIcon originalIcon = new ImageIcon(imageUrl);
                Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }
        } catch (Exception e) {
            return createPlaceholderImage(width, height);
        }
    }

    private static ImageIcon createPlaceholderImage(int width, int height) {
        Image image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.drawString("Немає", width/2 - 15, height/2);
        g.drawString("фото", width/2 - 15, height/2 + 15);
        g.dispose();
        return new ImageIcon(image);
    }

    public static ImageIcon scaleImage(ImageIcon icon, int width, int height) {
        Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }
}