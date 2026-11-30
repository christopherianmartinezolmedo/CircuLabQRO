package mx.circulab.modelo;

import java.math.BigDecimal;

public class DetalleEntrega {
    private int materialId;
    private String material;
    private BigDecimal pesoKg;

    public DetalleEntrega() { }

    public DetalleEntrega(int materialId, String material, BigDecimal pesoKg) {
        this.materialId = materialId;
        this.material = material;
        this.pesoKg = pesoKg;
    }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
}
