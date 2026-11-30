# AGENTS.md

Three independent Spring Boot services in one repo. There is no root POM/aggregator, README, CI, or lint/format config.

## Layout and commands

Each service is nested one level deep; run Maven from the inner directory (the outer one has no `pom.xml`):

| Service | Path | Port | Postgres DB |
| --- | --- | --- | --- |
| order | `order/order` | 8081 | `order` |
| user | `user/user` | 8082 | `user` |
| product | `product/product` | 8083 | `product` |

```bash
cd product/product
./mvnw spring-boot:run
./mvnw test
./mvnw -Dtest=ProductApplicationTests test   # single test
```

There is no root build; build and test each service separately.

## Tests require a live Postgres

All tests are bare `@SpringBootTest` `contextLoads` tests. There is no test profile and no H2 fallback (the H2 dependency is commented out in every POM), so `./mvnw test` fails with `Connection refused` unless Postgres is running and that service's database already exists.

## Local infrastructure

`docker compose up -d postgres` starts Postgres 14 on `localhost:5432` (user/password `gmojjod`/`boss`); `docker compose up -d` also starts pgAdmin on `localhost:5050`. Compose does **not** create the per-service databases; the image only creates the default `gmojjod` DB. Create the three databases once:

```bash
docker exec postgres_container createdb -U gmojjod user
docker exec postgres_container createdb -U gmojjod product
docker exec postgres_container createdb -U gmojjod order
```

Schema is managed by Hibernate `ddl-auto: update`; there are no migrations.

## Stack quirks

- Spring Boot **4.1.2** on **Java 25**. Boot 4 renamed starters: `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-h2console`. Do not "correct" these to Boot 3 names.
- Lombok is wired through explicit `annotationProcessorPaths` in each POM; keep that when touching compiler config.
- `@Entity(name = "products")` sets the entity name; JPQL must use `FROM products`, not `FROM Product`.
- `user/user/src/main/resources/application.yml` has every root key indented two spaces. Add new keys at that indentation, or they will nest under the previous key.

## Architecture

- Services do **not** call each other: no WebClient, Feign, RestTemplate, or RestClient. The order service keeps duplicate local `Product`/`User`/`Address` entities and repositories; user/product validation and stock checks are commented out, and cart prices are hardcoded to `1000`. Treat cross-service behavior as unimplemented.
- No Spring Security. `/api/cart` and `/api/orders` take the user from the `X-User-ID` header and trust it; those endpoints fail without the header.
- Product deletion is soft (`isActive = false`); `GET /api/products` returns active products only, but `/api/products/search` does not filter on `isActive`.
- API roots: `/api/users`, `/api/products` (plus `/search?keyword=`), `/api/cart`, `/api/orders`.
