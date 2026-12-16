#!/bin/sh
# Ejecuta Maven a través de .mvn/wrapper/maven-wrapper.jar (no requiere Maven instalado).
BASEDIR=$(cd "$(dirname "$0")" && pwd)
if [ -n "$JAVA_HOME" ]; then JAVACMD="$JAVA_HOME/bin/java"; else JAVACMD=java; fi
exec "$JAVACMD" -Dmaven.multiModuleProjectDirectory="$BASEDIR" \
  -cp "$BASEDIR/.mvn/wrapper/maven-wrapper.jar" \
  org.apache.maven.wrapper.MavenWrapperMain "$@"
