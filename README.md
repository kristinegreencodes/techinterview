# HireReady 💼

An Android app with one goal: **help Kristine land her first tech job** — help desk / IT support first,
then cybersecurity.

## What's inside
- **Practice (Mimo-style):** 9 units, 26 bite-size lessons — learn cards, quizzes, tap-in-order exercises and
  "write your own answer" cards, with explanations after every answer. Missed questions come back at the end
  of the lesson. XP, daily streak, and a lesson path that unlocks as you go.
  Units: How Tech Interviews Work · The STAR Method · Tell Me About Yourself · Common HR Questions ·
  Help Desk Technical · Customer Service Scenarios · Cybersecurity Interview Basics ·
  Landing a Cyber Internship · Closing the Interview.
- **Read aloud by default:** text-to-speech automatically reads every lesson card, quiz, feedback, question and mock-interview tip. Turn it off or change the voice speed in the Practice tab (or long-press 🔊 in a lesson).
- **Answers:** 46 common interview questions (HR, behavioral/STAR, help desk technical & scenarios,
  cybersecurity, internship). Each has *why they ask*, *how to answer*, an example answer, text-to-speech,
  and a box to write and save your own answer.
- **Mock interview:** the "interviewer" reads questions aloud, a timer runs while you answer out loud,
  then you see tips + an example and score yourself. Results show which answers to rework.
- **Videos:** YouTube videos on help desk interview questions, tech interview tips, STAR, HR questions,
  cybersecurity internships, SOC interviews, resumes and mock interviews — played inside the app with
  saved videos, notes, watched marks and background playback (same player as HackerTube).
- **🎧 Interview Tips (listen mode):** every help desk / tech interview tip video (help desk questions,
  tech interview tips, HR & STAR, mock interviews, cyber interviews) as one playlist. Play all, shuffle or
  only unwatched — it plays one after another in the background with the screen off, with Previous / Pause /
  Next / Stop in the notification and a sleep timer.
- **Resources:** job boards, internship sites, free interview practice tools and resume/pay research.

## How content is built
- `tools/lessons.py` + `tools/questions.py` → `python3 tools/content.py` writes `app/src/main/assets/lessons.json`
  and `questions.json`.
- `tools/seed.py` lists the video topics. GitHub Actions runs `tools/harvest.py` (yt-dlp) to find real videos and
  write `courses.json`. It refreshes once a month, or when a commit message contains `[harvest]`.

## Getting the APK
Every push builds a signed APK. Download `HireReady.apk` from the [`apk` branch](../../tree/apk)
and install it on your phone.

## Linux (Kali) desktop app
The same app for your PC lives in `desktop/` (Electron). Every push builds `.deb` packages and publishes them
to the [`linux` branch](../../tree/linux):
- `HireReady-1.1.0-amd64.deb` for normal Intel/AMD PCs
- `HireReady-1.1.0-arm64.deb` for ARM machines

Install: `sudo apt install ./HireReady-1.1.0-amd64.deb`, then open **HireReady** from the app menu (or run `hireready`).
Read-aloud uses `espeak-ng` (installed automatically with the app).
The one built-in player keeps playing as a mini-player while you use the rest of the app, and works with your
keyboard's media keys and the desktop's media controls.
