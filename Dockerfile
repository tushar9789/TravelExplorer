# Step 1: Build the WAR package using Maven & Temurin JDK 17
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# Copy source code and build WAR
COPY src ./src
RUN mvn clean package -DskipTests

# Step 2: Run Tomcat 10.1
FROM tomcat:10.1-jdk17-temurin

WORKDIR /usr/local/tomcat

# Remove default Tomcat sample webapps
RUN rm -rf webapps/*

# Copy generated WAR as ROOT.war so it serves at /
COPY --from=build /app/target/*.war webapps/ROOT.war

# Default port
EXPOSE 8080

# Support dynamic $PORT provided by cloud hosts (Render, Railway, Fly.io)
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" conf/server.xml && catalina.sh run"]