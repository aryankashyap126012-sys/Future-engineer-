package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class BonusTip(
    val title: String,
    val category: String,
    val body: String,
)

object CurriculumTemplates {

    val dreamRolesByBranch: Map<EngineeringBranch, List<String>> = mapOf(
        EngineeringBranch.CSE to listOf(
            "Software Developer",
            "Android Engineer",
            "Full-Stack Developer",
            "Data / ML Engineer",
            "Cloud & DevOps Engineer",
        ),
        EngineeringBranch.IT to listOf(
            "Full-Stack Developer",
            "Cybersecurity Analyst",
            "Cloud Architect",
            "QA Automation Engineer",
            "Product Engineer",
        ),
        EngineeringBranch.ECE to listOf(
            "Embedded Systems Engineer",
            "VLSI Design Engineer",
            "IoT Solutions Architect",
            "Signal Processing Engineer",
            "Software Developer",
        ),
        EngineeringBranch.MECH to listOf(
            "Design & CAD Engineer",
            "Robotics Engineer",
            "Manufacturing Engineer",
            "Automotive Systems Engg",
            "Data Analyst",
        ),
        EngineeringBranch.CIVIL to listOf(
            "Structural Engineer",
            "BIM Specialist",
            "Project Site Engineer",
            "Geotechnical Engineer",
            "Urban Planning Analyst",
        ),
    )

    val bonusTips: List<BonusTip> = listOf(
        BonusTip(
            title = "The 2-Project Rule",
            category = "Portfolio",
            body = "Recruiters prefer two deployed, well-documented projects solving real problems over ten unfinished tutorial clones. Write a crisp README with metrics.",
        ),
        BonusTip(
            title = "STAR Method for Interviews",
            category = "Behavioral",
            body = "Frame every project story in 90 seconds: Situation, Task, Action you owned, and measurable Result (latency cut, users helped, accuracy gain).",
        ),
        BonusTip(
            title = "Pattern-Based DSA Prep",
            category = "Coding",
            body = "Master 12 core patterns (sliding window, two pointers, BFS/DFS, binary search, DP) instead of memorizing 500 random problems.",
        ),
        BonusTip(
            title = "75% Attendance Buffer",
            category = "Campus",
            body = "Stay at 82%+ early in the semester so placement drives, hackathons, and interviews never push your attendance below the 75% eligibility cutoff.",
        ),
        BonusTip(
            title = "Cold Outreach That Works",
            category = "Networking",
            body = "Message alumni in 3 lines: shared college context, one concrete thing you built relevant to their team, and a gentle request for a 10-min chat.",
        ),
        BonusTip(
            title = "Resume One-Page Audit",
            category = "Career",
            body = "Lead every bullet with a strong action verb, name the tech stack once per project, and trim bullets beyond two lines for effortless 6-second scanning.",
        ),
        BonusTip(
            title = "Mock Interview Rhythm",
            category = "Confidence",
            body = "Practice speaking your thought process aloud for 15 minutes twice a week—clarity under silence beats typing the fastest answer.",
        ),
    )

