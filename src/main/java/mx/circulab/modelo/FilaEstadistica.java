package mx.circulab.modelo;

import java.math.BigDecimal;

/** Fila genérica para los reportes: una etiqueta, un conteo y un total en kilogramos. */
public class FilaEstadistica {
    private final String etiqueta;
    private final String detalle;
    private final long conteo;
    private final BigDecimal totalKg;

    public FilaEstadistica(String etiqueta, String detalle, long conteo, BigDecimal totalKg) {
        this.etiqueta = etiqueta;
        this.detalle = detalle;
        this.conteo = conteo;
        this.totalKg = totalKg;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getDetalle() { return detalle; }
    public long getConteo() { return conteo; }
    public BigDecimal getTotalKg() { return totalKg; }
}
