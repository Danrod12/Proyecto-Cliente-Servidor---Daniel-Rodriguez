/*
* Clase: ArchivoCsv.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package archivos;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.swing.JTable;

public class ArchivoCsv {
    public void exportarTabla(JTable tabla, File archivo) throws IOException {
        String[] encabezados = new String[tabla.getColumnCount()];
        Object[][] filas = new Object[tabla.getRowCount()][tabla.getColumnCount()];
        for (int c = 0; c < encabezados.length; c++) encabezados[c] = tabla.getColumnName(c);
        for (int f = 0; f < filas.length; f++)
            for (int c = 0; c < encabezados.length; c++) filas[f][c] = tabla.getValueAt(f, c);
        exportar(encabezados, filas, archivo);
    }
    public void exportar(String[] encabezados, Object[][] filas, File archivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            for (int c = 0; c < encabezados.length; c++) {
                if (c > 0) bw.write(';');
                bw.write(campo(encabezados[c]));
            }
            bw.newLine();
            for (Object[] fila : filas) {
                for (int c = 0; c < encabezados.length; c++) {
                    if (c > 0) bw.write(';');
                    Object valor = fila[c];
                    bw.write(campo(valor == null ? "" : valor.toString()));
                }
                bw.newLine();
            }
        }
    }
    private String campo(String valor) { return "\"" + valor.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\""; }
}
