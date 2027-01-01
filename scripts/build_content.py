#!/usr/bin/env python3
"""Turns the lesson texts in content/ into the JSON files the app reads.

    python3 scripts/build_content.py          write app/src/main/assets
    python3 scripts/build_content.py --check  only check that the assets are up to date

Lesson text format, one item per line, fields separated by " | ":

    @module b03 | English title | Malay title
    @lesson b03-l1 | Title | category
    intro Text shown first.
    note Title | A grammar or usage tip.
    w malay | english | bengali | example | example in English | example in Bengali
      An optional 7th field holds extras: say=..., cat=..., avoid=word;word (never offer together)
    s malay | english | bengali                 an extra sentence
    f {Word} in a sentence. | english | bengali | wrong;wrong;wrong | why     fill in the blank
    b sentence | english | bengali | other order;other order                  build a sentence
    @talk c03 | Title | Setting | formal or informal | category
    Name: malay | english | bengali

Questions are made from these lines. The same text always gives the same questions and IDs.
"""
import json
import os
import random
import re
import sys
import zlib

sys.path.insert(0, os.path.dirname(__file__))
from malay_sounds import plain, say  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app/src/main/assets")
LEVELS = ["beginner", "elementary", "intermediate"]
CATEGORIES = ["basics", "conversation", "numbers", "food", "travel", "shopping", "family", "work", "grammar", "expressions"]
# Words that can stand in more than one place. Sentences with them are not used for word order
# questions unless the author lists every correct order with a "b" line.
MOVABLE = set("""esok semalam sekarang tadi nanti hari pagi malam petang juga selalu kadang-kadang biasanya tolong sangat
sekali dan atau apa mana siapa bila berapa kenapa mengapa bagaimana setiap minggu bulan tahun pukul dulu lagi kalau
jika apabila kerana supaya walaupun tetapi tapi sambil sebelum selepas sila mungkin akhirnya kemudian mula-mula sebenarnya
memang boleh jangan baru pernah masih sudah saja sahaja hanya jom mari nampaknya ya encik puan semua bersama dahulu lebih""".split())
PREPOSITIONS = {"di", "ke", "dari", "daripada", "dengan", "untuk", "kepada", "pada", "tentang", "oleh", "bagi"}
SMALL_WORDS = set("a an the to of is am are be it in on at and or my your i you he she for with not very some".split())


class Lesson:
    def __init__(self, ident, title, category, module, level):
        self.id, self.title, self.category, self.module, self.level = ident, title, category, module, level
        self.intro, self.note = "", ("", "")
        self.words, self.sentences, self.fills, self.builds, self.talks = [], [], [], [], []


def slug(text):
    return re.sub(r"[^a-z0-9]+", "-", plain(text).lower()).strip("-")


def fail(where, message):
    sys.exit(f"{where}: {message}")


def parse(level_number, name):
    path = os.path.join(ROOT, "content", f"{level_number}-{name}.txt")
    modules, lesson, talk = [], None, None
    if not os.path.exists(path):
        return modules
    for number, raw in enumerate(open(path, encoding="utf-8"), 1):
        line, where = raw.strip(), f"{os.path.basename(path)}:{number}"
        if not line or line.startswith("#"):
            continue
        head, _, rest = line.partition(" ")
        cells = [cell.strip() for cell in rest.split(" | ")]
        if head == "@module":
            modules.append({"id": cells[0], "title": cells[1], "malayTitle": cells[2], "lessons": []})
        elif head == "@lesson":
            if cells[2] not in CATEGORIES:
                fail(where, f"unknown category {cells[2]}")
            lesson, talk = Lesson(*cells, modules[-1]["id"], level_number), None
            modules[-1]["lessons"].append(lesson)
        elif head == "@talk":
            talk = dict(id=cells[0], title=cells[1], setting=cells[2], formal=cells[3] == "formal", category=cells[4], lines=[])
            lesson.talks.append(talk)
        elif talk is not None:
            who, _, text = line.partition(": ")
            parts = [cell.strip() for cell in text.split(" | ")]
            if len(parts) != 3:
                fail(where, "a conversation line needs Malay, English and Bengali")
            talk["lines"].append(dict(who=who, ms=parts[0], en=parts[1], bn=parts[2]))
        elif head == "intro":
            lesson.intro = rest
        elif head == "note":
            lesson.note = (cells[0], cells[1])
        elif head == "w":
            if len(cells) not in (6, 7):
                fail(where, f"a word needs 6 fields, found {len(cells)}")
            extra = dict(part.split("=", 1) for part in cells[6].split(", ")) if len(cells) == 7 else {}
            lesson.words.append(dict(
                id="w-" + extra.get("id", slug(cells[0])), ms=plain(cells[0]), en=cells[1], bn=cells[2],
                say=extra.get("say") or say(cells[0]), category=extra.get("cat", lesson.category),
                avoid=extra.get("avoid", "").split(";"), lesson=lesson.id, level=level_number,
                example=dict(ms=cells[3], en=cells[4], bn=cells[5])))
        elif head in ("s", "f", "b"):
            if len(cells) < 3:
                fail(where, "a sentence needs Malay, English and Bengali")
            item = dict(ms=cells[0], en=cells[1], bn=cells[2])
            if head == "s":
                lesson.sentences.append(item)
            elif head == "b":
                lesson.builds.append(dict(item, orders=[o.strip() for o in cells[3].split(";")] if len(cells) > 3 else []))
            else:
                lesson.fills.append(dict(item, wrong=[w.strip() for w in cells[3].split(";")], why=cells[4]))
        else:
            fail(where, f"cannot read this line: {line[:40]}")
    return modules


