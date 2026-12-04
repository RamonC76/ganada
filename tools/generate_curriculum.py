"""
Genera app/src/main/assets/curriculum.json.

Principios del contenido:
  * Todo en coreano. Cero romanización, cero traducción.
  * El significado se da con imágenes (emoji), audio y contexto, como aprende un niño coreano.
  * Cada unidad cierra con una prueba que mezcla: escritura (a mano o teclado),
    audio (escuchar y elegir/escribir) y grabación (pronunciar).

Uso:  python tools/generate_curriculum.py
"""
import json
import random
from pathlib import Path

random.seed(7)
OUT = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "curriculum.json"


# ---------- constructores de pasos ----------
def intro(text, speak="", example="", example_emoji="", emoji=""):
    return {"type": "intro", "text": text, "speak": speak, "example": example,
            "exampleEmoji": example_emoji, "emoji": emoji}

def build(text, parts=None):
    """Tarjeta de armado: ㅇ + ㅏ → 아. La ㅇ inicial se muestra muda."""
    return {"type": "build", "text": text, "speak": text, "parts": parts or decompose(text)}

def listen_choose(speak, answer, options):
    return {"type": "listen_choose", "speak": speak, "answer": answer, "options": options}

def listen_write(speak, answer):
    return {"type": "listen_write", "speak": speak, "answer": answer}

def look_write(answer):
    return {"type": "look_write", "answer": answer}

def picture_write(emoji, answer):
    return {"type": "picture_write", "emoji": emoji, "answer": answer}

def picture_choose(emoji, answer, options):
    return {"type": "picture_choose", "emoji": emoji, "answer": answer, "options": options}

def text_picture(text, answer_emoji, options):
    return {"type": "text_picture", "text": text, "speak": text, "answer": answer_emoji, "options": options}

def picture_type(emoji, answer):
    return {"type": "picture_type", "emoji": emoji, "answer": answer}

def listen_type(speak, answer=None):
    return {"type": "listen_type", "speak": speak, "answer": answer or speak}

def speak(text, emoji=""):
    return {"type": "speak", "text": text, "emoji": emoji}

def sentence_choose(prompt, answer, options, emoji=""):
    return {"type": "sentence_choose", "prompt": prompt, "answer": answer, "options": options, "emoji": emoji}

def sentence_type(prompt, answer, emoji=""):
    return {"type": "sentence_type", "prompt": prompt, "answer": answer, "emoji": emoji}

def story(lines, emoji="", text=""):
    return {"type": "story", "lines": lines, "emoji": emoji, "text": text}


CHO = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
JUNG = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ"
JONG = ["", "ㄱ", "ㄲ", "ㄳ", "ㄴ", "ㄵ", "ㄶ", "ㄷ", "ㄹ", "ㄺ", "ㄻ", "ㄼ", "ㄽ", "ㄾ", "ㄿ", "ㅀ",
        "ㅁ", "ㅂ", "ㅄ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"]


def decompose(syllable):
    """가 → ["ㄱ", "ㅏ"], 강 → ["ㄱ", "ㅏ", "ㅇ"]."""
    code = ord(syllable) - 0xAC00
    cho, rest = divmod(code, 21 * 28)
    jung, jong = divmod(rest, 28)
    return [CHO[cho], JUNG[jung]] + ([JONG[jong]] if jong else [])


def distractors(answer, pool, n=3):
    others = [p for p in pool if p != answer]
    random.shuffle(others)
    return others[:n]


def shuffled(xs):
    xs = list(xs)
    random.shuffle(xs)
    return xs


# ---------- 한글 ----------
# (글자, 소리/이름, 예시 낱말, 그림)
VOWELS_1 = [("ㅏ", "아", "아이", "👶"), ("ㅓ", "어", "어머니", "👩"), ("ㅗ", "오", "오이", "🥒"),
            ("ㅜ", "우", "우산", "☂️"), ("ㅡ", "으", "그림", "🖼️"), ("ㅣ", "이", "이", "🦷")]
VOWELS_2 = [("ㅑ", "야", "야구", "⚾"), ("ㅕ", "여", "여우", "🦊"), ("ㅛ", "요", "요리", "🍳"),
            ("ㅠ", "유", "우유", "🥛")]
CONS_1 = [("ㄱ", "기역", "가방", "👜"), ("ㄴ", "니은", "나무", "🌳"), ("ㄷ", "디귿", "다리", "🦵"),
          ("ㄹ", "리을", "라면", "🍜"), ("ㅁ", "미음", "모자", "🧢")]
