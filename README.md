<p align="center">
  <img src="docs/assets/banner.svg" alt="market-backend: products and purchases over REST. A market stall with a striped awning, a hanging scale and three crates of fruit and vegetables with their prices." width="100%">
</p>

# market-backend

[![CI](https://github.com/Joako601/market-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/Joako601/market-backend/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/Joako601/market-backend)](https://github.com/Joako601/market-backend/releases)
[![License: MIT](https://img.shields.io/github/license/Joako601/market-backend)](LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/Joako601/market-backend/badge)](https://scorecard.dev/viewer/?uri=github.com/Joako601/market-backend)

market-backend is a REST API that stores the products, categories and purchases of a grocery store, for developers building a client app on top of it.

Clients work with English JSON and never see the database, whose tables are in Spanish. The [Mobile-Bear-Login](https://github.com/Joako601/Mobile-Bear-Login) Flutter app uses this API as its backend.

## Status

School project at version `0.x`. It is not ready for production: read the [limitations](#limitations) first.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/swagger-dark.png">
    <img src="docs/assets/swagger-light.png" alt="Swagger UI listing the three purchase endpoints and the five product endpoints" width="720">
  </picture>
</p>

## What it does

- **Manages products.** Lists, creates and deletes them, and filters them by category.
- **Records purchases.** Saves a purchase and its items in one transaction, and lists them by client.
- **Explains rejected data.** A reference to a missing category, client or product returns `400` with a problem body, not a `500`.
- **Documents itself.** Swagger UI shows every endpoint and lets you try it.
- **Starts with data.** One SQL script creates the schema and loads sample records.

## Quick start

You need Java 21 and PostgreSQL 14 or later.

Create the database and load the schema with sample data:

```sh
createdb -U postgres market
psql -U postgres -d market -f db/market.sql
```

Copy the config template and set your PostgreSQL password:

```sh
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
```

Start the server on port 8090:

```sh
./gradlew bootRun
```

```sh
curl http://localhost:8090/products/1
```

```json
{"active":true,"category":{"active":true,"category":"Frutas y verduras","categoryId":1},"categoryId":1,"name":"Guayaba","price":30,"productId":1,"stock":500}
```

`db/market.sql` drops and recreates every table, so you can run it again to reset the data.

## Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/products` | List all products |
| `GET` | `/products/{id}` | Get one product, or `404` |
| `GET` | `/products/category/{id}` | List products in a category, or `404` |
| `POST` | `/products` | Create a product, returns `201` |
| `DELETE` | `/products/{id}` | Delete a product, or `404` |
| `GET` | `/purchases/all` | List all purchases with their items |
| `GET` | `/purchases/client/{idClient}` | List a client's purchases, or `404` |
| `POST` | `/purchases/save` | Create a purchase with its items, returns `201` |

Request bodies, response schemas and examples are in Swagger UI at <http://localhost:8090/swagger-ui.html> while the server runs. The raw OpenAPI document is at `/v3/api-docs`.

Create a product:

```sh
curl -X POST http://localhost:8090/products \
  -H 'Content-Type: application/json' \
  -d '{"name": "Coca cola", "categoryId": 5, "price": 22, "stock": 300, "active": true}'
```

A request that references a missing category, client or product returns `400` with an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem body:

```json
{"title":"Bad Request","status":400,"detail":"Invalid data: a referenced record does not exist or a constraint was violated"}
```

## Architecture

Controllers call the domain, and the domain only knows interfaces. The persistence layer implements them, so changing the storage does not touch controllers or services.

```mermaid
flowchart LR
  client[API client] -->|JSON, port 8090| web[Controllers]
  web --> service[Services]
  service --> port[Repository interfaces]
  adapter[Repository implementations] -.->|implement| port
  adapter --> mapper[MapStruct mappers]
  adapter --> crud[Spring Data]
  crud --> db[(PostgreSQL)]
```

| Package | Responsibility |
|---|---|
| `web` | Endpoints, CORS and error responses |
| `domain` | Models, services and repository interfaces |
| `persistence` | JPA entities, mappers and database access |

[ARCHITECTURE.md](ARCHITECTURE.md) follows a request through every layer and explains the design decisions.

## Limitations

- No authentication. Anyone who can reach the port can create and delete data. Run it locally or on a trusted network.
- The server stores the `total` sent by the client. It does not compare it with the product price.
- Saving a purchase does not reduce the stock.
- CORS allows every origin (`*`) so a local Flutter or web client can call it.
- The API is at `0.x`. Endpoints can change between minor versions; the [changelog](CHANGELOG.md) lists every change.

## Tests

```sh
./gradlew test
```

The tests start the full application, so PostgreSQL must be running with the `market` database. CI runs them against a PostgreSQL 17 container.

## Documentation

- [ARCHITECTURE.md](ARCHITECTURE.md): layers, request flow and C4 diagrams.
- [CONTRIBUTING.md](.github/CONTRIBUTING.md): setup, commit format and releases.
- [CHANGELOG.md](CHANGELOG.md): changes in each version.
- Swagger UI: the full API contract, served by the app.

## Contributing and security

Bug reports and suggestions are welcome as [issues](https://github.com/Joako601/market-backend/issues). See [CONTRIBUTING.md](.github/CONTRIBUTING.md) to set up the project.

Report vulnerabilities privately, as described in [SECURITY.md](.github/SECURITY.md).

## Author

**Joaquin Uriona**, Junior Backend Developer. Author of the API, built as a school project.
[GitHub](https://github.com/Joako601) · [LinkedIn](https://www.linkedin.com/in/joaquin-uriona-3b47133ab/)

## License

[MIT](LICENSE)
