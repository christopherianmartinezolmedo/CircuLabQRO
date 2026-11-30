package mx.circulab.modelo;

import java.time.LocalDate;

/**
 * Participante (supertipo) con los atributos de su subtipo.
 * Según tipoParticipante solo se usan los campos del subtipo correspondiente:
 * CIUDADANO -> nombre, apellidos, fechaNacimiento
 * ESCUELA   -> nombre, claveCct, nivelEducativo, cantidad (alumnos)
 * EMPRESA   -> nombre (razón social), rfc, giro, cantidad (empleados)
 */
public class Participante {
    private int participanteId;
    private String tipoParticipante;
    private String correo;
    private String telefono;
    private int coloniaId;
    private String colonia;
    private String calleNumero;
    private int puntosAcumulados;
    private boolean activo = true;

    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private LocalDate fechaNacimiento;
    private String claveCct;
    private String nivelEducativo;
    private String rfc;
    private String giro;
    private Integer cantidad;

    public int getParticipanteId() { return participanteId; }
    public void setParticipanteId(int participanteId) { this.participanteId = participanteId; }
    public String getTipoParticipante() { return tipoParticipante; }
    public void setTipoParticipante(String tipoParticipante) { this.tipoParticipante = tipoParticipante; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public int getColoniaId() { return coloniaId; }
    public void setColoniaId(int coloniaId) { this.coloniaId = coloniaId; }
    public String getColonia() { return colonia; }
    public void setColonia(String colonia) { this.colonia = colonia; }
    public String getCalleNumero() { return calleNumero; }
    public void setCalleNumero(String calleNumero) { this.calleNumero = calleNumero; }
    public int getPuntosAcumulados() { return puntosAcumulados; }
    public void setPuntosAcumulados(int puntosAcumulados) { this.puntosAcumulados = puntosAcumulados; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidoPaterno() { return apellidoPaterno; }
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }
    public String getApellidoMaterno() { return apellidoMaterno; }
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getClaveCct() { return claveCct; }
    public void setClaveCct(String claveCct) { this.claveCct = claveCct; }
    public String getNivelEducativo() { return nivelEducativo; }
    public void setNivelEducativo(String nivelEducativo) { this.nivelEducativo = nivelEducativo; }
    public String getRfc() { return rfc; }
    public void setRfc(String rfc) { this.rfc = rfc; }
    public String getGiro() { return giro; }
    public void setGiro(String giro) { this.giro = giro; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    /** Nombre para mostrar según el subtipo. */
    public String getNombreMostrado() {
        if ("CIUDADANO".equals(tipoParticipante)) {
            return (nombre + " " + apellidoPaterno + (apellidoMaterno == null ? "" : " " + apellidoMaterno)).trim();
        }
        return nombre;
    }
}
