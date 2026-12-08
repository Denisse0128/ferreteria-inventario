package pe.ferreteria.inventario.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "movimiento_entrada")
@DiscriminatorValue("ENTRADA")
@PrimaryKeyJoinColumn(name = "id_movimiento")
public class Entrada extends Movimiento {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_proveedor", nullable = false)
    private Proveedor proveedor;

    @Column(name = "numero_guia", length = 40)
    private String numeroGuia;

    @Override
    public String getTipo() { return "ENTRADA"; }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }
    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }
}
