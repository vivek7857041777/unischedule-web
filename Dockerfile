FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src src
RUN mkdir classes && find src -name '*.java' > sources.txt && javac --release 21 -d classes @sources.txt && jar --create --file UniScheduleWeb.jar --main-class unischedule.web.WebApp -C classes .
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN mkdir lib
ADD https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar /app/lib/postgresql.jar
ADD https://repo.maven.apache.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar /app/lib/zxing-core.jar
COPY --from=build /app/UniScheduleWeb.jar .
COPY database database
RUN chmod 644 /app/lib/*.jar && chmod -R a+rX /app/database
USER 10001
EXPOSE 10000
CMD ["java","-Xmx256m","-cp","UniScheduleWeb.jar:lib/*","unischedule.web.WebApp"]
