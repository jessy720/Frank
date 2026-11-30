package com.mycompany.sgcv;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;

/**
 * Colores y estilos del sistema SGCV en un solo lugar.
 * Si quieres cambiar un color, lo cambias aquí y se actualiza en todas las pantallas.
 */
public class Estilo {

    public static final Color AZUL_OSCURO = new Color(31, 58, 95);     // #1F3A5F barra superior, títulos
    public static final Color AZUL = new Color(47, 109, 163);          // #2F6DA3 botones principales
    public static final Color FONDO = new Color(244, 246, 249);        // #F4F6F9 fondo de pantallas
    public static final Color TEXTO = new Color(30, 42, 56);           // #1E2A38 texto principal
    public static final Color TEXTO_SUAVE = new Color(95, 107, 122);   // #5F6B7A texto secundario
    public static final Color BORDE = new Color(213, 219, 227);        // #D5DBE3 borde de campos
    public static final Color AMARILLO_HOVER = new Color(255, 235, 120); // #FFEB78 hover de etiquetas
    public static final Color VERDE = new Color(46, 158, 107);         // #2E9E6B éxito / aceptar
    public static final Color ROJO = new Color(214, 69, 69);           // #D64545 error / cancelar

    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 14);

    // Campo de texto con borde fino y margen interno (el texto ya no toca el borde)
    public static void campo(JTextField campo) {
        campo.setFont(FUENTE);
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    public static void boton(JButton boton) {
        boton(boton, AZUL);
    }

    public static void boton(JButton boton, Color fondo) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBackground(fondo);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
