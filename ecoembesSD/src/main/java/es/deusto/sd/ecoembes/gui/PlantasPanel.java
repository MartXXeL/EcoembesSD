package es.deusto.sd.ecoembes.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.*;

public class PlantasPanel extends JPanel {

    private EcoembesGUI mainFrame;
    private JTable plantasTable;
    private DefaultTableModel plantasTableModel;
    private JTextField fechaField;
    
    private JTable contenedoresTable;
    private DefaultTableModel contenedoresTableModel;

    private static final String BASE_URL = "http://localhost:9101";
    private static final String DB_URL = "jdbc:sqlite:./db/ecoembes.db";

    public PlantasPanel(EcoembesGUI mainFrame) {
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

        JLabel fechaLabel = new JLabel("Fecha:");
        fechaLabel.setFont(new Font("Arial", Font.BOLD, 12));
        topPanel.add(fechaLabel);
        
        fechaField = new JTextField(java.time.LocalDate.now().toString(), 12);
        topPanel.add(fechaField);
        
        JButton verInfoButton = crearBoton("Ver Informacion", new Color(33, 150, 243));
        verInfoButton.addActionListener(e -> verInfoPlanta());
        topPanel.add(verInfoButton);
        
        JButton asignarButton = crearBoton("Asignar Contenedores", new Color(76, 175, 80));
        asignarButton.addActionListener(e -> asignarContenedores());
        topPanel.add(asignarButton);

        add(topPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(700);
        splitPane.setResizeWeight(0.7);

        String[] columns = {"ID", "Nombre", "Codigo", "Tipo", "Capacidad Total"};
        plantasTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        plantasTable = new JTable(plantasTableModel);
        plantasTable.setFont(new Font("Arial", Font.PLAIN, 12));
        plantasTable.setRowHeight(25);
        plantasTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        plantasTable.getTableHeader().setBackground(new Color(46, 125, 50));
        plantasTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane plantasScroll = new JScrollPane(plantasTable);
        plantasScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Plantas de Reciclaje",
                0,
                0,
                new Font("Arial", Font.BOLD, 13),
                new Color(46, 125, 50)
        ));
        
        splitPane.setLeftComponent(plantasScroll);

