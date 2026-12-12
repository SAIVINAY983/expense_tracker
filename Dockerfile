# ============================================================
# Stage 1: Build WAR using Maven Wrapper and Java 17
# ============================================================
FROM eclipse-temurin:17.0.13_11-jdk-jammy AS build

WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B clean package

# ============================================================
# Stage 2: Run on Apache Tomcat 10.1 (Java 17)
# ============================================================
FROM tomcat:10.1.34-jdk17-temurin-jammy

# Remove default Tomcat apps for security and deploy as ROOT.war
RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/expense-tracker.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

# Bind Tomcat to Render's assigned PORT (defaults to 8080 locally)
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
