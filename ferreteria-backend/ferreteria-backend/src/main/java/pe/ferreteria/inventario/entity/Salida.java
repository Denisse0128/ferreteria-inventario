package pe.ferreteria.inventario.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "movimiento_salida")
@DiscriminatorValue("SALIDA")
@PrimaryKeyJoinColumn(name = "id_movimiento")
public class Salida extends Movimiento {

    @Column(nullable = false, length = 100)
    private String motivo;

    @Column(length = 120)
    private String destino;

    @Override
    public String getTipo() { return "SALIDA"; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
}
