.PHONY: db stop-db kafka up down run-dev run-jwt

db:
	docker rm -f pg-fipe 2>/dev/null || true
	docker run --name pg-fipe -e POSTGRES_PASSWORD=postgres -p 5433:5432 -d postgres:16
	docker exec -it pg-fipe psql -U postgres -c "DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname='fipe') THEN CREATE USER fipe WITH PASSWORD 'fipe'; END IF; END $$;"
	docker exec -it pg-fipe psql -U postgres -c "SELECT 'CREATE DATABASE fipe OWNER fipe' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname='fipe')\gexec"

stop-db:
	docker rm -f pg-fipe 2>/dev/null || true

kafka:
	docker compose up -d kafka

up: db kafka

down:
	docker compose down
	$(MAKE) stop-db

run-dev:
	./mvnw -q -pl api-gateway -am spring-boot:run -Dspring-boot.run.profiles=dev

run-jwt:
	./mvnw -q -pl api-gateway -am spring-boot:run -Dspring-boot.run.profiles=local-jwt
