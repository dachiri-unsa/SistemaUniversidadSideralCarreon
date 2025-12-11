#!/bin/bash
set -euo pipefail

echo "🔨 Compilando proyecto..."

TOMCAT_HOME="$HOME/1-Proyectos_Achiri/Descargas_codigo/Apache_Tomcat/apache-tomcat-9.0.113"
PROJECT_DIR="$PWD"
SRC_DIR="$PROJECT_DIR/src/main/java"
WEB_DIR="$PROJECT_DIR/webapp"
CLASSES_DIR="$WEB_DIR/WEB-INF/classes"
LIB_DIR="$WEB_DIR/WEB-INF/lib"

# comprobaciones
[ -d "$SRC_DIR" ] || { echo "❌ No encuentro $SRC_DIR"; exit 1; }
[ -d "$WEB_DIR/WEB-INF" ] || { echo "❌ No encuentro $WEB_DIR/WEB-INF"; exit 1; }
[ -d "$TOMCAT_HOME" ] || { echo "❌ No encuentro $TOMCAT_HOME"; exit 1; }

echo "📁 Src: $SRC_DIR"
echo "📁 Web: $WEB_DIR"
echo "📁 Tomcat: $TOMCAT_HOME"

rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"

# construir classpath: incluir todas las jars de WEB-INF/lib y Tomcat/lib
CP=""
if compgen -G "$LIB_DIR/*.jar" > /dev/null; then
  for j in "$LIB_DIR"/*.jar; do CP="$CP:$j"; done
fi
if [ -d "$TOMCAT_HOME/lib" ]; then
  for j in "$TOMCAT_HOME/lib"/*.jar; do CP="$CP:$j"; done
fi
CP="${CP#:}"

echo "📦 Compilando clases Java..."
mapfile -t JAVA_FILES < <(find "$SRC_DIR" -name "*.java" -print)
if [ ${#JAVA_FILES[@]} -eq 0 ]; then
  echo "❌ No se encontraron archivos .java en $SRC_DIR"; exit 1
fi

javac -cp "$CP" -d "$CLASSES_DIR" "${JAVA_FILES[@]}"

echo "✅ Compilación exitosa!"
cd "$WEB_DIR"
rm -f SistemaGestionAlumnos.war
jar -cvf SistemaGestionAlumnos.war .

echo "🚀 Desplegando en Tomcat..."
# borrar despliegue antiguo (evita conflictos)
rm -rf "$TOMCAT_HOME/webapps/SistemaGestionAlumnos" "$TOMCAT_HOME/webapps/SistemaGestionAlumnos.war" || true
cp -v SistemaGestionAlumnos.war "$TOMCAT_HOME/webapps/"

echo "✅ WAR copiado."

# intentar iniciar Tomcat si no está corriendo
"$TOMCAT_HOME/bin/startup.sh" || echo "Si Tomcat ya está corriendo, check logs en $TOMCAT_HOME/logs"

echo "✅ Listo — abre http://localhost:8080/SistemaGestionAlumnos/"
