#!/usr/bin/env bash
# Lance les 5 philosophes (le superviseur doit déjà tourner sur le port 9000).
cd "$(dirname "$0")/philosophe"
mvn -q package -DskipTests
for i in 0 1 2 3 4; do
  java -jar target/philo-philosophe-rest-0.0.1-SNAPSHOT.jar --philo.id=$i &
done
wait
echo "Tous les philosophes se sont retirés."
