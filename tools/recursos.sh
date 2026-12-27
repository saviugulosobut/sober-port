#!/usr/bin/env bash
# Copia os recursos originais do jar (uma vez). O Sober nunca e executado.
set -euo pipefail
raiz=$PWD
dest=$raiz/src/main/resources
if [ ! -d "$dest/assets" ]; then
  mkdir -p /tmp/r "$dest" && cd /tmp/r
  gh release download --repo "$GITHUB_REPOSITORY" --pattern '*.jar' --output sober.jar
  unzip -q -o sober.jar 'assets/*' 'fabric.mod.json' '*.mixins.json' -d x
  unzip -q -o sober.jar '*.accesswidener' '*LICENSE*' -d x || true
  cp -r x/. "$dest/"
  find "$dest" -name '*.class' -delete
  cd "$raiz"
fi
find src/main/resources -type f | grep -Ei 'shader|\.(vsh|fsh|glsl)$' | sort > reports/shaders.txt || true
