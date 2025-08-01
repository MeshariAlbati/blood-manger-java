package com.bloodmanager.utils;

import com.bloodmanager.constants.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class IconGenerator {
    public static ImageIcon createUserIcon(int size) {
        try {
            // Try to load from resources first
            BufferedImage image = ImageIO.read(new File("src/main/resources/images/user1.png"));
            if (image != null) {
                return new ImageIcon(image.getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }
            return createFallbackUserIcon(size);
        } catch (Exception e) {
            e.printStackTrace();
            return createFallbackUserIcon(size);
        }
    }
    
    public static ImageIcon createPasswordIcon(int size) {
        try {
            // Try to load from resources first
            BufferedImage image = ImageIO.read(new File("src/main/resources/images/padlock1.png"));
            if (image != null) {
                return new ImageIcon(image.getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }
            return createFallbackPasswordIcon(size);
        } catch (Exception e) {
            e.printStackTrace();
            return createFallbackPasswordIcon(size);
        }
    }

    private static ImageIcon createFallbackUserIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(UIConstants.ICON_COLOR);
        int headSize = size / 3;
        g2d.fillOval(size/2 - headSize/2, size/4, headSize, headSize);
        g2d.fillOval(size/4, size/2, size/2, size/2);
        g2d.dispose();
        return new ImageIcon(image);
    }
    
    private static ImageIcon createFallbackPasswordIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(UIConstants.ICON_COLOR);
        g2d.fillRoundRect(size/4, size/3, size/2, size/2, size/8, size/8);
        g2d.setStroke(new BasicStroke(size/8f));
        g2d.drawArc(size/4, size/8, size/2, size/3, 0, 180);
        g2d.dispose();
        return new ImageIcon(image);
    }
} 