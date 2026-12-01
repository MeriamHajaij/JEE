#!/usr/bin/env bash
# Kafka doit tourner. Usage : ./lancer.sh [true|false]  (false = sans ordre global -> interblocage possible)
cd "$(dirname "$0")"
SESSION=s$(date +%s)
mvn -q package -DskipTests
for i in 0 1 2 3 4; do
  java -jar target/philo-distribue-kafka-0.0.1-SNAPSHOT.jar --philo.id=$i --philo.session=$SESSION --philo.ordre-global=${1:-true} &
done
wait
