package com.dam.taller.controller;

import com.dam.taller.model.Averia;
import com.dam.taller.model.EstadoReparacion;
import com.dam.taller.model.Vehiculo;
import com.dam.taller.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoRepository vehiculoRepository;

    public VehiculoController(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    // GET /api/vehiculos -> 200
    @GetMapping
    public ResponseEntity<List<Vehiculo>> listar() {
        return ResponseEntity.ok(vehiculoRepository.findAll());
    }

    // GET /api/vehiculos/{id} -> 200 / 404
    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> obtener(@PathVariable Long id) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(vehiculo.get());
    }

    // POST /api/vehiculos -> 201
    @PostMapping
    public ResponseEntity<Vehiculo> crear(@RequestBody Vehiculo vehiculo) {
        vehiculo.setId(null); // por si envían un id, siempre se crea uno nuevo
        Vehiculo guardado = vehiculoRepository.save(vehiculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // PUT /api/vehiculos/{id} -> 200 / 404 (solo matricula, modelo y fechaMatriculacion)
    @PutMapping("/{id}")
    public ResponseEntity<Vehiculo> modificar(@PathVariable Long id, @RequestBody Vehiculo datos) {
        Optional<Vehiculo> optional = vehiculoRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Vehiculo vehiculo = optional.get();
        vehiculo.setMatricula(datos.getMatricula());
        vehiculo.setModelo(datos.getModelo());
        vehiculo.setFechaMatriculacion(datos.getFechaMatriculacion());
        return ResponseEntity.ok(vehiculoRepository.save(vehiculo));
    }

    // DELETE /api/vehiculos/{id} -> 204 / 404 / 409
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        Optional<Vehiculo> optional = vehiculoRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Vehiculo vehiculo = optional.get();

        // Comprobación ANTES de borrar: si alguna avería no está terminada -> 409
        for (Averia averia : vehiculo.getAverias()) {
            if (averia.getEstado() != EstadoReparacion.TERMINADO) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
        }

        // Todas terminadas (o ninguna): gracias a CascadeType.ALL se borran también sus averías
        vehiculoRepository.delete(vehiculo);
        return ResponseEntity.noContent().build();
    }

    // GET /api/vehiculos/{id}/averias -> 200 / 404
    @GetMapping("/{id}/averias")
    public ResponseEntity<List<Averia>> listarAverias(@PathVariable Long id) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(vehiculo.get().getAverias());
    }
}
