package mx.circulab.vista;

import mx.circulab.dao.CatalogoDAO;
import mx.circulab.dao.EntregaDAO;
import mx.circulab.modelo.DetalleEntrega;
import mx.circulab.modelo.Entrega;
import mx.circulab.modelo.OpcionCombo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** CRUD de entregas de material reciclable, con su detalle por tipo de material. */
public class EntregasPanel extends JPanel {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final EntregaDAO dao = new EntregaDAO();
    private final CatalogoDAO catalogos = new CatalogoDAO();
    private final Runnable alCambiar;

    private final JComboBox<OpcionCombo> cbParticipante = new JComboBox<>();
    private final JComboBox<OpcionCombo> cbPunto = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(14);
    private final JTextField txtObservaciones = new JTextField(22);
    private final JComboBox<OpcionCombo> cbMaterial = new JComboBox<>();
    private final JTextField txtPeso = new JTextField(6);
    private final JTextField txtBuscar = new JTextField(16);
    private final JLabel lblTotal = new JLabel("Total: 0.00 kg");

    private final DefaultTableModel modeloDetalle = new DefaultTableModel(new Object[]{"ID", "Material", "Peso (kg)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tablaDetalle = new JTable(modeloDetalle);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Fecha", "Participante", "Tipo", "Punto de acopio", "Materiales", "Total kg", "Puntos"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final List<DetalleEntrega> detalles = new ArrayList<>();
    private List<Entrega> entregasMostradas = new ArrayList<>();
    private int idSeleccionado = 0;

    public EntregasPanel(Runnable alCambiar) {
        this.alCambiar = alCambiar;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        nombrar();
        construirInterfaz();
        cargarCombos();
        cargarTabla("");
        limpiar();
    }

    private void nombrar() {
        cbParticipante.setName("entrega.participante");
        cbPunto.setName("entrega.punto");
        txtFecha.setName("entrega.fecha");
        txtObservaciones.setName("entrega.observaciones");
        cbMaterial.setName("entrega.material");
        txtPeso.setName("entrega.peso");
        txtBuscar.setName("entrega.buscar");
        tabla.setName("entrega.tabla");
    }

    private void construirInterfaz() {
        // ---- Datos generales
        JPanel datos = Estilo.tarjeta("Datos de la entrega");
        datos.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        agregar(datos, g, 0, "Participante:", cbParticipante);
        agregar(datos, g, 1, "Punto de acopio:", cbPunto);
        agregar(datos, g, 2, "Fecha (AAAA-MM-DD HH:MM):", txtFecha);
        agregar(datos, g, 3, "Observaciones:", txtObservaciones);

        // ---- Detalle de materiales
        JPanel detalle = Estilo.tarjeta("Materiales entregados");
        detalle.setLayout(new BorderLayout(6, 6));
        JPanel captura = new JPanel(new GridLayout(2, 1, 0, 2));
        captura.setOpaque(false);
        JPanel renglon1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JPanel renglon2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        renglon1.setOpaque(false);
        renglon2.setOpaque(false);
        cbMaterial.setPreferredSize(new Dimension(330, 26));
        renglon1.add(new JLabel("Material:"));
        renglon1.add(cbMaterial);
        renglon2.add(new JLabel("Peso (kg):"));
        renglon2.add(txtPeso);
        JButton btnAgregar = Estilo.boton("+ Agregar", Estilo.HOJA);
        JButton btnQuitar = Estilo.boton("Quitar", Estilo.GRIS);
        btnAgregar.setBorder(new javax.swing.border.EmptyBorder(4, 12, 4, 12));
        btnQuitar.setBorder(new javax.swing.border.EmptyBorder(4, 12, 4, 12));
        btnAgregar.setName("entrega.agregarMaterial");
        renglon2.add(btnAgregar);
        renglon2.add(btnQuitar);
        captura.add(renglon1);
        captura.add(renglon2);
        Estilo.formatearTabla(tablaDetalle);
        tablaDetalle.getColumnModel().getColumn(0).setMaxWidth(40);
        JScrollPane spDetalle = new JScrollPane(tablaDetalle);
        spDetalle.setPreferredSize(new Dimension(380, 100));
        lblTotal.setFont(Estilo.NEGRITA);
        lblTotal.setForeground(Estilo.VERDE);
        detalle.add(captura, BorderLayout.NORTH);
        detalle.add(spDetalle, BorderLayout.CENTER);
        detalle.add(lblTotal, BorderLayout.SOUTH);

        JPanel formulario = new JPanel(new GridLayout(1, 2, 10, 0));
        formulario.setOpaque(false);
        formulario.add(datos);
        formulario.add(detalle);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Buscar por participante o punto:"));
        busqueda.add(txtBuscar);
        JButton btnBuscar = Estilo.boton("Buscar", Estilo.PETROLEO);
        JButton btnTodos = Estilo.boton("Mostrar todos", Estilo.GRIS);
        btnBuscar.setName("entrega.btnBuscar");
        busqueda.add(btnBuscar);
        busqueda.add(btnTodos);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(formulario, BorderLayout.CENTER);
        norte.add(busqueda, BorderLayout.SOUTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        botones.setOpaque(false);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.GRIS);
        JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE);
        JButton btnActualizar = Estilo.boton("Actualizar", Estilo.AMBAR);
        JButton btnEliminar = Estilo.boton("Eliminar", Estilo.ROJO);
        btnGuardar.setName("entrega.guardar");
        btnActualizar.setName("entrega.actualizar");
        btnEliminar.setName("entrega.eliminar");
        btnLimpiar.setName("entrega.limpiar");
        botones.add(btnLimpiar);
        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);

        Estilo.formatearTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        int[] anchos = {45, 120, 210, 90, 190, 330, 70, 60};
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        tabla.getColumnModel().getColumn(0).setMaxWidth(55);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarMaterial());
        btnQuitar.addActionListener(e -> quitarMaterial());
        btnBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText()));
        btnTodos.addActionListener(e -> { txtBuscar.setText(""); cargarTabla(""); });
        btnLimpiar.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) seleccionarFila();
        });
    }

    private void agregar(JPanel panel, GridBagConstraints g, int fila, String etiqueta, JComponent campo) {
        g.gridx = 0; g.gridy = fila; g.weightx = 0;
        JLabel l = new JLabel(etiqueta);
        l.setForeground(Estilo.PETROLEO);
        panel.add(l, g);
        g.gridx = 1; g.weightx = 1;
        panel.add(campo, g);
    }

    private void cargarCombos() {
        try {
            cbParticipante.removeAllItems();
            for (OpcionCombo op : catalogos.listarParticipantes()) cbParticipante.addItem(op);
            cbPunto.removeAllItems();
            for (OpcionCombo op : catalogos.listarPuntosActivos()) cbPunto.addItem(op);
            cbMaterial.removeAllItems();
            for (OpcionCombo op : catalogos.listarMateriales()) cbMaterial.addItem(op);
        } catch (Exception ex) {
            mostrarError("No se pudieron cargar los catálogos. Revisa la conexión.\n" + ex.getMessage());
        }
    }

    /** Se llama al cambiar de pestaña para reflejar puntos de acopio nuevos. */
    public void refrescarCatalogos() {
        Object participante = cbParticipante.getSelectedItem();
        Object punto = cbPunto.getSelectedItem();
        cargarCombos();
        if (participante != null) seleccionarCombo(cbParticipante, participante.toString());
        if (punto != null) seleccionarCombo(cbPunto, punto.toString());
    }

    public void cargarTabla(String filtro) {
        try {
            tabla.clearSelection();
            modelo.setRowCount(0);
            entregasMostradas = dao.listar(filtro);
            for (Entrega e : entregasMostradas) {
                modelo.addRow(new Object[]{e.getEntregaId(), e.getFechaEntrega().format(FORMATO), e.getParticipante(),
                        e.getTipoParticipante().toLowerCase(), e.getPunto(), e.getResumenMateriales(), e.getTotalKg(),
                        e.getPuntosOtorgados()});
            }
        } catch (Exception ex) {
            mostrarError("No fue posible consultar las entregas.\n" + ex.getMessage());
        }
    }

    private void agregarMaterial() {
        OpcionCombo material = (OpcionCombo) cbMaterial.getSelectedItem();
        if (material == null) return;
        BigDecimal peso;
        try { peso = new BigDecimal(txtPeso.getText().trim()); }
        catch (NumberFormatException ex) { mostrarError("El peso debe ser numérico."); return; }
        if (peso.signum() <= 0) { mostrarError("El peso debe ser mayor que cero."); return; }
        for (DetalleEntrega d : detalles) {
            if (d.getMaterialId() == material.getId()) {
                d.setPesoKg(d.getPesoKg().add(peso));
                refrescarDetalle();
                txtPeso.setText("");
                return;
            }
        }
        detalles.add(new DetalleEntrega(material.getId(), material.toString(), peso));
        refrescarDetalle();
        txtPeso.setText("");
    }

    private void quitarMaterial() {
        int fila = tablaDetalle.getSelectedRow();
        if (fila < 0) { mostrarError("Selecciona un material del detalle."); return; }
        detalles.remove(fila);
        refrescarDetalle();
    }

    private void refrescarDetalle() {
        modeloDetalle.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleEntrega d : detalles) {
            modeloDetalle.addRow(new Object[]{d.getMaterialId(), d.getMaterial(), d.getPesoKg()});
            total = total.add(d.getPesoKg());
        }
        lblTotal.setText("Total: " + total + " kg");
    }

    private Entrega leerFormulario() {
        if (cbParticipante.getSelectedItem() == null || cbPunto.getSelectedItem() == null)
            throw new IllegalArgumentException("Selecciona el participante y el punto de acopio.");
        if (detalles.isEmpty()) throw new IllegalArgumentException("Agrega al menos un material a la entrega.");
        Entrega e = new Entrega();
        e.setParticipanteId(((OpcionCombo) cbParticipante.getSelectedItem()).getId());
        e.setPuntoId(((OpcionCombo) cbPunto.getSelectedItem()).getId());
        try { e.setFechaEntrega(LocalDateTime.parse(txtFecha.getText().trim(), FORMATO)); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD HH:MM."); }
        if (e.getFechaEntrega().isAfter(LocalDateTime.now().plusMinutes(5)))
            throw new IllegalArgumentException("La fecha de entrega no puede estar en el futuro.");
        e.setObservaciones(txtObservaciones.getText());
        e.setDetalles(new ArrayList<>(detalles));
        return e;
    }

    private void guardar() {
        try {
            int puntos = dao.insertar(leerFormulario());
            JOptionPane.showMessageDialog(this, "Entrega registrada correctamente.\nPuntos otorgados al participante: " + puntos);
            limpiar();
            cargarTabla(txtBuscar.getText());
            alCambiar.run();
        } catch (Exception ex) { mostrarError(ex.getMessage()); }
    }

    private void actualizar() {
        if (idSeleccionado == 0) { mostrarError("Selecciona una entrega de la tabla."); return; }
        try {
            Entrega e = leerFormulario();
            e.setEntregaId(idSeleccionado);
            int puntos = dao.actualizar(e);
            JOptionPane.showMessageDialog(this, "Entrega actualizada correctamente.\nPuntos recalculados: " + puntos);
            limpiar();
            cargarTabla(txtBuscar.getText());
            alCambiar.run();
        } catch (Exception ex) { mostrarError(ex.getMessage()); }
    }

    private void eliminar() {
        if (idSeleccionado == 0) { mostrarError("Selecciona una entrega de la tabla."); return; }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Deseas eliminar la entrega seleccionada?\nTambién se descontarán los puntos que otorgó.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                dao.eliminar(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Entrega eliminada correctamente.");
                limpiar();
                cargarTabla(txtBuscar.getText());
                alCambiar.run();
            } catch (Exception ex) { mostrarError("No se pudo eliminar la entrega.\n" + ex.getMessage()); }
        }
    }

    private void seleccionarFila() {
        if (tabla.getSelectedRow() >= tabla.getRowCount()) return;
        int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        idSeleccionado = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
        txtFecha.setText(modelo.getValueAt(fila, 1).toString());
        seleccionarCombo(cbParticipante, modelo.getValueAt(fila, 2) + " (" + modelo.getValueAt(fila, 3) + ")");
        seleccionarCombo(cbPunto, modelo.getValueAt(fila, 4).toString());
        try {
            detalles.clear();
            detalles.addAll(dao.listarDetalle(idSeleccionado));
            refrescarDetalle();
        } catch (Exception ex) { mostrarError("No se pudo cargar el detalle.\n" + ex.getMessage()); }
        txtObservaciones.setText(entregasMostradas.stream().filter(x -> x.getEntregaId() == idSeleccionado)
                .map(Entrega::getObservaciones).filter(o -> o != null).findFirst().orElse(""));
    }

    private void seleccionarCombo(JComboBox<OpcionCombo> combo, String nombre) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().equals(nombre)) { combo.setSelectedIndex(i); return; }
        }
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        detalles.clear();
        refrescarDetalle();
        txtFecha.setText(LocalDateTime.now().format(FORMATO));
        txtObservaciones.setText("");
        txtPeso.setText("");
        if (cbParticipante.getItemCount() > 0) cbParticipante.setSelectedIndex(0);
        if (cbPunto.getItemCount() > 0) cbPunto.setSelectedIndex(0);
        if (cbMaterial.getItemCount() > 0) cbMaterial.setSelectedIndex(0);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "CircuLab QRO - Error", JOptionPane.ERROR_MESSAGE);
    }
}
