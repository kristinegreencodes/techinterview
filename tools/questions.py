# Interview question bank for HireReady (Answers tab + Mock Interview).
# Each entry: category, question, why they ask, how to answer, example answer, star (behavioral?)

CATS = ["HR & General", "Behavioral (STAR)", "Help Desk Technical", "Help Desk Scenarios", "Cybersecurity", "Internship"]

Qs = []
def q(cat, question, why, how, model, star=False):
    Qs.append({"id": f"q{len(Qs)+1}", "cat": cat, "q": question, "why": why, "how": how, "model": model, "star": star})

H, B, T, S, C, I = CATS

# ---------------- HR & General ----------------
q(H, "Tell me about yourself.",
  "It's the warm-up, but it sets the first impression. They want a quick summary of why you fit this job.",
  "Present → Past → Future in 60–90 seconds. Only include what's relevant to the role. End by connecting to this job.",
  "I'm currently building my IT career — I'm studying for the CompTIA A+ and starting a cybersecurity degree, and I practice with home labs and small apps I build myself. Before this, I spent several years in customer support for clients like eBay, working from a ticket queue, solving account and technical issues, and keeping high satisfaction scores. I also worked as an executive assistant, managing tools and accounts for a marketing team. Help desk is the perfect next step: it uses the patience and communication I've built, and lets me grow my technical skills toward cybersecurity.")
q(H, "Why do you want to work here?",
  "They want to know you chose them on purpose and aren't just applying everywhere.",
  "Mention something specific you learned about the company (customers, mission, growth, training) and connect it to your goals.",
  "I looked into your team and liked that you support [type of clients] — I enjoy work where helping one person helps a whole business keep running. Your posting also mentions training and a path into security, which matches exactly where I want to grow.")
q(H, "Why should we hire you?",
  "They're asking you to sell yourself in under a minute.",
  "Give 2–3 reasons tied to the job posting, each with a bit of proof. Close with enthusiasm.",
  "Three reasons. First, I have years of real customer support experience — ticket queues, upset users and metrics are familiar to me. Second, I'm building the technical side fast: A+ studies, a cybersecurity degree and hands-on labs. Third, I'm reliable and I document well, so the people after me can solve problems faster. I'd be ready to take calls quickly and keep growing.")
q(H, "What is your greatest weakness?",
  "They're testing honesty and self-awareness, not looking for perfection.",
  "Name a real, non-critical weakness, what you're doing about it, and the progress you've made. Avoid 'I'm a perfectionist'.",
  "I'm still newer to some enterprise tools like Active Directory. To close that gap I set up a practice lab with Windows Server, and I've been practicing user creation, group membership and password resets. I'm getting faster every week, and I'll keep using the lab to practice anything new I see on the job.")
q(H, "What is your greatest strength?",
  "They want one strength that matters for this job — and proof.",
  "Strength → proof (example or metric) → why it helps in this role.",
  "Staying calm and clear with frustrated people. In customer support I handled escalated calls regularly and kept strong satisfaction scores. On a help desk, users are often stressed when they call, so being patient and explaining things simply really matters.")
q(H, "Where do you see yourself in five years?",
  "They want to see ambition that fits their company — and that you won't leave right away.",
  "Show growth inside their organization: master this role, earn certifications, take on more responsibility.",
  "In five years I see myself in a security-focused role, like a SOC analyst. To get there I want to master help desk first — learn your systems and users really well — while earning Security+ and growing into more advanced tickets. I'd love to do that growth here.")
q(H, "Why are you leaving your current job? / Why the career change?",
  "They're checking for red flags and whether your move makes sense.",
  "Stay positive and future-focused. Never criticize a past employer. Explain the change as intentional.",
  "I've enjoyed solving people's problems in customer support, and the part I liked most was the technical troubleshooting. So I decided to make it my career — I'm studying for certifications and a cybersecurity degree, and help desk is the natural place to start.")
q(H, "What are your salary expectations?",
  "They're checking whether you fit the budget.",
  "Research the range first (posting, Glassdoor, Indeed). Give a range and show flexibility.",
  "Based on my research for help desk roles in this area, I'm looking for around $X to $Y per hour. I'm flexible, and I'm also interested in the training and growth this role offers, so I'm happy to talk about the full package.")
