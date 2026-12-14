# Video catalog for HireReady.
# Each "course" is a track of interview / job-hunting topics. Each topic has a YouTube
# search query; harvest.py turns these into real, verified videos and writes
# app/src/main/assets/courses.json.
#
# Note on queries: words containing digits or "+" (e.g. "Security+") are treated as
# must-match keywords by harvest.py, so only use them when the title must contain them.

CATEGORIES = [
    "Help Desk & IT Support",
    "Tech Interviews",
    "HR & Behavioral",
    "Cybersecurity Careers",
    "Resume & Job Search",
    "Mock Interviews",
]

C = []

def course(cid, name, category, cert, desc, topics):
    C.append({
        "id": cid,
        "name": name,
        "category": category,
        "cert": cert,          # shown as a chip; used here as a short "goal" label
        "description": desc,
        "topics": [{"name": t[0], "query": t[1]} for t in topics],
    })

# ---------------- Help Desk & IT Support ----------------
course("helpdesk-qa", "Help Desk Interview Questions", "Help Desk & IT Support", "Help desk / Tier 1",
       "The questions help desk and IT support interviewers ask most, with example answers from people who hire for these roles.",
       [("Top help desk interview questions", "help desk interview questions and answers"),
        ("IT support interview questions", "IT support interview questions and answers"),
        ("Desktop support interview", "desktop support interview questions and answers"),
        ("Service desk analyst interview", "service desk analyst interview questions"),
        ("Help desk interview tips", "help desk interview tips how to pass"),
        ("Entry level IT interview with no experience", "entry level IT interview no experience tips")])

course("helpdesk-tech", "Technical Questions They Ask", "Help Desk & IT Support", "Know the basics",
       "The technical topics help desk interviews test: Active Directory, DNS/DHCP, networking basics, Windows and Microsoft 365 troubleshooting, ticketing.",
       [("Active Directory for help desk", "active directory explained help desk password reset"),
        ("DNS and DHCP explained", "DNS and DHCP explained interview"),
        ("Networking basics for interviews", "networking interview questions for help desk"),
        ("Troubleshooting methodology", "IT troubleshooting methodology explained help desk"),
        ("Windows troubleshooting", "windows troubleshooting help desk technician"),
        ("Outlook and Office troubleshooting", "outlook troubleshooting help desk"),
        ("Ticketing systems and ServiceNow", "help desk ticketing system explained servicenow"),
        ("A day in the life of help desk", "day in the life help desk technician")])

course("helpdesk-scenarios", "Troubleshooting Scenarios", "Help Desk & IT Support", "Think out loud",
       "How to talk through \"a user can't print / can't connect / is locked out\" scenario questions step by step.",
       [("Help desk scenario questions", "help desk scenario based interview questions"),
        ("User can't connect to the internet", "troubleshooting no internet connection help desk"),
        ("Printer issues", "printer troubleshooting help desk"),
        ("Account lockouts and password resets", "account locked out active directory unlock help desk"),
        ("Slow computer troubleshooting", "slow computer troubleshooting IT support"),
        ("Help desk ticket walkthrough", "help desk ticket walkthrough real example")])

course("customer-service", "Customer Service Skills for IT", "Help Desk & IT Support", "Soft skills",
       "Help desk is customer service with a technical twist. Your customer support background is a strength — here's how to show it.",
       [("Customer service skills for help desk", "customer service skills for help desk IT support"),
        ("Handling an angry caller", "how to handle angry customer IT support call"),
        ("Explaining tech to non-technical users", "explaining technical things to non technical people"),
        ("Phone etiquette for help desk", "help desk phone etiquette call tips"),
        ("Customer service to IT career change", "customer service to IT help desk career change")])

# ---------------- Tech Interviews ----------------
course("tech-interview-tips", "How to Pass a Tech Interview", "Tech Interviews", "Interview strategy",
       "General tech interview strategy: preparing, answering technical questions clearly, and what interviewers really look for.",
       [("IT interview tips", "IT job interview tips how to prepare"),
        ("What to say when you don't know the answer", "what to say when you don't know the answer interview IT"),
        ("Technical interview tips for beginners", "technical interview tips for beginners IT"),
        ("What IT hiring managers look for", "what IT hiring managers look for entry level"),
        ("Common IT interview mistakes", "IT interview mistakes to avoid")])

course("remote-interviews", "Remote & Video Interviews", "Tech Interviews", "Remote jobs",
       "Most remote help desk jobs interview over Zoom or Teams. Set up, look professional and sound confident on camera.",
       [("Video interview tips", "video interview tips zoom teams"),
        ("Phone screen tips", "phone screen interview tips recruiter"),
        ("Remote help desk jobs explained", "remote help desk jobs how to get"),
        ("Work from home IT jobs", "work from home IT support jobs entry level")])

course("next-level-roles", "Beyond Help Desk Interviews", "Tech Interviews", "Level up",
       "Questions for the next step up: desktop support, NOC technician, junior system administrator.",
       [("NOC technician interview", "NOC technician interview questions"),
        ("Junior system administrator interview", "junior system administrator interview questions"),
        ("Network technician interview", "network technician interview questions entry level"),
        ("Help desk to sysadmin roadmap", "help desk to system administrator career path")])