def meaning_words(english):
    every = set(re.findall(r"[a-z']+", re.sub(r"\(.*?\)", "", english.lower())))
    return every - SMALL_WORDS or every


def may_appear_together(a, b):
    """False if both words could be the right answer to the same question."""
    if a["id"] == b["id"] or a["bn"] == b["bn"] or a["ms"].lower() == b["ms"].lower():
        return False
    if b["ms"].lower() in a["avoid"] or a["ms"].lower() in b["avoid"]:
        return False
    first, second = meaning_words(a["en"]), meaning_words(b["en"])
    return not (first <= second or second <= first)


def pick_words(target, pool, count, rng):
    """Wrong answers: first from the same lesson, then the same topic, then anywhere nearby."""
    def distance(word):
        return (word["lesson"] != target["lesson"], word["category"] != target["category"],
                abs(word["position"] - target["position"]) // 12, rng.random())
    chosen = []
    for word in sorted(pool, key=distance):
        if may_appear_together(target, word) and all(may_appear_together(word, other) for other in chosen):
            chosen.append(word)
        if len(chosen) == count:
            return chosen
    fail(target["id"], "not enough wrong answers")


def pick_sentences(target, pool, count, rng):
    """Wrong sentences that look a little like the right one, so a quick guess is not enough."""
    def parts(sentence):
        return {tile.lower() for tile in tiles(sentence["ms"])}

    def distance(sentence):
        shared = len(parts(sentence) & parts(target))
        return (abs(sentence["order"] - target["order"]) > 60, -min(shared, 2),
                abs(len(parts(sentence)) - len(parts(target))), rng.random())
    ranked = sorted(pool, key=distance)
    chosen = []
    for sentence in ranked:
        texts = [target, *chosen]
        if all(sentence["ms"].lower() != t["ms"].lower() and sentence["en"].lower() != t["en"].lower() for t in texts):
            chosen.append(sentence)
        if len(chosen) == count:
            return chosen
    fail(target["ms"], "not enough wrong sentences")


def tiles(sentence):
    return [t for t in (word.strip(".,?!") for word in sentence.split(" ")) if t]


def build_orders(sentence):
    """Every accepted order, or None if the sentence is not suited to a word order question."""
    words = tiles(sentence)
    lower = [word.lower() for word in words]
    places = [i for i, word in enumerate(lower) if word in PREPOSITIONS]
    if not 3 <= len(words) <= 7 or "," in sentence or set(lower) & MOVABLE or len(places) > 1 or len(set(lower)) < len(lower):
        return None
    orders = [" ".join(words)]
    if places and places[0] >= 2 and lower[places[0]] == "di":
        orders.append(" ".join(words[places[0]:] + words[:places[0]]))
    return orders


def find_blank(word, example):
    matches = list(re.finditer(rf"(?<![\w-]){re.escape(word)}(?![\w-])", example, re.IGNORECASE))
    return matches[0] if len(matches) == 1 else None


def like(model, text):
    return text[0].upper() + text[1:] if model[0].isupper() else text


def make_questions(lesson, words, sentences):
    rng = random.Random(lesson.id)
    known = [w for w in words if w["level"] == lesson.level or w["position"] < lesson.words[0]["position"]]
    own = lesson.words[:]
    rng.shuffle(own)
    examples = {w["id"]: next(s for s in sentences if s["ms"] == w["example"]["ms"]) for w in own}
    turn = iter(own * 12)
    questions = []

    def add(part, slot, kind, text, why, word=None, options=(), option_words=False, answers=(), replaces=None):
        prefix = "x" if part == "EXERCISE" else "a"
        ident = f"{lesson.id}-{prefix}{slot}" + ("t" if replaces else "")
        item = dict(id=ident, lesson=lesson.id, part=part, position=slot, type=kind, ms=text["ms"], en=text["en"], bn=text["bn"],
                    options=list(options), optionsAreWords=option_words, answers=list(answers), why=why)
        if word:
            item["word"] = word["id"]
        if replaces:
            item["replaces"] = replaces
        questions.append(item)
        return ident

    def means(word):
        return f"“{word['ms']}” means “{word['en']}”. Example: {word['example']['ms']} ({word['example']['en']})"

    def choose(part, slot, kind, word, replaces=None):
        options = [word, *pick_words(word, known, 3, rng)]
        rng.shuffle(options)
        return add(part, slot, kind, word, means(word), word, [o["id"] for o in options], True, [word["ms"]], replaces)

    def fill(part, slot, used):
        if lesson.fills and not used["fill"]:
            used["fill"] = True
            item = lesson.fills[0]
            answer = re.search(r"\{(.+?)\}", item["ms"]).group(1)
            options = [answer, *item["wrong"]]
            rng.shuffle(options)
            text = dict(item, ms=re.sub(r"\{.+?\}", "_____", item["ms"]))
            return add(part, slot, "FILL", text, item["why"], None, options, False, [answer])
        for _ in range(len(own)):
            word = next(turn)
            match = find_blank(word["ms"], word["example"]["ms"])
            if match and len(word["example"]["ms"].split()) > len(word["ms"].split()) + 1:
                answer = match.group(0)
                options = [answer, *(like(answer, o["ms"]) for o in pick_words(word, known, 3, rng))]
                rng.shuffle(options)
                text = dict(word["example"])
                text["ms"] = text["ms"][:match.start()] + "_____" + text["ms"][match.end():]
                why = f"“{word['ms']}” means “{word['en']}”. The full sentence is: {word['example']['ms']}"
                return add(part, slot, "FILL", text, why, word, options, False, [answer])
        return None

    def build(part, slot, used):
        authored = [b for b in lesson.builds if b["ms"] not in used["build"]]
        if authored:
            item = authored[0]
            orders = [" ".join(tiles(item["ms"])), *(" ".join(tiles(o)) for o in item["orders"] if o)]
            for order in orders[1:]:
                if sorted(w.lower() for w in tiles(order)) != sorted(w.lower() for w in tiles(orders[0])):
                    fail(lesson.id, f"this order has different words: {order}")
            word = None
        else:
            candidates = [(w, build_orders(w["example"]["ms"])) for w in own] + [(None, build_orders(s["ms"]), s) for s in lesson.sentences]
            candidates = [c for c in candidates if c[1] and (c[0]["example"] if c[0] else c[2])["ms"] not in used["build"]]
            if not candidates:
                return None
            word, orders = candidates[0][0], candidates[0][1]
            item = word["example"] if word else candidates[0][2]
        used["build"].add(item["ms"])
        words_ = tiles(item["ms"])
        words_ = [w if w in NAMES or i else w[0].lower() + w[1:] for i, w in enumerate(words_)]
        mixed = words_[:]
        while mixed == words_:
            rng.shuffle(mixed)
        why = f"“{item['ms']}” means “{item['en']}”"
        return add(part, slot, "BUILD", item, why, word, mixed, False, orders)

    def translate(part, slot, kind, word, replaces=None):
        sentence = examples[word["id"]]
        options = [sentence, *pick_sentences(sentence, sentences, 3, rng)]
        rng.shuffle(options)
        why = f"“{sentence['ms']}” means “{sentence['en']}”"
        return add(part, slot, kind, sentence, why, word, [o["ms"] for o in options], False, [sentence["ms"]], replaces)

    used = dict(fill=False, build=set())
    # Four exercises. They give feedback but no score.
    group = own[:4]
    for word in sorted((w for w in known if w["lesson"] != lesson.id), key=lambda w: abs(w["position"] - own[0]["position"])):
        if len(group) == 4:
            break
        if all(may_appear_together(word, other) for other in group):
            group.append(word)
    for i, a in enumerate(group):
        for b in group[i + 1:]:
            if not may_appear_together(a, b) and a["bn"] == b["bn"]:
                fail(lesson.id, f"these two words cannot be matched apart: {a['ms']}, {b['ms']}")
    add("EXERCISE", 1, "MATCH", dict(ms="", en="Match the pairs", bn="জোড়া মেলান"),
        "Each Malay word now sits next to its meaning.", None, [w["id"] for w in group], True)
    word = next(turn)
    listening = choose("EXERCISE", 2, "LISTEN_WORD", word)
    choose("EXERCISE", 2, "CHOOSE_MALAY", word, replaces=listening)
    build("EXERCISE", 3, used) or translate("EXERCISE", 3, "TRANSLATE", next(turn))
    fill("EXERCISE", 4, used) or choose("EXERCISE", 4, "CHOOSE_MEANING", next(turn))
    # Five assessment questions. These decide the score.
    choose("ASSESSMENT", 1, "CHOOSE_MEANING", next(turn))
    fill("ASSESSMENT", 2, used) or choose("ASSESSMENT", 2, "CHOOSE_MALAY", next(turn))
    word = next(turn)
    listening = translate("ASSESSMENT", 3, "LISTEN_SENTENCE", word)
    translate("ASSESSMENT", 3, "TRANSLATE", word, replaces=listening)
    build("ASSESSMENT", 4, used) or choose("ASSESSMENT", 4, "CHOOSE_MALAY", next(turn))
    translate("ASSESSMENT", 5, "TRANSLATE", next(turn))
    return questions


NAMES = set("Rahat Aina Ali Siti Ravi Mei Farid Amir Ahmad Encik Puan Cikgu Lim Kuala Lumpur Malaysia Melaka Pinang Pulau Langkawi Ipoh Johor Bahru "
            "Isnin Selasa Rabu Khamis Jumaat Sabtu Ahad Januari Februari Mac April Mei Jun Julai Ogos September Oktober November Disember "
            "Melayu Bangladesh Inggeris Bahasa Cina India KL MRT LRT Dhaka Hana Zul Nurul Kumar Tan Hari Raya Dr".split())


def build_all():
    levels = [parse(i, name) for i, name in enumerate(LEVELS, 1)]
    lessons = [lesson for modules in levels for module in modules for lesson in module["lessons"]]
    words, sentences, seen = [], [], {}
    for lesson in lessons:
        for word in lesson.words:
            if word["id"] in seen:
                fail(lesson.id, f"{word['ms']} was already taught in {seen[word['id']]}")
            seen[word["id"]] = lesson.id
            word["position"] = len(words) + 1
            words.append(word)
            sentences.append(dict(word["example"], order=len(sentences)))
        sentences.extend(dict(s, order=len(sentences) + i) for i, s in enumerate(lesson.sentences))
    files = {}
    talks = 0
    for number, (name, modules) in enumerate(zip(LEVELS, levels), 1):
        quiz, talk_list, module_list = [], [], []
        for place, module in enumerate(modules, 1):
            lesson_list = []
            for lesson in module["lessons"]:
                if not (lesson.intro and lesson.note[1] and len(lesson.words) >= 3):
                    fail(lesson.id, "needs an intro, a note and at least three words")
                lesson_list.append(dict(
                    id=lesson.id, category=lesson.category, position=lessons.index(lesson) + 1, title=lesson.title,
                    intro=lesson.intro, noteTitle=lesson.note[0], note=lesson.note[1], minutes=max(4, 2 + len(lesson.words) // 2),
                    words=[w["id"] for w in lesson.words], sentences=lesson.sentences))
                quiz += make_questions(lesson, words, sentences)
                for talk in lesson.talks:
                    talks += 1
                    talk_list.append(dict(talk, lesson=lesson.id, level=number, position=talks))
            module_list.append(dict(id=module["id"], position=place, title=module["title"], malayTitle=module["malayTitle"], lessons=lesson_list))
        files[f"lessons/{name}.json"] = dict(level=number, modules=module_list)
        files[f"quizzes/{name}.json"] = dict(questions=quiz)
        files[f"conversations/{name}.json"] = dict(conversations=talk_list)
    for category in CATEGORIES:
        files[f"vocabulary/{category}.json"] = dict(category=category, words=[
            {key: w[key] for key in ("id", "ms", "en", "bn", "say", "level", "position", "lesson", "example")}
            for w in words if w["category"] == category])
    texts = {path: json.dumps(data, ensure_ascii=False, indent=1) + "\n" for path, data in files.items()}
    version = zlib.crc32("".join(texts[path] for path in sorted(texts)).encode()) & 0x7FFFFFFF
    texts["content.json"] = json.dumps(dict(version=version)) + "\n"
    questions = sum(len(files[f"quizzes/{n}.json"]["questions"]) for n in LEVELS)
    print(f"{len(lessons)} lessons, {len(words)} words, {len(sentences)} sentences, {questions} questions, {talks} conversations")
    return texts


def main():
    texts = build_all()
    if "--check" in sys.argv:
        old = [p for p, t in texts.items() if not os.path.exists(f"{ASSETS}/{p}") or open(f"{ASSETS}/{p}", encoding="utf-8").read() != t]
        if old:
            sys.exit("Run scripts/build_content.py again. Out of date: " + ", ".join(old))
        print("Assets are up to date")
        return
    for path, text in texts.items():
        os.makedirs(os.path.dirname(f"{ASSETS}/{path}"), exist_ok=True)
        open(f"{ASSETS}/{path}", "w", encoding="utf-8").write(text)


if __name__ == "__main__":
    main()
