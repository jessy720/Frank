package com.mycompany.sgcv;

import javax.swing.JOptionPane;

public class PnlNuevoCliente extends javax.swing.JPanel {

    public PnlNuevoCliente() {
        initComponents();
        aplicarEstilo();
        cboSexo.setSelectedIndex(-1); // el combo empieza sin selección
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> limpiar());
    }

    private void aplicarEstilo() {
        lblTitulo.setForeground(Estilo.AZUL_OSCURO);
        lblDni.setForeground(Estilo.TEXTO);
        lblNombres.setForeground(Estilo.TEXTO);
        lblApellidos.setForeground(Estilo.TEXTO);
        lblSexo.setForeground(Estilo.TEXTO);
        Estilo.campo(txtDni);
        Estilo.campo(txtNombres);
        Estilo.campo(txtApellidos);
        Estilo.boton(btnCancelar, Estilo.ROJO);
        Estilo.boton(btnGuardar, Estilo.VERDE);
    }

    // Valida los datos y guarda el cliente en CLIENTES.dat
    private void guardar() {
        String dni = txtDni.getText().trim();
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();

        if (dni.isEmpty() || nombres.isEmpty() || apellidos.isEmpty()
                || cboSexo.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this,
                    "Complete todos los campos y seleccione el sexo.",
                    "Datos incompletos", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!dni.matches("\\d{8}")) {
            JOptionPane.showMessageDialog(this,
                    "El DNI debe tener 8 dígitos.",
                    "DNI no válido", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (nombres.length() > 30 || apellidos.length() > 30) {
            JOptionPane.showMessageDialog(this,
                    "Nombres y apellidos pueden tener como máximo 30 caracteres.",
                    "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            return;
        }

        GestionArchivos archivos = new GestionArchivos();
        if (archivos.guardarCliente(dni, nombres, apellidos,
                cboSexo.getSelectedItem().toString())) {
            JOptionPane.showMessageDialog(this, "Cliente guardado correctamente.");
            limpiar();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el cliente.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Deja los campos vacíos y el combo sin selección
    private void limpiar() {
        txtDni.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        cboSexo.setSelectedIndex(-1);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblDni = new javax.swing.JLabel();
        txtDni = new javax.swing.JTextField();
        lblNombres = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        lblApellidos = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        lblSexo = new javax.swing.JLabel();
        cboSexo = new javax.swing.JComboBox<>();
        btnCancelar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        lblImagen = new javax.swing.JLabel();

        jPanel3.setBackground(new java.awt.Color(244, 246, 249));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblTitulo.setFont(new java.awt.Font("Tw Cen MT", 1, 28)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("<html><center>NUEVO CLIENTE</center></html>");
        jPanel3.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 70, 310, -1));
        lblDni.setText("DNI");
        jPanel3.add(lblDni, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 155, -1, -1));
        jPanel3.add(txtDni, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 150, 200, 28));
        lblNombres.setText("Nombres");
        jPanel3.add(lblNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 199, -1, -1));
        jPanel3.add(txtNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 194, 200, 28));
        lblApellidos.setText("Apellidos");
        jPanel3.add(lblApellidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 243, -1, -1));
        jPanel3.add(txtApellidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 238, 200, 28));
        lblSexo.setText("Sexo");
        jPanel3.add(lblSexo, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 287, -1, -1));
        cboSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Masculino", "Femenino", "Prefiero no decirlo" }));
        jPanel3.add(cboSexo, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 282, 200, 28));
        btnCancelar.setText("Cancelar");
        jPanel3.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 350, -1, -1));
        btnGuardar.setText("Guardar");
        jPanel3.add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 350, -1, -1));
        lblImagen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/ClienteN.png"))); // NOI18N
        jPanel3.add(lblImagen, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 130, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 536, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox<String> cboSexo;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblApellidos;
    private javax.swing.JLabel lblDni;
    private javax.swing.JLabel lblImagen;
    private javax.swing.JLabel lblNombres;
    private javax.swing.JLabel lblSexo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtDni;
    private javax.swing.JTextField txtNombres;
    // End of variables declaration//GEN-END:variables
}
