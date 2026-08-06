@echo off
if not exist .mvn\wrapper\maven-wrapper.jar powershell -Command "Invoke-WebRequest -Uri https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar -OutFile .mvn\wrapper\maven-wrapper.jar"
java -classpath .mvn\wrapper\maven-wrapper.jar -Dmaven.multiModuleProjectDirectory=%CD% org.apache.maven.wrapper.MavenWrapperMain %*