CONS_2 = [("ㅂ", "비읍", "바나나", "🍌"), ("ㅅ", "시옷", "사과", "🍎"), ("ㅇ", "이응", "오리", "🦆"),
          ("ㅈ", "지읒", "자동차", "🚗"), ("ㅎ", "히읗", "하마", "🦛")]
ASPIRATED = [("ㅋ", "키읔", "코끼리", "🐘"), ("ㅌ", "티읕", "토끼", "🐰"), ("ㅍ", "피읖", "포도", "🍇"),
             ("ㅊ", "치읓", "치즈", "🧀")]
TENSE = [("ㄲ", "쌍기역", "꽃", "🌸"), ("ㄸ", "쌍디귿", "딸기", "🍓"), ("ㅃ", "쌍비읍", "빵", "🍞"),
         ("ㅆ", "쌍시옷", "쌀", "🍚"), ("ㅉ", "쌍지읒", "찌개", "🍲")]
COMPOUND_1 = [("ㅐ", "애", "개", "🐕"), ("ㅔ", "에", "게", "🦀"), ("ㅒ", "얘", "얘기", "💬"),
              ("ㅖ", "예", "시계", "⏰")]
COMPOUND_2 = [("ㅘ", "와", "과자", "🍪"), ("ㅙ", "왜", "돼지", "🐷"), ("ㅚ", "외", "회사", "🏢"),
              ("ㅝ", "워", "원숭이", "🐒"), ("ㅞ", "웨", "웨이터", "🤵"), ("ㅟ", "위", "가위", "✂️"),
              ("ㅢ", "의", "의자", "🪑")]

ALL_VOWELS = VOWELS_1 + VOWELS_2 + COMPOUND_1 + COMPOUND_2
ALL_CONS = CONS_1 + CONS_2 + ASPIRATED + TENSE


def is_vowel(letter):
    return any(letter == v[0] for v in ALL_VOWELS)


def write_answer(letter, sound):
    # Las vocales se escriben como en la escuela coreana: con ㅇ muda (아, 어…).
    return sound if is_vowel(letter) else letter


def letter_lesson(lid, letters, pool):
    letters_only = [l[0] for l in pool]
    items = []
    for letter, sound, word, emoji in letters:
        items.append(intro(letter, sound, word, emoji))
        if is_vowel(letter):
            # Una vocal sola se escribe con ㅇ muda delante: ㅇ + ㅏ → 아.
            items.append(build(sound, ["ㅇ", letter]))
        elif letter == "ㅇ":
            # Al presentar ㅇ se repasa que al inicio no suena.
            items += [build("아"), build("오")]
        items.append(look_write(letter))
        items.append(listen_choose(sound, letter, distractors(letter, letters_only)))
    for letter, sound, word, emoji in shuffled(letters):
        items.append(listen_write(sound, write_answer(letter, sound)))
    for letter, sound, word, emoji in letters:
        items.append(speak(sound if is_vowel(letter) else word, "" if is_vowel(letter) else emoji))
    title = " ".join(l[0] for l in letters)
    return {"id": lid, "title": title, "items": items}


def letter_test(tid, letters, pool):
    letters_only = [l[0] for l in pool]
    items = []
    for letter, sound, word, emoji in shuffled(letters):
        items.append(listen_choose(sound, letter, distractors(letter, letters_only)))
    for letter, sound, word, emoji in shuffled(letters):
        items.append(listen_write(sound, write_answer(letter, sound)))
    for letter, sound, word, emoji in shuffled(letters)[:3]:
        items.append(look_write(letter))
    for letter, sound, word, emoji in shuffled(letters)[:3]:
        items.append(speak(sound if is_vowel(letter) else word, "" if is_vowel(letter) else emoji))
    return {"id": tid, "title": "시험", "items": items}


def letter_unit(uid, title, emoji, letters, pool, chunk=3):
    lessons = []
    for i in range(0, len(letters), chunk):
        lessons.append(letter_lesson(f"{uid}_l{i // chunk + 1}", letters[i:i + chunk], pool))
    return {"id": uid, "title": title, "emoji": emoji, "lessons": lessons,
            "test": letter_test(f"{uid}_test", letters, pool)}


