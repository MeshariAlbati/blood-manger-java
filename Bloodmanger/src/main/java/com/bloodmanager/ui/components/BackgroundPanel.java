package com.bloodmanager.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class BackgroundPanel extends JPanel {
    private BufferedImage backgroundImage;
    private final float opacity;

    public BackgroundPanel(String imagePath, float opacity) {
        this.opacity = opacity;
        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream(imagePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (backgroundImage != null) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            
            // Scale the image to fit the panel while maintaining aspect ratio
            double scale = Math.max(
                (double) getWidth() / backgroundImage.getWidth(),
                (double) getHeight() / backgroundImage.getHeight()
            );
            
            int scaledWidth = (int) (backgroundImage.getWidth() * scale);
            int scaledHeight = (int) (backgroundImage.getHeight() * scale);
            
            // Center the image
            int x = (getWidth() - scaledWidth) / 2;
            int y = (getHeight() - scaledHeight) / 2;
            
            g2d.drawImage(backgroundImage, x, y, scaledWidth, scaledHeight, null);
            g2d.dispose();
        }
    }
} 