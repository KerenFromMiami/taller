#!/bin/bash
# Script de pruebas con curl (equivalente a lo que se haría en Postman)
U=http://localhost:8080/api
r(){ echo; echo ">>> $1 $2 $3"; curl -s -w "\n[HTTP %{http_code}]\n" -X "$1" "$U$2" -H "Content-Type: application/json" ${3:+-d "$3"}; }

echo "===== CRUD VEHÍCULOS ====="
r POST /vehiculos '{"matricula":"1234ABC","modelo":"Seat Ibiza","fechaMatriculacion":"2018-05-10"}'
r POST /vehiculos '{"matricula":"5678DEF","modelo":"Ford Focus","fechaMatriculacion":"2020-01-20"}'
r GET  /vehiculos
r GET  /vehiculos/1
r PUT  /vehiculos/1 '{"matricula":"1234ABC","modelo":"Seat Ibiza FR","fechaMatriculacion":"2018-05-10"}'
echo "===== 404 ====="
r GET  /vehiculos/99
r PUT  /vehiculos/99 '{"matricula":"X","modelo":"X"}'
r DELETE /vehiculos/99
r GET  /averias/99
echo "===== AVERÍAS ====="
r POST /averias '{"descripcion":"Ruido en los frenos","estado":"PENDIENTE","vehiculo":{"id":1}}'
r POST /averias '{"descripcion":"Cambio de aceite","vehiculo":{"id":1}}'
r POST /averias '{"descripcion":"Sin vehiculo"}'
r POST /averias '{"descripcion":"Vehiculo inexistente","vehiculo":{"id":99}}'
r GET  /vehiculos/1/averias
r GET  /vehiculos/99/averias
sleep 1
r PUT  /averias/2 '{"descripcion":"Cambio de aceite y filtro","estado":"EN_REPARACION"}'
r GET  /averias
echo "===== BORRADO 409 ====="
r DELETE /vehiculos/1
r GET  /vehiculos/1/averias
echo "===== BORRADO 204 ====="
r PUT  /averias/1 '{"descripcion":"Ruido en los frenos","estado":"TERMINADO"}'
r PUT  /averias/2 '{"descripcion":"Cambio de aceite y filtro","estado":"TERMINADO"}'
r DELETE /vehiculos/1
r GET  /vehiculos/1
r GET  /averias
echo "===== BORRAR AVERÍA ====="
r POST /averias '{"descripcion":"Luz fundida","vehiculo":{"id":2}}'
r DELETE /averias/3
r GET  /vehiculos/2/averias
r DELETE /averias/3
