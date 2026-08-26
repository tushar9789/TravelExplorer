# ================================
# Stage 1: Build WAR using Maven
# ================================
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy Maven configuration first
COPY pom.xml .

# Download dependencies
RUN mvn dependency:go-offline -B || true

# Copy source code
COPY src ./src

# Build WAR file
RUN mvn clean package -DskipTests


# ================================
# Stage 2: Run application on Tomcat
# ================================
FROM tomcat:10.1-jdk17-temurin

WORKDIR /usr/local/tomcat

# Remove default Tomcat applications
RUN rm -rf webapps/*

# Copy generated WAR as ROOT application
COPY --from=build /app/target/*.war webapps/ROOT.war

# Render will provide PORT
EXPOSE 8080

# Start Tomcat on Render's PORT
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" conf/server.xml && catalina.sh run"]