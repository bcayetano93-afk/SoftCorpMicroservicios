#!/usr/bin/env bash
# =============================================================================
# Levanta SoftCorp en modo local (sin Docker Compose): 3 bases de datos en contenedores
# + 6 microservicios con "java -jar", en el orden correcto y esperando a que cada uno arranque.
#
# Uso (desde la raíz del proyecto):
#   ./scripts/levantar-local.sh            # compila los .jar y levanta todo
#   ./scripts/levantar-local.sh --sin-build  # usa los .jar ya compilados
#   ./scripts/detener-local.sh             # apaga los microservicios
#
# Por qué "java -jar" y no "mvn spring-boot:run": cada "mvn spring-boot:run" deja además un
# proceso de Maven de ~300 MB; con 6 microservicios eso son ~1.7 GB de memoria desperdiciada.
# =============================================================================
set -e
cd "$(dirname "$0")/.."
LOGS=logs
mkdir -p "$LOGS"

# 1. Bases de datos (una por microservicio, cada una con un motor distinto)
echo "▶ Bases de datos: pg-acceso (PostgreSQL), mysql-incidencias (MySQL), mariadb-soporte (MariaDB)"
docker start pg-acceso mysql-incidencias mariadb-soporte > /dev/null

# 2. Compilar los .jar (se omite con --sin-build)
if [ "$1" != "--sin-build" ]; then
  echo "▶ Compilando los 6 microservicios (mvn clean package)..."
  mvn -q clean package -DskipTests
fi

# Arranca un microservicio y espera a que Spring Boot diga "Started ..."
# $1 = módulo, $2 = memoria máxima de la JVM
levantar() {
  nohup java -Xms64m -Xmx"$2" -XX:TieredStopAtLevel=1 -jar "$1/target/$1-1.0.0.jar" > "$LOGS/$1.log" 2>&1 &
  until grep -qE "Started .* in|APPLICATION FAILED" "$LOGS/$1.log"; do sleep 2; done
  if grep -q "APPLICATION FAILED" "$LOGS/$1.log"; then
    echo "✘ $1 FALLÓ (ver $LOGS/$1.log)"; exit 1
  fi
  echo "▶ $1 arrancó $(grep -oE 'in [0-9.]+ seconds' "$LOGS/$1.log" | head -1)"
}

# 3. Infraestructura, en orden: Config (todos le piden su configuración) → Eureka (todos se registran) → Gateway
levantar softcorp-config 192m
levantar softcorp-eureka 192m
levantar softcorp-gateway 256m

# 4. Microservicios de negocio (pueden arrancar a la vez: ya existen Config y Eureka).
#    Se espera solo a estos 3 arranques ($!): un "wait" sin PIDs esperaría también a los procesos
#    java de la infraestructura (hijos de este script), que nunca terminan.
levantar ms-acceso 256m & P1=$!
levantar ms-incidencias 256m & P2=$!
levantar ms-soporte 256m & P3=$!
wait $P1 $P2 $P3

echo ""
echo "✔ Listo. Espera ~30 s a que el Gateway vea a los 3 microservicios en Eureka."
echo "  Gateway (API):  http://localhost:8080/api"
echo "  Eureka (panel): http://localhost:8761"
echo "  Logs:           $LOGS/*.log"
