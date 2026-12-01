#!/usr/bin/env bash
# Lance les 5 philosophes distribués. Usage : ./lancer.sh          (avec ordre global)
#                                            ./lancer.sh false    (sans -> risque d'interblocage)
cd "$(dirname "$0")"
mvn -q package -DskipTests
ORDRE=${1:-true}
for i in 0 1 2 3 4; do
  java -jar target/philo-distribue-rest-0.0.1-SNAPSHOT.jar --philo.id=$i --philo.ordre-global=$ORDRE &
done
wait
