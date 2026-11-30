package com.mycompany.sgcv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * USUARIOS.dat -> registro fijo: usuario (20 chars) + clave (8 chars) + estado (1 char)
 * tamaño = (20+8+1)*2 = 58 bytes
 */
public class GestionUsuarios {

    private static final String ARCHIVO = "USUARIOS.dat";
    private static final int TAM_USR = 20;
    private static final int TAM_PSW = 8;
    private static final int REG = (TAM_USR + TAM_PSW + 1) * 2;

    private void escribirTexto(RandomAccessFile raf, String texto, int tam) throws IOException {
        for (int i = 0; i < tam; i++) {
            raf.writeChar(i < texto.length() ? texto.charAt(i) : ' ');
        }
    }

    private String leerTexto(RandomAccessFile raf, int tam) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tam; i++) {
            sb.append(raf.readChar());
        }
        return sb.toString();
    }

    // Devuelve una línea con el MISMO formato que antes (usuario 0-19, clave 20-27,
    // espacio en 28, estado en 29), así InicioSesion sigue funcionando igual.
    public String obtenerLineaUsuario(String usr) {
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "r")) {
            long total = raf.length() / REG;
            for (long i = 0; i < total; i++) {
                raf.seek(i * REG);
                String u = leerTexto(raf, TAM_USR);
                String p = leerTexto(raf, TAM_PSW);
                char estado = raf.readChar();
                if (u.trim().equalsIgnoreCase(usr.trim())) {
                    return u + p + " " + estado;
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo de usuarios.");
        }
        return null;
    }

    public void agregarUsuario(String usr, String psw, char estado) {
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "rw")) {
            raf.seek(raf.length());
            escribirTexto(raf, usr, TAM_USR);
            escribirTexto(raf, psw, TAM_PSW);
            raf.writeChar(estado);
        } catch (IOException e) {
            System.err.println("Error al guardar el usuario.");
        }
    }

    // Pasa USUARIOS.txt -> USUARIOS.dat. Solo trabaja si USUARIOS.dat todavía no
    // existe, así que se puede dejar llamada en main sin duplicar usuarios.
    public void migrarDesdeTxt() {
        if (new java.io.File(ARCHIVO).exists()) {
            return; // ya fue migrado antes
        }
        try (BufferedReader br = new BufferedReader(new FileReader("USUARIOS.txt"))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.length() >= 30) {
                    agregarUsuario(linea.substring(0, 20).trim(),
                                   linea.substring(20, 28).trim(),
                                   linea.charAt(29));
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer USUARIOS.txt");
        }
    }
}