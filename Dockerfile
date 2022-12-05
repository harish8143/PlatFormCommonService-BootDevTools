#### Dockerfile

# Alpine Linux with OpenJDK JRE
FROM picoded/ubuntu-openjdk-8-jdk:latest

# copy WAR into image
COPY target/platform-common-service-*.jar /app.jar

# run application with this command line
CMD ["/usr/bin/java", "-jar", "-Dspring.profiles.active=devcloud", "/app.jar"]
