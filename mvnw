#!/bin/sh
set -e
MVNW_REPOURL=${MVNW_REPOURL:-https://repo.maven.apache.org/maven2}
WRAPPER_JAR=.mvn/wrapper/maven-wrapper.jar
[ -f "$WRAPPER_JAR" ] || { mkdir -p .mvn/wrapper; curl -fsSL "$MVNW_REPOURL/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar" -o "$WRAPPER_JAR"; }
exec java -classpath "$WRAPPER_JAR" -Dmaven.multiModuleProjectDirectory="$PWD" org.apache.maven.wrapper.MavenWrapperMain "$@"
