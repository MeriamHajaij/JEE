# TP Micro-services Spring Boot (TP1 à TP5)

Un dossier par TP, un projet Maven par micro-service (Spring Boot 3.5.7, Java 17).
Lancer un service : `cd <dossier> && mvn spring-boot:run`
Changer le port : `mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"`

- tp1 : hello-service + Dockerfile
- tp2 : produit-service / client-service (REST) + philosophes REST (centralisé, distribué)
- tp3 : docker-compose.yml (Kafka + Kafka UI), commandes / clients / statistiques, philosophes Kafka
- tp4 : eureka-server, servicea, serviceb (guide spring.io)
- tp5 : service-client, service-commande (Resilience4j)

Les explications pas à pas et les réponses aux questions sont dans le document fourni avec ce code.
