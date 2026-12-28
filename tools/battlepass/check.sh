#!/usr/bin/env bash
# Depuis la racine du dépôt, avec JDK 17 et Python 3 (lecture JSON uniquement).
set -euo pipefail
out=$(mktemp -d)
trap 'rm -rf -- "$out"' EXIT
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d "$out" tools/battlepass/*.java
java -cp "$out" Catalog "$out/export"
for period in daily weekly seasonal legendary; do
  cmp "$out/export/$period.md" "docs/battlepass/missions/$period.md"
  cmp "$out/export/data/$period.json" "docs/battlepass/missions/data/$period.json"
done
python3 - "${1:-}" <<'PY'
import json, sys, re
from pathlib import Path
registers = json.loads(Path(sys.argv[1]).read_text()) if sys.argv[1] else None
types = {event: category for category, events in {
    "block": "mine build harvest", "entity_type": "kill breed bow night tame",
    "potion": "brew", "worldgen/biome": "biome", "worldgen/structure": "visit",
    "custom_stat": "travel", "item": "craft trade smelt fish eat enchant"
}.items() for event in events.split()}
ranges = dict(zip("Facile Normal Intermédiaire Difficile Expert Légendaire Mythique".split(),
                  [(500,1500),(1500,3000),(3000,5000),(5000,10000),(10000,20000),(20000,35000),(35000,50000)]))
ids, signatures = set(), set()
def require(value, context):
    if not value:
        raise ValueError(context)
def reference(kind, target):
    require(re.fullmatch(r'minecraft:[a-z0-9_]+', target), target)
    if registers is not None:
        require(target[10:] in registers[kind], (kind, target))
for category, size, days in [('daily',1200,1),('weekly',700,7),('seasonal',500,60),('legendary',100,15)]:
    rows = json.loads(Path(f'docs/battlepass/missions/data/{category}.json').read_text())
    require(len(rows) == size, category)
    for row in rows:
        key = row['id']
        require(key not in ids and key.startswith(category + '/'), key)
        ids.add(key)
        require(row['category']==category and row['availability_days']==days, key)
        low, high = ranges[row['difficulty']]
        require(low <= row['xp'] <= high and row['weight']>0, key)
        require(row['requires'] and row['name_fr'] and row['description_fr'], key)
        require(row['mode'] in {'single','combined','timed','sequence'}, key)
        require((row['mode']=='timed') == (row['timer_minutes']>0), key)
        reference('item', row['icon'])
        signature = set()
        for goal in row['objectives']:
            reference(types[goal['event']], goal['target'])
            require(goal['count']>0 and goal['label_fr'], key)
            signature.add((goal['event'],goal['target']))
        require(signature and len(signature)==len(row['objectives']) and frozenset(signature) not in signatures, key)
        signatures.add(frozenset(signature))
print(len(ids), 'définitions contrôlées. Registres externes :', registers is not None)
PY
java -cp "$out" SeasonStudy