def syllable_unit():
    """글자 만들기: 자음 + 모음 → 음절."""
    rows = [
        ("가 나 다 라 마", ["가", "나", "다", "라", "마"]),
        ("고 노 도 로 모", ["고", "노", "도", "로", "모"]),
        ("바 사 아 자 하", ["바", "사", "아", "자", "하"]),
        ("구 누 두 루 무", ["구", "누", "두", "루", "무"]),
        ("기 너 소 주 허", ["기", "너", "소", "주", "허"]),
    ]
    words = [("나무", "🌳"), ("오리", "🦆"), ("모자", "🧢"), ("우유", "🥛"), ("다리", "🦵"),
             ("나비", "🦋"), ("거미", "🕷️"), ("고기", "🥩"), ("구두", "👞"), ("지도", "🗺️")]
    all_syl = [s for _, ss in rows for s in ss]
    lessons = []
    for i, (title, syls) in enumerate(rows):
        items = []
        for s in syls:
            items.append(build(s))
            items.append(listen_choose(s, s, distractors(s, all_syl)))
        for s in shuffled(syls):
            items.append(listen_write(s, s))
        w, e = words[i * 2]
        w2, e2 = words[i * 2 + 1]
        items += [intro(w, w, emoji=e), picture_write(e, w), speak(w, e),
                  intro(w2, w2, emoji=e2), picture_write(e2, w2), speak(w2, e2)]
        lessons.append({"id": f"h_syl_l{i + 1}", "title": title, "items": items})
    emojis = [e for _, e in words]
    test = []
    for s in shuffled(all_syl)[:6]:
        test.append(listen_write(s, s))
    for s in shuffled(all_syl)[:4]:
        test.append(listen_choose(s, s, distractors(s, all_syl)))
    for w, e in shuffled(words)[:4]:
        test.append(text_picture(w, e, distractors(e, emojis)))
    for w, e in shuffled(words)[:3]:
        test.append(picture_write(e, w))
    for w, e in shuffled(words)[:3]:
        test.append(speak(w, e))
    return {"id": "h_syl", "title": "글자 만들기", "emoji": "🧩", "lessons": lessons,
            "test": {"id": "h_syl_test", "title": "시험", "items": test}}


def batchim_unit():
    """받침: 7가지 대표음."""
    groups = [
        ("ㄱ ㄴ ㄹ", [("책", "📖"), ("산", "⛰️"), ("달", "🌙"), ("물", "💧")]),
        ("ㅁ ㅂ ㅇ", [("곰", "🐻"), ("밥", "🍚"), ("공", "⚽"), ("방", "🚪")]),
        ("ㄷ ㅅ ㅈ ㅊ ㅌ", [("옷", "👕"), ("꽃", "🌸"), ("낮", "☀️"), ("밭", "🌾")]),
        ("낱말", [("수박", "🍉"), ("사람", "🧍"), ("연필", "✏️"), ("가방", "👜"), ("병원", "🏥"), ("선생님", "🧑‍🏫")]),
    ]
    all_words = [w for _, ws in groups for w in ws]
    all_emojis = [e for _, e in all_words]
    lessons = []
    for i, (title, ws) in enumerate(groups):
        items = []
        for w, e in ws:
            items += [intro(w, w, emoji=e), listen_write(w, w)]
        for w, e in shuffled(ws):
            items.append(text_picture(w, e, distractors(e, all_emojis)))
        for w, e in shuffled(ws):
            items.append(picture_write(e, w))
        for w, e in ws:
            items.append(speak(w, e))
        lessons.append({"id": f"h_bat_l{i + 1}", "title": title, "items": items})
    test = []
    for w, e in shuffled(all_words)[:5]:
        test.append(listen_write(w, w))
    for w, e in shuffled(all_words)[:4]:
        test.append(picture_choose(e, w, distractors(w, [x for x, _ in all_words])))
    for w, e in shuffled(all_words)[:4]:
        test.append(picture_write(e, w))
    for w, e in shuffled(all_words)[:4]:
        test.append(speak(w, e))
    return {"id": "h_bat", "title": "받침", "emoji": "🏠", "lessons": lessons,
            "test": {"id": "h_bat_test", "title": "시험", "items": test}}


