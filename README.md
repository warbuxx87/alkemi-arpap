# ARPAP — Portfolio Analytics & Reporting

> Java/Spring Boot tool that collects crypto, equity, bond and real-estate market data and generates portfolio and delta reports. MongoDB.

<p>
<img src="https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java" />
<img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot" />
<img src="https://img.shields.io/badge/MongoDB-47A248?style=flat-square&logo=mongodb&logoColor=white" alt="MongoDB" />
</p>

A reporting pipeline for Arkana's portfolio. It collects prices from several APIs (including Yahoo Finance for real estate and bond markets), archives them to MongoDB, and produces formatted balance and **delta reports** between any two dates.

## How it works

- `java/ARPAP_Collector` collects data, with retries and error reporting.
- `java/ARPAP` handles report generation, including multi-source delta reports and balance totals.
- `java/SpringBootCRUD` is the persistence layer.

## Stack

Java, Spring Boot, MongoDB

## Running locally

```bash
cd java/ARPAP && mvn spring-boot:run
```

## Credits

Built at Alkemi / Arkana by Elliott Brown (2022).

---
<sub>Part of <a href="https://github.com/warbuxx87">Ryan Breen's</a> work · <a href="https://www.linkedin.com/in/breen-ryan/">LinkedIn</a></sub>
