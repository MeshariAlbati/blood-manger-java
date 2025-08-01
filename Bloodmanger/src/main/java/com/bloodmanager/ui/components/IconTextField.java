package com.bloodmanager.ui.components;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.utils.IconGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.imageio.ImageIO;

public class IconTextField extends JPanel {
    private final JTextField textField;
    private final JLabel iconLabel;

    public IconTextField(boolean isPassword, String placeholder) {
        this(isPassword, placeholder, null);
    }

    public IconTextField(boolean isPassword, String placeholder, String customIconPath) {
        setLayout(new BorderLayout(5, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Create icon based on field type or custom icon
        ImageIcon icon;
        String tooltipText;
        
        if (customIconPath != null) {
            try {
                icon = new ImageIcon(ImageIO.read(getClass().getResourceAsStream(customIconPath))
                    .getScaledInstance(UIConstants.ICON_SIZE, UIConstants.ICON_SIZE, Image.SCALE_SMOOTH));
                tooltipText = placeholder;
            } catch (Exception e) {
                e.printStackTrace();
                // Fallback to default icons if custom icon fails to load
                if (isPassword) {
                    icon = IconGenerator.createPasswordIcon(UIConstants.ICON_SIZE);
                    tooltipText = "Password";
                } else {
                    icon = IconGenerator.createUserIcon(UIConstants.ICON_SIZE);
                    tooltipText = "Username";
                }
            }
        } else {
            if (isPassword) {
                icon = IconGenerator.createPasswordIcon(UIConstants.ICON_SIZE);
                tooltipText = "Password";
            } else {
                icon = IconGenerator.createUserIcon(UIConstants.ICON_SIZE);
                tooltipText = "Username";
            }
        }
        
        iconLabel = new JLabel(icon);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        iconLabel.setToolTipText(tooltipText);

        // Create text field
        if (isPassword) {
            textField = new ModernPasswordField();
            ((ModernPasswordField) textField).setPlaceholder(placeholder);
            ((ModernPasswordField) textField).setEchoChar('●'); // Use a dot for password masking
        } else {
            textField = new ModernTextField();
            ((ModernTextField) textField).setPlaceholder(placeholder);
        }
        textField.setBorder(null);
        textField.setToolTipText(tooltipText);
        textField.setPreferredSize(new Dimension(UIConstants.FIELD_WIDTH - 40, UIConstants.BUTTON_HEIGHT - 10));

        // Add components
        add(iconLabel, BorderLayout.WEST);
        add(textField, BorderLayout.CENTER);
        
        // Set tooltip for the entire panel
        setToolTipText(tooltipText);
    }

    public String getText() {
        if (textField instanceof JPasswordField) {
            return new String(((JPasswordField) textField).getPassword());
        }
        return textField.getText();
    }

    public void setText(String text) {
        textField.setText(text);
    }
}

class ModernPasswordField extends JPasswordField {
    private String placeholder;
    private boolean showingPlaceholder;
    
    public ModernPasswordField() {
        super();
        setupPasswordField();
    }
    
    private void setupPasswordField() {
        setBackground(Color.WHITE);
        setForeground(UIConstants.TEXT_COLOR);
        setFont(new Font("Segoe UI", Font.PLAIN, UIConstants.NORMAL_FONT_SIZE));
        
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    setText("");
                    setEchoChar('●');
                    setForeground(UIConstants.TEXT_COLOR);
                    showingPlaceholder = false;
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (getPassword().length == 0 && placeholder != null) {
                    setText(placeholder);
                    setEchoChar((char) 0); // Show plain text for placeholder
                    setForeground(Color.GRAY);
                    showingPlaceholder = true;
                }
            }
        });
    }
    
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        if (getPassword().length == 0) {
            setText(placeholder);
            setEchoChar((char) 0); // Show plain text for placeholder
            setForeground(Color.GRAY);
            showingPlaceholder = true;
        }
    }
    
    @Override
    public char[] getPassword() {
        if (showingPlaceholder) {
            return new char[0];
        }
        return super.getPassword();
    }
} 