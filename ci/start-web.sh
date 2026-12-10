#!/usr/bin/env bash
# Chay web Celine Closet tren may CI (GitHub Actions - Ubuntu) de Selenium kiem thu.
# Dung Tomcat 11 + H2 (che do tuong thich SQL Server) thay cho SQL Server -> nhe, khoi dong nhanh.
# Tren may sep (Windows/Eclipse) KHONG can file nay: chay web bang Tomcat trong Eclipse nhu binh thuong.
set -euo pipefail
TOMCAT_VER=11.0.30
H2_VER=2.3.232
ROOT=$(cd "$(dirname "$0")/.." && pwd)
W=${CI_WORK:-$ROOT/target/ci-web}
MAVEN=https://repo1.maven.org/maven2
DB_URL="jdbc:h2:$W/db/celine;MODE=MSSQLServer;IGNORECASE=TRUE;DATABASE_TO_UPPER=FALSE;CASE_INSENSITIVE_IDENTIFIERS=TRUE"

rm -rf "$W" && mkdir -p "$W/db" && cd "$W"
echo ">> Tai Tomcat $TOMCAT_VER va H2 $H2_VER"
if [ -n "${TOMCAT_ZIP:-}" ]; then cp "$TOMCAT_ZIP" tomcat.zip; else
  curl -sSfL --retry 5 --retry-delay 5 --retry-all-errors -o tomcat.zip "$MAVEN/org/apache/tomcat/tomcat/$TOMCAT_VER/tomcat-$TOMCAT_VER.zip"; fi
unzip -q tomcat.zip && mv "apache-tomcat-$TOMCAT_VER" tomcat && chmod +x tomcat/bin/*.sh
if [ -n "${H2_JAR:-}" ]; then cp "$H2_JAR" tomcat/lib/h2.jar; else
  curl -sSfL --retry 5 --retry-delay 5 --retry-all-errors -o tomcat/lib/h2.jar "$MAVEN/com/h2database/h2/$H2_VER/h2-$H2_VER.jar"; fi

echo ">> Tao database tu script SQL (bang + du lieu mau)"
java -cp tomcat/lib/h2.jar org.h2.tools.RunScript -url "$DB_URL" -user sa -password x -script "$ROOT/ci/h2-schema.sql"
cat > tomcat/bin/setenv.sh <<ENV
export DB_URL="$DB_URL"
export DB_USER=sa
export DB_PASSWORD=x
export CATALINA_OPTS="-Dfile.encoding=UTF-8"
ENV

echo ">> Build file war va deploy voi context root 'Celine Closet' (giong Eclipse)"
(cd "$ROOT" && mvn -q -B package -DskipTests)
cp "$ROOT/target/celine-closset-web.war" "tomcat/webapps/Celine Closet.war"
tomcat/bin/startup.sh

echo ">> Cho web san sang"
for i in $(seq 1 60); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:8080/Celine%20Closet/home" || true)
  if [ "$code" = "200" ]; then
    curl -s -o /dev/null "http://localhost:8080/Celine%20Closet/products" || true   # lam nong ket noi DB
    echo "Web da chay: http://localhost:8080/Celine%20Closet/"; exit 0
  fi
  sleep 2
done
echo "Web khong khoi dong duoc"; tail -50 tomcat/logs/catalina.out || true; exit 1