    fun defaultDailyTasks(branch: EngineeringBranch, today: String): List<DailyTaskEntity> {
        val items = when (branch) {
            EngineeringBranch.CSE, EngineeringBranch.IT -> listOf(
                DailyTaskEntity(title = "Solve 2 DSA problems", category = "DSA", estimatedMinutes = 45, sortOrder = 0),
                DailyTaskEntity(title = "Revise 1 Core CS concept (OS/DBMS/CN)", category = "Core", estimatedMinutes = 25, sortOrder = 1),
                DailyTaskEntity(title = "30 mins Aptitude & Logical reasoning", category = "Aptitude", estimatedMinutes = 30, sortOrder = 2),
                DailyTaskEntity(title = "Push 1 meaningful commit to a project", category = "Project", estimatedMinutes = 35, sortOrder = 3),
            )
            EngineeringBranch.ECE -> listOf(
                DailyTaskEntity(title = "Solve 2 C / Embedded logic problems", category = "Coding", estimatedMinutes = 40, sortOrder = 0),
                DailyTaskEntity(title = "Revise 1 Digital / Analog circuit topic", category = "Core", estimatedMinutes = 30, sortOrder = 1),
                DailyTaskEntity(title = "30 mins Aptitude & Quantitative drill", category = "Aptitude", estimatedMinutes = 30, sortOrder = 2),
                DailyTaskEntity(title = "Practice 1 Verilog or MCU simulation step", category = "Lab", estimatedMinutes = 35, sortOrder = 3),
            )
            EngineeringBranch.MECH -> listOf(
                DailyTaskEntity(title = "Practice 1 CAD / SolidWorks sketch", category = "CAD", estimatedMinutes = 40, sortOrder = 0),
                DailyTaskEntity(title = "Revise 1 Thermo / SOM core formula set", category = "Core", estimatedMinutes = 25, sortOrder = 1),
                DailyTaskEntity(title = "30 mins Aptitude & Data Interpretation", category = "Aptitude", estimatedMinutes = 30, sortOrder = 2),
                DailyTaskEntity(title = "Log 1 simulation or design portfolio note", category = "Project", estimatedMinutes = 25, sortOrder = 3),
            )
            EngineeringBranch.CIVIL -> listOf(
                DailyTaskEntity(title = "Practice 1 AutoCAD / Revit detail", category = "BIM", estimatedMinutes = 40, sortOrder = 0),
                DailyTaskEntity(title = "Revise 1 Structural / RCC code concept", category = "Core", estimatedMinutes = 25, sortOrder = 1),
                DailyTaskEntity(title = "30 mins Aptitude & Quantitative practice", category = "Aptitude", estimatedMinutes = 30, sortOrder = 2),
                DailyTaskEntity(title = "Read 1 site engineering case study", category = "Field", estimatedMinutes = 20, sortOrder = 3),
            )
        }
        return items.map { it.copy(completedDate = "", completed = false) }
    }

