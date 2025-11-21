# Delivery Service Automation Tests

## Project Description
Automated testing project for delivery service web application using Playwright and Java. Includes UI and API tests with Allure reporting. The project also includes API mocking capabilities using WireMock for isolated testing.

## Technology Stack
- **Java 17** - main programming language
- **Playwright** - browser automation framework
- **JUnit 5** - testing framework
- **Allure** - test reporting
- **Gradle** - build system
- **Dotenv** - environment configuration
- **WireMock** - API mocking and service virtualization
- **REST Assured** - API testing library

## Prerequisites
- Java 17 or higher
- Node.js (for Playwright)
- Gradle

## Quick Start

### 1. Clone repository
```bash
git clone <repository-url>
cd Patterns_API_Project

cp .env.example .env
# Edit .env file with your configuration

# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "ru.netology.delivery.test.WireMockTests"

# Run tests with Allure report
./gradlew test allureServe