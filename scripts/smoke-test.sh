#!/usr/bin/env bash
# Checks that the running services work together. Creates one car and deletes it again.
# Needs VEHICLES_API_PASSWORD. Usage: scripts/smoke-test.sh [vehicles-api URL] [Eureka URL]
set -euo pipefail

api="${1:-http://localhost:8080}"
eureka="${2:-http://localhost:8761}"
login="admin:${VEHICLES_API_PASSWORD:?Set VEHICLES_API_PASSWORD}"
fail() { echo "FAILED: $*" >&2; exit 1; }

car='{"condition":"USED","details":{"body":"sedan","model":"Impala","manufacturer":{"code":101,"name":"Chevrolet"},"numberOfDoors":4,"fuelType":"Gasoline","engine":"3.6L V6","mileage":32280,"modelYear":2018,"productionYear":2018,"externalColor":"white"},"location":{"lat":40.73061,"lon":-73.935242}}'

status=$(curl -s -o /dev/null -w '%{http_code}' -H 'Content-Type: application/json' -d "$car" "$api/cars")
[ "$status" = 401 ] || fail "creating a car without a login returned $status instead of 401"
echo "OK: changes need a login"

id=$(curl -fsS -u "$login" -H 'Content-Type: application/json' -d "$car" "$api/cars" | jq -er .id) || fail "could not create a car"
trap 'curl -fsS -u "$login" -X DELETE "$api/cars/$id" >/dev/null || true' EXIT

found=$(curl -fsS "$api/cars/$id")
jq -e '.price | startswith("USD ")' <<<"$found" >/dev/null || fail "no price from pricing-service: $found"
jq -e '.location.address != null' <<<"$found" >/dev/null || fail "no address from boogle-maps: $found"
echo "OK: car has a price and an address"

for app in PRICING-SERVICE BOOGLE-MAPS VEHICLES-API; do
  for attempt in $(seq 30); do
    curl -fsS "$eureka/eureka/apps/$app" >/dev/null 2>&1 && break
    [ "$attempt" -lt 30 ] || fail "$app is not registered with Eureka"
    sleep 1
  done
  echo "OK: $app is registered with Eureka"
done
