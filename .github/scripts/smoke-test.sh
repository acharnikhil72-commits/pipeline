#!/usr/bin/env bash
# End-to-end check: create, search, book and delete an event through the running stack.
set -euo pipefail

retry() { for _ in $(seq 60); do if eval "$1" >/dev/null 2>&1; then return 0; fi; sleep 5; done; echo "FAILED: $2"; return 1; }

retry 'curl -sf localhost:8080/events' "event-service up"
retry 'curl -sf localhost:8081/v1/search' "search-service up"

id=$(curl -sf -X POST localhost:8080/events -H 'Content-Type: application/json' \
  -d '{"name":"Music Night","description":"Live set","venue":"Arena","location":"Bengaluru","eventDate":"2027-01-15","artistId":"a1","seats":{"A1":true,"A2":false,"A3":true}}' | jq -r .id)
echo "created $id"

retry "curl -sf localhost:9200/events/_doc/$id | jq -e '._source.seats == [\"A1\",\"A3\"] and ._source.artistId == \"a1\"'" "create reaches Elasticsearch"
retry "curl -sf 'localhost:8081/v1/search?q=music&location=bengaluru' | jq -e '.eventIds | index(\"$id\")'" "search finds it"

curl -sf -X PUT localhost:8080/events/$id -H 'Content-Type: application/json' \
  -d '{"name":"Jazz Night","description":"Live set","venue":"Arena","location":"Bengaluru","eventDate":"2027-01-15","artistId":"a1","seats":{"A1":false,"A3":true}}' >/dev/null
retry "curl -sf localhost:9200/events/_doc/$id | jq -e '._source.name == \"Jazz Night\" and ._source.seats == [\"A3\"]'" "update reaches Elasticsearch"

retry "curl -sf 'localhost:8082/booking?eventId=$id&requestedSeats=A3' | jq -e '.reservedSeats == [\"A3\"]'" "booking"
retry "curl -sf localhost:8088/events/$id" "gateway route to event-service"
retry "curl -sf 'localhost:8088/v1/search?q=jazz'" "gateway route to search-service"
retry "curl -sf 'localhost:8088/booking?eventId=$id&requestedSeats=A3'" "gateway route to booking-service"

curl -sf -X DELETE localhost:8080/events/$id >/dev/null
retry "test \$(curl -s -o /dev/null -w '%{http_code}' localhost:9200/events/_doc/$id) = 404" "delete reaches Elasticsearch"
echo "ALL CHECKS PASSED"
