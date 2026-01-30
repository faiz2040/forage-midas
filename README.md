# Midas
Project repo for the JPMC Advanced Software Engineering Forage program

📖 Overview
This repository contains the Midas Core service, a high-volume financial transaction processing system built during the JPMorgan Chase & Co. Software Engineering Job Simulation on Forage.

Midas Core is designed to receive, validate, and record financial transactions at scale using a decoupled, microservice architecture. It demonstrates the use of message queues (Kafka), relational databases (H2), and REST APIs to handle complex financial workflows.

🚀 Tech Stack
Java 17: Core programming language.
Spring Boot 3.2.5: Dependency injection and application framework.
Apache Kafka: Message broker for asynchronous transaction processing.
Spring Data JPA: For ORM and database interactions.
H2 Database: In-memory SQL database for rapid testing.
Maven: Build automation tool.
Jackson: For JSON serialization and deserialization.

💡 What I Built & Implemented
I completed this project through 5 distinct tasks, implementing the following features:

1. Environment & Project Setup
   Configured a Maven-based Java 17 development environment in IntelliJ IDEA.
   Integrated critical Spring Boot dependencies (spring-boot-starter-web, spring-kafka, spring-boot-starter-data-jpa).
   Set up automated testing using Maven.

2. Asynchronous Messaging (Kafka)
   Created TransactionListener.java: Implemented a Kafka consumer to listen to the trader-updates topic.
   Wrote logic to deserialize incoming JSON payloads into Transaction domain objects using ObjectMapper.
   Handled asynchronous message consumption to process transactions as they arrive.

3. Database Design & Business Logic
   Created UserRecord.java & TransactionRecord.java: Designed JPA entities to model relational data.
   Implemented @ManyToOne relationships to link senders and recipients to their transactions.
   Implemented Business Rules: Added validation logic to ensure senders have sufficient funds before processing.
   Integrated UserRecordRepository and TransactionRecordRepository for database operations.

4. External Microservice Integration
   Integrated External API: Used RestTemplate to POST transaction data to an external Incentive API.
   Dynamic Balance Updates: Wrote logic to apply incentive bonuses to recipients without deducting them from senders.

5. RESTful API Development
   Created BalanceController.java: Built a REST Controller to expose user account data.
   Implemented a GET /balance endpoint that accepts a userId and returns the current balance as JSON.
   Configured the application to run on port 33400 alongside the Kafka listener.


Prerequisites:
1)Java 17.
2)Maven.
3)Kafka (or run the provided embedded/test containers).

This project was completed as part of the JPMorgan Chase & Co. Software Engineering Virtual Experience on Forage.

Original Repository: vagabond-systems/forage-midas
