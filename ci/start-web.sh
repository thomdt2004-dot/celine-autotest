#!/usr/bin/env bash
# Chay web Celine Closet tren may CI (GitHub Actions - Ubuntu) de Selenium kiem thu.
# Database: SQL Server 2022 that (service container trong workflow), tao bang file database/CELINE_CLOSET_DATABASE.sql
# Tren may sep (Windows/Eclipse) KHONG can file nay: chay web bang Tomcat trong Eclipse nhu binh thuong.
#
# Bien moi truong:
#   MSSQL_CONTAINER  id/ten container SQL Server (de chay sqlcmd ben trong container)
#   DB_PASSWORD      mat khau user sa
set -euo pipefail
TOMCAT_VER=11.0.30
ROOT=$(cd "$(dirname "$0")/.." && pwd)
W=${CI_WORK:-$ROOT/target/ci-web}
: "${DB_PASSWORD:?Can DB_PASSWORD}"
: "${MSSQL_CONTAINER:?Can MSSQL_CONTAINER}"
SQLCMD="docker exec $MSSQL_CONTAINER /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P $DB_PASSWORD -C -I -b"

echo ">> Cho SQL Server san sang"
for i in $(seq 1 60); do $SQLCMD -Q "SELECT 1" >/dev/null 2>&1 && break; sleep 2; done

echo ">> Tao database CelineClossetDB tu script SQL (bang + du lieu mau)"
docker cp "$ROOT/database/CELINE_CLOSET_DATABASE.sql" "$MSSQL_CONTAINER:/tmp/db.sql"
$SQLCMD -f 65001 -i /tmp/db.sql | grep -E "THANH CONG|Msg " || true
$SQLCMD -d CelineClossetDB -Q "SET NOCOUNT ON; SELECT COUNT(*) AS soTaiKhoan FROM TAI_KHOAN"

rm -rf "$W" && mkdir -p "$W" && cd "$W"
echo ">> Tai Tomcat $TOMCAT_VER"
curl -sSfL --retry 5 --retry-delay 5 --retry-all-errors -o tomcat.zip \
  "https://archive.apache.org/dist/tomcat/tomcat-11/v$TOMCAT_VER/bin/apache-tomcat-$TOMCAT_VER.zip"
unzip -q tomcat.zip && mv "apache-tomcat-$TOMCAT_VER" tomcat && chmod +x tomcat/bin/*.sh
cat > tomcat/bin/setenv.sh <<ENV
export DB_URL="jdbc:sqlserver://localhost:1433;databaseName=CelineClossetDB;encrypt=true;trustServerCertificate=true;"
export DB_USER=sa
export DB_PASSWORD='$DB_PASSWORD'
export CATALINA_OPTS="-Dfile.encoding=UTF-8"
ENV

echo ">> Build file war va deploy voi context root 'celine-closset-web' (giong Eclipse)"
(cd "$ROOT" && mvn -q -B package -Dmaven.test.skip=true)
cp "$ROOT/target/celine-closset-web.war" tomcat/webapps/
tomcat/bin/startup.sh

echo ">> Cho web san sang"
for i in $(seq 1 90); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:8080/celine-closset-web/home" || true)
  if [ "$code" = "200" ]; then
    curl -s -o /dev/null "http://localhost:8080/celine-closset-web/products" || true   # lam nong ket noi DB
    echo "Web da chay: http://localhost:8080/celine-closset-web/"; exit 0
  fi
  sleep 2
done
echo "Web khong khoi dong duoc"; tail -80 tomcat/logs/catalina.out || true; exit 1
