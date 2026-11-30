package mx.circulab.vista;

import mx.circulab.dao.CatalogoDAO;
import mx.circulab.dao.PuntoAcopioDAO;
import mx.circulab.modelo.OpcionCombo;
import mx.circulab.modelo.PuntoAcopio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

/** CRUD de puntos de acopio. */
public class PuntosAcopioPanel extends JPanel {
    private final PuntoAcopioDAO dao = new PuntoAcopioDAO();
    private final CatalogoDAO catalogos = new CatalogoDAO();

    private final JTextField txtNombre = new JTextField(24);
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"FIJO", "MOVIL"});
    private final JComboBox<OpcionCombo> cbColonia = new JComboBox<>();
    private final JTextField txtDireccion = new JTextField(24);
    private final JTextField txtLatitud = new JTextField(10);
    private final JTextField txtLongitud = new JTextField(10);
    private final JTextField txtCapacidad = new JTextField(10);
    private final JTextField txtResponsable = new JTextField(18);
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private final JTextField txtBuscar = new JTextField(16);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Tipo", "Colonia", "Dirección", "Latitud", "Longitud", "Capacidad (kg)",
                    "Responsable", "Activo"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private int idSeleccionado = 0;

    public PuntosAcopioPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        nombrar();
        construirInterfaz();
        cargarCombos();
        cargarTabla("");
    }

    private void nombrar() {
        txtNombre.setName("punto.nombre");
        cbTipo.setName("punto.tipo");
        cbColonia.setName("punto.colonia");
        txtDireccion.setName("punto.direccion");
        txtLatitud.setName("punto.latitud");
        txtLongitud.setName("punto.longitud");
        txtCapacidad.setName("punto.capacidad");
        txtResponsable.setName("punto.responsable");
        txtBuscar.setName("punto.buscar");
        tabla.setName("punto.tabla");
    }

    private void construirInterfaz() {
        JPanel formulario = Estilo.tarjeta("Datos del punto de acopio");
        formulario.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        agregar(formulario, g, 0, 0, "Nombre:", txtNombre);
        agregar(formulario, g, 0, 1, "Tipo:", cbTipo);
        agregar(formulario, g, 0, 2, "Colonia:", cbColonia);
        agregar(formulario, g, 0, 3, "Dirección:", txtDireccion);
        agregar(formulario, g, 2, 0, "Latitud:", txtLatitud);
        agregar(formulario, g, 2, 1, "Longitud:", txtLongitud);
        agregar(formulario, g, 2, 2, "Capacidad (kg):", txtCapacidad);
        agregar(formulario, g, 2, 3, "Responsable:", txtResponsable);
        chkActivo.setBackground(Color.WHITE);
        g.gridx = 3; g.gridy = 4;
        formulario.add(chkActivo, g);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Buscar por nombre o municipio:"));
        busqueda.add(txtBuscar);
        JButton btnBuscar = Estilo.boton("Buscar", Estilo.PETROLEO);
        JButton btnTodos = Estilo.boton("Mostrar todos", Estilo.GRIS);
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
        btnGuardar.setName("punto.guardar");
        btnActualizar.setName("punto.actualizar");
        btnEliminar.setName("punto.eliminar");
        btnBuscar.setName("punto.btnBuscar");
        botones.add(btnLimpiar);
        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);

        Estilo.formatearTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getColumnModel().getColumn(0).setMaxWidth(45);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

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

    private void agregar(JPanel panel, GridBagConstraints g, int x, int y, String etiqueta, JComponent campo) {
        g.gridx = x; g.gridy = y; g.weightx = 0;
        JLabel l = new JLabel(etiqueta);
        l.setForeground(Estilo.PETROLEO);
        panel.add(l, g);
        g.gridx = x + 1; g.weightx = 1;
        panel.add(campo, g);
    }

    private void cargarCombos() {
        try {
            cbColonia.removeAllItems();
            for (OpcionCombo op : catalogos.listarColonias()) cbColonia.addItem(op);
        } catch (Exception ex) {
            mostrarError("No se pudieron cargar las colonias. Revisa la conexión.\n" + ex.getMessage());
        }
    }

    public void cargarTabla(String filtro) {
        try {
            tabla.clearSelection();
            modelo.setRowCount(0);
            for (PuntoAcopio p : dao.listar(filtro)) {
                modelo.addRow(new Object[]{p.getPuntoId(), p.getNombre(), p.getTipoPunto(), p.getColonia(),
                        p.getDireccion(), p.getLatitud(), p.getLongitud(), p.getCapacidadKg(), p.getResponsable(),
                        p.isActivo() ? "Sí" : "No"});
            }
        } catch (Exception ex) {
            mostrarError("No fue posible consultar los puntos de acopio.\n" + ex.getMessage());
        }
    }

    private PuntoAcopio leerFormulario() {
        if (txtNombre.getText().trim().isEmpty()) throw new IllegalArgumentException("Escribe el nombre del punto.");
        if (txtDireccion.getText().trim().isEmpty()) throw new IllegalArgumentException("Escribe la dirección.");
        if (cbColonia.getSelectedItem() == null) throw new IllegalArgumentException("Selecciona una colonia.");
        BigDecimal capacidad = numero(txtCapacidad.getText(), "La capacidad", false);
        if (capacidad.signum() <= 0) throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        BigDecimal lat = numero(txtLatitud.getText(), "La latitud", true);
        BigDecimal lon = numero(txtLongitud.getText(), "La longitud", true);
        if (lat != null && lat.abs().compareTo(new BigDecimal(90)) > 0)
            throw new IllegalArgumentException("La latitud debe estar entre -90 y 90.");
        if (lon != null && lon.abs().compareTo(new BigDecimal(180)) > 0)
            throw new IllegalArgumentException("La longitud debe estar entre -180 y 180.");

        PuntoAcopio p = new PuntoAcopio();
        p.setNombre(txtNombre.getText().trim());
        p.setTipoPunto((String) cbTipo.getSelectedItem());
        p.setColoniaId(((OpcionCombo) cbColonia.getSelectedItem()).getId());
        p.setDireccion(txtDireccion.getText().trim());
        p.setLatitud(lat);
        p.setLongitud(lon);
        p.setCapacidadKg(capacidad);
        p.setResponsable(txtResponsable.getText().trim());
        p.setActivo(chkActivo.isSelected());
        return p;
    }

    private BigDecimal numero(String texto, String campo, boolean opcional) {
        if (texto.trim().isEmpty()) {
            if (opcional) return null;
            throw new IllegalArgumentException(campo + " es obligatoria.");
        }
        try { return new BigDecimal(texto.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(campo + " debe ser numérica."); }
    }

    private void guardar() {
        try {
            dao.insertar(leerFormulario());
            JOptionPane.showMessageDialog(this, "Punto de acopio registrado correctamente.");
            limpiar();
            cargarTabla(txtBuscar.getText());
        } catch (Exception ex) { mostrarError(ex.getMessage()); }
    }

    private void actualizar() {
        if (idSeleccionado == 0) { mostrarError("Selecciona un punto de acopio de la tabla."); return; }
        try {
            PuntoAcopio p = leerFormulario();
            p.setPuntoId(idSeleccionado);
            dao.actualizar(p);
            JOptionPane.showMessageDialog(this, "Punto de acopio actualizado correctamente.");
            limpiar();
            cargarTabla(txtBuscar.getText());
        } catch (Exception ex) { mostrarError(ex.getMessage()); }
    }

    private void eliminar() {
        if (idSeleccionado == 0) { mostrarError("Selecciona un punto de acopio de la tabla."); return; }
        int opcion = JOptionPane.showConfirmDialog(this, "¿Deseas eliminar el punto de acopio seleccionado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                dao.eliminar(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Punto de acopio eliminado correctamente.");
                limpiar();
                cargarTabla(txtBuscar.getText());
            } catch (Exception ex) {
                mostrarError("No se pudo eliminar. El punto tiene entregas o lotes registrados; "
                        + "puedes marcarlo como inactivo.\n" + ex.getMessage());
            }
        }
    }

    private void seleccionarFila() {
        if (tabla.getSelectedRow() >= tabla.getRowCount()) return;
        int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        idSeleccionado = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
        txtNombre.setText(texto(modelo.getValueAt(fila, 1)));
        cbTipo.setSelectedItem(texto(modelo.getValueAt(fila, 2)));
        seleccionarCombo(cbColonia, texto(modelo.getValueAt(fila, 3)));
        txtDireccion.setText(texto(modelo.getValueAt(fila, 4)));
        txtLatitud.setText(texto(modelo.getValueAt(fila, 5)));
        txtLongitud.setText(texto(modelo.getValueAt(fila, 6)));
        txtCapacidad.setText(texto(modelo.getValueAt(fila, 7)));
        txtResponsable.setText(texto(modelo.getValueAt(fila, 8)));
        chkActivo.setSelected("Sí".equals(modelo.getValueAt(fila, 9)));
    }

    private String texto(Object o) { return o == null ? "" : o.toString(); }

    private void seleccionarCombo(JComboBox<OpcionCombo> combo, String nombre) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().equals(nombre)) { combo.setSelectedIndex(i); return; }
        }
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        for (JTextField t : new JTextField[]{txtNombre, txtDireccion, txtLatitud, txtLongitud, txtCapacidad, txtResponsable})
            t.setText("");
        cbTipo.setSelectedIndex(0);
        if (cbColonia.getItemCount() > 0) cbColonia.setSelectedIndex(0);
        chkActivo.setSelected(true);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "CircuLab QRO - Error", JOptionPane.ERROR_MESSAGE);
    }
}
