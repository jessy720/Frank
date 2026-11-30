package com.mycompany.sgcv;

import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * Persistencia con RandomAccessFile (registros de tamaño fijo).
 *
 * INTENTOS.dat   -> un registro por dispositivo: host (30 chars) + intentos (int)
 *                   tamaño = 30*2 + 4 = 64 bytes (cada char ocupa 2 bytes)
 * BLOQUEADOS.dat -> un registro por bloqueo: host (30 chars) + ip (20 chars)
 *                   tamaño = (30+20)*2 = 100 bytes
 * CLIENTES.dat   -> un registro por cliente: dni (8) + nombres (30) + apellidos (30) + sexo (20)
 *                   tamaño = (8+30+30+20)*2 = 176 bytes
 */
public class GestionArchivos {

    private static final String ARCH_INTENTOS = "INTENTOS.dat";
    private static final String ARCH_BLOQUEADOS = "BLOQUEADOS.dat";
    private static final String ARCH_CLIENTES = "CLIENTES.dat";

    private static final int TAM_HOST = 30;
    private static final int TAM_IP = 20;
    private static final int TAM_DNI = 8;
    private static final int TAM_NOMBRE = 30;
    private static final int TAM_SEXO = 20;

    private static final int REG_INTENTOS = TAM_HOST * 2 + 4;
    private static final int REG_BLOQUEADOS = (TAM_HOST + TAM_IP) * 2;

    // Escribe un texto ocupando SIEMPRE 'tam' caracteres (rellena con espacios)
    private void escribirTexto(RandomAccessFile raf, String texto, int tam) throws IOException {
        for (int i = 0; i < tam; i++) {
            char c = (i < texto.length()) ? texto.charAt(i) : ' ';
            raf.writeChar(c);
        }
    }

    // Lee 'tam' caracteres y quita los espacios sobrantes
    private String leerTexto(RandomAccessFile raf, int tam) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tam; i++) {
            sb.append(raf.readChar());
        }
        return sb.toString().trim();
    }

    // Devuelve el número de registro del host, o -1 si todavía no existe
    private long buscarHost(RandomAccessFile raf, String host) throws IOException {
        long total = raf.length() / REG_INTENTOS;
        for (long i = 0; i < total; i++) {
            raf.seek(i * REG_INTENTOS);
            if (leerTexto(raf, TAM_HOST).equalsIgnoreCase(host)) {
                return i;
            }
        }
        return -1;
    }

    public int leerIntentos() {
        int intentos = 0;
        String host = GetHostName_GetAddressIP.GetHostName();
        try (RandomAccessFile raf = new RandomAccessFile(ARCH_INTENTOS, "r")) {
            long pos = buscarHost(raf, host);
            if (pos != -1) {
                raf.seek(pos * REG_INTENTOS + TAM_HOST * 2); // salta el host
                intentos = raf.readInt();
            }
        } catch (IOException e) {
            intentos = 0; // si el archivo no existe aún, 0 intentos
        }
        return intentos;
    }

    public void guardarIntentos(int intentos) {
        String host = GetHostName_GetAddressIP.GetHostName();
        try (RandomAccessFile raf = new RandomAccessFile(ARCH_INTENTOS, "rw")) {
            long pos = buscarHost(raf, host);
            if (pos == -1) {
                pos = raf.length() / REG_INTENTOS; // registro nuevo al final
            }
            raf.seek(pos * REG_INTENTOS);
            escribirTexto(raf, host, TAM_HOST);
            raf.writeInt(intentos);
        } catch (IOException e) {
            System.out.println("Error al guardar intentos.");
        }
    }

    public void registrarHost(String hostName, String ipAddress) {
        try (RandomAccessFile raf = new RandomAccessFile(ARCH_BLOQUEADOS, "rw")) {
            raf.seek(raf.length()); // agregar al final
            escribirTexto(raf, hostName, TAM_HOST);
            escribirTexto(raf, ipAddress, TAM_IP);
        } catch (IOException e) {
            System.out.println("Error al registrar el bloqueo.");
        }
    }

    // Agrega un cliente al final de CLIENTES.dat. Devuelve false si falla.
    public boolean guardarCliente(String dni, String nombres, String apellidos, String sexo) {
        try (RandomAccessFile raf = new RandomAccessFile(ARCH_CLIENTES, "rw")) {
            raf.seek(raf.length()); // agregar al final
            escribirTexto(raf, dni, TAM_DNI);
            escribirTexto(raf, nombres, TAM_NOMBRE);
            escribirTexto(raf, apellidos, TAM_NOMBRE);
            escribirTexto(raf, sexo, TAM_SEXO);
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar el cliente.");
            return false;
        }
    }
}
