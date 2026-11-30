package mx.circulab.vista;

import mx.circulab.dao.CanjeDAO;
import mx.circulab.modelo.OpcionCombo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Canje de recompensas: registrar, consultar y cancelar canjes. */
public class CanjesPanel extends JPanel {
    private final CanjeDAO dao = new CanjeDAO();
    private final Runnable alCambiar;

    private final JComboBox<OpcionCombo> cbParticipante = new JComboBox<>();
    private final JComboBox<OpcionCombo> cbRecompensa = new JComboBox<>();
    private final JTextField txtBuscar = new JTextField(16);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Fecha", "Participante", "Tipo", "Recompensa", "Puntos usados"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public CanjesPanel(Runnable alCambiar) {
        this.alCambiar = alCambiar;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        cbParticipante.setName("canje.participante");
        cbRecompensa.setName("canje.recompensa");
        txtBuscar.setName("canje.buscar");
        tabla.setName("canje.tabla");
        construirInterfaz();
        refrescar();
    }

    private void construirInterfaz() {
        JPanel formulario = Estilo.tarjeta("Canjear puntos por una recompensa");
        formulario.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0;
        formulario.add(etiqueta("Participante (saldo actual):"), g);
        g.gridx = 1; g.weightx = 1;
        formulario.add(cbParticipante, g);
        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        formulario.add(etiqueta("Recompensa (costo y stock):"), g);
        g.gridx = 1; g.weightx = 1;
        formulario.add(cbRecompensa, g);
        JButton btnCanjear = Estilo.boton("Registrar canje", Estilo.VERDE);
        btnCanjear.setName("canje.registrar");
        g.gridx = 2; g.gridy = 0; g.gridheight = 2; g.weightx = 0; g.fill = GridBagConstraints.NONE;
        formulario.add(btnCanjear, g);
        JLabel nota = new JLabel("El sistema valida que el participante tenga saldo suficiente y que la recompensa tenga stock.");
        nota.setForeground(Estilo.GRIS);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 3; g.gridheight = 1; g.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(nota, g);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Buscar por participante o recompensa:"));
        busqueda.add(txtBuscar);
        JButton btnBuscar = Estilo.boton("Buscar", Estilo.PETROLEO);
        btnBuscar.setName("canje.btnBuscar");
        busqueda.add(btnBuscar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(formulario, BorderLayout.CENTER);
        norte.add(busqueda, BorderLayout.SOUTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        botones.setOpaque(false);
        JButton btnCancelar = Estilo.boton("Cancelar canje seleccionado", Estilo.ROJO);
        btnCancelar.setName("canje.cancelar");
        botones.add(btnCancelar);

        Estilo.formatearTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getColumnModel().getColumn(0).setMaxWidth(55);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        btnCanjear.addActionListener(e -> canjear());
        btnBuscar.addActionListener(e -> cargarTabla());
        btnCancelar.addActionListener(e -> cancelar());
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Estilo.PETROLEO);
        return l;
    }

    public void refrescar() {
        try {
            Object part = cbParticipante.getSelectedItem();
            Object rec = cbRecompensa.getSelectedItem();
            cbParticipante.removeAllItems();
            for (OpcionCombo op : dao.listarParticipantesConSaldo()) cbParticipante.addItem(op);
            cbRecompensa.removeAllItems();
            for (OpcionCombo op : dao.listarRecompensas()) cbRecompensa.addItem(op);
            seleccionarPorId(cbParticipante, part);
            seleccionarPorId(cbRecompensa, rec);
        } catch (Exception ex) {
            error("No se pudieron cargar los catálogos.\n" + ex.getMessage());
        }
        cargarTabla();
    }

    private void seleccionarPorId(JComboBox<OpcionCombo> combo, Object anterior) {
        if (!(anterior instanceof OpcionCombo)) return;
        int id = ((OpcionCombo) anterior).getId();
        for (int i = 0; i < combo.getItemCount(); i++)
            if (combo.getItemAt(i).getId() == id) { combo.setSelectedIndex(i); return; }
    }

    private void cargarTabla() {
        try {
            modelo.setRowCount(0);
            for (Object[] fila : dao.listar(txtBuscar.getText())) modelo.addRow(fila);
        } catch (Exception ex) {
            error("No fue posible consultar los canjes.\n" + ex.getMessage());
        }
    }

    private void canjear() {
        OpcionCombo part = (OpcionCombo) cbParticipante.getSelectedItem();
        OpcionCombo rec = (OpcionCombo) cbRecompensa.getSelectedItem();
        if (part == null || rec == null) { error("Selecciona el participante y la recompensa."); return; }
        try {
            int saldo = dao.registrar(part.getId(), rec.getId());
            JOptionPane.showMessageDialog(this, "Canje registrado correctamente.\nSaldo restante: " + saldo + " puntos.");
            refrescar();
            alCambiar.run();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void cancelar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { error("Selecciona un canje de la tabla."); return; }
        int id = Integer.parseInt(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0).toString());
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Deseas cancelar el canje seleccionado?\nSe devolverán los puntos al participante y la pieza al stock.",
                "Confirmar cancelación", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                dao.cancelar(id);
                JOptionPane.showMessageDialog(this, "Canje cancelado correctamente.");
                refrescar();
                alCambiar.run();
            } catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "CircuLab QRO - Error", JOptionPane.ERROR_MESSAGE);
    }
}
