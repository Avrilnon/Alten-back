### Getting started

- Requirements
    - [maven](https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html) >= v3.6.0
    - java 17+
    - postgresql 14+
  

- Used libraries
    - [Spring-Boot](https://spring.io/guides/gs/spring-boot/)
  

- Preparation for postgreSQL database
    - create role with name "postgres" and password "yourpassword"
    - create database with name "productdb" and owner "postgres"
  

- Run application with IntelliJ IDEA

```bash
mvn package
mvn clean install
```

- Verify via Swagger UI
    - http://localhost:8080/swagger-ui/index.html
  

- Run unit tests

```bash
mvn test
```
