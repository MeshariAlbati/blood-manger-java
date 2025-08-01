package com.bloodmanager.ui.components;

import com.bloodmanager.constants.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

public class ModernTextField extends JTextField {
    private String placeholder;
    private boolean showingPlaceholder;
    
    public ModernTextField() {
        super();
        setupTextField();
    }
    
    private void setupTextField() {
        setBackground(Color.WHITE);
        setForeground(UIConstants.TEXT_COLOR);
        setFont(new Font("Segoe UI", Font.PLAIN, UIConstants.NORMAL_FONT_SIZE));
        setPreferredSize(new Dimension(UIConstants.FIELD_WIDTH, UIConstants.BUTTON_HEIGHT));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    setText("");
                    setForeground(UIConstants.TEXT_COLOR);
                    showingPlaceholder = false;
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (getText().isEmpty() && placeholder != null) {
                    setText(placeholder);
                    setForeground(Color.GRAY);
                    showingPlaceholder = true;
                }
            }
        });
    }
    
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        if (getText().isEmpty()) {
            setText(placeholder);
            setForeground(Color.GRAY);
            showingPlaceholder = true;
        }
    }
    
    @Override
    public String getText() {
        if (showingPlaceholder) {
            return "";
        }
        return super.getText();
    }
} 