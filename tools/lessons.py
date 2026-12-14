# Mimo-style practice lessons for HireReady.
# Run:  python3 tools/content.py   (writes app/src/main/assets/lessons.json + questions.json)
#
# Step types
#   learn  : a short teaching card (title + body, simple HTML: <b>, <i>, <br>)
#   mcq    : multiple choice (q, options, answer index, explain)
#   order  : tap the pieces into the right order (q, items in correct order, explain)
#   write  : write your own answer (q, hints, model answer) — saved in the app

def L(title, body): return {"type": "learn", "title": title, "body": body}
def Q(q, options, answer, explain): return {"type": "mcq", "q": q, "options": options, "answer": answer, "explain": explain}
def O(q, items, explain): return {"type": "order", "q": q, "items": items, "explain": explain}
def W(q, hints, model): return {"type": "write", "q": q, "hints": hints, "model": model}

STAR = ["Situation", "Task", "Action", "Result"]

UNITS = []
def unit(uid, title, subtitle, icon, lessons):
    UNITS.append({"id": uid, "title": title, "subtitle": subtitle, "icon": icon,
                  "lessons": [{"id": f"{uid}-{i+1}", "title": t, "steps": s} for i, (t, s) in enumerate(lessons)]})

# =====================================================================
unit("basics", "How Tech Interviews Work", "Know the game before you play it", "🧭", [
 ("The interview stages", [
  L("What to expect", "Most help desk and entry-level IT hiring follows the same path:<br><br>"
    "1. <b>Recruiter / HR phone screen</b> (15–30 min) — are you a fit on schedule, pay, basics?<br>"
    "2. <b>Hiring manager interview</b> — behavioral questions + light technical questions.<br>"
    "3. <b>Technical round</b> (sometimes) — troubleshooting scenarios, networking basics.<br>"
    "4. <b>Panel or final</b> — meet the team, culture fit.<br><br>Every stage is testing something different."),
  Q("The first call is usually with a recruiter. What are they mainly checking?",
    ["Whether you can configure a router", "Basic fit: availability, pay range, communication, interest", "Your Python skills", "Your college GPA"],
    1, "Recruiters screen for basic fit and clear communication. Deep technical questions usually come later with the hiring manager or team."),
  L("What interviewers score you on", "For entry-level IT roles, interviewers mostly look for:<br><br>"
    "• <b>Communication</b> — can you explain things clearly and calmly?<br>"
    "• <b>Troubleshooting mindset</b> — do you think step by step?<br>"
    "• <b>Customer service</b> — will users enjoy working with you?<br>"
    "• <b>Willingness to learn</b> — certs, labs, studying on your own.<br>"
    "• <b>Basic technical knowledge</b> — they don't expect you to know everything."),
  Q("For a Tier 1 help desk job, which matters MOST to most hiring managers?",
    ["Knowing every Linux command", "Calm communication and a step-by-step troubleshooting approach", "Having a master's degree", "Being able to code an app"],
    1, "Tier 1 is about helping people. A calm, logical approach and good communication beat memorized trivia. Technical depth grows on the job."),
  Q("You come from customer support. How should you treat that experience in an interview?",
    ["Hide it — it's not technical", "Present it as a strength: handling users, tickets, de-escalation and SLAs", "Mention it only if asked", "Apologize for not having IT experience"],
    1, "Help desk is customer support for technology. Ticket queues, angry callers, metrics and clear explanations are exactly what the job needs."),
 ]),
 ("Preparing like a pro", [
  L("Research the company", "Before every interview, spend 15 minutes on:<br><br>"
    "• What the company does and who its customers are<br>"
    "• The job posting — highlight every tool and skill it mentions<br>"
    "• Recent news or values on their website<br>"
    "• Your interviewer on LinkedIn<br><br>Then prepare one line that connects <b>you</b> to <b>them</b>."),
  O("Put this interview prep routine in a smart order:",
    ["Read the job posting and highlight the skills", "Match each skill to a story from your experience", "Practice answers out loud", "Prepare 2–3 questions to ask them", "Test your camera, mic and internet (for video interviews)"],
    "Start from what they want (the posting), map your stories to it, rehearse, then handle logistics."),
  Q("The posting mentions Active Directory, ServiceNow and Microsoft 365. You've only used Microsoft 365. Best move?",
    ["Say you know all three", "Skip applying", "Be honest, and show you've started learning AD and ServiceNow (labs, videos)", "Don't bring it up"],
    2, "Never fake skills — they'll test you. Showing that you're already learning the missing tools turns a gap into proof of motivation."),
  L("The 'Brag sheet'", "Write down 6–8 short stories from your past jobs:<br><br>"
    "• A time you fixed a tough problem<br>• A difficult customer you turned around<br>• A time you learned something fast<br>"
    "• A mistake you made and fixed<br>• A time you beat a metric or goal<br>• A time you helped a teammate<br><br>"
    "Almost every behavioral question can be answered with one of these stories."),
  Q("Why prepare 6–8 stories instead of memorizing an answer for every question?",
    ["Because interviewers only ask 6 questions", "One good story can answer many different behavioral questions", "Memorizing is against the rules", "Stories don't matter in tech interviews"],
    1, "\"Tell me about a challenge\", \"a difficult customer\" and \"a time you went above and beyond\" can often use the same strong story."),
 ]),
])

