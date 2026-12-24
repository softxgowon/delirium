FROM eclipse-temurin:17-jdk AS build
RUN apt-get update && apt-get install -y curl gnupg && echo "deb https://repo.scala-sbt.org/scalasbt/debian all main" > /etc/apt/sources.list.d/sbt.list && echo "deb https://repo.scala-sbt.org/scalasbt/debian /" > /etc/apt/sources.list.d/sbt_old.list && curl -sL "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0x2EE0EA64E40A89B84B2DF73499E82A75642AC823" | gpg --no-default-keyring --keyring gnupg-ring:/etc/apt/trusted.gpg.d/scalasbt-release.gpg --import && chmod 644 /etc/apt/trusted.gpg.d/scalasbt-release.gpg && apt-get update && apt-get install -y sbt
WORKDIR /app
COPY apps/server/project project
COPY apps/server/build.sbt .
RUN sbt update
COPY apps/server/src src
RUN sbt assembly

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/scala-3.3.4/delirium.jar delirium.jar
EXPOSE 3000 9092
CMD ["java", "-jar", "delirium.jar"]
