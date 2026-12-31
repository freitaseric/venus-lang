#!/usr/bin/env python3
"""Lists the LSP4J classes that native-image must keep for reflection.

LSP4J builds its messages by reflection, so run this again after changing its version:

    ./gradlew clean jar && python3 tools/generate_lsp_metadata.py build/libs/Venus-*.jar
"""
import json
import pathlib
import sys
import zipfile

OUTPUT = pathlib.Path("src/main/resources/META-INF/native-image/com.freitaseric/venus/reachability-metadata.json")

with zipfile.ZipFile(sys.argv[1]) as jar:
    classes = sorted(name[:-len(".class")].replace("/", ".") for name in jar.namelist()
                     if name.startswith("org/eclipse/lsp4j/") and name.endswith(".class"))

reflection = [{"type": {"proxy": [
    "org.eclipse.lsp4j.services.LanguageClient",
    "org.eclipse.lsp4j.jsonrpc.Endpoint",
]}}]
reflection += [{"type": name, "allDeclaredFields": True, "allDeclaredMethods": True, "allDeclaredConstructors": True,
                "unsafeAllocated": True} for name in classes]

OUTPUT.parent.mkdir(parents=True, exist_ok=True)
OUTPUT.write_text(json.dumps({"reflection": reflection}, indent=1) + "\n")
print(f"{len(classes)} classes in {OUTPUT}")
