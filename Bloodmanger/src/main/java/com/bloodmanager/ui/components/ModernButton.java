package com.bloodmanager.ui.components;

import com.bloodmanager.constants.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {
    private boolean isHovered = false;
    
    public ModernButton(String text) {
        super(text);
        setupButton();
    }
    
    private void setupButton() {
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(true);
        setBackground(UIConstants.PRIMARY_COLOR);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, UIConstants.NORMAL_FONT_SIZE));
        setPreferredSize(new Dimension(UIConstants.BUTTON_WIDTH, UIConstants.BUTTON_HEIGHT));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                setBackground(UIConstants.ACCENT_COLOR);
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                setBackground(UIConstants.PRIMARY_COLOR);
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(UIConstants.ACCENT_COLOR.darker());
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                setBackground(isHovered ? UIConstants.ACCENT_COLOR : UIConstants.PRIMARY_COLOR);
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        
        // Draw text
        FontMetrics fm = g2.getFontMetrics();
        Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
        int textX = (getWidth() - stringBounds.width) / 2;
        int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
        
        g2.setColor(getForeground());
        g2.drawString(getText(), textX, textY);
        
        g2.dispose();
    }
} 