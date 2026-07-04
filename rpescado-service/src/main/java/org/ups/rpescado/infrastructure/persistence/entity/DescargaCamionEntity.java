package org.ups.rpescado.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.TurnoOperativo;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "descarga_camion")
public class DescargaCamionEntity {

    @Id
    private UUID id;

    @Column(name = "identificador_camion", nullable = false, length = 50)
    private String identificadorCamion;

    @Column(name = "fecha_inicio", nullable = false)
    private Instant fechaInicio;

    @Column(nullable = false, length = 10)
    private String turno;

    @Column(nullable = false, length = 15)
    private String estado;

    @Column(name = "operador_inicio", nullable = false, length = 100)
    private String operadorInicio;

    protected DescargaCamionEntity() {
    }

    public DescargaCamionEntity(DescargaCamion domain) {
        this.id = domain.id();
        this.identificadorCamion = domain.identificadorCamion();
        this.fechaInicio = domain.fechaInicio();
        this.turno = domain.turno().name();
        this.estado = domain.estado().name();
        this.operadorInicio = domain.operadorInicio();
    }

    public DescargaCamion toDomain() {
        return new DescargaCamion(
                id,
                identificadorCamion,
                fechaInicio,
                TurnoOperativo.valueOf(turno),
                EstadoDescarga.valueOf(estado),
                operadorInicio
        );
    }

    public void apply(DescargaCamion domain) {
        this.identificadorCamion = domain.identificadorCamion();
        this.fechaInicio = domain.fechaInicio();
        this.turno = domain.turno().name();
        this.estado = domain.estado().name();
        this.operadorInicio = domain.operadorInicio();
    }
}
