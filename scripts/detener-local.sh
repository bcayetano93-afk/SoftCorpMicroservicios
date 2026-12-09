#!/usr/bin/env bash
# Apaga los 6 microservicios levantados con levantar-local.sh (las bases de datos siguen encendidas).
# Para apagar también las bases de datos:  docker stop pg-acceso mysql-incidencias mariadb-soporte
pkill -f "softcorp-config-1.0.0.jar|softcorp-eureka-1.0.0.jar|softcorp-gateway-1.0.0.jar|ms-acceso-1.0.0.jar|ms-incidencias-1.0.0.jar|ms-soporte-1.0.0.jar" \
  && echo "✔ Microservicios detenidos" || echo "No había microservicios corriendo"
