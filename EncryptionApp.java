import java.awt.*;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EncryptionApp extends JFrame {
    
    // UI Colors
    private final Color PRIMARY_BG = new Color(43, 45, 48);   // Dark Charcoal
    private final Color TEXT_COLOR = new Color(235, 235, 235); // Off-white
    private final Color ACCENT_GREEN = new Color(75, 175, 80); // Success Green
    private final Color ACCENT_BLUE = new Color(33, 150, 243);  // Primary Blue
    private final Color FIELD_BG = new Color(60, 63, 65);     // Darker Grey

    private JTextField keyField, inputField, outputField;
    private final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private final byte[] iv = new byte[16]; 

    public EncryptionApp() {
        setTitle("AES-128 Cryptography Tool");
        setSize(550, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Main Container with Padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(PRIMARY_BG);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        setContentPane(mainPanel);

        // Styling Inputs
        keyField = createStyledField();
        inputField = createStyledField();
        outputField = createStyledField();
        outputField.setEditable(false);
        outputField.setForeground(ACCENT_GREEN);

        // Buttons
        JButton encryptBtn = createStyledButton("ENCRYPT MESSAGE", ACCENT_BLUE);
        JButton decryptBtn = createStyledButton("DECRYPT MESSAGE", ACCENT_GREEN);

        // Adding components with spacing
        addLabel("SECRET KEY (16 CHARACTERS):");
        mainPanel.add(keyField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        addLabel("INPUT TEXT (OR BASE64 FOR DECRYPTION):");
        mainPanel.add(inputField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(encryptBtn);
        btnPanel.add(decryptBtn);
        mainPanel.add(btnPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        addLabel("OUTPUT:");
        mainPanel.add(outputField);

        // Actions
        encryptBtn.addActionListener(e -> process(Cipher.ENCRYPT_MODE));
        decryptBtn.addActionListener(e -> process(Cipher.DECRYPT_MODE));
    }

    private JTextField createStyledField() {
        JTextField field = new JTextField();
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        return field;
    }

    private JButton createStyledButton(String text, Color themeColor) {
    JButton btn = new JButton(text);
    
    // 1. FONT SIZE: Changed from 12 to 18 (Adjust this number as needed)
    btn.setFont(new Font("SansSerif", Font.BOLD, 18));
    
    // 2. BORDER COLOR: Create a border using the theme color
    // The '3' is the thickness of the border line
    btn.setBorder(BorderFactory.createLineBorder(themeColor, 3));
    
    // 3. TEXT COLOR: Make the text match the border color
    btn.setForeground(themeColor);
    
    // 4. TRANSPARENT BACKGROUND: This makes the button "outlined"
    btn.setContentAreaFilled(false);
    btn.setOpaque(false);
    
    // Standard cleanup
    btn.setFocusPainted(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    
    return btn;
}

    private void addLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(180, 180, 180));
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(label);
        add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void process(int mode) {
        try {
            String key = keyField.getText();
            if (key.length() != 16) {
                showError("Key must be exactly 16 characters!");
                return;
            }

            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(mode, keySpec, ivSpec);

            if (mode == Cipher.ENCRYPT_MODE) {
                byte[] encrypted = cipher.doFinal(inputField.getText().getBytes());
                outputField.setText(Base64.getEncoder().encodeToString(encrypted));
            } else {
                byte[] decoded = Base64.getDecoder().decode(inputField.getText());
                byte[] decrypted = cipher.doFinal(decoded);
                outputField.setText(new String(decrypted));
            }
        } catch (Exception ex) {
            showError("Invalid input or key.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Security Alert", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        // Set System Look and Feel for better edges
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new EncryptionApp().setVisible(true));
    }
}