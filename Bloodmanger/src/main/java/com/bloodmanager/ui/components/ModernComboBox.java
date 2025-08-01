package com.bloodmanager.ui.components;

import com.bloodmanager.constants.UIConstants;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class ModernComboBox extends JComboBox<String> {
    public ModernComboBox(String[] items) {
        super(items);
        setupComboBox();
    }
    
    private void setupComboBox() {
        setBackground(Color.WHITE);
        setForeground(UIConstants.TEXT_COLOR);
        setFont(new Font("Segoe UI", Font.PLAIN, UIConstants.NORMAL_FONT_SIZE));
        setPreferredSize(new Dimension(UIConstants.FIELD_WIDTH, UIConstants.BUTTON_HEIGHT));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton();
                button.setBackground(UIConstants.PRIMARY_COLOR);
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setContentAreaFilled(false);
                return button;
            }
        });
        
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                        int index, boolean isSelected,
                                                        boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (isSelected) {
                    setBackground(UIConstants.PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(UIConstants.TEXT_COLOR);
                }
                
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
    }
} 