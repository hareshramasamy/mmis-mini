#!/bin/bash

# Unset PostgreSQL environment variables that override H2 configuration
unset SPRING_DATASOURCE_URL
unset SPRING_DATASOURCE_USERNAME
unset SPRING_DATASOURCE_PASSWORD

# Start Spring Boot application
mvn spring-boot:run
