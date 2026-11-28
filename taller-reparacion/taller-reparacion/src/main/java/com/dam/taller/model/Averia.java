package com.dam.taller.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Averia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descripcion;

    // Se guarda como texto ('PENDIENTE', ...) y no como número
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReparacion estado;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaUltimaActualizacion;

    // Lado "muchos" y dueño de la relación (crea la columna vehiculo_id).
    // optional = false y nullable = false -> no se puede guardar una avería sin vehículo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    // Se ejecuta automáticamente justo antes del INSERT
    @PrePersist
    public void antesDeInsertar() {
        fechaCreacion = LocalDateTime.now();
        fechaUltimaActualizacion = fechaCreacion;
        if (estado == null) {
            estado = EstadoReparacion.PENDIENTE;   // valor por defecto
        }
    }

    // Se ejecuta automáticamente justo antes de cada UPDATE
    @PreUpdate
    public void antesDeActualizar() {
        fechaUltimaActualizacion = LocalDateTime.now();
    }
}
