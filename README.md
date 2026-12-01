# xbank-ms-auth

XBank authentication service. Wraps Keycloak: register, login, refresh, logout, me.

## Requirements

- Java 25 (the Gradle wrapper downloads everything else)
- Docker, for the dev and prod containers and the Docker tests
- The shared Docker network, on every machine that runs the containers:

```
docker network create xbank_network
```

## Ports

| Environment | How it runs | Host port |
|---|---|---|
| local | from the IDE or `./gradlew bootRun` | 9001 |
| dev | Docker, profile `dev` | 9101 |
| prod | Docker, profile `prod` | 9201 |

Inside Docker both containers listen on 9001. Health: `GET /actuator/health`.

## Run

Local:

```
./gradlew bootRun
```

Dev:

```
docker compose -f docker-compose.dev.yml up -d --build --wait
docker compose -f docker-compose.dev.yml down
```

Prod:

```
docker compose up -d --build --wait
docker compose down
```

## Tests

```
./gradlew build        # unit and integration tests, no Docker needed
./gradlew dockerTest   # starts both compose files and tests the containers
```

`dockerTest` needs Docker, the `xbank_network` network, and free host ports 9101 and 9201 (stop the dev/prod containers first).
