"""Harvest real YouTube study videos for every course topic in seed.py.

Runs in GitHub Actions (needs internet + yt-dlp). For each topic it searches
YouTube, keeps real study videos (no Shorts, no tiny clips), ranks them by views
and length, and writes app/src/main/assets/courses.json.
"""
import json, os, sys, time, math
import yt_dlp

sys.path.insert(0, os.path.dirname(__file__))
from seed import C, CATEGORIES

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "courses.json")
PER_TOPIC = int(os.environ.get("PER_TOPIC", "6"))
SEARCH_N = 15
BONUS = set()
BAD_WORDS = ["#shorts", "reaction", "prank", "meme", "tiktok", "funny", "asmr", "for kids",
             "class 11", "class 12", "class 10", "hindi", "urdu", "tamil", "telugu", "bangla",
             "malayalam", "kannada", "marathi", "in arabic", "en español", "in tagalog"]
STOP = set("""a an the and or of for to in on with vs explained explain tutorial beginners beginner
full course basics basic introduction intro what is how are guide easy""".split())
MIN_VIEWS = 2000

import re
def words(s):
    return [w for w in re.findall(r"[a-z0-9+#]+", s.lower()) if w not in STOP and len(w) > 1]

def relevance(query, title):
    q = set(words(query)); t = set(words(title))
    if not q: return 1.0
    keys = [w for w in q if "+" in w or any(ch.isdigit() for ch in w)]
    if keys and not any(k in t for k in keys):
        return 0.0                                  # e.g. a "Data+" topic must mention Data+
    hit = sum(1 for w in q if w in t or any(x.startswith(w[:5]) for x in t if len(w) >= 5))
    return hit / len(q)

ydl = yt_dlp.YoutubeDL({"quiet": True, "skip_download": True, "extract_flat": True,
                        "ignoreerrors": True, "noplaylist": True})

def search(q):
    for attempt in range(3):
        try:
            r = ydl.extract_info(f"ytsearch{SEARCH_N}:{q}", download=False)
            return (r or {}).get("entries") or []
        except Exception as e:
            print("  search error", e, file=sys.stderr)
            time.sleep(3 + attempt * 3)
    return []

def score(v):
    views = v.get("views") or 0
    dur = v.get("duration") or 0
    s = math.log10(views + 10) + 3 * v["_rel"]
    if dur >= 20 * 60: s += 0.6       # long lessons / full courses
    if dur >= 60 * 60: s += 0.4
    return s

stats = {"topics": 0, "videos": 0, "empty": []}
courses = []
for c in C:
    seen = set()
    topics = []
    for t in c["topics"]:
        stats["topics"] += 1
        res = search(t["query"])
        keep = []
        for e in res:
            if not e: continue
            vid = e.get("id")
            title = (e.get("title") or "").strip()
            dur = e.get("duration") or 0
            url = e.get("url") or ""
            if not vid or len(vid) != 11 or vid in seen: continue
            if "/shorts/" in url: continue
            if dur and dur < 180: continue          # skip shorts / tiny clips
            if e.get("live_status") in ("is_live", "is_upcoming"): continue
            if any(w in title.lower() for w in BAD_WORDS): continue
            rel = relevance(t["query"], title)
            if rel < 0.34: continue                 # must actually be about the topic
            keep.append({"_rel": rel,
                "id": vid,
                "title": title,
                "channel": e.get("channel") or e.get("uploader") or "",
                "duration": int(dur) if dur else 0,
                "views": int(e.get("view_count") or 0),
            })
        popular = [k for k in keep if k["views"] >= MIN_VIEWS]
        if len(popular) >= 2: keep = popular
        keep.sort(key=score, reverse=True)
        keep = keep[:PER_TOPIC]
        for k in keep: k.pop("_rel", None)
        for k in keep: seen.add(k["id"])
        if not keep: stats["empty"].append(f'{c["id"]}: {t["name"]}')
        stats["videos"] += len(keep)
        topics.append({"name": t["name"], "query": t["query"], "videos": keep})
        print(f'{c["id"]:20s} {t["name"][:40]:40s} {len(keep)}', flush=True)
        time.sleep(0.7)
    courses.append({k: c[k] for k in ("id", "name", "category", "cert", "description")}
                   | {"bonus": c["id"] in BONUS, "topics": topics})

data = {"generated": time.strftime("%Y-%m-%d"), "categories": CATEGORIES, "courses": courses}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w") as f:
    json.dump(data, f, ensure_ascii=False, indent=1)
print(json.dumps(stats, indent=1))
if stats["videos"] < 100:
    print("Too few videos harvested — YouTube may be blocking the runner", file=sys.stderr)
    sys.exit(1)
