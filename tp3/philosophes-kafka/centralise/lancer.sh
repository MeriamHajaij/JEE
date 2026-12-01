#!/usr/bin/env bash
# Kafka doit tourner (docker compose up -d dans tp3/). Lance superviseur + 5 philosophes.
cd "$(dirname "$0")"
SESSION=s$(date +%s)          # nouvelle session à chaque exécution
(cd superviseur && mvn -q package -DskipTests)
(cd philosophe && mvn -q package -DskipTests)
java -jar superviseur/target/philo-superviseur-kafka-0.0.1-SNAPSHOT.jar --philo.session=$SESSION &
SUP=$!
sleep 8
for i in 0 1 2 3 4; do
  java -jar philosophe/target/philo-philosophe-kafka-0.0.1-SNAPSHOT.jar --philo.id=$i --philo.session=$SESSION &
done
wait $(jobs -p | grep -v $SUP)
sleep 2; kill $SUP
