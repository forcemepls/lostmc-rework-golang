#!/bin/bash
JAVA_EXEC="java"
JVM_ARGS="-Xms2048M -Xmx4096M -Dfile.encoding=UTF-8"
JAR_FILE="zombie_survival.jar"

echo "Запуск сервера Minecraft..."
$JAVA_EXEC $JVM_ARGS -jar "$JAR_FILE"

read -p "Нажмите Enter для выхода..."
