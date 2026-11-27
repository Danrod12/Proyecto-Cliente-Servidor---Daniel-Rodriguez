/*
* Clase: PnlBitacora.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package formularios;

import archivos.ArchivoCsv;
import dao.BitacoraDAO;
import dominio.BitacoraAcceso;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;


// Panel que permite al Administrador consultar y exportar los accesos.

public class PnlBitacora extends JPanel {

    private final BitacoraDAO dao = new BitacoraDAO();
    private final JLabel lblEstado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Correo", "Resultado", "Fecha y hora"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlBitacora() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnActualizar = new JButton("Actualizar");
        JButton btnExportar = new JButton("Exportar CSV");
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(btnActualizar);
        barra.add(btnExportar);
        barra.add(lblEstado);

        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> cargar());
        btnExportar.addActionListener(e -> exportar());
        cargar();
    }

    private void cargar() {
        lblEstado.setText("Consultando bitácora...");
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        new SwingWorker<List<BitacoraAcceso>, Void>() {
            @Override
            protected List<BitacoraAcceso> doInBackground() throws Exception {
                return dao.listar();
            }

            @Override
            protected void done() {
                setCursor(java.awt.Cursor.getDefaultCursor());
                lblEstado.setText(" ");
                try {
                    modelo.setRowCount(0);
                    for (BitacoraAcceso acceso : get()) {
                        modelo.addRow(new Object[]{acceso.getCorreo(),
                            acceso.isExitoso() ? "Correcto" : "Incorrecto",
                            acceso.getFecha()});
                    }
                } catch (Exception ex) {
                    mostrarError(ex);
                }
            }
        }.execute();
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("bitacora_accesos.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        String[] encabezados = new String[modelo.getColumnCount()];
        Object[][] filas = new Object[modelo.getRowCount()][modelo.getColumnCount()];
        for (int columna = 0; columna < encabezados.length; columna++) {
            encabezados[columna] = modelo.getColumnName(columna);
        }
        for (int fila = 0; fila < filas.length; fila++) {
            for (int columna = 0; columna < encabezados.length; columna++) {
                filas[fila][columna] = modelo.getValueAt(fila, columna);
            }
        }

        File archivo = selector.getSelectedFile();
        lblEstado.setText("Exportando CSV...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new ArchivoCsv().exportar(encabezados, filas, archivo);
                return null;
            }

            @Override
            protected void done() {
                lblEstado.setText(" ");
                try {
                    get();
                    JOptionPane.showMessageDialog(PnlBitacora.this,
                            "Archivo CSV exportado.");
                } catch (Exception ex) {
                    mostrarError(ex);
                }
            }
        }.execute();
    }

    private void mostrarError(Exception ex) {
        Throwable causa = ex.getCause();
        String mensaje = causa == null
                ? "No se pudo completar la operación." : causa.getMessage();
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