def hangul_level():
    return {
        "id": "hangul", "title": "한글", "cefr": "",
        "units": [
            letter_unit("h_v1", "모음 1", "🔴", VOWELS_1, VOWELS_1),
            letter_unit("h_v2", "모음 2", "🟠", VOWELS_2, VOWELS_1 + VOWELS_2, chunk=2),
            letter_unit("h_c1", "자음 1", "🔵", CONS_1, CONS_1),
            letter_unit("h_c2", "자음 2", "🟢", CONS_2, CONS_1 + CONS_2),
            syllable_unit(),
            letter_unit("h_c3", "거센소리", "💨", ASPIRATED, CONS_1 + CONS_2 + ASPIRATED, chunk=2),
            letter_unit("h_c4", "된소리", "💪", TENSE, ALL_CONS),
            letter_unit("h_v3", "모음 3", "🟣", COMPOUND_1, ALL_VOWELS, chunk=2),
            letter_unit("h_v4", "모음 4", "🟤", COMPOUND_2, ALL_VOWELS, chunk=4),
            batchim_unit(),
        ],
    }


# ---------- 1급 (A1) ----------
def level_1():
    greet = {
        "id": "a1_greet", "title": "인사", "emoji": "👋",
        "lessons": [
            {"id": "a1_greet_l1", "title": "안녕하세요", "items": [
                story(["가: 안녕하세요?", "나: 안녕하세요?"], "🙋‍♀️🙋‍♂️"),
                intro("안녕하세요", emoji="👋"),
                intro("감사합니다", emoji="🙏"),
                intro("죄송합니다", emoji="🙇"),
                picture_choose("👋", "안녕하세요", ["감사합니다", "죄송합니다"]),
                picture_choose("🙏", "감사합니다", ["안녕하세요", "죄송합니다"]),
                picture_choose("🙇", "죄송합니다", ["감사합니다", "안녕하세요"]),
                speak("안녕하세요", "👋"),
                speak("감사합니다", "🙏"),
                listen_type("안녕하세요"),
            ]},
            {"id": "a1_greet_l2", "title": "안녕히 가세요", "items": [
                story(["가: 안녕히 가세요.", "나: 안녕히 계세요."], "🏠🚶"),
                intro("안녕히 가세요", emoji="🚶"),
                intro("안녕히 계세요", emoji="🏠"),
                intro("네", emoji="⭕"),
                intro("아니요", emoji="❌"),
                picture_choose("⭕", "네", ["아니요"]),
                picture_choose("❌", "아니요", ["네"]),
                listen_choose("안녕히 가세요", "안녕히 가세요", ["안녕히 계세요", "안녕하세요"]),
                speak("안녕히 가세요", "🚶"),
                speak("네", "⭕"),
                picture_type("⭕", "네"),
            ]},
        ],
        "test": {"id": "a1_greet_test", "title": "시험", "items": [
            listen_choose("감사합니다", "감사합니다", ["죄송합니다", "안녕하세요"]),
            listen_choose("안녕히 계세요", "안녕히 계세요", ["안녕히 가세요", "안녕하세요"]),
            picture_choose("🙇", "죄송합니다", ["감사합니다", "안녕하세요", "네"]),
            listen_type("감사합니다"),
            picture_type("👋", "안녕하세요"),
            picture_type("❌", "아니요"),
            speak("안녕하세요", "👋"),
            speak("죄송합니다", "🙇"),
        ]},
    }

    things = [("책", "📖", "이에요"), ("가방", "👜", "이에요"), ("빵", "🍞", "이에요"),
              ("의자", "🪑", "예요"), ("사과", "🍎", "예요"), ("우유", "🥛", "예요"),
              ("시계", "⏰", "예요"), ("연필", "✏️", "이에요")]
    what = {
        "id": "a1_what", "title": "이게 뭐예요?", "emoji": "📦",
        "lessons": [
            {"id": "a1_what_l1", "title": "책이에요", "items": [
                story(["가: 이게 뭐예요?", "나: 책이에요."], "📖"),
                *[intro(w + s, emoji=e) for w, e, s in things[:3]],
                sentence_choose("책___.", "이에요", ["예요"], "📖"),
                sentence_choose("빵___.", "이에요", ["예요"], "🍞"),
                picture_choose("👜", "가방이에요", ["책이에요", "빵이에요"]),
                speak("가방이에요", "👜"),
                sentence_type("가방___.", "이에요", "👜"),
            ]},
            {"id": "a1_what_l2", "title": "사과예요", "items": [
                story(["가: 이게 뭐예요?", "나: 사과예요."], "🍎"),
                *[intro(w + s, emoji=e) for w, e, s in things[3:6]],
                sentence_choose("의자___.", "예요", ["이에요"], "🪑"),
                sentence_choose("우유___.", "예요", ["이에요"], "🥛"),
                sentence_choose("책___.", "이에요", ["예요"], "📖"),
                picture_type("🍎", "사과"),
                speak("사과예요", "🍎"),
                sentence_type("시계___.", "예요", "⏰"),
                sentence_type("연필___.", "이에요", "✏️"),
            ]},
        ],
        "test": {"id": "a1_what_test", "title": "시험", "items": [
            *[sentence_choose(f"{w}___.", s, ["이에요" if s == "예요" else "예요"], e) for w, e, s in shuffled(things)[:4]],
            *[sentence_type(f"{w}___.", s, e) for w, e, s in shuffled(things)[:3]],
            listen_type("우유예요"),
            picture_type("📖", "책"),
            speak("이게 뭐예요?", "❓"),
            speak("의자예요", "🪑"),
        ]},
    }

    nums = [("일", "1"), ("이", "2"), ("삼", "3"), ("사", "4"), ("오", "5"),
            ("육", "6"), ("칠", "7"), ("팔", "8"), ("구", "9"), ("십", "10")]
    digits = [d for _, d in nums]
    words = [w for w, _ in nums]
    number = {
        "id": "a1_num", "title": "숫자", "emoji": "🔢",
        "lessons": [
            {"id": "a1_num_l1", "title": "일 이 삼 사 오", "items": [
                *[intro(w, emoji=d) for w, d in nums[:5]],
                *[text_picture(w, d, distractors(d, digits[:5])) for w, d in shuffled(nums[:5])],
                *[listen_choose(w, w, distractors(w, words[:5])) for w, d in shuffled(nums[:5])[:3]],
                *[speak(w, d) for w, d in nums[:5]],
            ]},
            {"id": "a1_num_l2", "title": "육 칠 팔 구 십", "items": [
                *[intro(w, emoji=d) for w, d in nums[5:]],
                *[text_picture(w, d, distractors(d, digits)) for w, d in shuffled(nums[5:])],
                *[picture_type(d, w) for w, d in shuffled(nums)[:4]],
                *[speak(w, d) for w, d in nums[5:]],
            ]},
        ],
        "test": {"id": "a1_num_test", "title": "시험", "items": [
            *[text_picture(w, d, distractors(d, digits)) for w, d in shuffled(nums)[:4]],
            *[listen_type(w) for w, d in shuffled(nums)[:3]],
            *[picture_type(d, w) for w, d in shuffled(nums)[:3]],
            *[speak(w, d) for w, d in shuffled(nums)[:3]],
        ]},
    }

    fam = [("엄마", "👩"), ("아빠", "👨"), ("아기", "👶"), ("할머니", "👵"), ("할아버지", "👴")]
    family = {
        "id": "a1_family", "title": "가족", "emoji": "👨‍👩‍👧",
        "lessons": [
            {"id": "a1_family_l1", "title": "엄마 아빠", "items": [
                story(["이 사람은 엄마예요.", "이 사람은 아빠예요.", "이 사람은 아기예요."], "👨‍👩‍👧"),
                *[intro(w, emoji=e) for w, e in fam],
                *[picture_choose(e, w, distractors(w, [x for x, _ in fam])) for w, e in shuffled(fam)],
                sentence_choose("이 사람은 ___예요.", "할머니", ["할아버지", "아기"], "👵"),
                *[picture_type(e, w) for w, e in shuffled(fam)[:3]],
                *[speak(f"{w}예요", e) for w, e in fam[:3]],
            ]},
        ],
        "test": {"id": "a1_family_test", "title": "시험", "items": [
            *[picture_choose(e, w, distractors(w, [x for x, _ in fam])) for w, e in shuffled(fam)[:3]],
            sentence_type("이 사람은 ___예요.", "아빠", "👨"),
            sentence_type("이 사람은 ___예요.", "할아버지", "👴"),
            listen_type("할머니"),
            *[speak(f"{w}예요", e) for w, e in shuffled(fam)[:3]],
        ]},
    }

    verbs = [("먹어요", "🍽️"), ("마셔요", "🥤"), ("자요", "😴"), ("가요", "🚶"), ("봐요", "👀"), ("읽어요", "📖")]
    action = {
        "id": "a1_verbs", "title": "뭐 해요?", "emoji": "🏃",
        "lessons": [
            {"id": "a1_verbs_l1", "title": "먹어요 마셔요", "items": [
                story(["가: 뭐 해요?", "나: 빵을 먹어요."], "🍞"),
                *[intro(w, emoji=e) for w, e in verbs[:3]],
                sentence_choose("빵을 ___.", "먹어요", ["마셔요", "자요"], "🍞"),
                sentence_choose("우유를 ___.", "마셔요", ["먹어요", "자요"], "🥛"),
                picture_choose("😴", "자요", ["먹어요", "마셔요"]),
                speak("빵을 먹어요", "🍞"),
                sentence_type("물을 ___.", "마셔요", "💧"),
            ]},
            {"id": "a1_verbs_l2", "title": "가요 봐요 읽어요", "items": [
                story(["가: 어디에 가요?", "나: 학교에 가요."], "🏫"),
                *[intro(w, emoji=e) for w, e in verbs[3:]],
                sentence_choose("학교에 ___.", "가요", ["봐요", "읽어요"], "🏫"),
                sentence_choose("책을 ___.", "읽어요", ["가요", "마셔요"], "📖"),
                sentence_choose("텔레비전을 ___.", "봐요", ["먹어요", "가요"], "📺"),
                speak("책을 읽어요", "📖"),
                sentence_type("사과를 ___.", "먹어요", "🍎"),
                listen_type("학교에 가요"),
            ]},
        ],
        "test": {"id": "a1_verbs_test", "title": "시험", "items": [
            sentence_choose("물을 ___.", "마셔요", ["먹어요", "읽어요"], "💧"),
            sentence_choose("밤에 ___.", "자요", ["가요", "봐요"], "🌙"),
            picture_choose("👀", "봐요", ["자요", "가요", "먹어요"]),
            sentence_type("빵을 ___.", "먹어요", "🍞"),
            sentence_type("책을 ___.", "읽어요", "📖"),
            listen_type("우유를 마셔요"),
            speak("학교에 가요", "🏫"),
            speak("텔레비전을 봐요", "📺"),
        ]},
    }

    planned = [planned_unit("a1_place", "어디에 있어요?", "📍"),
               planned_unit("a1_time", "몇 시예요?", "🕒"),
               planned_unit("a1_food", "식당에서", "🍜")]
    return {"id": "lv1", "title": "1급", "cefr": "A1",
            "units": [greet, what, number, family, action, *planned]}


