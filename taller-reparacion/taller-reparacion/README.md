# Taller de reparación – Spring Boot + JPA + MySQL/MariaDB

API REST para gestionar **vehículos** y sus **averías** (relación bidireccional uno a muchos).

## Puesta en marcha
1. Arrancar MySQL o MariaDB (XAMPP vale). La base de datos `taller_reparacion` **se crea sola** (`createDatabaseIfNotExist=true`).
2. Revisar usuario, contraseña y URL en `src/main/resources/application.properties`
   (MariaDB → `jdbc:mariadb://...`, MySQL → `jdbc:mysql://...`).
3. Abrir en IntelliJ y ejecutar `TallerReparacionApplication` (o `mvn spring-boot:run`).
4. Importar `Taller-Reparacion.postman_collection.json` en Postman y lanzar las peticiones en orden.

Requisitos: JDK 17 o superior y el plugin de Lombok activado en IntelliJ (*Enable annotation processing*).

## Estructura
```
src/main/java/com/dam/taller
├── TallerReparacionApplication.java
├── model
│   ├── EstadoReparacion.java   (enum PENDIENTE, EN_REPARACION, TERMINADO)
│   ├── Vehiculo.java           (@OneToMany, lado inverso)
│   └── Averia.java             (@ManyToOne, lado propietario + fechas automáticas)
├── repository
│   ├── VehiculoRepository.java (extends JpaRepository)
│   └── AveriaRepository.java
└── controller
    ├── VehiculoController.java (/api/vehiculos)
    └── AveriaController.java   (/api/averias)
```

## Endpoints
| Método | Ruta | Respuesta |
|---|---|---|
| GET | /api/vehiculos | 200 |
| GET | /api/vehiculos/{id} | 200, 404 |
| POST | /api/vehiculos | 201 |
| PUT | /api/vehiculos/{id} | 200, 404 |
| DELETE | /api/vehiculos/{id} | 204, 404, 409 |
| GET | /api/vehiculos/{id}/averias | 200, 404 |
| GET | /api/averias | 200 |
| GET | /api/averias/{id} | 200, 404 |
| POST | /api/averias | 201, 400, 404 |
| PUT | /api/averias/{id} | 200, 404 |
| DELETE | /api/averias/{id} | 204, 404 |

## Decisiones clave (para explicar en el vídeo)
- **CascadeType.ALL + orphanRemoval = true** en `Vehiculo.averias`: una avería no tiene sentido sin su vehículo
  (es una composición). Al borrar el vehículo se borran sus averías, y si una avería se quita de la lista, también se borra.
  La cascada solo se pone en el lado `@OneToMany`: nunca en `@ManyToOne`, porque borrar una avería borraría su vehículo.
- **Avería obligatoria con vehículo**: `@ManyToOne(optional = false)` + `@JoinColumn(nullable = false)` → `vehiculo_id NOT NULL`.
- **Enum como texto**: `@Enumerated(EnumType.STRING)`. Sin esto JPA guarda la posición (0, 1, 2).
- **Fechas automáticas**: `@PrePersist` (crea las dos fechas y pone PENDIENTE si no viene estado) y
  `@PreUpdate` (actualiza `fechaUltimaActualizacion`). `updatable = false` impide que `fechaCreacion` cambie.
- **Recursividad JSON**: `@JsonIgnore` en `Vehiculo.averias`. Las averías de un vehículo se consultan en
  `/api/vehiculos/{id}/averias`, y cada avería muestra su vehículo sin bucles.
- **Sincronización**: `vehiculo.addAveria(a)` al crear y `vehiculo.removeAveria(a)` al borrar.
- **Regla de borrado**: antes de borrar se recorren las averías; si alguna no está TERMINADO → 409 y no se borra nada.
