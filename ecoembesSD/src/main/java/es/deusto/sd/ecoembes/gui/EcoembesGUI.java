package es.deusto.sd.ecoembes.gui;

import javax.swing.*;
import java.awt.*;

public class EcoembesGUI extends JFrame {
    
    private String token;
    private JPanel contentPanel;
    private JTabbedPane tabbedPane;
    private JMenuBar menuBar;
    
    private LoginPanel loginPanel;
    private ContenedoresPanel contenedoresPanel;
    private PlantasPanel plantasPanel;
    
    public EcoembesGUI() {
        setTitle("Ecoembes - Sistema de Gestion de Reciclaje");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        loginPanel = new LoginPanel(this);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        contenedoresPanel = new ContenedoresPanel(this);
        plantasPanel = new PlantasPanel(this);
        
        tabbedPane.addTab("Contenedores", contenedoresPanel);
        tabbedPane.addTab("Plantas de Reciclaje", plantasPanel);
        
        crearMenuBar();
        
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(loginPanel, BorderLayout.CENTER);
        
        setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private void crearMenuBar() {
        menuBar = new JMenuBar();
        menuBar.setBackground(new Color(46, 125, 50));
        
        JMenu sesionMenu = new JMenu("Sesion");
        sesionMenu.setForeground(Color.WHITE);
        sesionMenu.setFont(new Font("Arial", Font.BOLD, 12));
        
        JMenuItem logoutItem = new JMenuItem("Cerrar Sesion");
        logoutItem.addActionListener(e -> logout());
        
        sesionMenu.add(logoutItem);
        
        JMenu ayudaMenu = new JMenu("Ayuda");
        ayudaMenu.setForeground(Color.WHITE);
        ayudaMenu.setFont(new Font("Arial", Font.BOLD, 12));
        
        JMenuItem acercaItem = new JMenuItem("Acerca de");
        acercaItem.addActionListener(e -> mostrarAcercaDe());
        ayudaMenu.add(acercaItem);
        
        menuBar.add(sesionMenu);
        menuBar.add(ayudaMenu);
        
        menuBar.add(Box.createHorizontalGlue());
        JLabel userLabel = new JLabel("Usuario: empleado@ecoembes.com ");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        menuBar.add(userLabel);
        
        menuBar.setVisible(false);
    }
    
    public void onLoginSuccess(String token) {
        this.token = token;
        
        contentPanel.removeAll();
        contentPanel.add(tabbedPane, BorderLayout.CENTER);
        
        setJMenuBar(menuBar);
        menuBar.setVisible(true);
        
        contenedoresPanel.cargarContenedores();
        plantasPanel.cargarPlantas();
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Esta seguro de cerrar sesion?",
                "Confirmar Logout",
                JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            onLogout();
        }
    }
    
    public void onLogout() {
        token = null;
        
        setJMenuBar(null);
        menuBar.setVisible(false);
        
        contentPanel.removeAll();
        contentPanel.add(loginPanel, BorderLayout.CENTER);
        
        loginPanel.limpiar();
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void mostrarAcercaDe() {
        JOptionPane.showMessageDialog(
                this,
                "Ecoembes - Sistema de Gestion de Reciclaje\n" +
                "Version 1.0\n\n" +
                "Desarrollado para la gestion inteligente de contenedores\n" +
                "y plantas de reciclaje.\n\n" +
                "(c) 2026 Ecoembes",
                "Acerca de",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    public void notificarCambioContenedores() {
        if (plantasPanel != null) {
            SwingUtilities.invokeLater(() -> plantasPanel.cargarContenedores());
        }
    }
    
    public String getToken() {
        return token;
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new EcoembesGUI().setVisible(true);
        });
    }
}