#!/usr/bin/env bash
# Confere nos mappings da 1.21.11 o nome dos metodos que faltam recriar
set -euo pipefail
raiz=$PWD
mkdir -p /tmp/m && cd /tmp/m
curl -fsSL -o yarn.jar "https://maven.fabricmc.net/net/fabricmc/yarn/$(curl -fsS https://meta.fabricmc.net/v2/versions/yarn/1.21.11 | jq -r '.[0].version')/yarn-$(curl -fsS https://meta.fabricmc.net/v2/versions/yarn/1.21.11 | jq -r '.[0].version')-mergedv2.jar"
unzip -p yarn.jar mappings/mappings.tiny > m.tiny
grep -E '(method_(74226|74227|75377)|comp_(4793|4794|4795|4796))[[:space:]]' m.tiny > "$raiz/reports/nomes.txt" || true