# =====================================================================
unit("star", "The STAR Method", "Answer behavioral questions like a pro", "⭐", [
 ("What is STAR?", [
  L("STAR = a story with a point", "When HR says <b>\"Tell me about a time when…\"</b>, they want a short story. STAR keeps it tight:<br><br>"
    "<b>S — Situation:</b> Where were you? What was going on? (1–2 sentences)<br>"
    "<b>T — Task:</b> What was <i>your</i> responsibility or goal?<br>"
    "<b>A — Action:</b> What did <i>you</i> do, step by step? (the biggest part)<br>"
    "<b>R — Result:</b> What happened? Numbers if possible. What did you learn?"),
  Q("Which part of a STAR answer should be the LONGEST?", STAR, 2,
    "Action is where you show your skills. Keep Situation and Task short — just enough context — and spend most of your time on what YOU did."),
  Q("What does the 'T' in STAR stand for?", ["Timeline", "Task", "Teamwork", "Technology"], 1,
    "T = Task: your specific responsibility or goal in that situation."),
  Q("Which question is a signal to use STAR?",
    ["What is DNS?", "Tell me about a time you handled an upset customer.", "What's your availability?", "Do you have reliable internet?"],
    1, "\"Tell me about a time…\", \"Give me an example of…\", \"Describe a situation where…\" are behavioral questions — perfect for STAR."),
  O("Put the STAR parts in order:", STAR, "Situation → Task → Action → Result. Context first, then what you had to do, what you did, and how it turned out."),
  L("Use 'I', not 'we'", "Interviewers are hiring <b>you</b>, not your old team. In the Action part, say <b>\"I checked…\", \"I escalated…\", \"I created…\"</b>.<br><br>"
    "It's fine to mention the team — just make your own role clear."),
  Q("Which Action sentence is stronger?",
    ["We fixed the problem together.", "I walked the customer through clearing their cache, then escalated the account bug with screenshots to Tier 2.", "The problem got fixed eventually.", "Someone on my team knew what to do."],
    1, "Specific, first-person actions show exactly what you can do."),
 ]),
 ("Spot the STAR parts", [
  L("Practice reading answers", "Now you'll see sentences from real-style answers. Decide which STAR part each one is."),
  Q("\"While working on an eBay support team, our queue doubled during the holiday season.\"", STAR, 0,
    "This sets the scene — that's the Situation."),
  Q("\"My goal was to keep my response time under 24 hours without lowering customer satisfaction.\"", STAR, 1,
    "This is your goal or responsibility — the Task."),
  Q("\"I built a set of template replies for the 10 most common issues and personalized the first line of each.\"", STAR, 2,
    "This is what you DID — the Action."),
  Q("\"My average handle time dropped by 20% and my satisfaction score stayed above 95%.\"", STAR, 3,
    "This is the outcome with numbers — the Result."),
  Q("\"Since then, I always look for repeat issues I can document so the whole team can solve them faster.\"", STAR, 3,
    "A lesson learned at the end is part of the Result — it shows growth."),
  Q("\"A customer called in furious because his account had been locked for the third time that week.\"", STAR, 0,
    "That's the scene-setting Situation."),
 ]),
 ("Build a STAR answer", [
  L("Let's assemble one", "Question: <b>\"Tell me about a time you solved a difficult problem for a customer.\"</b><br><br>Put the pieces in STAR order."),
  O("Arrange this answer in STAR order:",
    ["A customer couldn't receive payment emails and was about to lose a sale.",
     "I needed to find the cause and get her working before her deadline that afternoon.",
     "I checked her account settings, found her emails were being filtered to spam, and walked her through adding a safe-sender rule.",
     "She got the email within minutes, completed the sale, and left a 5-star survey."],
    "Situation (the problem) → Task (your goal) → Action (your steps) → Result (the outcome)."),
  O("Now this one — 'Tell me about a time you learned something quickly':",
    ["Our company switched to a new ticketing system with two weeks' notice.",
     "As a senior rep, I had to be ready to help teammates on day one.",
     "I watched the vendor's training videos, built a test ticket workflow, and wrote a one-page cheat sheet.",
     "Our team went live with no missed tickets, and my cheat sheet became part of new-hire training."],
    "Notice how the Result includes a lasting impact — the cheat sheet kept being used."),
  Q("Which Result is strongest?",
    ["It went fine.", "The customer was happy, I think.", "The issue was resolved in one call, and the customer's complaint was closed the same day.", "My manager knew about it."],
    2, "A strong Result is specific and measurable: time, numbers, ratings, money saved, or a lasting change."),
  Q("How long should a spoken STAR answer usually be?",
    ["10 seconds", "About 1–2 minutes", "5–10 minutes", "As long as possible to show detail"],
    1, "1–2 minutes keeps it focused. If they want more detail, they'll ask follow-up questions."),
 ]),
 ("Make results measurable", [
  L("Numbers make results stick", "Compare:<br><br>❌ \"I helped improve our team's performance.\"<br>"
    "✅ \"I helped cut our ticket backlog from 300 to under 50 in two weeks.\"<br><br>"
    "Things you can measure: tickets per day, handle time, CSAT/satisfaction score, backlog size, time saved, errors reduced, people trained."),
  Q("You don't remember the exact number. What should you do?",
    ["Make up a precise number", "Use an honest estimate like 'about' or 'roughly'", "Skip the Result", "Say it was a long time ago"],
    1, "Honest estimates (\"roughly 30%\", \"about 40 tickets a day\") are fine. Never invent exact figures you can't back up."),
  Q("Which metric fits a help desk STAR story best?",
    ["My Instagram followers", "First-call resolution rate went up", "How many emails I deleted", "My commute time"],
    1, "First-call resolution, handle time, CSAT and backlog are classic help desk metrics that managers care about."),
  Q("No numbers at all? Which is still a good Result?",
    ["Nothing happened.", "My manager asked me to train two new hires on the process I created.", "I don't know what happened after.", "It was okay."],
    1, "Recognition, a process adopted by others, or being trusted with more responsibility are strong results even without numbers."),
 ]),
 ("Write your own STAR story", [
  L("Your turn", "Use a real story from your own work history — customer support, teaching, an assistant role, anything.<br><br>Write it in STAR order. Your answer is saved in the app so you can review it before interviews."),
  W("Tell me about a time you dealt with a difficult customer.",
    ["S: Where were you, what was the customer upset about?", "T: What did you need to accomplish?", "A: What did YOU say and do, step by step?", "R: How did it end? Any numbers or feedback?"],
    "Example: \"At my customer support job, a seller called in angry because her listings had been removed right before a holiday sale (S). I needed to calm her down and find out if we could restore them quickly (T). I let her vent without interrupting, apologized for the stress, and repeated back the problem so she knew I understood. Then I checked the policy flag, found it was triggered by one keyword, and walked her through editing it while I submitted a review request (A). Her listings were back within two hours, she thanked me by name in the survey, and I shared the keyword issue with my team lead so others could catch it faster (R).\""),
  W("Tell me about a time you solved a problem without knowing the answer at first.",
    ["Pick a moment you had to research or ask for help", "Show the steps you took to figure it out", "End with the result and what you learned"],
    "Example: \"A customer couldn't log in even after a password reset (S). I didn't recognize the error, but I owned the ticket (T). I searched our knowledge base, tested the same steps on a test account, and found the browser was autofilling an old password. I had her clear saved passwords and use a private window (A). She logged in on the first try, and I added the fix to our internal notes, which cut similar tickets for my team (R).\""),
 ]),
])

