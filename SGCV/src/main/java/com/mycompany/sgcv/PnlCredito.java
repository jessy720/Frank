package com.mycompany.sgcv;

import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PnlCredito extends javax.swing.JPanel {

    // Condiciones fijas del crédito vehicular
    private static final double TEA = 0.14;             // 14 % anual
    private static final double INICIAL_MINIMA = 0.20;  // 20 % del precio
    private static final int CUOTAS_MIN = 12;
    private static final int CUOTAS_MAX = 72;

    // Marca -> modelos (se llena desde /Datos/Marcas.txt)
    private final Map<String, String[]> modelosPorMarca = new LinkedHashMap<>();

    public PnlCredito() {
        initComponents();
        aplicarEstilo();
        cargarMarcas();

        cboMarca.addActionListener(e -> cargarModelos());
        btnSimular.addActionListener(e -> simular());
        btnLimpiar.addActionListener(e -> limpiar());
        txtCuotas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                mostrarPlazo();
            }
        });
    }

    private void aplicarEstilo() {
        lblTitulo.setForeground(Estilo.AZUL_OSCURO);
        javax.swing.JLabel[] etiquetas = {lblId, lblMarca, lblModelo, lblAnio,
            lblPrecio, lblInicial, lblCuotas, lblPlazo};
        for (javax.swing.JLabel etiqueta : etiquetas) {
            etiqueta.setForeground(Estilo.TEXTO);
        }
        Estilo.campo(txtId);
        Estilo.campo(txtAnio);
        Estilo.campo(txtPrecio);
        Estilo.campo(txtInicial);
        Estilo.campo(txtCuotas);
        Estilo.campo(txtPlazo);
        txtPlazo.setEditable(false); // se calcula solo a partir de las cuotas
        txtPlazo.setBackground(Estilo.FONDO);

        Estilo.boton(btnLimpiar, Estilo.ROJO);
        Estilo.boton(btnSimular, Estilo.VERDE);

        // Cuadro informativo con la TEA y la cuota inicial mínima
        lblInfo.setText(String.format(Locale.US,
                "<html><b>Condiciones del crédito</b><br><br>"
                + "TEA: %.2f %%<br>"
                + "Cuota inicial mínima: %.0f %%<br>"
                + "Cuotas mensuales: %d a %d</html>",
                TEA * 100, INICIAL_MINIMA * 100, CUOTAS_MIN, CUOTAS_MAX));
        lblInfo.setFont(Estilo.FUENTE);
        lblInfo.setForeground(Estilo.TEXTO);
        lblInfo.setVerticalAlignment(SwingConstants.TOP);
        lblInfo.setOpaque(true);
        lblInfo.setBackground(java.awt.Color.WHITE);
        lblInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.AZUL, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        pnlTabla.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.BORDE));
    }

    // Lee Marcas.txt: cada línea es  Marca:Modelo1,Modelo2,...
    private void cargarMarcas() {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                getClass().getResourceAsStream("/Datos/Marcas.txt"), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(":");
                if (partes.length == 2) {
                    modelosPorMarca.put(partes[0].trim(), partes[1].split(","));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo de marcas.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        cboMarca.setModel(new DefaultComboBoxModel<>(modelosPorMarca.keySet().toArray(new String[0])));
        cargarModelos();
    }

    // Llena el combo de modelos según la marca elegida
    private void cargarModelos() {
        String marca = (String) cboMarca.getSelectedItem();
        if (marca != null) {
            cboModelo.setModel(new DefaultComboBoxModel<>(modelosPorMarca.get(marca)));
        }
    }

    // Plazo en años = número de cuotas mensuales / 12
    private void mostrarPlazo() {
        try {
            int cuotas = Integer.parseInt(txtCuotas.getText().trim());
            txtPlazo.setText(String.format(Locale.US, "%.1f", cuotas / 12.0));
        } catch (NumberFormatException e) {
            txtPlazo.setText("");
        }
    }

    private void simular() {
        double precio;
        double inicial;
        int cuotas;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim());
            inicial = Double.parseDouble(txtInicial.getText().trim());
            cuotas = Integer.parseInt(txtCuotas.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese números válidos en precio, cuota inicial y número de cuotas.",
                    "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (precio <= 0) {
            JOptionPane.showMessageDialog(this, "El precio debe ser mayor que 0.",
                    "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (inicial < precio * INICIAL_MINIMA) {
            JOptionPane.showMessageDialog(this, String.format(Locale.US,
                    "La cuota inicial no puede ser menor al %.0f %% del precio (S/ %.2f).",
                    INICIAL_MINIMA * 100, precio * INICIAL_MINIMA),
                    "Cuota inicial insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (inicial >= precio) {
            JOptionPane.showMessageDialog(this, "La cuota inicial debe ser menor que el precio.",
                    "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (cuotas < CUOTAS_MIN || cuotas > CUOTAS_MAX) {
            JOptionPane.showMessageDialog(this, String.format(
                    "El número de cuotas debe estar entre %d y %d.", CUOTAS_MIN, CUOTAS_MAX),
                    "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Cuota fija mensual (método francés)
        double saldo = precio - inicial;
        double tem = Math.pow(1 + TEA, 1.0 / 12) - 1; // tasa efectiva mensual
        double cuota = saldo * tem / (1 - Math.pow(1 + tem, -cuotas));

        String[] columnas = {"N°", "Saldo inicial", "Interés", "Amortización", "Cuota", "Saldo final"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (int i = 1; i <= cuotas; i++) {
            double interes = saldo * tem;
            double amortizacion = cuota - interes;
            double saldoFinal = (i == cuotas) ? 0 : saldo - amortizacion;
            modelo.addRow(new Object[]{i, dinero(saldo), dinero(interes),
                dinero(amortizacion), dinero(cuota), dinero(saldoFinal)});
            saldo = saldoFinal;
        }
        mostrarTabla(modelo);
    }

    private String dinero(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    private void mostrarTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(Estilo.FUENTE);
        tabla.setRowHeight(24);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(centro);
        }
        pnlTabla.removeAll();
        pnlTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
        pnlTabla.revalidate();
        pnlTabla.repaint();
    }

    // Borra los datos y la tabla (la simulación no se guarda en archivo)
    private void limpiar() {
        txtId.setText("");
        txtAnio.setText("");
        txtPrecio.setText("");
        txtInicial.setText("");
        txtCuotas.setText("");
        txtPlazo.setText("");
        cboMarca.setSelectedIndex(0);
        cargarModelos();
        pnlTabla.removeAll();
        pnlTabla.revalidate();
        pnlTabla.repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFormulario = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblMarca = new javax.swing.JLabel();
        cboMarca = new javax.swing.JComboBox<>();
        lblModelo = new javax.swing.JLabel();
        cboModelo = new javax.swing.JComboBox<>();
        lblAnio = new javax.swing.JLabel();
        txtAnio = new javax.swing.JTextField();
        lblPrecio = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        lblInicial = new javax.swing.JLabel();
        txtInicial = new javax.swing.JTextField();
        lblCuotas = new javax.swing.JLabel();
        txtCuotas = new javax.swing.JTextField();
        lblPlazo = new javax.swing.JLabel();
        txtPlazo = new javax.swing.JTextField();
        lblInfo = new javax.swing.JLabel();
        btnLimpiar = new javax.swing.JButton();
        btnSimular = new javax.swing.JButton();
        pnlTabla = new javax.swing.JPanel();

        setLayout(new java.awt.BorderLayout());

        pnlFormulario.setBackground(new java.awt.Color(244, 246, 249));
        pnlFormulario.setPreferredSize(new java.awt.Dimension(900, 310));
        pnlFormulario.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblTitulo.setFont(new java.awt.Font("Tw Cen MT", 1, 28)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("<html><center>CRÉDITO VEHICULAR</center></html>");
        pnlFormulario.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 620, -1));
        lblId.setText("ID");
        pnlFormulario.add(lblId, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 85, -1, -1));
        pnlFormulario.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 80, 150, 28));
        lblMarca.setText("Marca");
        pnlFormulario.add(lblMarca, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 125, -1, -1));
        cboMarca.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { }));
        pnlFormulario.add(cboMarca, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 120, 150, 28));
        lblModelo.setText("Modelo de auto");
        pnlFormulario.add(lblModelo, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 165, -1, -1));
        cboModelo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { }));
        pnlFormulario.add(cboModelo, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 160, 150, 28));
        lblAnio.setText("Año");
        pnlFormulario.add(lblAnio, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 205, -1, -1));
        pnlFormulario.add(txtAnio, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 200, 150, 28));
        lblPrecio.setText("Precio (S/)");
        pnlFormulario.add(lblPrecio, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 85, -1, -1));
        pnlFormulario.add(txtPrecio, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 80, 140, 28));
        lblInicial.setText("Cuota inicial (S/)");
        pnlFormulario.add(lblInicial, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 125, -1, -1));
        pnlFormulario.add(txtInicial, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 120, 140, 28));
        lblCuotas.setText("N° de cuotas");
        pnlFormulario.add(lblCuotas, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 165, -1, -1));
        pnlFormulario.add(txtCuotas, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 160, 140, 28));
        lblPlazo.setText("Plazo (años)");
        pnlFormulario.add(lblPlazo, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 205, -1, -1));
        pnlFormulario.add(txtPlazo, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 200, 140, 28));
        lblInfo.setText("Condiciones del crédito");
        pnlFormulario.add(lblInfo, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 80, 240, 148));
        btnLimpiar.setText("Limpiar");
        pnlFormulario.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 260, -1, -1));
        btnSimular.setText("Simular");
        pnlFormulario.add(btnSimular, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 260, -1, -1));

        add(pnlFormulario, java.awt.BorderLayout.PAGE_START);

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setLayout(new java.awt.BorderLayout());
        add(pnlTabla, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnSimular;
    private javax.swing.JComboBox<String> cboMarca;
    private javax.swing.JComboBox<String> cboModelo;
    private javax.swing.JLabel lblAnio;
    private javax.swing.JLabel lblCuotas;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblInicial;
    private javax.swing.JLabel lblMarca;
    private javax.swing.JLabel lblModelo;
    private javax.swing.JLabel lblPlazo;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTextField txtAnio;
    private javax.swing.JTextField txtCuotas;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtInicial;
    private javax.swing.JTextField txtPlazo;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
