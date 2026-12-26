# Debezium Cassandra connector with the JAR built in, so nothing is downloaded at start-up
FROM eclipse-temurin:17-jre
ARG DEBEZIUM_VERSION=3.0.1.Final
ADD --chmod=644 https://repo1.maven.org/maven2/io/debezium/debezium-connector-cassandra-5/${DEBEZIUM_VERSION}/debezium-connector-cassandra-5-${DEBEZIUM_VERSION}-jar-with-dependencies.jar /opt/debezium-connector.jar