# ---------------- HR & Behavioral ----------------
course("star-method", "The STAR Method", "HR & Behavioral", "Behavioral answers",
       "Situation, Task, Action, Result — the structure HR and hiring managers expect for \"Tell me about a time when…\" questions.",
       [("STAR method explained", "STAR method interview explained"),
        ("STAR method examples", "STAR method interview answer examples"),
        ("Behavioral interview questions", "behavioral interview questions and answers"),
        ("Tell me about a time you solved a problem", "tell me about a time you solved a difficult problem interview"),
        ("Tell me about a difficult customer", "tell me about a time you dealt with a difficult customer")])

course("hr-questions", "Common HR Questions", "HR & Behavioral", "HR round",
       "The questions almost every HR screen asks and how to answer them without rambling.",
       [("Tell me about yourself", "tell me about yourself best answer"),
        ("Why should we hire you", "why should we hire you best answer"),
        ("What is your greatest weakness", "what is your greatest weakness best answer"),
        ("Why do you want to work here", "why do you want to work here interview answer"),
        ("Why are you leaving your job / career gap", "how to explain a career gap in an interview"),
        ("Where do you see yourself in 5 years", "where do you see yourself in five years interview answer")])

course("closing-interview", "Closing Strong", "HR & Behavioral", "Final impression",
       "Questions to ask the interviewer, salary talk, thank-you emails and following up.",
       [("Questions to ask the interviewer", "best questions to ask at the end of an interview"),
        ("Salary expectations answer", "what are your salary expectations best answer"),
        ("Negotiating your first IT job offer", "how to negotiate salary first IT job offer"),
        ("Thank-you email after an interview", "thank you email after interview"),
        ("Interview body language and confidence", "interview confidence tips nervous")])

# ---------------- Cybersecurity Careers ----------------
course("cyber-internship", "Landing a Cybersecurity Internship", "Cybersecurity Careers", "Internship",
       "How students and career-changers find, apply to and win cybersecurity internships.",
       [("How to get a cybersecurity internship", "how to get a cybersecurity internship"),
        ("Cybersecurity internship interview questions", "cybersecurity internship interview questions"),
        ("Cybersecurity internship with no experience", "cybersecurity internship no experience"),
        ("What cyber interns actually do", "cybersecurity intern day in the life"),
        ("Turning an internship into a job", "how to turn your internship into a full time job")])

course("cyber-interview", "Entry-Level Cyber Interviews", "Cybersecurity Careers", "SOC Analyst Tier 1",
       "SOC analyst and junior security interview questions: CIA triad, ports, incident response, phishing, SIEM.",
       [("Cybersecurity interview questions", "cybersecurity interview questions and answers entry level"),
        ("SOC analyst interview questions", "SOC analyst interview questions and answers"),
        ("Incident response questions", "incident response interview questions"),
        ("Phishing analysis walkthrough", "phishing email analysis SOC analyst"),
        ("SIEM basics for interviews", "SIEM explained SOC analyst beginner")])

course("cyber-path", "Help Desk to Cybersecurity", "Cybersecurity Careers", "Career roadmap",
       "The realistic path: help desk → certs + home lab → SOC or security role. What to build while you work.",
       [("Help desk to cybersecurity", "help desk to cybersecurity career path"),
        ("Cybersecurity home lab for your resume", "cybersecurity home lab for resume beginners"),
        ("Cybersecurity portfolio projects", "cybersecurity portfolio projects beginners"),
        ("TryHackMe to get a job", "tryhackme get a job cybersecurity"),
        ("Which certifications to get first", "best entry level IT certifications to get hired"),
        ("Cybersecurity roadmap", "cybersecurity roadmap for beginners")])

# ---------------- Resume & Job Search ----------------
course("it-resume", "IT Resume & LinkedIn", "Resume & Job Search", "Get the interview",
       "Resumes and LinkedIn profiles that get past ATS filters and get you called for help desk and cyber roles.",
       [("IT resume with no experience", "IT resume no experience help desk"),
        ("Cybersecurity resume tips", "cybersecurity resume tips entry level"),
        ("Beat the ATS", "how to beat applicant tracking system resume"),
        ("LinkedIn profile for IT jobs", "linkedin profile tips IT jobs"),
        ("Transferable skills from customer service", "transferable skills customer service to IT resume")])

course("job-search", "Finding Tech Jobs", "Resume & Job Search", "Apply smarter",
       "Where to look, how to apply, and how to network your way into your first tech job.",
       [("How to get your first IT job", "how to get your first IT job"),
        ("Where to find remote IT jobs", "where to find remote IT jobs"),
        ("Networking and LinkedIn outreach", "how to network for a job on linkedin"),
        ("Recruiters and staffing agencies in IT", "IT staffing agency recruiter tips"),
        ("Job search mistakes", "job search mistakes to avoid IT")])

# ---------------- Mock Interviews ----------------
course("mock-interviews", "Watch Mock Interviews", "Mock Interviews", "See it done",
       "Full mock interviews you can watch and pause — answer each question yourself before the candidate does.",
       [("Help desk mock interview", "help desk mock interview"),
        ("IT support mock interview", "IT support mock interview"),
        ("SOC analyst mock interview", "SOC analyst mock interview"),
        ("Cybersecurity mock interview", "cybersecurity mock interview entry level"),
        ("Behavioral mock interview", "behavioral mock interview STAR")])
