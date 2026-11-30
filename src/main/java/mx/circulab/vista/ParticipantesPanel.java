package mx.circulab.vista;

import mx.circulab.dao.CatalogoDAO;
import mx.circulab.dao.ParticipanteDAO;
import mx.circulab.modelo.OpcionCombo;
import mx.circulab.modelo.Participante;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de participantes. El formulario cambia según el subtipo elegido
 * (ciudadano, escuela o empresa), reflejando la especialización del EER.
 */
public class ParticipantesPanel extends JPanel {
    private final ParticipanteDAO dao = new ParticipanteDAO();
    private final CatalogoDAO catalogos = new CatalogoDAO();
    private final Runnable alCambiar;

    // Datos comunes (supertipo)
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"CIUDADANO", "ESCUELA", "EMPRESA"});
    private final JTextField txtCorreo = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(12);
    private final JComboBox<OpcionCombo> cbColonia = new JComboBox<>();
    private final JTextField txtCalle = new JTextField(20);
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private final JLabel lblPuntos = new JLabel("0 pts");

    // Subtipo ciudadano
    private final JTextField txtNombre = new JTextField(16);
    private final JTextField txtApPaterno = new JTextField(16);
    private final JTextField txtApMaterno = new JTextField(16);
    private final JTextField txtFechaNac = new JTextField(10);
    // Subtipo escuela
    private final JTextField txtEscuela = new JTextField(22);
    private final JTextField txtCct = new JTextField(10);
    private final JComboBox<String> cbNivel = new JComboBox<>(
            new String[]{"PREESCOLAR", "PRIMARIA", "SECUNDARIA", "MEDIA SUPERIOR", "SUPERIOR"});
    private final JTextField txtAlumnos = new JTextField(6);
    // Subtipo empresa
    private final JTextField txtRazon = new JTextField(22);
    private final JTextField txtRfc = new JTextField(13);
    private final JTextField txtGiro = new JTextField(18);
    private final JTextField txtEmpleados = new JTextField(6);

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel panelSubtipo = new JPanel(tarjetas);
    private final JComboBox<String> cbFiltroTipo = new JComboBox<>(new String[]{"TODOS", "CIUDADANO", "ESCUELA", "EMPRESA"});
    private final JTextField txtBuscar = new JTextField(14);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Tipo", "Nombre", "Correo", "Teléfono", "Colonia", "Puntos", "Activo"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private List<Participante> mostrados = new ArrayList<>();
    private int idSeleccionado = 0;

    public ParticipantesPanel(Runnable alCambiar) {
        this.alCambiar = alCambiar;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        nombrar();
        construirInterfaz();
        cargarColonias();
        cargarTabla();
    }

    private void nombrar() {
        cbTipo.setName("part.tipo");
        txtCorreo.setName("part.correo");
        txtTelefono.setName("part.telefono");
        cbColonia.setName("part.colonia");
        txtCalle.setName("part.calle");
        txtNombre.setName("part.nombre");
        txtApPaterno.setName("part.apPaterno");
        txtApMaterno.setName("part.apMaterno");
        txtFechaNac.setName("part.fechaNac");
        txtEscuela.setName("part.escuela");
        txtCct.setName("part.cct");
        cbNivel.setName("part.nivel");
        txtAlumnos.setName("part.alumnos");
        txtRazon.setName("part.razon");
        txtRfc.setName("part.rfc");
        txtGiro.setName("part.giro");
        txtEmpleados.setName("part.empleados");
        txtBuscar.setName("part.buscar");
        cbFiltroTipo.setName("part.filtroTipo");
        tabla.setName("part.tabla");
        chkActivo.setName("part.activo");
    }

    private void construirInterfaz() {
        // ---- Supertipo
        JPanel comunes = Estilo.tarjeta("Datos generales (participante)");
        comunes.setLayout(new GridBagLayout());
        GridBagConstraints g = base();
        fila(comunes, g, 0, "Tipo de participante:", cbTipo);
        fila(comunes, g, 1, "Correo:", txtCorreo);
        fila(comunes, g, 2, "Teléfono:", txtTelefono);
        fila(comunes, g, 3, "Colonia:", cbColonia);
        fila(comunes, g, 4, "Calle y número:", txtCalle);
        JPanel estado = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        estado.setOpaque(false);
        chkActivo.setBackground(Color.WHITE);
        lblPuntos.setFont(Estilo.NEGRITA);
        lblPuntos.setForeground(Estilo.VERDE);
        estado.add(chkActivo);
        estado.add(new JLabel("   Saldo de puntos:"));
        estado.add(lblPuntos);
        fila(comunes, g, 5, "", estado);

        // ---- Subtipos (una tarjeta por tipo)
        JPanel pCiudadano = new JPanel(new GridBagLayout());
        pCiudadano.setOpaque(false);
        GridBagConstraints g1 = base();
        fila(pCiudadano, g1, 0, "Nombre(s):", txtNombre);
        fila(pCiudadano, g1, 1, "Apellido paterno:", txtApPaterno);
        fila(pCiudadano, g1, 2, "Apellido materno:", txtApMaterno);
        fila(pCiudadano, g1, 3, "Fecha de nacimiento (AAAA-MM-DD):", txtFechaNac);

        JPanel pEscuela = new JPanel(new GridBagLayout());
        pEscuela.setOpaque(false);
        GridBagConstraints g2 = base();
        fila(pEscuela, g2, 0, "Nombre de la escuela:", txtEscuela);
        fila(pEscuela, g2, 1, "Clave CCT:", txtCct);
        fila(pEscuela, g2, 2, "Nivel educativo:", cbNivel);
        fila(pEscuela, g2, 3, "Número de alumnos:", txtAlumnos);

        JPanel pEmpresa = new JPanel(new GridBagLayout());
        pEmpresa.setOpaque(false);
        GridBagConstraints g3 = base();
        fila(pEmpresa, g3, 0, "Razón social:", txtRazon);
        fila(pEmpresa, g3, 1, "RFC:", txtRfc);
        fila(pEmpresa, g3, 2, "Giro:", txtGiro);
        fila(pEmpresa, g3, 3, "Número de empleados:", txtEmpleados);

        panelSubtipo.setOpaque(false);
        panelSubtipo.add(pCiudadano, "CIUDADANO");
        panelSubtipo.add(pEscuela, "ESCUELA");
        panelSubtipo.add(pEmpresa, "EMPRESA");
        JPanel subtipo = Estilo.tarjeta("Datos del subtipo (especialización)");
        subtipo.setLayout(new BorderLayout());
        subtipo.add(panelSubtipo, BorderLayout.NORTH);
        cbTipo.addActionListener(e -> tarjetas.show(panelSubtipo, (String) cbTipo.getSelectedItem()));

        JPanel formulario = new JPanel(new GridLayout(1, 2, 10, 0));
        formulario.setOpaque(false);
        formulario.add(comunes);
        formulario.add(subtipo);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Tipo:"));
        busqueda.add(cbFiltroTipo);
        busqueda.add(new JLabel("Buscar por nombre o correo:"));
        busqueda.add(txtBuscar);
        JButton btnBuscar = Estilo.boton("Buscar", Estilo.PETROLEO);
        JButton btnTodos = Estilo.boton("Mostrar todos", Estilo.GRIS);
        btnBuscar.setName("part.btnBuscar");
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
        btnGuardar.setName("part.guardar");
        btnActualizar.setName("part.actualizar");
        btnEliminar.setName("part.eliminar");
        btnLimpiar.setName("part.limpiar");
        botones.add(btnLimpiar);
        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);

        Estilo.formatearTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        int[] anchos = {45, 90, 260, 250, 100, 260, 70, 60};
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        tabla.getColumnModel().getColumn(0).setMaxWidth(55);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> cargarTabla());
        cbFiltroTipo.addActionListener(e -> cargarTabla());
        btnTodos.addActionListener(e -> { txtBuscar.setText(""); cbFiltroTipo.setSelectedIndex(0); cargarTabla(); });
        btnLimpiar.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) seleccionarFila();
        });
    }

    private GridBagConstraints base() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 6, 3, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        return g;
    }

    private void fila(JPanel panel, GridBagConstraints g, int y, String etiqueta, JComponent campo) {
        g.gridx = 0; g.gridy = y; g.weightx = 0;
        JLabel l = new JLabel(etiqueta);
        l.setForeground(Estilo.PETROLEO);
        panel.add(l, g);
        g.gridx = 1; g.weightx = 1;
        panel.add(campo, g);
    }

    private void cargarColonias() {
        try {
            cbColonia.removeAllItems();
            for (OpcionCombo op : catalogos.listarColonias()) cbColonia.addItem(op);
        } catch (Exception ex) {
            error("No se pudieron cargar las colonias. Revisa la conexión.\n" + ex.getMessage());
        }
    }

    public void cargarTabla() {
        try {
            tabla.clearSelection();
            modelo.setRowCount(0);
            mostrados = dao.listar(txtBuscar.getText(), (String) cbFiltroTipo.getSelectedItem());
            for (Participante p : mostrados) {
                modelo.addRow(new Object[]{p.getParticipanteId(), p.getTipoParticipante().toLowerCase(),
                        p.getNombreMostrado(), p.getCorreo(), p.getTelefono(), p.getColonia(),
                        p.getPuntosAcumulados(), p.isActivo() ? "Sí" : "No"});
            }
        } catch (Exception ex) {
            error("No fue posible consultar los participantes.\n" + ex.getMessage());
        }
    }

    private Participante leerFormulario() {
        Participante p = new Participante();
        p.setTipoParticipante((String) cbTipo.getSelectedItem());
        String correo = txtCorreo.getText().trim();
        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            throw new IllegalArgumentException("Escribe un correo electrónico válido.");
        p.setCorreo(correo);
        String tel = txtTelefono.getText().trim();
        if (!tel.isEmpty() && !tel.matches("\\d{10}"))
            throw new IllegalArgumentException("El teléfono debe tener 10 dígitos.");
        p.setTelefono(tel);
        if (cbColonia.getSelectedItem() == null) throw new IllegalArgumentException("Selecciona una colonia.");
        p.setColoniaId(((OpcionCombo) cbColonia.getSelectedItem()).getId());
        p.setCalleNumero(txtCalle.getText());
        p.setActivo(chkActivo.isSelected());

        switch (p.getTipoParticipante()) {
            case "CIUDADANO" -> {
                p.setNombre(requerido(txtNombre, "el nombre"));
                p.setApellidoPaterno(requerido(txtApPaterno, "el apellido paterno"));
                p.setApellidoMaterno(txtApMaterno.getText().trim());
                String f = txtFechaNac.getText().trim();
                if (!f.isEmpty()) {
                    try { p.setFechaNacimiento(LocalDate.parse(f)); }
                    catch (DateTimeParseException ex) { throw new IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD."); }
                    if (p.getFechaNacimiento().isAfter(LocalDate.now()))
                        throw new IllegalArgumentException("La fecha de nacimiento no puede estar en el futuro.");
                }
            }
            case "ESCUELA" -> {
                p.setNombre(requerido(txtEscuela, "el nombre de la escuela"));
                String cct = requerido(txtCct, "la clave CCT").toUpperCase();
                if (cct.length() != 10) throw new IllegalArgumentException("La clave CCT debe tener 10 caracteres.");
                p.setClaveCct(cct);
                p.setNivelEducativo((String) cbNivel.getSelectedItem());
                p.setCantidad(enteroOpcional(txtAlumnos, "El número de alumnos"));
            }
            default -> {
                p.setNombre(requerido(txtRazon, "la razón social"));
                String rfc = requerido(txtRfc, "el RFC").toUpperCase();
                if (!rfc.matches("^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$"))
                    throw new IllegalArgumentException("El RFC no tiene un formato válido (12 o 13 caracteres).");
                p.setRfc(rfc);
                p.setGiro(requerido(txtGiro, "el giro"));
                p.setCantidad(enteroOpcional(txtEmpleados, "El número de empleados"));
            }
        }
        return p;
    }

    private String requerido(JTextField campo, String nombre) {
        String v = campo.getText().trim();
        if (v.isEmpty()) throw new IllegalArgumentException("Escribe " + nombre + ".");
        return v;
    }

    private Integer enteroOpcional(JTextField campo, String nombre) {
        String v = campo.getText().trim();
        if (v.isEmpty()) return null;
        try {
            int n = Integer.parseInt(v);
            if (n <= 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(nombre + " debe ser un entero mayor que cero.");
        }
    }

    private void guardar() {
        try {
            Participante p = leerFormulario();
            dao.insertar(p);
            JOptionPane.showMessageDialog(this, "Participante registrado correctamente con el ID " + p.getParticipanteId() + ".");
            limpiar();
            cargarTabla();
            alCambiar.run();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void actualizar() {
        if (idSeleccionado == 0) { error("Selecciona un participante de la tabla."); return; }
        try {
            Participante p = leerFormulario();
            p.setParticipanteId(idSeleccionado);
            dao.actualizar(p);
            JOptionPane.showMessageDialog(this, "Participante actualizado correctamente.");
            limpiar();
            cargarTabla();
            alCambiar.run();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void eliminar() {
        if (idSeleccionado == 0) { error("Selecciona un participante de la tabla."); return; }
        int opcion = JOptionPane.showConfirmDialog(this, "¿Deseas eliminar al participante seleccionado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                dao.eliminar(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Participante eliminado correctamente.");
                limpiar();
                cargarTabla();
                alCambiar.run();
            } catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private void seleccionarFila() {
        if (tabla.getSelectedRow() >= tabla.getRowCount()) return;
        int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
        Participante p = mostrados.stream().filter(x -> x.getParticipanteId() == id).findFirst().orElse(null);
        if (p == null) return;
        limpiarCampos();
        idSeleccionado = id;
        cbTipo.setSelectedItem(p.getTipoParticipante());
        txtCorreo.setText(p.getCorreo());
        txtTelefono.setText(nulo(p.getTelefono()));
        for (int i = 0; i < cbColonia.getItemCount(); i++)
            if (cbColonia.getItemAt(i).getId() == p.getColoniaId()) cbColonia.setSelectedIndex(i);
        txtCalle.setText(nulo(p.getCalleNumero()));
        chkActivo.setSelected(p.isActivo());
        lblPuntos.setText(p.getPuntosAcumulados() + " pts");
        String cantidad = p.getCantidad() == null ? "" : p.getCantidad().toString();
        switch (p.getTipoParticipante()) {
            case "CIUDADANO" -> {
                txtNombre.setText(p.getNombre());
                txtApPaterno.setText(p.getApellidoPaterno());
                txtApMaterno.setText(nulo(p.getApellidoMaterno()));
                txtFechaNac.setText(p.getFechaNacimiento() == null ? "" : p.getFechaNacimiento().toString());
            }
            case "ESCUELA" -> {
                txtEscuela.setText(p.getNombre());
                txtCct.setText(p.getClaveCct());
                cbNivel.setSelectedItem(p.getNivelEducativo());
                txtAlumnos.setText(cantidad);
            }
            default -> {
                txtRazon.setText(p.getNombre());
                txtRfc.setText(p.getRfc());
                txtGiro.setText(p.getGiro());
                txtEmpleados.setText(cantidad);
            }
        }
    }

    private String nulo(String s) { return s == null ? "" : s; }

    private void limpiarCampos() {
        for (JTextField t : new JTextField[]{txtCorreo, txtTelefono, txtCalle, txtNombre, txtApPaterno, txtApMaterno,
                txtFechaNac, txtEscuela, txtCct, txtAlumnos, txtRazon, txtRfc, txtGiro, txtEmpleados})
            t.setText("");
        cbNivel.setSelectedIndex(1);
        chkActivo.setSelected(true);
        lblPuntos.setText("0 pts");
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        limpiarCampos();
        cbTipo.setSelectedIndex(0);
        if (cbColonia.getItemCount() > 0) cbColonia.setSelectedIndex(0);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "CircuLab QRO - Error", JOptionPane.ERROR_MESSAGE);
    }
}
