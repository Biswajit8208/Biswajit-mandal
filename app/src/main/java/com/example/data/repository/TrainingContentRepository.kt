package com.example.data.repository

import com.example.data.local.db.TrainingDao
import com.example.data.local.db.TrainingProgressEntity
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class TrainingContentRepository(
    private val trainingDao: TrainingDao
) {
    val allProgress: Flow<List<TrainingProgressEntity>> = trainingDao.getAllProgress()
    val completedProgress: Flow<List<TrainingProgressEntity>> = trainingDao.getCompletedProgress()

    suspend fun saveLessonProgress(
        lessonId: String,
        industryId: String,
        jobRoleId: String,
        courseId: String,
        quizScore: Int
    ) {
        val progress = TrainingProgressEntity(
            lessonId = lessonId,
            industryId = industryId,
            jobRoleId = jobRoleId,
            courseId = courseId,
            isCompleted = quizScore >= 50,
            quizScore = quizScore,
            maxQuizScore = 100,
            completedAt = System.currentTimeMillis()
        )
        trainingDao.saveProgress(progress)
    }

    fun getIndustries(): List<Industry> {
        return GlobalTrainingLibrary.industries
    }
}

object GlobalTrainingLibrary {

    val industries: List<Industry> = listOf(
        Industry(
            id = "IND_MFG",
            nameEn = "Manufacturing & Production",
            nameHi = "उत्पादन एवं निर्माण (Manufacturing)",
            iconCategory = "PRECISION_MANUFACTURING",
            description = "CNC/VMC Operating, Tool & Die, Sheet Metal, Press Machine, Quality Inspection (QA/QC), Assembly line, 5S, Kaizen.",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_CNC",
                    industryId = "IND_MFG",
                    titleEn = "CNC / VMC Machine Operator",
                    titleHi = "सीएनसी / वीएमसी मशीन ऑपरेटर",
                    description = "G-Code & M-Code understanding, tool offset setting, workpiece clamping, cycle run, micrometer vernier checks.",
                    averageSalaryRange = "₹18,000 - ₹28,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_CNC_OPS",
                            jobRoleId = "ROLE_CNC",
                            nameEn = "CNC Offset & Workpiece Setup",
                            nameHi = "टूल ऑफसेट और वर्कपीस सेटिंग",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_CNC_101",
                                    skillId = "SKILL_CNC_OPS",
                                    title = "CNC Lathe & Milling Fundamentals",
                                    difficulty = "Beginner to Intermediate",
                                    durationText = "20 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_CNC_GCODE",
                                            courseId = "CRS_CNC_101",
                                            title = "G-Codes, M-Codes & Machine Coordinate Systems",
                                            category = "Machine Operating",
                                            durationText = "12 Mins",
                                            theoryPoints = listOf(
                                                "G00 = Rapid positioning without cutting metal.",
                                                "G01 = Linear feed cutting with specified feed rate (F).",
                                                "G02 / G03 = Circular clockwise & counter-clockwise interpolation.",
                                                "M03 = Spindle Clockwise ON, M05 = Spindle Stop, M08 = Coolant ON, M09 = Coolant OFF, M30 = Program End & Reset."
                                            ),
                                            practicalGuidance = listOf(
                                                "Always verify tool offset in single block mode before pressing Cycle Start.",
                                                "Keep your hand on the Emergency Stop button during the first test workpiece cycle.",
                                                "Clean chuck jaws and fixture chips with brass brush or vacuum before loading raw material."
                                            ),
                                            safetyStandards = listOf(
                                                "Never open the machine safety interlock door while spindle is running.",
                                                "Wear safety goggles, steel-toe shoes, and avoid loose gloves near rotating chucks."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "CNC प्रोग्राम में 'M08' कोड किस काम आता है?",
                                                    options = listOf("कूलेंट चालू करना (Coolant ON)", "स्पिंडल बंद करना", "दरवाजा खोलना", "मशीन ऑफ करना"),
                                                    correctOptionIndex = 0,
                                                    explanation = "M08 कोड कूलेंट पंप चालू करने के लिए दिया जाता है।"
                                                ),
                                                QuizQuestion(
                                                    question = "टूल को बिना कटाई किए तेजी से पोजीशन पर ले जाने के लिए कौन सा कोड लगता है?",
                                                    options = listOf("G00", "G01", "G99", "M03"),
                                                    correctOptionIndex = 0,
                                                    explanation = "G00 Rapid Traverse का कोड होता है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                ),
                JobRole(
                    id = "ROLE_QA_QC",
                    industryId = "IND_MFG",
                    titleEn = "Quality Inspector (QA / QC)",
                    titleHi = "क्वालिटी इंस्पेक्टर (QA / QC)",
                    description = "Dimensional inspection, tolerance limits, vernier caliper, micrometer, height gauge, visual defect audit.",
                    averageSalaryRange = "₹16,000 - ₹25,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_METROLOGY",
                            jobRoleId = "ROLE_QA_QC",
                            nameEn = "Precision Measurement & Metrology",
                            nameHi = "परिशुद्ध मापन यंत्र और टॉलरेंस",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_QA_101",
                                    skillId = "SKILL_METROLOGY",
                                    title = "Vernier Caliper, Micrometer & GD&T Basics",
                                    difficulty = "Beginner",
                                    durationText = "15 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_VERNIER_CALIPER",
                                            courseId = "CRS_QA_101",
                                            title = "Least Count & Correct Reading of Calipers",
                                            category = "Quality Control",
                                            durationText = "10 Mins",
                                            theoryPoints = listOf(
                                                "Standard Metric Vernier Caliper least count is 0.02 mm (or 0.01 mm for digital).",
                                                "External jaws measure OD (Outer Diameter), internal jaws measure ID (Inner Diameter), depth bar measures step/depth.",
                                                "Zero Error must be checked before taking official component readings."
                                            ),
                                            practicalGuidance = listOf(
                                                "Wipe the measuring faces with a clean lint-free cloth.",
                                                "Do not overtighten thumb screw; use gentle consistent contact pressure."
                                            ),
                                            safetyStandards = listOf(
                                                "Never use measuring instruments on moving or rotating parts on machine.",
                                                "Store calipers in protective velvet/foam lined boxes when not in use."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "सामान्य एनालॉग वर्नियर कैलिपर का लीस्ट काउंट (अल्पतमांक) कितना होता है?",
                                                    options = listOf("0.02 mm", "1.0 mm", "0.5 mm", "5.0 mm"),
                                                    correctOptionIndex = 0,
                                                    explanation = "मेट्रिक वर्नियर कैलिपर की न्यूनतम मापक क्षमता (Least Count) 0.02 मिमी होती है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Industry(
            id = "IND_AUTO",
            nameEn = "Automotive & Auto Components",
            nameHi = "ऑटोमोबाइल एवं कंपोनेंट्स (Automotive)",
            iconCategory = "DIRECTIONS_CAR",
            description = "Vehicle assembly line, Engine & Gearbox sub-assembly, EV Battery pack, Sheet metal press, Robotic welding, Paint shop.",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_AUTO_ASSY",
                    industryId = "IND_AUTO",
                    titleEn = "Assembly Line Operator",
                    titleHi = "ऑटोमोबाइल असेंबली ऑपरेटर",
                    description = "Pneumatic torque wrench tightening, poka-yoke verification, harness clipping, component fitment.",
                    averageSalaryRange = "₹17,000 - ₹24,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_TORQUE",
                            jobRoleId = "ROLE_AUTO_ASSY",
                            nameEn = "Torque Tightening & Poka-Yoke",
                            nameHi = "टॉर्क टाइटनिंग एवं पोका-योके",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_AUTO_101",
                                    skillId = "SKILL_TORQUE",
                                    title = "Poka-Yoke & Torque Specifications",
                                    difficulty = "Beginner",
                                    durationText = "12 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_AUTO_POKA",
                                            courseId = "CRS_AUTO_101",
                                            title = "Torque Click Wrench & Mistake Proofing",
                                            category = "Automotive Assembly",
                                            durationText = "8 Mins",
                                            theoryPoints = listOf(
                                                "Torque is measured in Nm (Newton-meter).",
                                                "Poka-Yoke means error prevention so wrong parts cannot physically be fitted.",
                                                "Torque wrenches must be calibrated regularly and never used as breaker bars."
                                            ),
                                            practicalGuidance = listOf(
                                                "Listen for the tactile single 'Click' sound of the torque wrench. Do not double click.",
                                                "Mark inspected fasteners with torque witness paint pen."
                                            ),
                                            safetyStandards = listOf(
                                                "Maintain straight posture to avoid back strain during line cycle times."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "टॉर्क रिंच से 'Click' आवाज आने का क्या मतलब होता है?",
                                                    options = listOf("सही टॉर्क लग चुका है (Target Torque Reached)", "बोल्ट टूट गया", "टूल खराब है", "और कसने की जरूरत है"),
                                                    correctOptionIndex = 0,
                                                    explanation = "क्लिक आवाज आने पर सही निर्धारित टॉर्क पूरा हो जाता है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Industry(
            id = "IND_ELEC",
            nameEn = "Electrical & Electronics",
            nameHi = "इलेक्ट्रिकल एवं इलेक्ट्रॉनिक्स",
            iconCategory = "BOLT",
            description = "Control panel wiring, PLC automation, PCB soldering, industrial motors, relay testing, multimeters, Lockout/Tagout (LOTO).",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_ELEC_TECH",
                    industryId = "IND_ELEC",
                    titleEn = "Industrial Electrician",
                    titleHi = "औद्योगिक इलेक्ट्रीशियन",
                    description = "3-Phase 415V distribution, MCB/MCCB, contactors, motor starter star-delta, multimeter testing, earthing.",
                    averageSalaryRange = "₹19,000 - ₹30,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_LOTO",
                            jobRoleId = "ROLE_ELEC_TECH",
                            nameEn = "Electrical Safety & LOTO",
                            nameHi = "इलेक्ट्रिकल सुरक्षा एवं LOTO प्रक्रिया",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_ELEC_101",
                                    skillId = "SKILL_LOTO",
                                    title = "Lockout / Tagout (LOTO) & Multimeter Testing",
                                    difficulty = "Beginner to Advanced",
                                    durationText = "15 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_ELEC_LOTO",
                                            courseId = "CRS_ELEC_101",
                                            title = "LOTO Procedure & Dead Circuit Verification",
                                            category = "Electrical Safety",
                                            durationText = "10 Mins",
                                            theoryPoints = listOf(
                                                "LOTO (Lockout Tagout) guarantees power is isolated before working on panels.",
                                                "Always perform 'Test-Before-Touch' using a calibrated digital multimeter.",
                                                "Single Phase is 230V AC; Three Phase is 415V AC in Indian industrial power systems."
                                            ),
                                            practicalGuidance = listOf(
                                                "Apply your personal padlock on isolator switch and keep key in your pocket.",
                                                "Attach danger warning tag mentioning name, employee ID, and contact number."
                                            ),
                                            safetyStandards = listOf(
                                                "Wear 11kV tested rubber insulating gloves and dielectric safety boots."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "LOTO प्रक्रिया का मुख्य उद्देश्य क्या है?",
                                                    options = listOf("मेंटेनेंस के दौरान अनपेक्षित बिजली चालू होने से रोकना", "बिजली का बिल कम करना", "मशीन की स्पीड बढ़ाना", "तार की लंबाई नापना"),
                                                    correctOptionIndex = 0,
                                                    explanation = "LOTO (Lockout-Tagout) बिजली कट करके लॉक लगाने की जीवन रक्षक सुरक्षा प्रक्रिया है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Industry(
            id = "IND_LOGISTICS",
            nameEn = "Logistics & Warehousing",
            nameHi = "लॉजिस्टिक्स एवं वेयरहाउस (Logistics)",
            iconCategory = "INVENTORY_2",
            description = "Forklift operation, pallet racking, barcode scanning, FIFO inventory, dispatch staging, material handling safety.",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_WAREHOUSE_OP",
                    industryId = "IND_LOGISTICS",
                    titleEn = "Warehouse Associate & Forklift Operator",
                    titleHi = "वेयरहाउस सहायक एवं फोर्कलिफ्ट ऑपरेटर",
                    description = "FIFO (First-In-First-Out) material picking, pallet loading, handheld terminal (HHT) scanning.",
                    averageSalaryRange = "₹15,000 - ₹23,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_FIFO",
                            jobRoleId = "ROLE_WAREHOUSE_OP",
                            nameEn = "FIFO Inventory & Pallet Stacking",
                            nameHi = "FIFO नियम एवं सुरक्षित पैलेट स्टैकिंग",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_LOG_101",
                                    skillId = "SKILL_FIFO",
                                    title = "Warehouse Operations & Material Handling",
                                    difficulty = "Beginner",
                                    durationText = "12 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_LOG_FIFO",
                                            courseId = "CRS_LOG_101",
                                            title = "FIFO Principles & Safe Lifting Ergonomics",
                                            category = "Warehousing",
                                            durationText = "8 Mins",
                                            theoryPoints = listOf(
                                                "FIFO (First-In, First-Out) ensures older manufactured batches ship before newer ones.",
                                                "Heavy boxes should be kept at waist height (Green Zone) on racking.",
                                                "Never lift heavy weights with back curved; always bend knees and keep load close to chest."
                                            ),
                                            practicalGuidance = listOf(
                                                "Scan location barcode first, then scan item barcode for picking accuracy.",
                                                "Keep warehouse pedestrian walkways clear of loose pallets or wrapping plastic."
                                            ),
                                            safetyStandards = listOf(
                                                "High-visibility fluorescent vest and safety shoes are mandatory in warehouse aisles."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "वेयरहाउस में FIFO का क्या मतलब होता है?",
                                                    options = listOf("First-In, First-Out (पहले आया सामान पहले भेजना)", "Fast In Fast Out", "Free Inventory Final Order", "Fixed Item Fixed Order"),
                                                    correctOptionIndex = 0,
                                                    explanation = "FIFO नियम के अनुसार पहले बनी हुई या आई हुई सामग्री को पहले उपयोग में लिया जाता है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Industry(
            id = "IND_CONST",
            nameEn = "Construction & Infrastructure",
            nameHi = "कंस्ट्रक्शन एवं सिविल इंफ्रास्ट्रक्चर",
            iconCategory = "CONSTRUCTION",
            description = "Bar bending, shuttering, concrete pouring, masonry, site safety, scaffolding, working at heights.",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_SITE_SAFETY",
                    industryId = "IND_CONST",
                    titleEn = "Construction Technician & Safety Marshal",
                    titleHi = "कंस्ट्रक्शन तकनीशियन व साइट सुरक्षा",
                    description = "Full body safety harness, lifeline hookup, scaffolding inspection, concrete testing.",
                    averageSalaryRange = "₹16,000 - ₹26,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_HEIGHT_SAFETY",
                            jobRoleId = "ROLE_SITE_SAFETY",
                            nameEn = "Working at Height & Full Body Harness",
                            nameHi = "ऊंचाई पर काम एवं सेफ्टी हार्नेस",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_CONST_101",
                                    skillId = "SKILL_HEIGHT_SAFETY",
                                    title = "Site Height Safety & PPE Standards",
                                    difficulty = "Beginner",
                                    durationText = "14 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_CONST_HARNESS",
                                            courseId = "CRS_CONST_101",
                                            title = "Full Body Harness 100% Tie-Off Rule",
                                            category = "Site Safety",
                                            durationText = "9 Mins",
                                            theoryPoints = listOf(
                                                "Working above 1.8 meters (6 feet) legally requires fall arrest systems.",
                                                "Full Body Harness with shock absorbing lanyard must be anchored to strong structure.",
                                                "Scaffolding green tag indicates safe for use; red tag means prohibited."
                                            ),
                                            practicalGuidance = listOf(
                                                "Adjust leg and chest straps snugly so you can slide flat hand beneath them.",
                                                "Anchor lanyard above shoulder height to reduce free-fall distance."
                                            ),
                                            safetyStandards = listOf(
                                                "Hard hat with chin strap fastened is mandatory on all construction sites."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "कितनी ऊंचाई से ऊपर काम करने पर सेफ्टी हार्नेस लगाना अनिवार्य होता है?",
                                                    options = listOf("1.8 मीटर (लगभग 6 फीट) या अधिक", "10 मीटर", "50 मीटर", "0.5 मीटर"),
                                                    correctOptionIndex = 0,
                                                    explanation = "भारतीय एवं अंतर्राष्ट्रीय सुरक्षा नियमों के अनुसार 1.8 मीटर से अधिक ऊंचाई पर सेफ्टी हार्नेस अनिवार्य है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Industry(
            id = "IND_IT_DIGITAL",
            nameEn = "IT, Digital & Office Skills",
            nameHi = "डिजिटल एवं ऑफिस कंप्यूटर स्किल्स",
            iconCategory = "COMPUTER",
            description = "MS Excel, basic spreadsheets, formulas, data entry, digital payments, internet banking safety, smartphone tools.",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_EXCEL_DATA",
                    industryId = "IND_IT_DIGITAL",
                    titleEn = "Data Entry & Office Assistant",
                    titleHi = "डाटा एंट्री व ऑफिस असिस्टेंट",
                    description = "Excel SUM, AVERAGE, VLOOKUP, attendance sheet formatting, email communication.",
                    averageSalaryRange = "₹15,000 - ₹24,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_EXCEL_BASIC",
                            jobRoleId = "ROLE_EXCEL_DATA",
                            nameEn = "Excel Formulas & Shortcuts",
                            nameHi = "एक्सेल फॉर्मूले एवं जरूरी शॉर्टकट",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_IT_101",
                                    skillId = "SKILL_EXCEL_BASIC",
                                    title = "Excel for Factory Supervisors & Workers",
                                    difficulty = "Beginner",
                                    durationText = "15 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_EXCEL_FORMULA",
                                            courseId = "CRS_IT_101",
                                            title = "Basic SUM, COUNT and Attendance Calculations in Excel",
                                            category = "Computer Skills",
                                            durationText = "10 Mins",
                                            theoryPoints = listOf(
                                                "Every Excel formula starts with '=' sign (e.g. =SUM(A1:A10)).",
                                                "Ctrl + C copies, Ctrl + V pastes, Ctrl + Z undos mistakes.",
                                                "=COUNTIF(B2:AF2, \"P\") counts total present days in attendance row."
                                            ),
                                            practicalGuidance = listOf(
                                                "Keep column headers bold and frozen using 'Freeze Panes' for large sheets."
                                            ),
                                            safetyStandards = listOf(
                                                "Never share passwords or OTPs for digital accounts."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "MS Excel में कोई भी फॉर्मूला किस चिन्ह से शुरू होता है?",
                                                    options = listOf("बराबर चिन्ह (=)", "प्लस (+)", "हैश (#)", "डॉलर ($)"),
                                                    correctOptionIndex = 0,
                                                    explanation = "एक्सेल में सभी गणना और फॉर्मूले '=' (Equal sign) से शुरू होते हैं।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Industry(
            id = "IND_SAFETY_5S",
            nameEn = "Industrial Safety & 5S Excellence",
            nameHi = "औद्योगिक सुरक्षा एवं 5S कार्यशाला",
            iconCategory = "SECURITY",
            description = "Fire extinguisher types (A, B, C, D, Electrical), First Aid, CPR basics, 5S Japanese methodology, PPE compliance.",
            jobRoles = listOf(
                JobRole(
                    id = "ROLE_SAFETY_REP",
                    industryId = "IND_SAFETY_5S",
                    titleEn = "Safety Warden & 5S Coordinator",
                    titleHi = "सेफ्टी वार्डन एवं 5S कोऑर्डिनेटर",
                    description = "Emergency evacuation drills, fire fighting using PASS technique, hazard spotting.",
                    averageSalaryRange = "₹18,000 - ₹28,000 / mo",
                    skills = listOf(
                        Skill(
                            id = "SKILL_FIRE_SAFETY",
                            jobRoleId = "ROLE_SAFETY_REP",
                            nameEn = "Fire Fighting & PASS Technique",
                            nameHi = "अग्निशमन एवं PASS तकनीक",
                            courses = listOf(
                                TrainingCourse(
                                    id = "CRS_SAFETY_101",
                                    skillId = "SKILL_FIRE_SAFETY",
                                    title = "Fire Extinguisher PASS Method & 5S",
                                    difficulty = "Beginner",
                                    durationText = "12 Mins",
                                    lessons = listOf(
                                        Lesson(
                                            id = "LES_FIRE_PASS",
                                            courseId = "CRS_SAFETY_101",
                                            title = "Fire Types & PASS Method for Extinguishers",
                                            category = "Fire Safety",
                                            durationText = "8 Mins",
                                            theoryPoints = listOf(
                                                "Class A: Solid combustibles (Wood, Paper).",
                                                "Class B: Flammable liquids (Petrol, Diesel, Thinner).",
                                                "Class C: Flammable gases (LPG, CNG).",
                                                "Electrical Fires: CO2 and DCP (Dry Chemical Powder) extinguishers.",
                                                "PASS = Pull pin, Aim at base of fire, Squeeze lever, Sweep side to side."
                                            ),
                                            practicalGuidance = listOf(
                                                "Always stand upwind (facing wind from behind) when operating fire extinguishers outdoors.",
                                                "Never use water on electrical or oil fires."
                                            ),
                                            safetyStandards = listOf(
                                                "Know the 2 nearest emergency exit doors in your factory building."
                                            ),
                                            quizQuestions = listOf(
                                                QuizQuestion(
                                                    question = "फायर एक्सटिंग्विशर चलाने के 'PASS' नियम में 'P' का क्या मतलब है?",
                                                    options = listOf("Pull the pin (पिन खींचना)", "Push the button", "Power on", "Pour water"),
                                                    correctOptionIndex = 0,
                                                    explanation = "PASS में P = Pull the pin (सेफ्टी पिन निकालना) होता है।"
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    )
}
