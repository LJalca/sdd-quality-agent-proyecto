package org.ups.rpescado.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.ups.rpescado.domain.model.RegistroPesoCaja;
import org.ups.rpescado.domain.model.TurnoOperativo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "registro_peso_caja")
public class RegistroPesoCajaEntity {

    @Id
    private UUID id;

    @Column(name = "descarga_id", nullable = false)
    private UUID descargaId;

    @Column(name = "numero_caja", nullable = false)
    private int numeroCaja;

    @Column(name = "peso_kg", nullable = false, precision = 8, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "fecha_registro", nullable = false)
    private Instant fechaRegistro;

    @Column(nullable = false, length = 10)
    private String turno;

    @Column(name = "operador_id", nullable = false, length = 100)
    private String operadorId;

    protected RegistroPesoCajaEntity() {
    }

    public RegistroPesoCajaEntity(RegistroPesoCaja domain) {
        this.id = domain.id();
        this.descargaId = domain.descargaId();
        this.numeroCaja = domain.numeroCaja();
        this.pesoKg = domain.pesoKg();
        this.fechaRegistro = domain.fechaRegistro();
        this.turno = domain.turno().name();
        this.operadorId = domain.operadorId();
    }

    public RegistroPesoCaja toDomain() {
        return new RegistroPesoCaja(
                id,
                descargaId,
                numeroCaja,
                pesoKg,
                fechaRegistro,
                TurnoOperativo.valueOf(turno),
                operadorId
        );
    }
}
