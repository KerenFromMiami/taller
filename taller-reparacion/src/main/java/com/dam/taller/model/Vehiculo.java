package com.dam.taller.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String matricula;
    private String modelo;
    private LocalDate fechaMatriculacion;

    // Lado "uno" de la relación. mappedBy indica que el dueño de la relación
    // (el que tiene la clave ajena) es el atributo "vehiculo" de Averia.
    // CascadeType.ALL  -> las operaciones sobre el vehículo (guardar, borrar...) se propagan a sus averías.
    // orphanRemoval    -> si una avería se quita de la lista, se borra de la BD.
    // @JsonIgnore      -> evita la recursividad infinita al convertir a JSON
    //                     (las averías se consultan en GET /api/vehiculos/{id}/averias).
    @OneToMany(mappedBy = "vehiculo", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Averia> averias = new ArrayList<>();

    // Métodos para mantener sincronizados los dos lados de la relación
    public void addAveria(Averia averia) {
        averias.add(averia);
        averia.setVehiculo(this);
    }

    public void removeAveria(Averia averia) {
        averias.remove(averia);
    }
}
