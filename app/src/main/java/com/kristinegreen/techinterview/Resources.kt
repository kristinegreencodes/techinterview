package com.kristinegreen.techinterview

/** Free, well-known resources for landing a first tech job. */
object Resources {
    fun rows(): List<Row> = listOf(
        Row.Header("FIND HELP DESK & IT JOBS"),
        Row.Link("LinkedIn Jobs", "Search \"help desk\", \"IT support\", \"service desk\" — filter by Remote and Entry level.", "https://www.linkedin.com/jobs/search/?keywords=help%20desk&f_E=1%2C2&f_WT=2"),
        Row.Link("Indeed: remote help desk", "Remote help desk and IT support listings.", "https://www.indeed.com/jobs?q=help+desk&l=Remote"),
        Row.Link("Dice", "Tech-focused job board.", "https://www.dice.com/jobs?q=help%20desk"),
        Row.Link("USAJOBS", "Federal IT jobs, plus Pathways programs for students and recent grads.", "https://www.usajobs.gov"),

        Row.Header("CYBERSECURITY INTERNSHIPS"),
        Row.Link("Handshake", "Internships for students — many schools (including online ones) give free access.", "https://joinhandshake.com"),
        Row.Link("LinkedIn: cybersecurity intern", "Live cybersecurity internship listings.", "https://www.linkedin.com/jobs/search/?keywords=cybersecurity%20intern"),
        Row.Link("CyberSeek", "Map of US cybersecurity jobs and career pathways.", "https://www.cyberseek.org"),
        Row.Link("USAJOBS Pathways for students", "Federal internships for current students.", "https://www.usajobs.gov/Help/working-in-government/unique-hiring-paths/students/"),

        Row.Header("INTERVIEW PRACTICE"),
        Row.Link("Google Interview Warmup", "Free tool: answer common interview questions out loud and get feedback.", "https://grow.google/certificates/interview-warmup/"),
        Row.Link("Big Interview (check your school/library)", "Mock interview videos — some schools and libraries give free access.", "https://www.biginterview.com"),
        Row.Link("r/ITCareerQuestions", "Real people sharing help desk interview questions and job-hunt tips.", "https://www.reddit.com/r/ITCareerQuestions/"),
        Row.Link("r/SecurityCareerAdvice", "Advice on breaking into cybersecurity.", "https://www.reddit.com/r/SecurityCareerAdvice/"),

        Row.Header("BUILD PROOF FOR YOUR RESUME"),
        Row.Link("TryHackMe: Pre Security & SOC Level 1", "Guided labs you can list as projects.", "https://tryhackme.com"),
        Row.Link("Professor Messer", "Free CompTIA A+, Network+ and Security+ courses.", "https://www.professormesser.com"),
        Row.Link("ISC2 Certified in Cybersecurity", "Entry-level security certification with free training.", "https://www.isc2.org/certifications/cc"),
        Row.Link("Microsoft Learn", "Free training for Microsoft 365, Entra ID and Windows — tools help desks use daily.", "https://learn.microsoft.com/training/"),

        Row.Header("RESUME & PAY RESEARCH"),
        Row.Link("Glassdoor salaries", "Look up typical pay before the salary question.", "https://www.glassdoor.com/Salaries/help-desk-salary-SRCH_KO0,9.htm"),
        Row.Link("BLS: Computer support specialists", "Official US job outlook and pay data.", "https://www.bls.gov/ooh/computer-and-information-technology/computer-support-specialists.htm"),
        Row.Link("Jobscan", "Check how well your resume matches a job posting (ATS).", "https://www.jobscan.co"),
        Row.Note("Tip: For every job you apply to, copy 3–5 key skills from the posting into your resume (only if you really have them) and prepare one STAR story for each."),
    )
}