# =====================================================================
unit("tmay", "Tell Me About Yourself", "Nail the first question", "🙋", [
 ("The Present–Past–Future formula", [
  L("It's not your life story", "\"Tell me about yourself\" really means: <b>\"Why are you a good fit for THIS job?\"</b><br><br>Use <b>Present → Past → Future</b>:<br><br>"
    "<b>Present:</b> What you're doing now (studying, certs, current role).<br>"
    "<b>Past:</b> Relevant experience that led you here.<br>"
    "<b>Future:</b> Why this job is the next step. <br><br>Aim for 60–90 seconds."),
  O("Put this answer in Present → Past → Future order:",
    ["I'm currently studying for my CompTIA A+ and working toward a cybersecurity degree.",
     "Before that, I spent several years in customer support, handling technical account issues for eBay and other clients.",
     "I'm excited about this help desk role because it combines my customer service strengths with the technical skills I'm building."],
    "Present (now) → Past (experience) → Future (why this job)."),
  Q("Which is the WORST way to start 'Tell me about yourself'?",
    ["\"I'm an IT support candidate with a strong customer service background…\"", "\"Well, I was born in… and I grew up…\"", "\"I'm currently studying for my CompTIA A+…\"", "\"I've spent several years solving customer problems…\""],
    1, "Personal life history wastes your best minute. Start with your professional present."),
  Q("How long should your answer be?", ["15 seconds", "60–90 seconds", "5 minutes", "Until they interrupt"], 1,
    "60–90 seconds is enough to hit Present, Past and Future without rambling."),
  Q("Which detail fits best in this answer for a help desk job?",
    ["Your favorite TV show", "Handling 40+ support tickets a day with high satisfaction scores", "Your political views", "Why you didn't like your last boss"],
    1, "Pick details that prove you can do the job. Keep it professional and positive."),
 ]),
 ("Career changer version", [
  L("Turn the switch into a story", "Changing careers? Make it sound <b>intentional</b>, not random:<br><br>"
    "• Name the skills that carry over (communication, troubleshooting, patience, training others).<br>"
    "• Show proof you're serious (certs, labs, degree, home projects).<br>"
    "• Connect it: \"That's why I'm going for help desk — it's where those skills meet.\""),
  Q("You were a teacher before support work. How do you mention it?",
    ["Don't mention it", "\"Teaching taught me to explain complex things simply and stay patient — skills I use every day with users.\"", "\"I quit teaching because it was exhausting.\"", "\"Teaching has nothing to do with IT.\""],
    1, "Teaching = explaining things clearly to people at different levels. That's a core help desk skill. Keep the reason for leaving positive."),
  Q("Which line best shows you're serious about IT?",
    ["\"I've always liked computers.\"", "\"I'm studying for CompTIA A+, I built a home lab with a Windows server, and I'm enrolled in a cybersecurity degree.\"", "\"I heard IT pays well.\"", "\"My friend said I should try it.\""],
    1, "Concrete actions — certs, labs, coursework — are proof. \"I like computers\" isn't."),
  W("Write your own 'Tell me about yourself' (Present → Past → Future).",
    ["Present: What are you doing/studying right now?", "Past: Which experience is most relevant to IT?", "Future: Why this role, why now?"],
    "Example: \"I'm currently building my IT skills — I'm studying for the CompTIA A+ and starting a cybersecurity degree, and I build small apps and labs to practice. Before that, I spent several years in customer support for clients like eBay, where I handled account and technical issues, worked from a ticket queue, and kept high satisfaction scores. I also worked as an executive assistant, managing tools and accounts for a digital marketing team. A help desk role is the natural next step for me: it uses the patience and communication I built in support, and lets me grow my technical skills toward a career in cybersecurity.\""),
 ]),
])

