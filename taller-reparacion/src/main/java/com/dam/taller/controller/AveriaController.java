package com.dam.taller.controller;

import com.dam.taller.model.Averia;
import com.dam.taller.model.Vehiculo;
import com.dam.taller.repository.AveriaRepository;
import com.dam.taller.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/averias")
public class AveriaController {

    private final AveriaRepository averiaRepository;
    private final VehiculoRepository vehiculoRepository;

    public AveriaController(AveriaRepository averiaRepository, VehiculoRepository vehiculoRepository) {
        this.averiaRepository = averiaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    // GET /api/averias -> 200
    @GetMapping
    public ResponseEntity<List<Averia>> listar() {
        return ResponseEntity.ok(averiaRepository.findAll());
    }

    // GET /api/averias/{id} -> 200 / 404
    @GetMapping("/{id}")
    public ResponseEntity<Averia> obtener(@PathVariable Long id) {
        Optional<Averia> averia = averiaRepository.findById(id);
        if (averia.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(averia.get());
    }

    // POST /api/averias -> 201 / 400 / 404
    @PostMapping
    public ResponseEntity<Averia> crear(@RequestBody Averia averia) {
        // 400 si no se indica el vehículo
        if (averia.getVehiculo() == null || averia.getVehiculo().getId() == null) {
            return ResponseEntity.badRequest().build();
        }
        // 404 si el vehículo no existe
        Optional<Vehiculo> optional = vehiculoRepository.findById(averia.getVehiculo().getId());
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Vehiculo vehiculo = optional.get();

        averia.setId(null);
        vehiculo.addAveria(averia); // sincroniza los dos lados: lista del vehículo + vehiculo de la avería
        Averia guardada = averiaRepository.save(averia);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    // PUT /api/averias/{id} -> 200 / 404 (solo descripcion y estado)
    @PutMapping("/{id}")
    public ResponseEntity<Averia> modificar(@PathVariable Long id, @RequestBody Averia datos) {
        Optional<Averia> optional = averiaRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Averia averia = optional.get();
        averia.setDescripcion(datos.getDescripcion());
        if (datos.getEstado() != null) {
            averia.setEstado(datos.getEstado());
        }
        return ResponseEntity.ok(averiaRepository.save(averia));
    }

    // DELETE /api/averias/{id} -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        Optional<Averia> optional = averiaRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Averia averia = optional.get();
        averia.getVehiculo().removeAveria(averia); // la quitamos también de la lista del vehículo
        averiaRepository.delete(averia);
        return ResponseEntity.noContent().build();
    }
}