        String[] contColumns = {"ID", "Ubicacion", "C.Postal", "Capacidad", "Cantidad", "Nivel"};
        contenedoresTableModel = new DefaultTableModel(contColumns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        contenedoresTable = new JTable(contenedoresTableModel);
        contenedoresTable.setFont(new Font("Arial", Font.PLAIN, 11));
        contenedoresTable.setRowHeight(22);
        contenedoresTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        contenedoresTable.getTableHeader().setBackground(new Color(255, 152, 0));
        contenedoresTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane contScroll = new JScrollPane(contenedoresTable);
        contScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Listado de Contenedores",
                0,
                0,
                new Font("Arial", Font.BOLD, 12),
                new Color(255, 152, 0)
        ));
        
        splitPane.setRightComponent(contScroll);

        add(splitPane, BorderLayout.CENTER);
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

    public void cargarPlantas() {
        plantasTableModel.setRowCount(0);

        String sql = """
            SELECT id, nombre, plant_code, tipo_comunicacion, capacidad_total
            FROM plantas
            ORDER BY id
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                plantasTableModel.addRow(new Object[]{
                        rs.getLong("id"),
                        rs.getString("nombre"),
                        rs.getString("plant_code"),
                        rs.getString("tipo_comunicacion"),
                        rs.getDouble("capacidad_total")
                });
            }

        } catch (SQLException e) {
            mostrarError("Error leyendo plantas de la BD", e.getMessage());
        }
        
        cargarContenedores();
    }

    public void cargarContenedores() {
        contenedoresTableModel.setRowCount(0);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/ecoembes/contenedores/todos"))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JSONArray array = new JSONArray(response.body());
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    contenedoresTableModel.addRow(new Object[]{
                            obj.getInt("id"),
                            obj.getString("ubicacion"),
                            obj.getInt("cPostal"),
                            obj.getInt("capacidad"),
                            obj.getInt("cantidadActual"),
                            obj.optString("nivelLlenado", "N/A")
                    });
                }
            }
        } catch (Exception ex) {
            System.err.println("Error cargando contenedores: " + ex.getMessage());
        }
    }

    private void asignarContenedores() {
        int selectedRow = plantasTable.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Selecciona una planta primero");
            return;
        }

        long plantaId = (long) plantasTableModel.getValueAt(selectedRow, 0);
        String fecha = fechaField.getText().trim();
        
        if (!validarFecha(fecha)) {
            mostrarError("Fecha invalida", "Formato correcto: YYYY-MM-DD");
            return;
        }

        String idsStr = JOptionPane.showInputDialog(
                this,
                "Introduce IDs de contenedores separados por comas:\n(Consulta la tabla de la derecha)",
                "Asignar Contenedores",
                JOptionPane.PLAIN_MESSAGE
        );

        if (idsStr != null && !idsStr.trim().isEmpty()) {
            try {
                String[] ids = idsStr.split(",");
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < ids.length; i++) {
                    String id = ids[i].trim();
                    if (!id.matches("\\d+")) {
                        mostrarError("ID invalido", "El ID '" + id + "' no es un numero valido");
                        return;
                    }
                    json.append(id);
                    if (i < ids.length - 1) json.append(",");
                }
                json.append("]");

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/eco/plantas/" + plantaId + "/asignar-ids?fecha=" + fecha + "&token=" + mainFrame.getToken()))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    mostrarExito("Contenedores asignados correctamente");
                } else {
                    mostrarAdvertencia("Respuesta: " + response.body());
                }

            } catch (Exception ex) {
                mostrarError("Error de conexion", ex.getMessage());
            }
        }
    }

    private void verInfoPlanta() {
        int row = plantasTable.getSelectedRow();
        if (row == -1) {
            mostrarAdvertencia("Selecciona una planta");
            return;
        }

        long plantaId = (long) plantasTableModel.getValueAt(row, 0);
        String nombrePlanta = (String) plantasTableModel.getValueAt(row, 1);
        String fecha = fechaField.getText().trim();
        
        if (!validarFecha(fecha)) {
            mostrarError("Fecha invalida", "Formato correcto: YYYY-MM-DD");
            return;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/eco/plantas/" + plantaId + "/fecha/" + fecha))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                mostrarError("Error", response.body());
                return;
            }

            JSONObject info = new JSONObject(response.body());
            mostrarDialogoInfoPlanta(info, nombrePlanta);

        } catch (Exception e) {
            mostrarError("Error consultando planta", e.getMessage());
        }
    }

    private void mostrarDialogoInfoPlanta(JSONObject info, String nombrePlanta) {
        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Informacion de la planta",
                true
        );
        dialog.setSize(700, 600);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(new Color(46, 125, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(nombrePlanta);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel fechaLabel = new JLabel("Fecha: " + info.getString("fecha"));
        fechaLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        fechaLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel);
        headerPanel.add(fechaLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);

        double capacidadDia = info.getDouble("capacidadDia");
        double capacidadActual = info.getDouble("capacidadActual");
        double porcentajeUso = ((capacidadDia - capacidadActual) / capacidadDia) * 100;

        JPanel capacidadPanel = new JPanel(new BorderLayout(5, 5));
        capacidadPanel.setBackground(Color.WHITE);
        capacidadPanel.setBorder(BorderFactory.createTitledBorder("Capacidad diaria"));

        JLabel capLabel = new JLabel(String.format(
                "Capacidad total: %.2f  |  Disponible: %.2f",
                capacidadDia, capacidadActual
        ));
        capLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) porcentajeUso);
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.1f %% utilizado", porcentajeUso));
        progressBar.setPreferredSize(new Dimension(0, 30));

        if (porcentajeUso < 50) {
            progressBar.setForeground(new Color(76, 175, 80));
        } else if (porcentajeUso < 80) {
            progressBar.setForeground(new Color(255, 152, 0));
        } else {
            progressBar.setForeground(new Color(244, 67, 54));
        }

        capacidadPanel.add(capLabel, BorderLayout.NORTH);
        capacidadPanel.add(progressBar, BorderLayout.CENTER);

        centerPanel.add(capacidadPanel);
        centerPanel.add(Box.createVerticalStrut(10));

        JPanel contPanel = new JPanel(new BorderLayout(5, 5));
        contPanel.setBackground(Color.WHITE);
        contPanel.setBorder(BorderFactory.createTitledBorder("Contenedores asignados"));

        JSONArray asignados = info.getJSONArray("asignados");

        if (asignados.length() == 0) {
            JLabel emptyLabel = new JLabel("No hay contenedores asignados para esta fecha");
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            contPanel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            String[] cols = {"ID", "Capacidad", "Cantidad actual"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

            for (int i = 0; i < asignados.length(); i++) {
                JSONObject c = asignados.getJSONObject(i);
                model.addRow(new Object[]{
                        c.getLong("id"),
                        c.getDouble("capacidad"),
                        c.getDouble("cantidadActual")
                });
            }

            JTable table = new JTable(model);
            table.setRowHeight(24);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(600, 200));

            contPanel.add(scroll, BorderLayout.CENTER);
        }

        centerPanel.add(contPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private boolean validarFecha(String fecha) {
        return fecha.matches("\\d{4}-\\d{2}-\\d{2}");
    }
    
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                titulo,
                JOptionPane.ERROR_MESSAGE
        );
    }
    
    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Advertencia",
                JOptionPane.WARNING_MESSAGE
        );
    }
    
    private void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Exito",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}