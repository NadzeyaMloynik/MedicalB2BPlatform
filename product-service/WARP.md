# WARP.md

This file provides guidance to WARP (warp.dev) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.7 microservice for managing products and categories, built with Java 21. It uses PostgreSQL for persistence, Liquibase for schema migrations, and includes Redis support for caching (configured but not actively used in code).

**Base URL**: `http://localhost:8082/api/product-service`

## Build & Run Commands

### Build
```bash
# Clean and package
mvn clean package

# Skip tests
mvn clean package -DskipTests

# Compile only
mvn compile
```

### Run
```bash
# Run the application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev
```

### Testing
No test files currently exist in the project. When adding tests:
- Place them in `src/test/java/com/uni/product_service/`
- Run with: `mvn test`
- Run specific test: `mvn test -Dtest=YourTestClass`

## Database Setup

The application requires PostgreSQL. Configure via environment variables or `application.yml`:
- **DB_HOST**: Database host (default: `localhost`)
- **DB_USERNAME**: Database username (default: `postgres`)
- **DB_PASSWORD**: Database password (default: `1233`)

Database: `product-service-db` on port `5432`

Liquibase migrations are in `src/main/resources/db/changelog/changeset/`:
1. `001_create_category_table.yml`
2. `002_create_product_table.yml`
3. `003_create_images_table.yml`

## Architecture

### Layered Architecture
The codebase follows a standard Spring Boot layered architecture:

```
Controllers → Services → Repositories → Database
     ↓           ↓
   DTOs      Mappers (MapStruct)
```

### Core Domain Models
- **Category**: Product categories with hierarchical support, has active/inactive status
- **Product**: Products belong to categories, have pricing, images, and company association
- **Image**: Product images stored as URLs, multiple images per product

### Key Business Logic

**Price Calculation**: Products have `netPrice` and calculated `price` with 7% markup:
```java
price = netPrice + (netPrice × 0.07)
```
This is handled automatically in `ProductService.createProduct()` and `ProductService.updateProduct()`.

**Category Status Cascading**: When a category's status changes, ALL products in that category automatically inherit the same status (see `CategoryService.changeCategoryStatus()`).

### Technology Stack

**Core**: Spring Boot 3.5.7, Java 21, Maven

**Data**: 
- Spring Data JPA with Specifications for dynamic querying
- PostgreSQL (runtime dependency)
- Liquibase for migrations
- Redis + Spring Cache (configured, not implemented)

**Mapping**: MapStruct 1.5.5.Final for DTO ↔ Entity conversion

**Validation**: Jakarta Validation (Bean Validation)

**HTTP Client**: Spring Cloud OpenFeign (dependency present, no clients implemented)

**Testing**: Spring Boot Test, WireMock (dependency present, no tests implemented)

**Other**: Lombok, JWT libraries (jjwt - not actively used, Spring Security is commented out)

## Package Structure

```
com.uni.product_service/
├── controllers/          # REST endpoints
│   ├── CategoryController
│   └── ProductController
├── services/            # Business logic
│   ├── CategoryService
│   ├── ProductService
│   └── ImageService
├── repositories/        # JPA repositories
├── models/             # JPA entities
├── dtos/               # Data Transfer Objects
│   ├── create/         # DTOs for creating resources
│   ├── update/         # DTOs for updating resources
│   └── out/            # DTOs for responses
├── mappers/            # MapStruct mappers
├── specifications/     # JPA Specifications for queries
└── exceptions/         # Custom exceptions and handlers
    ├── categories/
    ├── products/
    └── handlers/       # GlobalExceptionHandler
```

## Development Guidelines

### Adding New Entities
1. Create entity in `models/`
2. Create repository in `repositories/`
3. Create DTOs in `dtos/create/`, `dtos/update/`, `dtos/out/`
4. Create MapStruct mapper in `mappers/`
5. Create service in `services/`
6. Create controller in `controllers/`
7. Add Liquibase changeset in `db/changelog/changeset/`
8. Update `db.changelog-master.yml` to include new changeset

### Using Specifications
This project uses Spring Data JPA Specifications for dynamic, composable queries. See `ProductSpecifications` and `CategorySpecifications` for examples. Each filter is a separate specification that returns `null` if the parameter is not provided, allowing flexible query building:

```java
Specification<Product> spec = Specification.allOf(
    ProductSpecifications.hasIds(ids),
    ProductSpecifications.hasName(name),
    ProductSpecifications.isAvailable(availability)
);
```

### MapStruct Configuration
MapStruct annotation processor is configured in `pom.xml` to run AFTER Lombok (order matters). Both are annotation processors in the maven-compiler-plugin configuration.

### Pagination
All list endpoints use Spring Data pagination with default values:
- Default page: `0`
- Default size: `10`
- Default sort: `id DESC`

### Exception Handling
All exceptions are handled globally by `GlobalExceptionHandler`. Custom exceptions:
- `NoSuchProductException`
- `NoSuchCategoryException`
- `CategoryNameAlreadyInUseException`

## API Endpoints

### Products (`/api/product-service/products`)
- `GET /` - List products with filtering (ids, companyId, categoryId, name, availability, minPrice, maxPrice)
- `GET /{id}` - Get single product
- `POST /` - Create product
- `PUT /{id}` - Update product
- `PATCH /{id}?status={boolean}` - Change product active status

### Categories (`/api/product-service/categories`)
- `GET /` - List categories with filtering (ids, name, availability)
- `GET /{id}` - Get single category
- `POST /` - Create category
- `PUT /{id}` - Update category
- `PATCH /{id}?status={boolean}` - Change category status (cascades to products)

## Notes

- Spring Security dependencies are commented out in `pom.xml`
- Redis/Cache dependencies are included but caching is not implemented in code
- No Feign clients are currently implemented despite dependency being present
- JWT dependencies are present but not configured or used
- No tests exist yet; testing infrastructure is set up but not utilized
