FROM openjdk:17-alpine
EXPOSE 8886
ADD /target/hip-feed-listener-0.0.1-SNAPSHOT.jar hip-feed-listener-0.0.1-SNAPSHOT.jar
ENTRYPOINT ["java","-jar","hip-feed-listener-0.0.1-SNAPSHOT.jar"]