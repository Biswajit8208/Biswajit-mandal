package com.example.data.model

object WorkerStrings {

    fun getAppTitle(lang: String): String = "WORKER SINU"
    fun getTagline(lang: String): String = when (lang) {
        "Hindi" -> "हर वर्कर का फ्री डिजिटल सीनू"
        "Marathi" -> "प्रत्येक कामगाराचा मोफत डिजिटल सीनू"
        "Bengali" -> "প্রত্যেক শ্রমিকের ফ্রি ডিজিটাল সিনু"
        "English" -> "Every Worker's Free Digital Sinu"
        else -> "Har Worker Ka Free Digital Sinu"
    }

    fun getGoodMorning(name: String, lang: String): String = when (lang) {
        "Hindi" -> "नमस्ते, $name जी"
        "Marathi" -> "नमस्कार, $name जी"
        "Bengali" -> "নমস্কার, $name"
        "English" -> "Welcome, $name"
        else -> "Namaste, $name bhai"
    }

    fun getSalaryCalculator(lang: String): String = when (lang) {
        "Hindi" -> "सैलरी कैलकुलेटर"
        "Marathi" -> "पगार कॅल्क्युलेटर"
        "Bengali" -> "বেতন ক্যালকুলেটর"
        "English" -> "Salary Calculator"
        else -> "Salary Calculator"
    }

    fun getOTCalculator(lang: String): String = when (lang) {
        "Hindi" -> "OT (ओवरटाइम) हिसाब"
        "Marathi" -> "ओव्हरटाईम हिशोब"
        "Bengali" -> "ওভারটাইম হিসাব"
        "English" -> "Overtime (OT) Calc"
        else -> "OT (Overtime) Calculator"
    }

    fun getAttendance(lang: String): String = when (lang) {
        "Hindi" -> "हाजिरी (Attendance)"
        "Marathi" -> "हजेरी नोंद"
        "Bengali" -> "হাজিরা খাতা"
        "English" -> "Attendance Record"
        else -> "Haziri / Attendance"
    }

    fun getDocumentVault(lang: String): String = when (lang) {
        "Hindi" -> "दस्तावेज़ वॉल्ट (Docs)"
        "Marathi" -> "कागदपत्रे वॉल्ट"
        "Bengali" -> "ডকুমেন্ট ভল্ট"
        "English" -> "Document Vault"
        else -> "Document Vault (Locker)"
    }

    fun getFindJobs(lang: String): String = when (lang) {
        "Hindi" -> "नौकरी खोजें (Jobs)"
        "Marathi" -> "नोकरी शोधा"
        "Bengali" -> "চাকরি খুঁজুন"
        "English" -> "Find Jobs"
        else -> "Naukri / Jobs"
    }

    fun getSkills(lang: String): String = when (lang) {
        "Hindi" -> "हुनर और सीख (Skills)"
        "Marathi" -> "कौशल्य विकास"
        "Bengali" -> "দক্ষতা প্রশিক্ষণ"
        "English" -> "Skill Training"
        else -> "Skills & Seekho"
    }

    fun getWorkerSaathi(lang: String): String = when (lang) {
        "Hindi" -> "वर्कर साथी AI"
        "Marathi" -> "कामगार साथी AI"
        "Bengali" -> "শ্রমিক সাথী AI"
        "English" -> "Worker Saathi AI"
        else -> "Worker Saathi AI"
    }

    fun getEmergencyHelp(lang: String): String = when (lang) {
        "Hindi" -> "आपातकालीन मदद (Emergency)"
        "Marathi" -> "तातडीची मदत"
        "Bengali" -> "জরুরি সাহায্য"
        "English" -> "Emergency Helpline"
        else -> "Emergency SOS"
    }

    fun getMyPF(lang: String): String = when (lang) {
        "Hindi" -> "मेरा PF / UAN"
        "Marathi" -> "माझा PF / UAN"
        "Bengali" -> "আমার PF / UAN"
        "English" -> "My PF / UAN"
        else -> "Mera PF / UAN"
    }

    fun getFreeBadge(lang: String): String = when (lang) {
        "Hindi" -> "100% मुफ्त वर्कर सेवा"
        "Marathi" -> "१००% मोफत सेवा"
        "Bengali" -> "১০০% সম্পূর্ণ ফ্রি"
        "English" -> "100% Free For Workers"
        else -> "100% Free For Workers"
    }
}
