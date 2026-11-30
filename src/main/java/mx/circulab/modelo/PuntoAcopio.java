package mx.circulab.modelo;

import java.math.BigDecimal;

public class PuntoAcopio {
    private int puntoId;
    private String nombre;
    private String tipoPunto;
    private int coloniaId;
    private String colonia;
    private String direccion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private BigDecimal capacidadKg;
    private String responsable;
    private boolean activo = true;

    public int getPuntoId() { return puntoId; }
    public void setPuntoId(int puntoId) { this.puntoId = puntoId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoPunto() { return tipoPunto; }
    public void setTipoPunto(String tipoPunto) { this.tipoPunto = tipoPunto; }
    public int getColoniaId() { return coloniaId; }
    public void setColoniaId(int coloniaId) { this.coloniaId = coloniaId; }
    public String getColonia() { return colonia; }
    public void setColonia(String colonia) { this.colonia = colonia; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public BigDecimal getLatitud() { return latitud; }
    public void setLatitud(BigDecimal latitud) { this.latitud = latitud; }
    public BigDecimal getLongitud() { return longitud; }
    public void setLongitud(BigDecimal longitud) { this.longitud = longitud; }
    public BigDecimal getCapacidadKg() { return capacidadKg; }
    public void setCapacidadKg(BigDecimal capacidadKg) { this.capacidadKg = capacidadKg; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
