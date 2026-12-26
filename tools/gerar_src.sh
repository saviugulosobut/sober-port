#!/usr/bin/env bash
# Gera src/ uma unica vez: intermediary -> nomes Yarn da 1.21.1. O Sober nunca e executado.
set -euo pipefail
if [ -d src/main/java ]; then exit 0; fi
raiz=$PWD
mkdir -p /tmp/w && cd /tmp/w
gh release download --repo "$GITHUB_REPOSITORY" --pattern '*.jar' --output sober.jar
MC=1.21.1
Y=1.21.1+build.3
FABRIC=https://maven.fabricmc.net/net/fabricmc
curl -fsSL -o yarn.jar $FABRIC/yarn/$Y/yarn-$Y-mergedv2.jar
unzip -p yarn.jar mappings/mappings.tiny > mappings.tiny
VURL=$(curl -fsS https://piston-meta.mojang.com/mc/game/version_manifest_v2.json | jq -r --arg v $MC '.versions[] | select(.id==$v) | .url')
curl -fsSL -o client.jar "$(curl -fsS "$VURL" | jq -r '.downloads.client.url')"
curl -fsSL -o remapper.jar $FABRIC/tiny-remapper/0.11.1/tiny-remapper-0.11.1-fat.jar
curl -fsSL -o vineflower.jar https://repo1.maven.org/maven2/org/vineflower/vineflower/1.11.1/vineflower-1.11.1.jar
java -jar remapper.jar client.jar client-int.jar mappings.tiny official intermediary
java -jar remapper.jar sober.jar sober-named.jar mappings.tiny intermediary named client-int.jar
java -jar remapper.jar client-int.jar client-named.jar mappings.tiny intermediary named
java -jar vineflower.jar -e=client-named.jar sober-named.jar saida
mkdir -p "$raiz/src/main/java"
cp -r saida/dev saida/dusk "$raiz/src/main/java/"
cd "$raiz"
find src/main/java -type f ! -name '*.java' -delete