    fun roadmapForBranch(branch: EngineeringBranch): List<RoadmapMilestoneEntity> {
        val raw = when (branch) {
            EngineeringBranch.CSE -> listOf(
                Triple("Programming Foundations", "Variables, OOP, Git workflow & clean code habits", "Core" to (4 to 14)),
                Triple("Data Structures & Algorithms", "Arrays, trees, graphs, DP & complexity mastery", "DSA" to (6 to 30)),
                Triple("CS Fundamentals", "OS, DBMS, Computer Networks & SQL fluency", "Theory" to (4 to 20)),
                Triple("Build 2 Portfolio Projects", "Ship full-stack or Android apps with README & demo", "Projects" to (3 to 28)),
                Triple("Internship & Certifications", "Earn a verified credential & real team experience", "Career" to (2 to 21)),
                Triple("System Design & Mock Rounds", "Low-level design, resume polish & placement mocks", "Placement" to (3 to 18)),
            )
            EngineeringBranch.IT -> listOf(
                Triple("Web & Programming Basics", "HTML/CSS/JS, OOP & version control with Git", "Core" to (4 to 14)),
                Triple("Backend, APIs & Databases", "REST services, SQL/NoSQL & authentication flows", "Stack" to (5 to 24)),
                Triple("DSA & Problem Solving", "100+ interview problems across key patterns", "DSA" to (4 to 25)),
                Triple("Cloud, Security & Testing", "Containers, CI/CD, OWASP basics & QA tests", "Cloud" to (4 to 20)),
                Triple("Deployed Capstone Apps", "Launch 2 production-grade apps with live metrics", "Projects" to (3 to 28)),
                Triple("Placement Interviews & Soft Skills", "Aptitude, group discussions & technical mocks", "Placement" to (3 to 16)),
            )
            EngineeringBranch.ECE -> listOf(
                Triple("Circuit & Digital Foundations", "KCL/KVL, Op-Amps, logic gates & Boolean design", "Core" to (4 to 18)),
                Triple("C & Microcontroller Mastery", "STM32/ESP32, GPIO, UART, SPI & I2C drivers", "Embedded" to (4 to 24)),
                Triple("Signals, Comms & Verilog", "DSP fundamentals, modulation & RTL coding", "VLSI" to (5 to 25)),
                Triple("Hardware / IoT Prototype", "Design a sensor-to-cloud or PCB project", "Projects" to (3 to 28)),
                Triple("Industry Certification", "Complete ARM, Xilinx, or IoT certification", "Career" to (2 to 18)),
                Triple("Core + Coding Placement Prep", "Aptitude, analog Q&A, C puzzles & mock rounds", "Placement" to (3 to 18)),
            )
            EngineeringBranch.MECH -> listOf(
                Triple("Engineering Mechanics & Drafting", "Statics, GD&T & orthographic projections", "Core" to (4 to 16)),
                Triple("CAD & 3D Modeling", "SolidWorks, CATIA or Fusion 360 assemblies", "CAD" to (4 to 24)),
                Triple("FEA, CFD & Thermo-Fluids", "ANSYS simulation, heat transfer & strength", "Analysis" to (4 to 24)),
                Triple("Robotics / Prototype Build", "Documented design-to-fabrication capstone", "Projects" to (3 to 28)),
                Triple("Industrial Training & Certs", "Shop-floor internship & CSWA certification", "Career" to (2 to 20)),
                Triple("GET Placement & Aptitude", "Technical core rounds, HR stories & case drills", "Placement" to (3 to 16)),
            )
            EngineeringBranch.CIVIL -> listOf(
                Triple("Surveying & Material Science", "Concrete tech, soil basics & AutoCAD drafting", "Core" to (4 to 16)),
                Triple("Structural Analysis & RCC", "Beams, columns, slabs & IS/ACI design codes", "Design" to (4 to 25)),
                Triple("BIM & Estimation Tools", "Revit, STAAD.Pro, ETABS & quantity surveying", "BIM" to (4 to 24)),
                Triple("Site Internship & Portfolio", "Real blueprint review & documented capstone", "Projects" to (3 to 28)),
                Triple("Safety & PMP/BIM Credential", "Verified certification in BIM or project mgmt", "Career" to (2 to 18)),
                Triple("Core Interview Readiness", "Estimation problems, aptitude & mock interviews", "Placement" to (3 to 16)),
            )
        }
        return raw.mapIndexed { index, (title, subtitle, meta) ->
            val (category, stats) = meta
            RoadmapMilestoneEntity(
                branch = branch.name,
                stepOrder = index + 1,
                title = title,
                subtitle = subtitle,
                category = category,
                skillCount = stats.first,
                estimatedDays = stats.second,
                isCompleted = false,
            )
        }
    }

    fun todayKey(): String = formatDate(Date())

