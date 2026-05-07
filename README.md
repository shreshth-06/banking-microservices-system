# Banking Microservices System

## Tech Stack
- Java
- Spring Boot
- Spring Cloud (Eureka, Gateway)
- PostgreSQL
- Resilience4j

## Services
- Account Service
- Transaction Service
- API Gateway
- Service Registry (Eureka)

## Architecture
Client → API Gateway → Services → Database

## Features
- Account creation
- Deposit / Withdraw
- Money transfer
- Transaction history

## How to Run

1. Start Eureka Server
2. Start Account Service
3. Start Transaction Service
4. Start API Gateway

## APIs
- POST /accounts
- POST /transactions/deposit
- POST /transactions/transfer

## Highlights
- Microservices architecture
- Service discovery (Eureka)
- API Gateway routing