q(H, "Do you have any questions for us?",
  "Not asking anything looks like low interest.",
  "Always ask 2–3. Focus on the role, team, training and success — not vacation or perks first.",
  "Yes — what does a typical day look like for someone in this role? How do you train new team members, and what tools and ticketing system do you use? And what does success look like in the first 90 days?")
q(H, "How do you keep your technical skills up to date?",
  "IT changes constantly — they want self-learners.",
  "Name concrete habits: courses, labs, certs, videos, communities, projects.",
  "I study a little every day. Right now I'm working through CompTIA A+ material, I watch Professor Messer and other study videos, and I practice in a home lab. I also build small study apps for myself, which forces me to really understand the topics.")

# ---------------- Behavioral (STAR) ----------------
q(B, "Tell me about a time you dealt with a difficult customer.",
  "Help desk is customer service. They want to see patience and de-escalation.",
  "STAR. Show listening, empathy, a clear fix and a positive result.",
  "S: A seller called in angry because her listings were removed right before a holiday sale. T: I needed to calm her down and see if we could restore them fast. A: I let her vent, apologized for the stress, repeated the problem back, then found a single keyword had triggered a policy flag. I walked her through editing it and submitted a review. R: Her listings were back within two hours, she thanked me in the survey, and I shared the keyword issue with my lead so others could solve it faster.", True)
q(B, "Tell me about a time you solved a difficult problem.",
  "They want to see your problem-solving process.",
  "STAR, with most time on the steps you took (Action). Mention how you narrowed it down.",
  "S: A customer couldn't log in even after a password reset. T: I owned the ticket and needed to find the cause. A: I checked the knowledge base, reproduced the steps on a test account and noticed the browser was autofilling an old password. I had her clear saved passwords and log in through a private window. R: She logged in on the first try, and I added the fix to our team notes, which reduced repeat tickets.", True)
q(B, "Tell me about a time you made a mistake.",
  "They're testing honesty and accountability.",
  "Pick a real but recoverable mistake. Own it, explain how you fixed it, and what you changed afterward.",
  "S: During a busy shift I sent a customer the wrong refund instructions. T: I had to fix it before it caused a problem. A: As soon as I noticed, I called her back, apologized, gave the right steps and stayed on the line while she finished. R: She completed it correctly, and I started using a short checklist before closing tickets — I haven't repeated that mistake.", True)
q(B, "Tell me about a time you had to learn something quickly.",
  "IT changes fast. They want fast learners.",
  "STAR: the new thing, your deadline, how you learned it, the outcome.",
  "S: Our team switched to a new ticketing system with two weeks' notice. T: I needed to be ready to help teammates on day one. A: I watched the vendor training, practiced in the test environment and wrote a one-page cheat sheet. R: We went live with no missed tickets, and my cheat sheet became part of new-hire training.", True)
q(B, "Tell me about a time you worked under pressure or with many priorities.",
  "Help desks get busy. They want to see how you prioritize.",
  "STAR: describe the pressure, how you decided what came first, and how you communicated.",
  "S: During a holiday rush our queue more than doubled. T: I had to stay within our 24-hour response target. A: I sorted tickets by impact — lockouts and payment issues first — used templates for repeat questions, and flagged a recurring bug to my lead. R: I stayed within target all season, and the bug fix cut those tickets by about half.", True)
q(B, "Tell me about a time you went above and beyond.",
  "They want people who care about the outcome, not just closing tickets.",
  "Pick something extra you did that had a lasting impact.",
  "S: I noticed many new reps struggled with the same account-recovery process. T: It wasn't my job, but it was hurting our response times. A: I wrote a step-by-step guide with screenshots and shared it with my lead. R: It was added to onboarding, and new reps started closing those tickets faster.", True)
