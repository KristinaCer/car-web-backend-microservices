# Back-end System for a Car Website

## Introduction

Back-end system for a car website is a project, based on microservices architecture.

## Architecture

Vehicles API was implemented using Java and Spring Boot, and it communicates with separate location and pricing microservices, registered to Eureka discovery server.

## Features

- REST API exploring the main HTTP verbs and features
- Hateoas
- Custom API Error handling using ControllerAdvice
- Swagger API docs
- HTTP WebClient
- Automatic model mapping
- H2 in-memory datbase

## Running with Docker

Requires JDK 11, Maven and Docker.

```
for s in discovery-server pricing-service boogle-maps vehicles-api; do mvn -f $s/pom.xml package; done
docker compose up --build --wait
scripts/smoke-test.sh
```

Vehicles API: http://localhost:8080/swagger-ui.html, Eureka: http://localhost:8761

## Pipeline

`.github/workflows/pipeline.yml` tests every branch and pull request, and fails if any test class
did not run. When a pull request is merged to `main`, it publishes the images to
GitHub Container Registry, tags them `test`, and tags the same images `production` once approved. The approval comes
from the required reviewers on the `production` environment in the repository settings.

The project was implemented as an Udacity Java Web Developer program's assignment.
