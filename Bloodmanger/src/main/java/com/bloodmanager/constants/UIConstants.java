package com.bloodmanager.constants;

import java.awt.*;

public class UIConstants {
    // Colors
    public static final Color PRIMARY_COLOR = new Color(220, 20, 20);  // Red color for blood theme
    public static final Color SECONDARY_COLOR = new Color(245, 245, 245);  // Light gray background
    public static final Color ACCENT_COLOR = new Color(180, 0, 0);  // Darker red for hover effects
    public static final Color TEXT_COLOR = new Color(51, 51, 51);
    public static final Color ERROR_COLOR = new Color(255, 51, 51);
    public static final Color ICON_COLOR = new Color(128, 128, 128);  // Gray for icons
    
    // Dimensions
    public static final int WINDOW_WIDTH = 1024;
    public static final int WINDOW_HEIGHT = 768;
    public static final int BUTTON_WIDTH = 150;
    public static final int BUTTON_HEIGHT = 40;
    public static final int FIELD_WIDTH = 250;
    public static final int PADDING = 20;
    public static final int LOGO_SIZE = 300;
    public static final int ICON_SIZE = 20;
    
    // Font sizes
    public static final int HEADER_FONT_SIZE = 28;  
    public static final int NORMAL_FONT_SIZE = 14;
    public static final int SMALL_FONT_SIZE = 12;
    
    // Strings
    public static final String APP_TITLE = "Blood Manager";
    public static final String[] USER_ROLES = {"Donor", "Receiver", "Admin"};
    public static final String[] LOGIN_ACTIONS = {"Login", "Sign Up"};
    public static final String[] BLOOD_TYPES = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
} 