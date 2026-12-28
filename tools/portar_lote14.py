#!/usr/bin/env python3
"""Config: o jar original traz o <clinit> vazio; os campos ficam null, como la."""
from pathlib import Path

p = Path("src/main/java/dev/sober/Config.java")
t = p.read_text()
t = t.replace("private static final Gson GSON;", "private static final Gson GSON = null;")
t = t.replace("private static final Map<String, String> LEGACY;", "private static final Map<String, String> LEGACY = null;")
p.write_text(t)
