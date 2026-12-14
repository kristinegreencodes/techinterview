"""Builds the practice content assets from lessons.py and questions.py."""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from lessons import UNITS
from questions import Qs, CATS

ASSETS = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets")
os.makedirs(ASSETS, exist_ok=True)

steps = 0
for u in UNITS:
    for l in u["lessons"]:
        for s in l["steps"]:
            steps += 1
            if s["type"] == "mcq":
                assert 0 <= s["answer"] < len(s["options"]), (l["id"], s["q"])
                assert len(set(s["options"])) == len(s["options"]), s["q"]
            if s["type"] == "order":
                assert len(s["items"]) >= 2 and len(set(s["items"])) == len(s["items"]), s["q"]
ids = [q["id"] for q in Qs]
assert len(ids) == len(set(ids))
assert all(q["cat"] in CATS for q in Qs)

with open(os.path.join(ASSETS, "lessons.json"), "w") as f:
    json.dump({"units": UNITS}, f, ensure_ascii=False, indent=1)
with open(os.path.join(ASSETS, "questions.json"), "w") as f:
    json.dump({"categories": CATS, "questions": Qs}, f, ensure_ascii=False, indent=1)
print(f"{len(UNITS)} units, {sum(len(u['lessons']) for u in UNITS)} lessons, {steps} steps, {len(Qs)} questions")
