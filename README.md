# HotelHub

Advanced Software Engineering final project, An-Najah National University.

## Requirements
Java 17+ and Maven.

## Build and run
Run from the project root (`rooms.txt` is read from there):

    mvn compile        # build
    mvn test           # tests
    mvn compile exec:java

## Layout
- `src/main/java/hotelhub/` application code
- `src/main/java/com/thirdparty/` provided payment SDKs, **do not modify**
- `docs/diagrams/` PlantUML class diagrams
