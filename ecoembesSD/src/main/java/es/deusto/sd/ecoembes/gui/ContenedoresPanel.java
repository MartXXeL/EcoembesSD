package es.deusto.sd.ecoembes.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import org.json.*;

public class ContenedoresPanel extends JPanel {
    
    private EcoembesGUI mainFrame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField codigoPostalField;
    
    private static final String BASE_URL = "http://localhost:9101";
    
    public ContenedoresPanel(EcoembesGUI mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel cpLabel = new JLabel("Codigo Postal:");
        cpLabel.setFont(new Font("Arial", Font.BOLD, 12));
        topPanel.add(cpLabel);
        
        codigoPostalField = new JTextField(10);
        topPanel.add(codigoPostalField);
        
        JButton filtrarButton = crearBoton("Filtrar", new Color(33, 150, 243));
        filtrarButton.addActionListener(e -> filtrarPorCP());
        topPanel.add(filtrarButton);
        
        JButton crearButton = crearBoton("Crear Contenedor", new Color(76, 175, 80));
        crearButton.addActionListener(e -> crearContenedor());
        topPanel.add(crearButton);
        
        JButton historialButton = crearBoton("Ver Historial", new Color(156, 39, 176));
        historialButton.addActionListener(e -> verHistorial());
        topPanel.add(historialButton);
        
        JButton simularButton = crearBoton("Simular Sensores", new Color(255, 152, 0));
        simularButton.addActionListener(e -> simularSensores());
        topPanel.add(simularButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Ubicacion", "C.Postal", "Capacidad", "Cantidad", "Nivel"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(46, 125, 50));
        table.getTableHeader().setForeground(Color.WHITE);
        
        aplicarRenderer();
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void aplicarRenderer() {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    String nivel = (String) tableModel.getValueAt(row, 5);
                    
                    if ("VERDE".equals(nivel)) {
                        c.setBackground(new Color(200, 230, 201));
                    } else if ("NARANJA".equals(nivel)) {
                        c.setBackground(new Color(255, 224, 178));
                    } else if ("ROJO".equals(nivel)) {
                        c.setBackground(new Color(255, 205, 210));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(table.getSelectionBackground());
                }
                
                return c;
            }
        });
    }
    
    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return btn;
    }
    
    public void cargarContenedores() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/ecoembes/contenedores/todos"))
                    .GET()
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                actualizarTabla(response.body());
            }
        } catch (Exception ex) {
            mostrarError("Error cargando contenedores", ex.getMessage());
        }
    }
    
    private void filtrarPorCP() {
        String cp = codigoPostalField.getText().trim();
        if (cp.isEmpty()) {
            cargarContenedores();
            return;
        }
        
        if (!cp.matches("\\d+")) {
            mostrarError("Codigo postal invalido", "El codigo postal debe ser numerico");
            return;
        }
        
        try {
            HttpClient client = HttpClient.newHttpClient();
            String fecha = java.time.LocalDate.now().toString();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/ecoembes/contenedores/zona/" + cp + "/fecha/" + fecha))
                    .GET()
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                actualizarTabla(response.body());
                aplicarRenderer();
            }
        } catch (Exception ex) {
            mostrarError("Error filtrando", ex.getMessage());
        }
    }
    
    private void actualizarTabla(String json) {
        tableModel.setRowCount(0);
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                tableModel.addRow(new Object[]{
                    obj.getInt("id"),
                    obj.getString("ubicacion"),
                    obj.getInt("cPostal"),
                    obj.getInt("capacidad"),
                    obj.getInt("cantidadActual"),
                    obj.optString("nivelLlenado", obj.optString("nivelEnFecha", "N/A"))
                });
            }
        } catch (Exception ex) {
            mostrarError("Error parseando respuesta", ex.getMessage());
        }
    }
    
    private void crearContenedor() {
        JTextField ubicacionField = new JTextField();
        JTextField cpField = new JTextField();
        JTextField capacidadField = new JTextField();
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Ubicacion:"));
        panel.add(ubicacionField);
        panel.add(new JLabel("Codigo Postal:"));
        panel.add(cpField);
        panel.add(new JLabel("Capacidad:"));
        panel.add(capacidadField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Crear Nuevo Contenedor", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String ubicacion = ubicacionField.getText().trim();
            String cp = cpField.getText().trim();
            String capacidad = capacidadField.getText().trim();
            
            if (ubicacion.isEmpty() || cp.isEmpty() || capacidad.isEmpty()) {
                mostrarError("Campos vacios", "Todos los campos son obligatorios");
                return;
            }
            
            if (!cp.matches("\\d+")) {
                mostrarError("Codigo postal invalido", "Debe ser numerico");
                return;
            }
            
            if (!capacidad.matches("\\d+")) {
                mostrarError("Capacidad invalida", "Debe ser un numero entero");
                return;
            }
            
            try {
                String body = String.format("ubicacion=%s&cPostal=%s&capacidad=%s&token=%s",
                        ubicacion, cp, capacidad, mainFrame.getToken());
                
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/ecoembes/contenedores"))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
                
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 201) {
                    mostrarExito("Contenedor creado correctamente");
                    cargarContenedores();
                    mainFrame.notificarCambioContenedores();
                } else {
                    mostrarError("Error", response.body());
                }
            } catch (Exception ex) {
                mostrarError("Error de conexion", ex.getMessage());
            }
        }
    }
    
    private void verHistorial() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Selecciona un contenedor primero");
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        
        JTextField inicioField = new JTextField(java.time.LocalDate.now().minusDays(10).toString());
        JTextField finField = new JTextField(java.time.LocalDate.now().toString());
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Fecha Inicio:"));
        panel.add(inicioField);
        panel.add(new JLabel("Fecha Fin:"));
        panel.add(finField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Seleccionar Periodo", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String inicio = inicioField.getText().trim();
            String fin = finField.getText().trim();
            
            if (!inicio.matches("\\d{4}-\\d{2}-\\d{2}") || !fin.matches("\\d{4}-\\d{2}-\\d{2}")) {
                mostrarError("Fecha invalida", "Formato correcto: YYYY-MM-DD");
                return;
            }
            
            LocalDate fechaInicio = LocalDate.parse(inicio);
            LocalDate fechaFin = LocalDate.parse(fin);
            
            if (fechaFin.isBefore(fechaInicio)) {
                mostrarError("Rango invalido", "La fecha de fin no puede ser anterior a la de inicio");
                return;
            }
            
            try {
                String url = String.format("%s/ecoembes/contenedores/%d/estado?fechaInicio=%s&fechaFin=%s",
                        BASE_URL, id, inicio, fin);
                
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();
                
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    mostrarHistorialVisual(response.body(), id);
                }
            } catch (Exception ex) {
                mostrarError("Error", ex.getMessage());
            }
        }
    }
    
    private void mostrarHistorialVisual(String json, int id) {
    	JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Historial Contenedor #" + id, true);
    	dialog.setSize(600, 500);
    	dialog.setLocationRelativeTo(this);
    	    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    	    mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    	    mainPanel.setBackground(Color.WHITE);
    	    
    	    JLabel titleLabel = new JLabel("Historial de Contenedor #" + id);
    	    titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
    	    titleLabel.setForeground(new Color(46, 125, 50));
    	    mainPanel.add(titleLabel, BorderLayout.NORTH);
    	    
    	    String[] columns = {"Fecha", "Nivel"};
    	    DefaultTableModel model = new DefaultTableModel(columns, 0) {
    	        @Override
    	        public boolean isCellEditable(int row, int column) {
    	            return false;
    	        }
    	    };
    	    
    	    try {
    	        JSONObject obj = new JSONObject(json);
    	        
    	        List<String> fechas = new ArrayList<>();
    	        for (String key : obj.keySet()) {
    	            fechas.add(key);
    	        }
    	        Collections.sort(fechas);
    	        
    	        for (String fecha : fechas) {
    	            String nivel = obj.optString(fecha, "N/A");
    	            model.addRow(new Object[]{fecha, nivel});
    	        }
    	    } catch (Exception ex) {
    	        ex.printStackTrace();
    	    }
    	    
    	    JTable histTable = new JTable(model);
    	    histTable.setFont(new Font("Arial", Font.PLAIN, 12));
    	    histTable.setRowHeight(30);
    	    histTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
    	    histTable.getTableHeader().setBackground(new Color(46, 125, 50));
    	    histTable.getTableHeader().setForeground(Color.WHITE);
    	    
    	    histTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
    	        @Override
    	        public Component getTableCellRendererComponent(JTable table, Object value,
    	                boolean isSelected, boolean hasFocus, int row, int column) {
    	            
    	            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
    	            
    	            if (!isSelected && column == 1) {
    	                String nivel = (String) value;
    	                if ("VERDE".equals(nivel)) {
    	                    c.setBackground(new Color(200, 230, 201));
    	                    c.setForeground(new Color(27, 94, 32));
    	                } else if ("NARANJA".equals(nivel)) {
    	                    c.setBackground(new Color(255, 224, 178));
    	                    c.setForeground(new Color(230, 81, 0));
    	                } else if ("ROJO".equals(nivel)) {
    	                    c.setBackground(new Color(255, 205, 210));
    	                    c.setForeground(new Color(183, 28, 28));
    	                } else {
    	                    c.setBackground(Color.WHITE);
    	                    c.setForeground(Color.BLACK);
    	                }
    	            } else if (!isSelected) {
    	                c.setBackground(Color.WHITE);
    	                c.setForeground(Color.BLACK);
    	            }
    	            
    	            return c;
    	        }
    	    });
    	    
    	    JScrollPane scrollPane = new JScrollPane(histTable);
    	    mainPanel.add(scrollPane, BorderLayout.CENTER);
    	    
    	    dialog.add(mainPanel);
    	    dialog.setVisible(true);
    	}

    	private void simularSensores() {
    	    int confirm = JOptionPane.showConfirmDialog(this, 
    	            "¿Simular lectura de sensores para HOY?", 
    	            "Confirmar Simulacion", 
    	            JOptionPane.YES_NO_OPTION);
    	    
    	    if (confirm == JOptionPane.YES_OPTION) {
    	        try {
    	            String body = "token=" + mainFrame.getToken();
    	            
    	            HttpClient client = HttpClient.newHttpClient();
    	            HttpRequest request = HttpRequest.newBuilder()
    	                    .uri(URI.create(BASE_URL + "/ecoembes/contenedores/simular"))
    	                    .header("Content-Type", "application/x-www-form-urlencoded")
    	                    .PUT(HttpRequest.BodyPublishers.ofString(body))
    	                    .build();
    	            
    	            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    	            
    	            if (response.statusCode() == 200) {
    	                mostrarExito("Sensores simulados correctamente");
    	                cargarContenedores();
    	            } else {
    	                mostrarError("Error", response.body());
    	            }
    	        } catch (Exception ex) {
    	            mostrarError("Error de conexion", ex.getMessage());
    	        }
    	    }
    	}

    	private void mostrarError(String titulo, String mensaje) {
    	    JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    	}

    	private void mostrarAdvertencia(String mensaje) {
    	    JOptionPane.showMessageDialog(this, mensaje, "Advertencia", JOptionPane.WARNING_MESSAGE);
    	}

    	private void mostrarExito(String mensaje) {
    	    JOptionPane.showMessageDialog(this, mensaje, "Exito", JOptionPane.INFORMATION_MESSAGE);
    	}
}