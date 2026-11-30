package mx.circulab.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;

/** Ventana principal de CircuLab QRO. */
public class MainFrame extends JFrame {
    private final EstadisticasPanel estadisticas = new EstadisticasPanel();
    private final EntregasPanel entregas = new EntregasPanel(estadisticas::cargar);
    private final PuntosAcopioPanel puntos = new PuntosAcopioPanel();
    private final ParticipantesPanel participantes = new ParticipantesPanel(estadisticas::cargar);
    private final CanjesPanel canjes = new CanjesPanel(estadisticas::cargar);
    private final JTabbedPane pestanas = new JTabbedPane();

    public MainFrame() {
        setTitle("CircuLab QRO - Plataforma de acopio y reciclaje");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        URL icono = getClass().getResource("/img/icono.png");
        if (icono != null) setIconImage(new ImageIcon(icono).getImage());
        construirInterfaz();
    }

    private void construirInterfaz() {
        getContentPane().setBackground(Estilo.ARENA);
        setLayout(new BorderLayout());

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Color.WHITE);
        encabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, Estilo.VERDE), new EmptyBorder(8, 16, 8, 16)));
        URL logo = getClass().getResource("/img/logo_header.png");
        JLabel lblLogo = logo != null ? new JLabel(new ImageIcon(logo)) : new JLabel("CircuLab QRO");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblLogo.setForeground(Estilo.PETROLEO);
        encabezado.add(lblLogo, BorderLayout.WEST);
        JLabel subtitulo = new JLabel("<html><div style='text-align:right'><b>Plataforma de acopio y reciclaje</b><br>"
                + "ODS 9 · ODS 11 · ODS 12 &nbsp;|&nbsp; Querétaro</div></html>");
        subtitulo.setForeground(Estilo.PETROLEO);
        encabezado.add(subtitulo, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        pestanas.setName("pestanas");
        pestanas.addTab("  Entregas  ", entregas);
        pestanas.addTab("  Participantes  ", participantes);
        pestanas.addTab("  Puntos de acopio  ", puntos);
        pestanas.addTab("  Canjes  ", canjes);
        pestanas.addTab("  Estadísticas  ", estadisticas);
        pestanas.addChangeListener(e -> {
            Component actual = pestanas.getSelectedComponent();
            if (actual == entregas) entregas.refrescarCatalogos();
            if (actual == participantes) participantes.cargarTabla();
            if (actual == canjes) canjes.refrescar();
            if (actual == estadisticas) estadisticas.cargar();
        });
        add(pestanas, BorderLayout.CENTER);

        JLabel pie = new JLabel("  Universidad Politécnica de Querétaro · Administración de bases de datos · Versión DEMO");
        pie.setForeground(Estilo.GRIS);
        pie.setBorder(new EmptyBorder(4, 8, 4, 8));
        add(pie, BorderLayout.SOUTH);
    }
}