# =====================================================================
unit("hr", "Common HR Questions", "The questions almost everyone gets", "💼", [
 ("Strengths & weaknesses", [
  L("The weakness question", "\"What is your greatest weakness?\" tests <b>self-awareness</b>. A good answer:<br><br>"
    "1. Name a real but not job-breaking weakness.<br>2. Show what you're doing to improve.<br>3. Show progress.<br><br>"
    "Avoid fake weaknesses like \"I'm a perfectionist\" or \"I work too hard\"."),
  Q("Which weakness answer is best for a help desk job?",
    ["\"I don't have any weaknesses.\"", "\"I'm a perfectionist.\"", "\"I used to hesitate to ask for help, so now I set a 15-minute rule: if I'm stuck that long, I check the knowledge base or ask a senior tech.\"", "\"I'm not good with people.\""],
    2, "It's real, it's fixable, and it shows a concrete improvement plan. \"Not good with people\" would be a deal-breaker for help desk."),
  Q("Your weakness is that you're still new to Active Directory. Best way to frame it?",
    ["\"I don't know AD at all, sorry.\"", "\"I'm newer to Active Directory, so I set up a practice lab with Windows Server and I'm going through user, group and password reset tasks.\"", "\"AD isn't important.\"", "\"I'll learn it if you make me.\""],
    1, "Honest + actively improving = a strong answer."),
  L("The strength question", "\"What's your greatest strength?\" Pick <b>one</b> strength that matters for the job, then prove it with a quick example.<br><br>"
    "Formula: <b>Strength → Proof → Why it helps here</b>."),
  Q("Which strength answer is strongest?",
    ["\"I'm a hard worker.\"", "\"Staying calm with frustrated users — at my last job I handled escalated calls and kept a 95% satisfaction score, which matters a lot on a busy help desk.\"", "\"I'm good at everything.\"", "\"I'm a people person.\""],
    1, "Specific strength + proof + connection to the role."),
 ]),
 ("Why you? Why us?", [
  L("\"Why should we hire you?\"", "Give them <b>3 reasons</b> that match the job posting:<br><br>"
    "1. A skill they need (customer service / troubleshooting)<br>2. Proof (experience, metrics)<br>3. Something extra (certs in progress, eagerness to learn, reliability)<br><br>Close with enthusiasm."),
  Q("\"Why do you want to work here?\" Best answer?",
    ["\"I need a job.\"", "\"You're hiring.\"", "\"I like that your IT team supports healthcare clinics — I want my work to help people directly, and your posting mentions training and growth into security.\"", "\"The pay is good.\""],
    2, "Show you researched them and connect what they offer to your goals."),
  Q("\"Why are you leaving your current job?\" Which is best?",
    ["\"My boss was terrible.\"", "\"I'm looking for a role where I can grow my technical skills and move toward cybersecurity.\"", "\"I was bored.\"", "\"I don't want to talk about it.\""],
    1, "Stay positive and future-focused. Never criticize past employers."),
  Q("You have a gap in your work history. What's the best approach?",
    ["Lie about the dates", "Briefly and honestly explain, then pivot to what you did to grow (studying, certs, projects)", "Refuse to answer", "Give a long, detailed explanation"],
    1, "Keep it short and honest (family, health, relocation, school), then focus on how you've been preparing for this role."),
  Q("\"Where do you see yourself in five years?\" For a help desk role, best answer?",
    ["\"In your job.\"", "\"Running my own company.\"", "\"Growing from help desk into a security role — after mastering support here, earning Security+ and taking on more responsibility.\"", "\"I don't know.\""],
    2, "Show ambition that fits their company and shows you'll grow, not leave in 3 months."),
 ]),
 ("Salary & logistics", [
  L("Talking money", "When asked about pay early:<br><br>"
    "• Research the range first (job posting, Glassdoor, Indeed, LinkedIn salary).<br>"
    "• Give a <b>range</b> based on research, not a single number.<br>"
    "• You can say: \"I'm flexible and looking at the whole package, but based on my research, roles like this pay around $X–$Y.\"<br><br>"
    "Many US states and cities now require pay ranges in job postings — check the listing first."),
  Q("A recruiter asks your salary expectations on the first call. Best response?",
    ["\"Whatever you want to pay me.\"", "\"Based on my research for help desk roles in this area, I'm looking for around $X–$Y, but I'm flexible depending on the full package.\"", "\"A million dollars.\"", "Hang up"],
    1, "A researched range shows professionalism and leaves room to negotiate."),
  Q("They ask if you have questions about schedule and shifts. Should you ask?",
    ["No, it looks lazy", "Yes — asking about shifts, on-call and training is normal and smart", "Only after you get an offer", "Only if they bring it up twice"],
    1, "Logistics questions are expected in the recruiter screen. It's better to learn about night shifts or on-call now."),
 ]),
])

