#!/bin/bash

# Description: run project
# Usage: run.sh JAVA_FILE METHOD_NAME

/usr/libexec/java_home -v 24 --exec java -jar Group2Project2.jar 2>/dev/stdout "$1" "$2" | grep -v "^SLF4J"

