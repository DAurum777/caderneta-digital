# Receita para o alojamento online construir e arrancar a aplicação
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY lib lib
COPY src src
COPY frontend frontend
RUN javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
# A hora de Angola, para a aplicação não achar que as ocorrências de agora são no futuro
CMD ["java", "-Duser.timezone=Africa/Luanda", "-cp", "out:lib/*", "ao.isptec.caderneta.Main"]