    fun formatDate(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    fun dayOffsetKey(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return formatDate(cal.time)
    }

    fun displayDate(isoDate: String): String {
        if (isoDate.isBlank()) return "No date"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = parser.parse(isoDate) ?: return isoDate
            SimpleDateFormat("MMM d, yyyy", Locale.US).format(parsed)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun sampleCertificates(): List<CertificateEntity> = listOf(
        CertificateEntity(
            title = "Android Kotlin Developer Associate",
            issuer = "Google Developers Training",
            category = CertificateCategory.TECHNICAL.name,
            credentialId = "GD-AND-2026-4812",
            issueDate = dayOffsetKey(45),
            notes = "Covered Jetpack Compose, Coroutines, Room, and Material 3.",
            verified = true,
        ),
        CertificateEntity(
            title = "Cloud Foundations Essentials",
            issuer = "AWS Academy",
            category = CertificateCategory.TECHNICAL.name,
            credentialId = "AWS-CF-99210",
            issueDate = dayOffsetKey(110),
            notes = "Core compute, networking, IAM security, and cost modeling.",
            verified = true,
        ),
        CertificateEntity(
            title = "Dean's Merit Honor Roll",
            issuer = "Dept. of Engineering",
            category = CertificateCategory.ACADEMIC.name,
            credentialId = "HON-2026-S5",
            issueDate = dayOffsetKey(140),
            notes = "Awarded for 9.1 SGPA and consistent lab attendance.",
            verified = true,
        ),
    )

    fun sampleAttendance(): List<AttendanceRecordEntity> {
        val subjects = listOf("DSA Lecture", "OS Lab", "DBMS Seminar", "Aptitude Workshop", "Capstone Review")
        val statuses = listOf(
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT, AttendanceStatus.LATE, AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT, AttendanceStatus.EXCUSED, AttendanceStatus.PRESENT,
            AttendanceStatus.ABSENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
        )
        return statuses.mapIndexed { idx, st ->
            AttendanceRecordEntity(
                date = dayOffsetKey(idx + 1),
                title = subjects[idx % subjects.size],
                status = st.name,
                notes = if (st == AttendanceStatus.EXCUSED) "Inter-college hackathon travel" else "",
            )
        }
    }

    fun sampleProjects(): List<ProjectEntity> = listOf(
        ProjectEntity(
            title = "Campus Pulse Attendance App",
            role = "Lead Android Dev",
            category = "Mobile",
            status = ProjectStatus.COMPLETED.name,
            progress = 100,
            description = "Offline-first Kotlin & Jetpack Compose tracker used by student clubs to log sessions and predict safe attendance margins.",
            techStackCsv = "Kotlin, Compose, Room, Material 3",
            startDate = dayOffsetKey(95),
            endDate = dayOffsetKey(20),
            outcome = "Adopted by 120+ classmates with zero crashes.",
            linkUrl = "https://github.com/example/campus-pulse",
        ),
        ProjectEntity(
            title = "Placement Prep Analytics Dashboard",
            role = "Full-Stack Developer",
            category = "Web",
            status = ProjectStatus.IN_PROGRESS.name,
            progress = 68,
            description = "Visualizes DSA topic mastery, mock interview feedback, and daily consistency streaks for final-year placement cohorts.",
            techStackCsv = "Kotlin, SQL, Charts, REST",
            startDate = dayOffsetKey(40),
            outcome = "Prototype ready for student peer testing.",
        ),
    )

    fun sampleGoals(): List<GoalEntity> = listOf(
        GoalEntity(
            title = "Land Summer Software Engineering Internship",
            category = "Career",
            horizon = GoalHorizon.ONE_YEAR.name,
            priority = GoalPriority.HIGH.name,
            targetDate = dayOffsetKey(-120),
            progress = 65,
            description = "Secure a paid product engineering internship before Semester 7 placements begin.",
            milestonesSerialized = serializeMilestones(
                listOf(
                    GoalMilestone("Complete 150 pattern-based DSA questions", true),
                    GoalMilestone("Polish 1-page resume & GitHub READMEs", true),
                    GoalMilestone("Apply to 25 target engineering teams", false),
                    GoalMilestone("Complete 5 timed mock interviews", false),
                )
            ),
        ),
        GoalEntity(
            title = "Maintain 85%+ Semester Attendance",
            category = "Academic",
            horizon = GoalHorizon.SHORT_TERM.name,
            priority = GoalPriority.MEDIUM.name,
            targetDate = dayOffsetKey(-60),
            progress = 80,
            description = "Keep a comfortable buffer above the 75% placement drive requirement.",
            milestonesSerialized = serializeMilestones(
                listOf(
                    GoalMilestone("Attend all morning lab sessions", true),
                    GoalMilestone("Log daily attendance immediately after class", true),
                    GoalMilestone("Zero unexcused absences during finals month", false),
                )
            ),
        ),
    )
}