# =====================================================================
unit("helpdesk", "Help Desk Technical", "Show you can troubleshoot", "🛠️", [
 ("The troubleshooting method", [
  L("CompTIA's troubleshooting steps", "Interviewers love candidates who follow a method. CompTIA A+ uses these steps:<br><br>"
    "1. <b>Identify the problem</b> (ask questions, check what changed)<br>"
    "2. <b>Establish a theory</b> of probable cause (question the obvious)<br>"
    "3. <b>Test the theory</b> to find the cause<br>"
    "4. <b>Plan and implement</b> the fix<br>"
    "5. <b>Verify</b> full functionality + prevent it happening again<br>"
    "6. <b>Document</b> findings, actions and outcomes"),
  O("Put the troubleshooting steps in order:",
    ["Identify the problem", "Establish a theory of probable cause", "Test the theory", "Plan and implement the solution", "Verify full system functionality", "Document findings, actions and outcomes"],
    "Saying these steps out loud in a scenario question instantly shows structure."),
  Q("What's usually the FIRST thing you do when a user reports a problem?",
    ["Reimage the computer", "Ask questions to identify the problem: what happened, when, what changed, any error messages?", "Escalate to Tier 2", "Restart the server"],
    1, "Gather information first. \"What changed?\" solves a surprising number of tickets."),
  Q("Why is documenting the ticket so important?",
    ["It isn't — fixing is all that matters", "So the next tech (or you) can solve it faster, spot patterns, and the company has a record", "Only to make the ticket longer", "Because managers like reading"],
    1, "Good notes build the knowledge base and help spot recurring problems."),
  Q("\"Question the obvious\" means…",
    ["Assume the user is lying", "Check simple causes first: is it plugged in, powered on, connected, the right account?", "Skip easy steps to save time", "Ask the manager"],
    1, "Simple causes are common. Checking them first saves time — just ask politely."),
 ]),
 ("Accounts & passwords", [
  L("The #1 help desk ticket", "Password resets and account lockouts are a huge part of help desk work, usually in <b>Active Directory (AD)</b> or Microsoft Entra ID (formerly Azure AD).<br><br>"
    "Key steps: <b>verify identity first</b>, check if the account is locked vs. password expired, unlock/reset, have the user set a new password, and check for the cause (e.g., an old password saved on a phone)."),
  Q("A caller says they're the CEO and need their password reset NOW. What do you do first?",
    ["Reset it immediately — it's the CEO", "Verify their identity using the company's verification process", "Hang up", "Email the new password to any address they give you"],
    1, "Always verify identity — urgency and authority are classic social engineering tricks. Follow procedure politely for everyone."),
  Q("A user's account keeps locking out every few minutes after a password change. Likely cause?",
    ["Their monitor is broken", "An old password saved on another device (phone email, mapped drive) keeps trying to log in", "The internet is down", "The keyboard is in the wrong language"],
    1, "Saved old credentials on phones, mapped drives or apps are a classic cause of repeated lockouts."),
  Q("What is Active Directory used for?",
    ["Editing photos", "Centrally managing users, computers, groups and permissions in a Windows network", "Browsing the web", "Writing documents"],
    1, "AD is the directory service most companies use to manage who can log in and what they can access."),
  Q("What is MFA?",
    ["Multiple File Access", "Multi-Factor Authentication: proving identity with two or more factors, like a password plus a phone code", "A type of malware", "A Microsoft font"],
    1, "MFA combines something you know, have, or are. Expect MFA reset/setup tickets at help desk."),
 ]),
 ("Networking basics they ask", [
  L("Networking in plain English", "<b>IP address</b> — a device's address on the network.<br>"
    "<b>DHCP</b> — automatically hands out IP addresses.<br>"
    "<b>DNS</b> — turns names (google.com) into IP addresses.<br>"
    "<b>Default gateway</b> — the router that leads off your network.<br><br>"
    "Useful commands: <b>ipconfig /all</b>, <b>ping</b>, <b>nslookup</b>, <b>tracert</b>, <b>ipconfig /release</b> & <b>/renew</b>, <b>ipconfig /flushdns</b>."),
  Q("A user's IP address starts with 169.254. What does that tell you?",
    ["They're on the fastest network", "The PC couldn't get an address from DHCP (it's an APIPA self-assigned address)", "DNS is working perfectly", "They have a virus"],
    1, "169.254.x.x is APIPA — Windows assigns it when it can't reach a DHCP server. Check the cable/Wi-Fi, then try ipconfig /release and /renew."),
  Q("A user can reach websites by IP address but not by name. What's the likely problem?",
    ["DNS", "The monitor", "The printer driver", "The keyboard"], 0,
    "If IPs work but names don't, name resolution (DNS) is failing. Try nslookup and ipconfig /flushdns."),
  Q("Which command shows a Windows PC's IP address, gateway and DNS servers?",
    ["ping", "ipconfig /all", "chkdsk", "dir"], 1, "ipconfig /all shows the full network configuration."),
  Q("Match the port: HTTPS uses…", ["21", "25", "443", "3389"], 2,
    "HTTPS = 443. Other common ones: HTTP 80, SSH 22, DNS 53, RDP 3389, SMTP 25."),
  Q("Which port does Remote Desktop (RDP) use?", ["22", "53", "80", "3389"], 3, "RDP uses TCP 3389."),
  O("A user has no internet. Put these checks in a sensible order:",
    ["Ask if anything changed and if others are affected", "Check the physical connection or Wi-Fi", "Run ipconfig to check for a valid IP address", "Ping the default gateway", "Test DNS with nslookup or by browsing to a site"],
    "Work from the user outward: info → physical → IP → gateway → DNS. This is the bottom-up approach interviewers love."),
 ]),
 ("Common ticket scenarios", [
  Q("A user says their computer is 'slow'. Good first questions?",
    ["\"Did you break it?\"", "\"Since when? All programs or one? Did anything change, like an update or new software?\"", "\"Have you tried buying a new one?\"", "No questions — reimage it"],
    1, "Clarify scope and timing first. Then check Task Manager for CPU/memory/disk usage, startup apps and pending updates."),
  Q("Where would you check what's using all the CPU and memory on Windows?",
    ["Task Manager", "Paint", "Calculator", "Notepad"], 0, "Task Manager (Ctrl+Shift+Esc) shows processes, performance and startup apps."),
  Q("A whole department can't print, but one person's PC works fine. Where would you look first?",
    ["Each person's keyboard", "The printer or print server/queue, since many users are affected", "The CEO's laptop", "The Wi-Fi password"],
    1, "When many users share the problem, look at the shared resource: printer, print queue/spooler, or network path."),
  Q("A user clicked a link in a suspicious email and entered their password. What should you do?",
    ["Tell them not to worry", "Treat it as a security incident: reset the password, check MFA, and report to security per company policy", "Delete the email and move on", "Wait to see what happens"],
    1, "Speed matters. Reset credentials, check sign-ins, and follow the incident reporting process. Never blame the user — you want people to report quickly."),
  Q("You can't solve a ticket after trying everything you know. What now?",
    ["Close the ticket", "Tell the user it's impossible", "Document what you tried, escalate to Tier 2 per process, and keep the user updated", "Keep trying for 5 hours"],
    1, "Escalating with good notes is a skill, not a failure. Interviewers want to hear that you know when and how to escalate."),
  Q("The interviewer asks a technical question you don't know. Best answer?",
    ["Make something up confidently", "\"I'm not sure, but here's how I'd find out: I'd check our knowledge base and documentation, test in a safe way, and ask a senior tech if needed.\"", "Stay silent", "Change the subject"],
    1, "Honesty + a process to find the answer is exactly what help desk needs. Guessing wrong is worse than saying you'd look it up."),
 ]),
])

