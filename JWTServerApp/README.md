## Spring Security + JPA + JWT + Redis

### Requirements:

1. JDK: 21
2. Gradle: 8.6
3. Docker
4. Redis

### Build:

1. Gradle: gradle clean build
2. Docker: docker build -t jwt-service:1.0 .

### Start:

1. Run redis from docker.
2. Run image from docker: docker run -d -p 8081:8081 jwt-service:1.0
