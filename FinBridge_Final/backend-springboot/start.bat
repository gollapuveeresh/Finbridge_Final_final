@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.3"
set "MAVEN_HOME=%~dp0.maven\apache-maven-3.9.6"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
set "DB_PASSWORD=@Samreen9#@"
set "DB_URL=jdbc:postgresql://db.vtcgcjtroxvtsjjfattt.supabase.co:5432/postgres"
set "DB_USERNAME=postgres"
set "JWT_SECRET=finbridge-super-secret-jwt-key-change-this-in-production-min-32-chars"
echo Starting FinBridge Spring Boot Backend on port 5000...
mvn spring-boot:run -DskipTests

