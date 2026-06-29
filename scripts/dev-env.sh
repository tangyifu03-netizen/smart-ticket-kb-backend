#!/usr/bin/env bash
set -euo pipefail

export JAVA_HOME="/Users/1f/Documents/Codex/2026-06-29/kan-k/work/tools/jdk-17.0.19+10/Contents/Home"
export MAVEN_HOME="/Users/1f/Documents/Codex/2026-06-29/kan-k/work/tools/apache-maven-3.9.16"
export PATH="$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH"

java -version
mvn -version
