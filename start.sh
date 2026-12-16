#!/usr/bin/env bash
# Compila y arranca los cuatro servicios en local (Redis y MySQL ya en marcha). Logs en ./logs
set -e
cd "$(dirname "$0")"
./mvnw -q -B -DskipTests package
mkdir -p logs
for service in flight-service payment-service ticket-service user-service; do
  java -jar "$service/target/$service-1.0.0.jar" > "logs/$service.log" 2>&1 &
  echo $! > "logs/$service.pid"
  echo "$service arrancando (pid $(cat "logs/$service.pid"))"
done