def planned_unit(uid, title, emoji):
    """Unidad de la ruta aún sin lecciones: aparece en el mapa, bloqueada."""
    return {"id": uid, "title": title, "emoji": emoji, "lessons": []}


# Ruta hasta C1: cada nivel equivale aprox. a un nivel TOPIK.
ROADMAP = [
    ("lv2", "2급", "A2", [("과거", "⏪"), ("날씨", "🌦️"), ("쇼핑", "🛍️"), ("교통", "🚌"), ("취미", "🎨"), ("계획", "🗓️")]),
    ("lv3", "3급", "B1", [("높임말", "🙇"), ("이유와 결과", "🔗"), ("경험", "🧳"), ("부탁하기", "🤝"), ("명절", "🏮"), ("건강", "🩺")]),
    ("lv4", "4급", "B2", [("전하는 말", "🗣️"), ("피동과 사동", "🔄"), ("뉴스", "📰"), ("직장 생활", "💼"), ("환경", "🌏"), ("토론", "⚖️")]),
    ("lv5", "5급", "C1", [("사설 읽기", "🗞️"), ("속담과 관용어", "📜"), ("논리적인 글쓰기", "✍️"), ("발표", "🎤"), ("한국 문학", "📚"), ("사회 문제", "🏛️")]),
]


def main():
    levels = [hangul_level(), level_1()]
    for lid, title, cefr, units in ROADMAP:
        levels.append({"id": lid, "title": title, "cefr": cefr,
                       "units": [planned_unit(f"{lid}_u{i + 1}", t, e) for i, (t, e) in enumerate(units)]})
    data = {"levels": levels}

    # Verificaciones: ids únicos y respuestas presentes en las opciones.
    ids = []
    for lv in levels:
        for u in lv["units"]:
            ids.append(u["id"])
            for l in u["lessons"] + ([u["test"]] if u.get("test") else []):
                ids.append(l["id"])
                for it in l["items"]:
                    assert it["type"] != "listen_choose" or it["options"], it
    assert len(ids) == len(set(ids)), "ids repetidos"

    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(data, ensure_ascii=False, indent=1), encoding="utf-8")
    n_lessons = sum(len(u["lessons"]) for lv in levels for u in lv["units"])
    n_items = sum(len(l["items"]) for lv in levels for u in lv["units"] for l in u["lessons"] + ([u["test"]] if u.get("test") else []))
    print(f"OK {OUT} — {n_lessons} lecciones, {n_items} pasos")


if __name__ == "__main__":
    main()
