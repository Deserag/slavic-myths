#!/usr/bin/env python3
"""Entity dependency candidates: class-level source edges, not resolved Java symbols."""
import argparse
from collections import defaultdict, Counter
import json
from pathlib import Path
import re
import sys
import tempfile

from architecture_inventory import mask, PACKAGE, IMPORT, QUALIFIED, cycles

PREFIX = "org.slavicmyths."
ENTITY = PREFIX + "entity."
TOKEN = re.compile(r"\b[A-Za-z_$][\w$]*\b")
CLIENT = re.compile(r"\b(?:net\.minecraft\.client|org\.slavicmyths(?:\.[\w$]+)*\.client)(?:\.[\w$]+)+")
RESPONSIBILITIES = {
    "ai": r"\b(?:registerGoals|aiStep|customServerAiStep|setTarget|tick)\s*\(",
    "persistence": r"\b(?:addAdditionalSaveData|readAdditionalSaveData|SavedData)\b",
    "sync": r"\b(?:SynchedEntityData|CustomPacketPayload|PacketDistributor|defineSynchedData)\b",
    "registration": r"\b(?:DeferredRegister|EntityAttributeCreationEvent|RegisterSpawnPlacementsEvent|ModEntities)\b",
    "combat": r"\b(?:hurt|doHurtTarget|DamageSource|battlePhase|BossThreat)\b",
}

def analyze(root):
    records, packages = {}, defaultdict(dict)
    for path in sorted(root.rglob("*.java")):
        clean = mask(path.read_text(encoding="utf-8-sig"))
        package = PACKAGE.search(clean)
        if not package or not package[1].startswith(PREFIX):
            continue
        if path.stem in ("package-info", "module-info"):
            continue
        fq = package[1] + "." + path.stem
        if fq in records:
            raise ValueError("Duplicate class path: " + fq)
        records[fq] = (package[1], clean)
        packages[package[1]][path.stem] = fq

    def resolve(name):
        while name.startswith(PREFIX):
            if name in records:
                return name
            name = name.rsplit(".", 1)[0]
        return None

    edges, wildcard_candidates, client, responsibilities = set(), [], [], {}
    for fq, (package, clean) in records.items():
        imports = IMPORT.findall(clean)
        body = IMPORT.sub("", PACKAGE.sub("", clean))
        tokens = set(TOKEN.findall(body))
        for name in set(imports) | set(QUALIFIED.findall(body)):
            target = resolve(name)
            if target and target != fq:
                edges.add((fq, target))
        for name in tokens.intersection(packages[package]):
            target = packages[package][name]
            if target != fq:
                edges.add((fq, target))
        for name in imports:
            if name.endswith(".*") and name[:-2] in packages:
                for short in sorted(tokens.intersection(packages[name[:-2]])):
                    target = packages[name[:-2]][short]
                    if target != fq:
                        wildcard_candidates.append((fq, target))
        refs = sorted(set(CLIENT.findall(clean)))
        if refs and "client" not in package.split("."):
            client.append({"class": fq, "references": refs})
        if fq.startswith(ENTITY):
            responsibilities[fq] = [key for key, pattern in RESPONSIBILITIES.items()
                                    if re.search(pattern, body)]
    sys.setrecursionlimit(max(sys.getrecursionlimit(), len(records) * 2 + 100))
    entity_nodes = {fq for fq in records if fq.startswith(ENTITY)}
    def touches(pair):
        return pair[0] in entity_nodes or pair[1] in entity_nodes
    def package_of(fq):
        return records[fq][0]
    boundary = [(a, b) for a, b in sorted(edges) if touches((a, b))]
    cross = Counter((package_of(a), package_of(b)) for a, b in boundary
                    if package_of(a) != package_of(b))
    common = {fq for fq, (pkg, _) in records.items()
              if "client" not in pkg.split(".") and fq != PREFIX + "SlavicMyths"
              and not fq.startswith(PREFIX + "registry.") and not fq.startswith(PREFIX + "compat.")}
    reduced_edges = [(a, b) for a, b in edges if a in common and b in common]
    return {
        "scope": "Lexical import/FQN and same-package identifier candidates; wildcard candidates separate; no type resolution, runtime, reflection, mixin or event graph.",
        "source_classes": len(records),
        "entity_classes": len(entity_nodes),
        "entity_incident_edges": boundary,
        "package_edges": [{"from": a, "to": b, "class_edges": count}
                          for (a, b), count in sorted(cross.items())],
        "entity_scc_all": [g for g in cycles(records, edges) if entity_nodes.intersection(g)],
        "entity_scc_without_client_registry_bootstrap_compat": [
            g for g in cycles(common, reduced_edges) if entity_nodes.intersection(g)],
        "wildcard_entity_candidates": sorted(set(pair for pair in wildcard_candidates if touches(pair))),
        "common_to_client_candidates": client,
        "entity_responsibility_candidates": responsibilities,
    }

def self_test():
    with tempfile.TemporaryDirectory() as temp:
        root = Path(temp)
        fixtures = {
            "A.java": "package org.slavicmyths.entity; import org.slavicmyths.region.B; class A { B b; C c; String s = \"net.minecraft.client.Minecraft\"; }",
            "B.java": "package org.slavicmyths.region; import org.slavicmyths.entity.A; class B { A a; }",
            "C.java": "package org.slavicmyths.entity; import org.slavicmyths.region.*; class C { B b; net.minecraft.client.Minecraft m; void aiStep() {} }",
        }
        for name, source in fixtures.items():
            (root / name).write_text(source, encoding="utf-8")
        result = analyze(root)
        assert result["entity_classes"] == 2
        assert result["entity_scc_all"] == [["org.slavicmyths.entity.A", "org.slavicmyths.region.B"]]
        assert result["wildcard_entity_candidates"] == [("org.slavicmyths.entity.C", "org.slavicmyths.region.B")]
        assert [row["class"] for row in result["common_to_client_candidates"]] == ["org.slavicmyths.entity.C"]
        assert result["entity_responsibility_candidates"]["org.slavicmyths.entity.C"] == ["ai"]
    print("PASS entity dependency inventory self-test")

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path("src/main/java"))
    parser.add_argument("--output", type=Path, default=Path("build/reports/refactoring/entity-dependencies.json"))
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    report = analyze(args.root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(f"Entity dependency candidates: {report['entity_classes']} entity classes, "
          f"{len(report['entity_incident_edges'])} incident edges, "
          f"{len(report['entity_scc_all'])} SCCs touching entities")
    for key in ("entity_scc_all", "entity_scc_without_client_registry_bootstrap_compat"):
        print(key, "sizes:", [len(group) for group in report[key]])
    for group in report["entity_scc_without_client_registry_bootstrap_compat"]:
        if len(group) <= 10:
            print("SMALL_ENTITY_SCC", ", ".join(group))
    candidates = [row for row in report["common_to_client_candidates"] if row["class"].startswith(ENTITY)]
    print("DIRECT_ENTITY_CLIENT_CANDIDATES", len(candidates))
    for row in candidates:
        print("ENTITY_CLIENT_CANDIDATE", row["class"], ", ".join(row["references"]))

if __name__ == "__main__":
    main()
