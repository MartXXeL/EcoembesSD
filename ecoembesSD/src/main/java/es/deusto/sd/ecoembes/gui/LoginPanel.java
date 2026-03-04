package es.deusto.sd.ecoembes.gui;

import javax.swing.*;
import org.json.JSONObject;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LoginPanel extends JPanel {
    
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private EcoembesGUI mainFrame;
    
    private static final String BASE_URL = "http://localhost:9101";
    
    public LoginPanel(EcoembesGUI mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(232, 245, 233)); // Verde claro
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        
        // Logo/Icono
        JLabel iconLabel = new JLabel("RECICLA");
        iconLabel.setFont(new Font("Arial", Font.BOLD, 48));
        iconLabel.setForeground(new Color(46, 125, 50));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(iconLabel, gbc);
        
        // Título
        JLabel titleLabel = new JLabel("ECOEMBES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(46, 125, 50));
        gbc.gridy = 1;
        add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Sistema de Gestion de Reciclaje");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        gbc.gridy = 2;
        add(subtitleLabel, gbc);
        
        // Panel de login
        JPanel loginCard = new JPanel(new GridBagLayout());
        loginCard.setBackground(Color.WHITE);
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.insets = new Insets(8, 8, 8, 8);
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Email
        cardGbc.gridx = 0;
        cardGbc.gridy = 0;
        cardGbc.gridwidth = 1;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 12));
        loginCard.add(emailLabel, cardGbc);
        
        emailField = new JTextField(20);
        emailField.setText("empleado@ecoembes.com");
        emailField.setFont(new Font("Arial", Font.PLAIN, 12));
        cardGbc.gridx = 1;
        loginCard.add(emailField, cardGbc);
        
        // Password
        cardGbc.gridx = 0;
        cardGbc.gridy = 1;
        JLabel passLabel = new JLabel("Contraseña:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 12));
        loginCard.add(passLabel, cardGbc);
        
        passwordField = new JPasswordField(20);
        passwordField.setText("1234");
        passwordField.setFont(new Font("Arial", Font.PLAIN, 12));
        passwordField.addActionListener(e -> login());
        cardGbc.gridx = 1;
        loginCard.add(passwordField, cardGbc);
        
        // Botón
        loginButton = new JButton("Iniciar Sesion");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(46, 125, 50));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> login());
        cardGbc.gridx = 0;
        cardGbc.gridy = 2;
        cardGbc.gridwidth = 2;
        cardGbc.insets = new Insets(15, 8, 8, 8);
        loginCard.add(loginButton, cardGbc);
        
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(loginCard, gbc);
    }
    
    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        
        loginButton.setEnabled(false);
        loginButton.setText("Conectando...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            String token = null;
            String error = null;
            
            @Override
            protected Boolean doInBackground() {
                try {
                    HttpClient client = HttpClient.newHttpClient();
                    String body = "email=" + email + "&password=" + password;
                    
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/ecoembes/usuario/login"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(body))
                            .build();
                    
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    
                    if (response.statusCode() == 200) {
                        JSONObject obj = new JSONObject(response.body());
                        token = obj.getString("token");
                        return true;
                    } else {
                        error = "Credenciales incorrectas";
                        return false;
                    }
                } catch (Exception ex) {
                    error = "Error de conexion: " + ex.getMessage();
                    return false;
                }
            }
            
            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Iniciar Sesion");
                
                try {
                    if (get() && token != null) {
                        mainFrame.onLoginSuccess(token);
                    } else {
                        JOptionPane.showMessageDialog(
                                LoginPanel.this,
                                error,
                                "Error de Autenticacion",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            LoginPanel.this,
                            "Error inesperado",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        
        worker.execute();
    }
    
    public void limpiar() {
        emailField.setText("");
        passwordField.setText("");
    }
}