# ----- EXPLANATION -----
# The reason why it is done in two stages:\
#   - in order for an app to be build it requires:
#       - jdk (Java Development Kit + tool needed to build)
#       - source code
#       - maven (what actually build the project)
#
#   - output from the build:
#       - app.jar (what is actual built application) 
#
#   - in order for an app to run it only requires:
#       - app.jar (that is the result of building)
#       - JRE (Java Runtime Environment) -> this runs the already build application
#
#
# The idea is that by having the two jobs separated, the first "BUILD"
# stage is discarded when the final image is created, hence we reduce
# the size of the final image.
#
#
#
#  ----- HOW TO RUN IT -----
#   1. make sure you are in the root dir of the project 
#   2. build the Docker Image -> docker build -t orchestrator ./orchestrator
#   3. run the contaier -> docker run --rm -p 8080:8080 orchestrator
#       NOTE: make sure to use --rm so it is deleted when finished
#
#   You know it is good when you see SPRING with giant letter in the terminal with no error
#       NOTE: you can access it on http://localhost:8080 but you will see a 404 error since nothing is implemented yet :)
#
#
# ----- FOR QUESTIONS -----
# If you have questions about that please ask me or read online

# TEST
FROM eclipse-temurin:21-jdk AS test

WORKDIR /app

COPY . .

# BUILD
FROM test AS build

RUN ./mvnw clean package -DskipTests

# PROD
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]