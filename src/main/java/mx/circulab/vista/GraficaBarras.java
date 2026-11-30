package mx.circulab.vista;

import mx.circulab.modelo.FilaEstadistica;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Gráfica de barras horizontales dibujada con Java2D (sin librerías externas). */
public class GraficaBarras extends JPanel {
    private List<FilaEstadistica> datos = new ArrayList<>();
    private final Color color;

    public GraficaBarras(Color color) {
        this.color = color;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(420, 260));
    }

    public void setDatos(List<FilaEstadistica> datos) {
        this.datos = datos;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (datos.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int margenIzq = 130, margenDer = 80, arriba = 10;
        int alto = getHeight() - arriba - 10;
        int filaAlto = Math.max(18, alto / datos.size());
        int barraAlto = (int) (filaAlto * 0.62);
        double maximo = datos.stream().map(FilaEstadistica::getTotalKg).mapToDouble(BigDecimal::doubleValue).max().orElse(1);
        int anchoUtil = getWidth() - margenIzq - margenDer;
        g2.setFont(Estilo.TEXTO);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < datos.size(); i++) {
            FilaEstadistica f = datos.get(i);
            int y = arriba + i * filaAlto;
            int ancho = (int) (anchoUtil * f.getTotalKg().doubleValue() / maximo);
            g2.setColor(Estilo.PETROLEO);
            String etiqueta = f.getEtiqueta();
            while (fm.stringWidth(etiqueta) > margenIzq - 12 && etiqueta.length() > 4) {
                etiqueta = etiqueta.substring(0, etiqueta.length() - 2);
            }
            g2.drawString(etiqueta, margenIzq - 8 - fm.stringWidth(etiqueta), y + barraAlto / 2 + fm.getAscent() / 2 - 2);
            g2.setColor(i == 0 ? Estilo.AMBAR : color);
            g2.fillRoundRect(margenIzq, y, Math.max(ancho, 2), barraAlto, 8, 8);
            g2.setColor(Estilo.GRIS);
            g2.drawString(String.format("%,.1f kg", f.getTotalKg().doubleValue()), margenIzq + ancho + 6,
                    y + barraAlto / 2 + fm.getAscent() / 2 - 2);
        }
    }
}