q(B, "Tell me about a time you disagreed with a coworker or manager.",
  "They're checking teamwork and professionalism.",
  "Show respectful communication, focus on the goal, and a good outcome. Never trash the other person.",
  "S: A teammate wanted to close tickets as soon as a fix was sent, before confirming it worked. T: I thought it would cause reopened tickets. A: I asked to talk privately, showed a few examples that had been reopened, and suggested a quick follow-up message instead. R: We tried it for a week, reopened tickets dropped, and the team kept the change.", True)
q(B, "Tell me about a time you explained something technical to a non-technical person.",
  "Help desk is translation between tech and people.",
  "Show how you simplified: analogies, plain words, checking understanding.",
  "S: An older customer was confused about two-factor authentication. T: She needed to set it up to protect her account. A: I compared it to needing both a key and a code to open a door, then walked her through each tap while she shared what she saw on screen. R: She set it up herself and said it was the first time someone made it make sense.", True)
q(B, "Tell me about a time you worked as part of a team.",
  "IT is a team sport — escalations, handoffs, shifts.",
  "Show your specific contribution and how it helped the team's result.",
  "S: Our support team was missing its satisfaction target. T: As one of the more experienced reps, I wanted to help us recover. A: I shared my most effective replies, offered to shadow two newer reps, and we started a short weekly huddle about tricky tickets. R: Our team score improved over the next month, and the huddle became a regular meeting.", True)

# ---------------- Help Desk Technical ----------------
q(T, "Walk me through how you troubleshoot a problem.",
  "They want a structured method, not random guessing.",
  "Use the CompTIA steps: identify the problem → theory → test → plan & fix → verify → document.",
  "First I identify the problem — I ask the user what happened, when it started, what changed and whether others are affected. Then I form a theory, starting with the simple stuff, and test it. Once I find the cause, I plan and apply the fix, verify everything works for the user, and think about how to prevent it. Last, I document what I found and did in the ticket so the next person can solve it faster.")
q(T, "What is DNS? What is DHCP?",
  "Two of the most common networking questions for help desk.",
  "Give simple definitions and a troubleshooting tip for each.",
  "DNS turns names like google.com into IP addresses — like a phone book. If a user can reach sites by IP but not by name, DNS is likely the problem. DHCP automatically gives devices an IP address, gateway and DNS settings. If a PC shows a 169.254 address, it couldn't reach DHCP.")
q(T, "What does a 169.254.x.x IP address mean?",
  "Classic troubleshooting knowledge check.",
  "Explain APIPA and what you'd do next.",
  "It's an APIPA address — Windows assigns it to itself when it can't get an address from a DHCP server. I'd check the cable or Wi-Fi connection, then run ipconfig /release and ipconfig /renew, and if it still fails, check whether other users have the same issue, which would point to the DHCP server or network.")
q(T, "What is Active Directory?",
  "Most companies use AD or Entra ID; you'll work in it daily.",
  "Define it and give examples of help desk tasks in AD.",
  "Active Directory is Microsoft's directory service for managing users, computers, groups and permissions in a Windows domain. At help desk I'd use it to unlock accounts, reset passwords, check group membership and see if an account is disabled or expired.")
q(T, "A user's account keeps getting locked out. What do you check?",
  "Very common real ticket.",
  "Verify identity, unlock, then look for the cause.",
  "After verifying their identity, I'd unlock the account and check whether the password recently changed. Repeated lockouts are often caused by an old password saved somewhere — a phone's email app, a mapped drive, a saved Wi-Fi or VPN profile. I'd have them update or remove those, and if it continues I'd check the lockout source in the logs or escalate.")
q(T, "What commands do you use to troubleshoot network issues on Windows?",
  "Checks hands-on familiarity.",
  "Name the command and what each tells you.",
  "ipconfig /all to see the IP, gateway and DNS settings; ping to test if I can reach the gateway or a server; tracert to see where traffic stops; nslookup to test DNS; and ipconfig /release, /renew and /flushdns to refresh the address or DNS cache.")
q(T, "What's the difference between RAM and storage?",
  "Basic hardware knowledge.",
  "Simple definitions plus why it matters for a slow PC.",
  "RAM is short-term memory the computer uses while programs are running — it's cleared when you power off. Storage, like an SSD or hard drive, keeps your files and programs long-term. A PC with too little RAM can feel slow when many programs are open.")
