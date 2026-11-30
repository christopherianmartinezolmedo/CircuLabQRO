package mx.circulab.vista;

import mx.circulab.dao.EstadisticaDAO;
import mx.circulab.modelo.FilaEstadistica;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Indicadores y gráficas generadas a partir de la base de datos. */
public class EstadisticasPanel extends JPanel {
    private final EstadisticaDAO dao = new EstadisticaDAO();
    private final JPanel indicadores = new JPanel(new GridLayout(1, 4, 10, 0));
    private final GraficaBarras graficaCategorias = new GraficaBarras(Estilo.VERDE);
    private final GraficaBarras graficaMeses = new GraficaBarras(Estilo.HOJA);
    private final DefaultTableModel modeloMunicipios = modeloSoloLectura("Municipio", "Entregas", "Kg recuperados");
    private final DefaultTableModel modeloTop = modeloSoloLectura("Participante", "Tipo", "Entregas", "Kg entregados");

    public EstadisticasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        construirInterfaz();
        cargar();
    }

    private static DefaultTableModel modeloSoloLectura(Object... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void construirInterfaz() {
        indicadores.setOpaque(false);
        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setOpaque(false);
        norte.add(indicadores, BorderLayout.CENTER);
        JButton btnActualizar = Estilo.boton("Actualizar estadísticas", Estilo.PETROLEO);
        btnActualizar.addActionListener(e -> cargar());
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barra.setOpaque(false);
        barra.add(btnActualizar);
        norte.add(barra, BorderLayout.NORTH);

        JPanel graficas = new JPanel(new GridLayout(1, 2, 10, 0));
        graficas.setOpaque(false);
        graficas.add(envolver("Kilogramos recuperados por categoría de material", graficaCategorias));
        graficas.add(envolver("Kilogramos recuperados por mes", graficaMeses));

        JTable tablaMunicipios = new JTable(modeloMunicipios);
        JTable tablaTop = new JTable(modeloTop);
        Estilo.formatearTabla(tablaMunicipios);
        Estilo.formatearTabla(tablaTop);
        JPanel tablas = new JPanel(new GridLayout(1, 2, 10, 0));
        tablas.setOpaque(false);
        tablas.add(envolver("Acopio por municipio", new JScrollPane(tablaMunicipios)));
        tablas.add(envolver("Top 10 participantes", new JScrollPane(tablaTop)));
        tablas.setPreferredSize(new Dimension(100, 230));

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(graficas, BorderLayout.CENTER);
        centro.add(tablas, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    private JPanel envolver(String titulo, JComponent contenido) {
        JPanel p = Estilo.tarjeta(titulo);
        p.setLayout(new BorderLayout());
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    private JPanel indicador(String nombre, String valor, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(color);
        p.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel v = new JLabel(valor);
        v.setFont(new Font("SansSerif", Font.BOLD, 26));
        v.setForeground(Color.WHITE);
        JLabel n = new JLabel(nombre);
        n.setFont(Estilo.NEGRITA);
        n.setForeground(Color.WHITE);
        p.add(v, BorderLayout.CENTER);
        p.add(n, BorderLayout.SOUTH);
        return p;
    }

    public void cargar() {
        try {
            indicadores.removeAll();
            Color[] colores = {Estilo.VERDE, Estilo.PETROLEO, Estilo.HOJA, Estilo.AMBAR};
            int i = 0;
            for (Map.Entry<String, String> e : dao.indicadores().entrySet()) {
                indicadores.add(indicador(e.getKey(), e.getValue(), colores[i++ % colores.length]));
            }
            indicadores.revalidate();
            graficaCategorias.setDatos(dao.kgPorCategoria());
            List<FilaEstadistica> meses = dao.kgPorMes();
            graficaMeses.setDatos(meses);
            modeloMunicipios.setRowCount(0);
            for (FilaEstadistica f : dao.kgPorMunicipio())
                modeloMunicipios.addRow(new Object[]{f.getEtiqueta(), f.getConteo(), f.getTotalKg()});
            modeloTop.setRowCount(0);
            for (FilaEstadistica f : dao.topParticipantes(10))
                modeloTop.addRow(new Object[]{f.getEtiqueta(), f.getDetalle(), f.getConteo(), f.getTotalKg()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No fue posible generar las estadísticas.\n" + ex.getMessage(),
                    "CircuLab QRO - Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
