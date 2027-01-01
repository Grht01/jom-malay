"""Writes pronunciation guides for Malay words, in the Kuala Lumpur (Johor-Riau) style.

One set of rules makes every guide, so the spelling system never varies. Source words may carry
marks that ordinary Malay spelling leaves out. They are removed before the word is shown:

  é  the strong "eh" sound, as in méja. A plain e is the weak "uh" sound.
  î  keep "ee" in a closed last syllable, as in Isnîn.
  û  keep "oo" in a closed last syllable.
"""
import re

MARKS = str.maketrans({"é": "e", "î": "i", "û": "u", "É": "E", "Î": "I", "Û": "U"})
VOWELS = "aeéiîoué" + "û"
DIGRAPHS = ("ng", "ny", "sy", "kh", "gh")
CLUSTERS = {("t", "r"), ("d", "r"), ("k", "r"), ("g", "r"), ("p", "r"), ("b", "r"), ("k", "l"), ("p", "l"), ("b", "l"), ("g", "l"), ("s", "t")}
CONSONANTS = {"c": "ch", "sy": "sh", "q": "k", "x": "ks", "gh": "g"}
ENDINGS = {"ai": "ye", "au": "ow", "oi": "oy"}


def plain(text):
    return text.translate(MARKS)


def _units(word):
    units, i = [], 0
    while i < len(word):
        if word[i:i + 2] in DIGRAPHS:
            units.append(word[i:i + 2])
            i += 2
        else:
            units.append(word[i])
            i += 1
    return units


def _syllables(word):
    """Splits a word into (onset, vowel, coda) parts."""
    ending = None
    for spelling in ENDINGS:
        if word.endswith(spelling) and len(word) > 2:
            word, ending = word[:-2] + "a", spelling
    units = _units(word)
    vowels = [i for i, unit in enumerate(units) if unit in VOWELS]
    result, start = [], 0
    for place, i in enumerate(vowels):
        onset = units[start:i]
        if place + 1 == len(vowels):
            coda = units[i + 1:]
            start = len(units)
        else:
            between = units[i + 1:vowels[place + 1]]
            if len(between) <= 1:
                coda = []
            elif tuple(between[-2:]) in CLUSTERS and len(between) > 2:
                coda = between[:-2]
            else:
                coda = between[:-1]
            start = i + 1 + len(coda)
        result.append([onset, units[i], coda])
    if ending:
        result[-1][1] = ending
    return result


def _word(word):
    parts = _syllables(word.lower())
    if not parts:
        return word.lower()
    spoken = []
    for index, (onset, vowel, coda) in enumerate(parts):
        last = index == len(parts) - 1
        begin = "".join(CONSONANTS.get(unit, unit) for unit in onset)
        if vowel in ENDINGS:
            sound = ENDINGS[vowel] if begin or vowel != "ai" else "eye"
            spoken.append(begin + sound)
            continue
        closed = bool(coda)
        if vowel == "a":
            sound = "uh" if last and not closed and len(parts) > 1 else "ah"
        elif vowel == "e":
            sound = "uh"
        elif vowel == "é":
            sound = "eh"
        elif vowel == "i":
            sound = "eh" if last and closed else "ee"
        elif vowel == "u":
            sound = "oh" if last and closed else "oo"
        else:
            sound = {"î": "ee", "û": "oo", "o": "oh"}[vowel]
        ends = [CONSONANTS.get(unit, unit) for unit in coda]
        if last and ends and ends[-1] == "r":
            ends.pop()
        if ends and ends[0] == "h" and sound.endswith("h"):
            ends.pop(0)
        spoken.append(begin + sound + "".join(ends))
    return "-".join(spoken)


def say(text):
    """"Terima kasih" becomes "tuh-ree-muh kah-seh"."""
    words = re.findall(r"[^\W\d_]+", text)
    return " ".join(_word(word) for word in words)


if __name__ == "__main__":
    EXPECTED = {
        "makan": "mah-kahn", "saya": "sah-yuh", "terima kasih": "tuh-ree-muh kah-seh", "méja": "meh-juh",
        "minum": "mee-nohm", "cuci": "choo-chee", "besar": "buh-sah", "empat": "uhm-paht", "pandai": "pahn-dye",
        "rumah": "roo-mah", "sembilan": "suhm-bee-lahn", "tujuh": "too-joh", "nyanyi": "nyah-nyee",
        "bunga": "boo-nguh", "baik": "bah-ehk", "pulau": "poo-low", "Isnîn": "ees-neen", "dia": "dee-uh",
    }
    for source, expected in EXPECTED.items():
        assert say(source) == expected, f"{source}: {say(source)} instead of {expected}"
    print("Pronunciation rules OK")