q(T, "What is a VPN and why would a user need one?",
  "Remote work makes VPN tickets common.",
  "Define it and connect it to help desk tickets.",
  "A VPN creates an encrypted tunnel from the user's device to the company network, so remote workers can securely reach internal resources like file shares. Common tickets are connection failures, expired credentials or MFA prompts, so I'd check their internet first, then their credentials and VPN client.")
q(T, "Name some common ports.",
  "Quick knowledge check, especially for security-leaning roles.",
  "Rattle off the classics with their service.",
  "SSH 22, SMTP 25, DNS 53, HTTP 80, HTTPS 443, DHCP 67 and 68, SMB 445 and RDP 3389.")
q(T, "What would you do if you didn't know the answer to a user's problem?",
  "They're testing honesty and resourcefulness.",
  "Be honest and describe your process for finding the answer, including when to escalate.",
  "I'd be honest with the user and tell them I'm going to look into it. I'd check our knowledge base and documentation, search the error message, and ask a senior teammate if needed. If it's beyond my access or the time limit, I'd escalate with clear notes and keep the user updated.")

# ---------------- Help Desk Scenarios ----------------
q(S, "A user says they can't connect to the internet. Walk me through it.",
  "Scenario question — they want to hear your step-by-step thinking out loud.",
  "Talk through bottom-up: questions → physical → IP → gateway → DNS → escalate.",
  "First I'd ask what they're seeing, when it started, and whether coworkers are affected. Then I'd check the physical side — cable or Wi-Fi connected, airplane mode off. Next, ipconfig to check for a valid IP; a 169.254 address points to DHCP. Then I'd ping the gateway, then test DNS with nslookup. If many users are affected, it's likely a network issue, so I'd escalate to the network team with my findings.")
q(S, "A user says their computer is very slow.",
  "Tests your questioning and basic Windows troubleshooting.",
  "Clarify scope, then check common causes in order.",
  "I'd ask whether it's slow all the time or in one program, and if anything changed recently. Then I'd open Task Manager to check CPU, memory and disk usage, look at startup apps, check free disk space and pending updates, and run a malware scan. A restart helps more often than people think. If it's hardware like a failing drive, I'd escalate for a replacement.")
q(S, "Someone calls claiming to be an executive and demands an immediate password reset.",
  "Tests your security awareness under pressure — a classic social engineering test.",
  "Stay polite but follow identity verification every time.",
  "I'd stay polite and explain that I need to verify their identity before resetting any password — it protects their account. I'd use our standard verification process. If they couldn't verify, I wouldn't reset it, and I'd report the call to security, because urgency and authority are common social engineering tactics.")
q(S, "A user clicked a phishing link and typed in their password.",
  "Tests incident awareness.",
  "Act quickly, follow procedure, don't blame.",
  "I'd thank them for reporting it right away, then reset their password, check that MFA is in place, and report it to the security team following our incident process so they can check sign-in logs and block the site. I'd also ask whether they downloaded anything, and remind them kindly how to spot phishing.")
q(S, "You have five tickets come in at once. How do you prioritize?",
  "Tests judgment about impact and urgency.",
  "Explain impact + urgency, SLAs, and communication.",
  "I'd prioritize by impact and urgency: anything affecting many users or a critical business function comes first, then time-sensitive single-user issues, then minor problems and requests. I'd follow our SLA rules, give quick updates to people who are waiting, and ask my lead if two issues seem equally urgent.")
q(S, "A whole department can't print.",
  "Tests your ability to think about shared resources.",
  "Many users affected → look at the shared device or service.",
  "Since many people are affected, I'd look at the shared pieces first: is the printer on, online and free of errors, and is the network connected? Then I'd check the print queue for a stuck job and the print spooler service on the print server. If one user can print and others can't, I'd compare their drivers and mappings.")

# ---------------- Cybersecurity ----------------
q(C, "What is the CIA triad?",
  "The most common entry-level security question.",
  "Define each part with an example control.",
  "Confidentiality, Integrity and Availability. Confidentiality means only authorized people can see data — for example encryption and access controls. Integrity means data isn't changed without permission — hashing helps verify that. Availability means systems are up when needed — backups and redundancy protect it.")
