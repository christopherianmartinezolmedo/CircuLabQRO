package mx.circulab.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Entrega {
    private int entregaId;
    private int participanteId;
    private String participante;
    private String tipoParticipante;
    private int puntoId;
    private String punto;
    private LocalDateTime fechaEntrega;
    private int puntosOtorgados;
    private String observaciones;
    private String resumenMateriales;
    private BigDecimal totalKg;
    private List<DetalleEntrega> detalles = new ArrayList<>();

    public int getEntregaId() { return entregaId; }
    public void setEntregaId(int entregaId) { this.entregaId = entregaId; }
    public int getParticipanteId() { return participanteId; }
    public void setParticipanteId(int participanteId) { this.participanteId = participanteId; }
    public String getParticipante() { return participante; }
    public void setParticipante(String participante) { this.participante = participante; }
    public String getTipoParticipante() { return tipoParticipante; }
    public void setTipoParticipante(String tipoParticipante) { this.tipoParticipante = tipoParticipante; }
    public int getPuntoId() { return puntoId; }
    public void setPuntoId(int puntoId) { this.puntoId = puntoId; }
    public String getPunto() { return punto; }
    public void setPunto(String punto) { this.punto = punto; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public int getPuntosOtorgados() { return puntosOtorgados; }
    public void setPuntosOtorgados(int puntosOtorgados) { this.puntosOtorgados = puntosOtorgados; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getResumenMateriales() { return resumenMateriales; }
    public void setResumenMateriales(String resumenMateriales) { this.resumenMateriales = resumenMateriales; }
    public BigDecimal getTotalKg() { return totalKg; }
    public void setTotalKg(BigDecimal totalKg) { this.totalKg = totalKg; }
    public List<DetalleEntrega> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleEntrega> detalles) { this.detalles = detalles; }
}