# =====================================================================
unit("service", "Customer Service Scenarios", "Your superpower in IT", "🎧", [
 ("Handling upset users", [
  L("De-escalation basics", "Many help desks teach a simple pattern like <b>LAST</b>:<br><br>"
    "<b>L</b>isten — let them explain without interrupting<br>"
    "<b>A</b>pologize — for the trouble, not blame<br>"
    "<b>S</b>olve — fix it or give a clear plan<br>"
    "<b>T</b>hank — thank them for their patience<br><br>Tone matters more than words."),
  O("Put the de-escalation steps in order:", ["Listen", "Apologize", "Solve", "Thank"], "LAST: Listen, Apologize, Solve, Thank."),
  Q("A user is yelling that IT 'never fixes anything'. Best first response?",
    ["\"That's not true.\"", "Let them finish, then: \"I'm sorry this keeps happening — that's really frustrating. Let's get it fixed. Can you tell me what you're seeing?\"", "Put them on hold", "Yell back"],
    1, "Acknowledge the emotion, then move to solving. Never argue."),
  Q("Which phrase is best for a non-technical user?",
    ["\"Your DHCP lease expired and the NIC got an APIPA address.\"", "\"Your computer lost its connection to the network. I'm going to reconnect it — it'll take about a minute.\"", "\"It's a layer 3 issue.\"", "\"It's complicated.\""],
    1, "Explain what happened, what you're doing and how long it takes — in plain words."),
  Q("You promised to call a user back today, but the fix will take until tomorrow. What do you do?",
    ["Don't call — they'll figure it out", "Call or message them before the end of the day with an update and a new time", "Close the ticket", "Wait until it's fixed"],
    1, "Keeping promises builds trust, even when the news isn't great."),
 ]),
 ("Prioritizing & escalation", [
  L("Priority = impact + urgency", "Help desks prioritize tickets by <b>impact</b> (how many people/how critical) and <b>urgency</b> (how soon it matters).<br><br>"
    "Example: the whole sales team can't log in &gt; one person's mouse is slow."),
  O("Prioritize these tickets (highest first):",
    ["Company email is down for everyone", "Payroll manager can't access payroll on payday", "One user's second monitor flickers", "Request to install a new desktop wallpaper"],
    "Widest business impact first, then time-critical single users, then minor issues and requests."),
  Q("An executive wants their non-urgent request done before an outage affecting 50 users. What do you say?",
    ["Drop everything for the executive", "Politely explain the outage is being handled first and give a time for their request — and follow your team's escalation rules", "Ignore the executive", "Do both badly"],
    1, "Follow priority rules, communicate clearly, and loop in your lead if there's pressure."),
  Q("When should you escalate a ticket?",
    ["Never — escalating looks bad", "When it's beyond your access or skill, it's taking longer than the SLA allows, or it's a security issue", "Every ticket, immediately", "Only on Fridays"],
    1, "Escalation is part of the process. Escalate with clear notes so Tier 2 doesn't repeat your steps."),
  W("Answer with STAR: 'Tell me about a time you had to juggle many urgent requests.'",
    ["Situation: a busy queue, peak season, outage…", "Task: what you had to keep under control", "Action: how you prioritized and communicated", "Result: what happened (metrics if possible)"],
    "Example: \"During a holiday rush on my support team, our queue jumped from about 80 to over 200 tickets a day (S). I had to keep my tickets within our 24-hour SLA (T). I sorted my queue by impact — account lockouts and payment problems first — used saved replies for repeat issues, and flagged a pattern of the same login bug to my lead so it could be fixed at the source (A). I stayed within SLA the whole season, and the bug fix cut those tickets by about half the next week (R).\""),
 ]),
])