q(C, "What's the difference between a threat, a vulnerability and a risk?",
  "Tests basic security vocabulary.",
  "Define all three and connect them.",
  "A vulnerability is a weakness, like an unpatched system. A threat is something that could exploit it, like an attacker or malware. Risk is the likelihood and impact of that threat exploiting the vulnerability — so patching lowers risk by removing the weakness.")
q(C, "What would you do if you saw a suspicious alert in the SIEM?",
  "SOC Tier 1 core task.",
  "Triage: gather context, check if it's a false positive, follow the playbook, escalate.",
  "I'd look at the details — user, host, source IP, time and what triggered it — and gather context, like whether the user normally logs in from there. I'd check other logs for related activity and look up any IPs or file hashes in threat intel tools. If it looks real, I'd follow the playbook and escalate with clear notes; if it's a false positive, I'd document why so the rule can be tuned.")
q(C, "What are the phases of incident response?",
  "Shows you know the process.",
  "Name the NIST lifecycle phases in order.",
  "Using the NIST lifecycle: Preparation; Detection and Analysis; Containment, Eradication and Recovery; and Post-Incident Activity, where the team reviews lessons learned to improve.")
q(C, "How would you recognize a phishing email?",
  "Phishing is the top entry point for attacks.",
  "List concrete signs and what you'd do.",
  "I'd check whether the sender's address and domain really match the company, hover over links to see the real URL, and look for urgency, threats, unexpected attachments, or requests for passwords or payments. I'd never click to test it — I'd report it to the security team so they can block it and check if others got it.")
q(C, "What is the principle of least privilege?",
  "Core access-control idea.",
  "Define it and give an example.",
  "Users and systems get only the access they need to do their job and nothing more. For example, a help desk tech can reset passwords but isn't a domain admin. It limits the damage if an account is compromised.")
q(C, "Why do you want to work in cybersecurity?",
  "They want genuine motivation and evidence of effort.",
  "Spark → what you've done to learn → what you want to protect.",
  "In customer support I helped people whose accounts were taken over, and I saw how much it hurt them. I wanted to be on the side that prevents it. Since then I've started a cybersecurity degree, I'm studying for Security+, and I practice in labs. My goal is to start in IT support and grow into a SOC analyst role.")

# ---------------- Internship ----------------
q(I, "Tell me about a project you've worked on.",
  "Projects are your experience when you don't have a security job yet.",
  "STAR: why you built it, the steps and tools, what you learned or found.",
  "S: I wanted hands-on practice with Windows logs. T: My goal was to detect a brute-force login attempt myself. A: I set up a small lab with a Windows Server domain controller and a client VM, generated failed logins, and found the 4625 failed-logon events in Event Viewer, then wrote up the pattern to look for. R: I can now explain how to spot brute-force attempts in logs, and I documented the whole lab so I can show it in interviews.", True)
q(I, "Why do you want this internship?",
  "They want to know you'll learn and contribute, not just collect a title.",
  "Connect their team's work to what you want to learn, and show what you'll bring.",
  "I want real-world experience with the tools and processes I've been studying — especially alert triage and how a real security team works together. In return, I bring strong customer-facing experience, careful documentation habits and a lot of motivation; I study and practice in labs every week.")
q(I, "What have you done outside of class to learn cybersecurity?",
  "Self-driven learning separates candidates.",
  "List concrete activities with a detail or two about one of them.",
  "I practice on TryHackMe, I run a small home lab with virtual machines, I watch study videos for Security+ and A+, and I build my own study apps to drill concepts. My favorite was a lab where I set up a Windows domain and practiced spotting failed logins in the event logs.")
q(I, "How do you handle a task you've never done before?",
  "Interns get new tasks constantly.",
  "Show initiative, research, and knowing when to ask.",
  "I start by making sure I understand the goal, then look for documentation or examples and try it in a safe place if I can. If I'm stuck after a reasonable amount of time, I ask with specific questions and show what I've already tried. Afterward I write down the steps so I can do it faster next time.")