# =====================================================================
unit("cyber", "Cybersecurity Interview Basics", "Entry-level security questions", "🛡️", [
 ("Core security concepts", [
  L("The CIA triad", "The most famous security interview question.<br><br>"
    "<b>Confidentiality</b> — only the right people can see data (encryption, access control).<br>"
    "<b>Integrity</b> — data isn't changed without permission (hashing, checksums).<br>"
    "<b>Availability</b> — systems are up when needed (backups, redundancy)."),
  Q("A ransomware attack locks a hospital's files. Which part of the CIA triad is hit most directly?",
    ["Confidentiality", "Integrity", "Availability", "None"], 2,
    "Ransomware's main impact is making data unavailable (though many groups now also steal data, which hits confidentiality too)."),
  Q("Hashing a file to make sure it wasn't changed protects…", ["Confidentiality", "Integrity", "Availability", "Authentication"], 1,
    "Hashes verify integrity: if the file changes, the hash changes."),
  Q("What is the principle of least privilege?",
    ["Give everyone admin rights", "Users get only the access they need to do their job — nothing more", "Only managers get computers", "Passwords should be short"],
    1, "Least privilege limits the damage if an account is compromised."),
  Q("What's the difference between a vulnerability and a threat?",
    ["They're the same", "A vulnerability is a weakness; a threat is something that could exploit it", "A threat is a weakness; a vulnerability is an attacker", "Vulnerabilities only exist in hardware"],
    1, "Risk is often described as threat × vulnerability (× impact)."),
  Q("Encryption mainly protects…", ["Confidentiality", "Availability", "Printer speed", "Integrity only"], 0,
    "Encryption keeps data unreadable to anyone without the key."),
 ]),
 ("SOC & incident response", [
  L("What a SOC does", "A <b>Security Operations Center (SOC)</b> monitors for threats 24/7.<br><br>"
    "<b>Tier 1 analysts</b> watch alerts in a <b>SIEM</b> (like Splunk or Microsoft Sentinel), triage them, filter false positives, and escalate real incidents.<br><br>"
    "Help desk experience helps: you already know tickets, users, AD and calm communication."),
  O("Put the NIST incident response lifecycle (SP 800-61) in order:",
    ["Preparation", "Detection & Analysis", "Containment, Eradication & Recovery", "Post-Incident Activity (lessons learned)"],
    "This classic lifecycle is still widely asked in interviews. (NIST's 2025 update maps it to the CSF 2.0 functions, but these four phases are what most interviewers expect.)"),
  Q("What is a SIEM?",
    ["A type of firewall cable", "A tool that collects and correlates logs from many systems to detect suspicious activity", "An antivirus for phones", "A password manager"],
    1, "SIEM = Security Information and Event Management. It's the main tool of a SOC analyst."),
  Q("An alert shows 50 failed logins on one account in 2 minutes from a foreign IP. What's this likely?",
    ["Normal activity", "A brute-force or password-spraying attempt", "A printer error", "A DNS update"],
    1, "Many failed logins in a short time from an unusual location suggests brute force. Check if any login succeeded, then follow the playbook."),
  Q("What's a false positive?",
    ["A real attack that was missed", "An alert that fires on harmless activity", "A virus that's positive", "A successful login"],
    1, "Tier 1 spends a lot of time separating false positives from real threats. A missed real attack is a false negative."),
  Q("How would you check if an email is phishing?",
    ["Click the link to see where it goes", "Check the sender address and domain, hover over links, look at headers, urgency and attachments — then report it", "Reply and ask if it's real", "Forward it to everyone"],
    1, "Never click — inspect safely. Sandboxes and tools like VirusTotal help analysts check links and files."),
 ]),
 ("Why cybersecurity?", [
  L("They will ask 'why security?'", "Have a genuine, specific reason. Good ingredients:<br><br>"
    "• A moment that sparked it (a scam you saw at work, a phishing ticket)<br>"
    "• What you've done since (labs, TryHackMe, certs, degree)<br>"
    "• What you want to protect (people, businesses, customers)"),
  Q("Which 'Why cybersecurity?' answer is strongest?",
    ["\"It pays a lot.\"", "\"Hackers are cool.\"", "\"In customer support I saw people lose money to account takeovers. That pushed me to learn how attacks work — I'm doing TryHackMe labs, studying for Security+, and I want to help stop those attacks.\"", "\"I don't know, everyone's doing it.\""],
    2, "Personal motivation + proof of effort + a goal of protecting people."),
  Q("How do you show security experience if you've never had a security job?",
    ["You can't", "Home lab projects, TryHackMe/Hack The Box rooms, CTFs, certs, a GitHub or blog writing up what you learned", "Say you hacked a company", "Lie on your resume"],
    1, "Projects you can talk about in detail are real experience. Write them up so interviewers can see them."),
  W("Write your answer: 'Why do you want to work in cybersecurity?'",
    ["What sparked your interest?", "What have you done to learn (labs, certs, degree)?", "What do you want to protect or achieve?"],
    "Example: \"Working in customer support, I helped people whose accounts were taken over, and I saw how much stress and money that cost them. I wanted to be on the side that stops it. Since then I've started a cybersecurity degree, I'm studying for CompTIA Security+, and I practice in labs on TryHackMe and my own home lab. Help desk is where I want to start, because it teaches the systems and users I'll be protecting — and my goal is to grow into a SOC analyst role.\""),
 ]),
])

# =====================================================================
unit("intern", "Landing a Cyber Internship", "Your foot in the door", "🎓", [
 ("Finding internships", [
  L("Where internships come from", "• <b>Your school</b> — career center, Handshake, student portal job boards<br>"
    "• <b>LinkedIn & Indeed</b> — search \"cybersecurity intern\", \"IT intern\", \"SOC intern\"<br>"
    "• <b>Government programs</b> — USAJOBS Pathways, state agencies<br>"
    "• <b>Local businesses & MSPs</b> — managed service providers often take IT interns<br>"
    "• <b>Networking</b> — local ISSA/ISC2/OWASP chapters, BSides conferences, Discord communities<br><br>"
    "Big companies often post summer internships in the fall — apply early."),
  Q("When do many large companies open applications for summer internships?",
    ["The week before summer", "Months ahead — often in the fall before", "Only in July", "They never post them"],
    1, "Many big programs recruit 6–9 months ahead. Smaller companies hire closer to the start date, so keep checking."),
  Q("You're an online student with no internship listings at your school. Best move?",
    ["Give up on internships", "Use Handshake/LinkedIn, contact local MSPs and nonprofits, check government Pathways programs, and network with local security groups", "Only apply to one big company", "Wait for someone to email you"],
    1, "Cast a wide net. Remote and small-company internships are very real options."),
  Q("A small local IT company (MSP) has no internship posted. What can you do?",
    ["Nothing", "Send a short, polite message offering to help part-time, mention your skills and studies, and ask for a quick call", "Show up and demand a job", "Send the same generic email 20 times"],
    1, "Many small shops don't post internships but will say yes to a motivated student who asks professionally."),
 ]),
 ("Standing out as a candidate", [
  L("What intern recruiters look for", "They don't expect experience — they look for <b>potential</b>:<br><br>"
    "• Curiosity and projects you did on your own<br>• Basic knowledge (networking, Linux, security concepts)<br>"
    "• Communication and reliability<br>• Certs in progress (A+, Network+, Security+, ISC2 CC)"),
  Q("Which resume line is strongest for a cyber internship?",
    ["\"Interested in cybersecurity.\"", "\"Built a home lab with a Windows Server domain controller and a Kali VM; practiced detecting brute-force logins using Windows Event Logs.\"", "\"Good with computers.\"", "\"Watched hacking movies.\""],
    1, "Specific projects with tools and outcomes give interviewers something to ask about."),
  Q("The interviewer says 'Tell me about a project.' What makes a great answer?",
    ["Listing every tool you've ever heard of", "Use STAR: why you built it, what you did step by step, what you learned or found", "Saying you haven't done any", "Talking about a group project where you did nothing"],
    1, "Projects are your experience. Tell them as STAR stories."),
  Q("Which free certification is designed for people starting out in cybersecurity?",
    ["CISSP", "ISC2 Certified in Cybersecurity (CC)", "OSCP", "CISM"], 1,
    "ISC2 CC is an entry-level cert, and ISC2 has offered free training and exams for it. CISSP, OSCP and CISM require experience or are advanced."),
  W("Write a 3-sentence answer: 'Why should we pick you for this internship?'",
    ["Your relevant background", "Proof you're learning (projects, certs, degree)", "What you'll bring to their team"],
    "Example: \"I bring years of customer support experience, so I'm comfortable working tickets, explaining technical issues and staying calm with users. I'm studying cybersecurity, working toward Security+, and I practice regularly in my home lab and on TryHackMe. I'm reliable, I learn fast, and I'll take every task seriously — from documentation to alert triage — because I want to turn this internship into a career.\""),
 ]),
 ("From internship to job", [
  Q("Best way to turn an internship into a full-time offer?",
    ["Do the minimum", "Be reliable, ask good questions, document your work, ask for feedback, and tell your manager you'd love to stay", "Keep quiet about wanting a job", "Only talk to other interns"],
    1, "Make your interest clear and make yourself easy to hire."),
  Q("At the end of your internship you have no offer. What's a smart move?",
    ["Disappear", "Ask your manager for a LinkedIn recommendation and to be a reference, and stay in touch", "Complain on social media", "Delete it from your resume"],
    1, "References and connections from internships often lead to jobs later."),
  O("Order these first-week intern habits:",
    ["Learn your team's tools and ticket process", "Ask your manager what success looks like", "Take notes and document everything you learn", "Share a short progress update at the end of the week"],
    "Learn the environment, clarify expectations, document, communicate. Managers remember interns who communicate."),
 ]),
])

# =====================================================================
unit("closing", "Closing the Interview", "Finish strong and follow up", "🤝", [
 ("Questions to ask them", [
  L("Always have questions", "\"Do you have any questions for us?\" — <b>never say no</b>. Good questions show interest:<br><br>"
    "• \"What does a typical day look like for this role?\"<br>"
    "• \"What ticketing system and tools does the team use?\"<br>"
    "• \"How do you train new help desk staff?\"<br>"
    "• \"What does success look like in the first 90 days?\"<br>"
    "• \"Is there a path to grow into security or sysadmin roles?\""),
  Q("Which question is best to ask at the end?",
    ["\"How soon can I take vacation?\"", "\"What does success look like in the first 90 days?\"", "\"What does your company do?\"", "\"No questions.\""],
    1, "It shows you're already thinking about doing well. \"What does your company do?\" shows you didn't research."),
  Q("Is it okay to ask about growth into cybersecurity during a help desk interview?",
    ["No, never", "Yes — framed as wanting to grow with them after mastering the help desk role", "Only in the first minute", "Only if you demand a promotion"],
    1, "Managers like ambitious people who plan to grow inside the company."),
 ]),
 ("After the interview", [
  O("Put your after-interview steps in order:",
    ["Write down the questions they asked and how you answered", "Send a thank-you email within 24 hours", "Follow up politely if you haven't heard back by their timeline", "Keep applying to other jobs while you wait"],
    "Reflect, thank, follow up, and keep momentum."),
  Q("What should a thank-you email include?",
    ["A long essay", "Thanks, one specific thing you enjoyed discussing, a reminder of why you're a fit, and your excitement", "A request for the salary", "Just 'thx'"],
    1, "Keep it short, specific and professional."),
  Q("You didn't get the job. Best response?",
    ["Ignore the email", "Thank them, ask if they have any feedback, and say you'd love to be considered for future roles", "Argue with the decision", "Post about it angrily"],
    1, "Staying gracious keeps the door open — many people get hired for the next opening."),
  W("Write a short thank-you email after a help desk interview.",
    ["Thank them by name", "Mention one specific thing you discussed", "Restate your fit in one sentence", "End with enthusiasm"],
    "Example:\nSubject: Thank you — Help Desk Technician interview\n\nHi Maria,\n\nThank you for taking the time to talk with me today about the Help Desk Technician role. I enjoyed hearing how your team is rolling out the new self-service portal — it sounds like a great way to cut down on password tickets.\n\nMy customer support background and the A+ training I'm completing would let me help users quickly and patiently from day one. I'm excited about the chance to join your team.\n\nBest regards,\nKristine Green"),
 ]),
])
