package com.example.language

object MultilingualPhrases {

    fun getActionConfirmation(langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "इस क्रिया के लिए आपकी पुष्टि आवश्यक है।"
        SupportedLanguage.HINGLISH -> "Yeh action karne ke liye aapka confirmation chahiye."
        SupportedLanguage.MARATHI -> "या कृतीसाठी तुमची स्पष्ट पुष्टी आवश्यक आहे."
        SupportedLanguage.BENGALI -> "এই ক্রিয়াকলাপের জন্য আপনার নিশ্চিতকরণ প্রয়োজন।"
        SupportedLanguage.TAMIL -> "இந்த செயலுக்கு உங்கள் உறுதிப்படுத்தல் தேவை."
        SupportedLanguage.TELUGU -> "ఈ చర్య కోసం మీ స్పష్టమైన నిర్ధారణ అవసరం."
        SupportedLanguage.GUJARATI -> "આ ક્રિયા માટે તમારી સ્પષ્ટ પુષ્ટિ જરૂરી છે."
        SupportedLanguage.PUNJABI -> "ਇਸ ਕਾਰਵਾਈ ਲਈ ਤੁਹਾਡੀ ਪੁਸ਼ਟੀ ਦੀ ਲੋੜ ਹੈ।"
        SupportedLanguage.KANNADA -> "ಈ ಕ್ರಿಯೆಗೆ ನಿಮ್ಮ ದೃಢೀಕರಣದ ಅಗತ್ಯವಿದೆ."
        SupportedLanguage.MALAYALAM -> "ഈ പ്രവർത്തനത്തിന് നിങ്ങളുടെ സ്ഥിരീകരണം ആവശ്യമാണ്."
        SupportedLanguage.URDU -> "اس عمل کے لیے آپ کی تصدیق درکار ہے۔"
        SupportedLanguage.ENGLISH -> "This action requires your explicit confirmation."
    }

    fun getAppNotFound(appName: String, langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "मुझे $appName नहीं मिला।"
        SupportedLanguage.HINGLISH -> "$appName nahi mil raha."
        SupportedLanguage.MARATHI -> "मला $appName सापडले नाही."
        SupportedLanguage.BENGALI -> "আমি $appName খুঁজে পাইনি।"
        SupportedLanguage.TAMIL -> "எங்களால் $appName-ஐ கண்டுபிடிக்க முடியவில்லை."
        SupportedLanguage.TELUGU -> "నాకు $appName కనుగొనబడలేదు."
        SupportedLanguage.GUJARATI -> "મને $appName મળ્યું નથી."
        SupportedLanguage.PUNJABI -> "ਮੈਨੂੰ $appName ਨਹੀਂ ਮਿਲਿਆ।"
        SupportedLanguage.KANNADA -> "ನನಗೆ $appName ಸಿಗಲಿಲ್ಲ."
        SupportedLanguage.MALAYALAM -> "എനിക്ക് $appName കണ്ടെത്താനായില്ല."
        SupportedLanguage.URDU -> "مجھے $appName نہیں ملا۔"
        SupportedLanguage.ENGLISH -> "I couldn't find $appName."
    }

    fun getOpeningApp(appName: String, langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "$appName खोल रहा हूँ।"
        SupportedLanguage.HINGLISH -> "$appName khol raha hoon."
        SupportedLanguage.MARATHI -> "$appName उघडत आहे."
        SupportedLanguage.BENGALI -> "$appName খুলছি।"
        SupportedLanguage.TAMIL -> "$appName திறக்கப்படுகிறது."
        SupportedLanguage.TELUGU -> "$appName తెరుస్తున్నాను."
        SupportedLanguage.GUJARATI -> "$appName ખોલી રહ્યો છું."
        SupportedLanguage.PUNJABI -> "$appName ਖੋਲ੍ਹ ਰਿਹਾ ਹਾਂ।"
        SupportedLanguage.KANNADA -> "$appName ತೆರೆಯಲಾಗುತ್ತಿದೆ."
        SupportedLanguage.MALAYALAM -> "$appName തുറക്കുന്നു."
        SupportedLanguage.URDU -> "$appName کھول رہا ہوں۔"
        SupportedLanguage.ENGLISH -> "Opening $appName."
    }

    fun getGoingBack(langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "पीछे जा रहा हूँ।"
        SupportedLanguage.HINGLISH -> "Peeche ja raha hoon."
        SupportedLanguage.MARATHI -> "मागे जात आहे."
        SupportedLanguage.BENGALI -> "পিছনে যাচ্ছি।"
        SupportedLanguage.TAMIL -> "பின்செல்கிறேன்."
        SupportedLanguage.TELUGU -> "వెనుకకు వెళ్తున్నాను."
        SupportedLanguage.GUJARATI -> "પાછળ જઈ રહ્યો છું."
        SupportedLanguage.PUNJABI -> "ਵਾਪਸ ਜਾ ਰਿਹਾ ਹਾਂ।"
        SupportedLanguage.KANNADA -> "ಹಿಂದಕ್ಕೆ ಹೋಗಲಾಗುತ್ತಿದೆ."
        SupportedLanguage.MALAYALAM -> "പിന്നോട്ട് പോകുന്നു."
        SupportedLanguage.URDU -> "پیچھے جا رہا ہوں۔"
        SupportedLanguage.ENGLISH -> "Going back."
    }

    fun getGoingHome(langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "होम स्क्रीन पर जा रहा हूँ।"
        SupportedLanguage.HINGLISH -> "Home screen pe ja raha hoon."
        SupportedLanguage.MARATHI -> "होम स्क्रीनवर जात आहे."
        SupportedLanguage.BENGALI -> "হোম স্ক্রিনে যাচ্ছি।"
        SupportedLanguage.TAMIL -> "முகப்புத் திரைக்குச் செல்கிறேன்."
        SupportedLanguage.TELUGU -> "హోమ్ స్క్రీన్‌కు వెళ్తున్నాను."
        SupportedLanguage.GUJARATI -> "હોમ સ્ક્રીન પર જઈ રહ્યો છું."
        SupportedLanguage.PUNJABI -> "ਹੋਮ ਸਕ੍ਰੀਨ ਤੇ ਜਾ ਰਿਹਾ ਹਾਂ।"
        SupportedLanguage.KANNADA -> "ಮುಖಪುಟಕ್ಕೆ ಹೋಗಲಾಗುತ್ತಿದೆ."
        SupportedLanguage.MALAYALAM -> "ഹോം സ്ക്രീനിലേക്ക് പോകുന്നു."
        SupportedLanguage.URDU -> "ہوم اسکرین پر جا رہا ہوں۔"
        SupportedLanguage.ENGLISH -> "Going to home screen."
    }

    fun getStoppingAgent(langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "एजेंट को रोका जा रहा है।"
        SupportedLanguage.HINGLISH -> "Agent ko rok raha hoon."
        SupportedLanguage.MARATHI -> "एजंट थांबवला आहे."
        SupportedLanguage.BENGALI -> "এজেন্ট বন্ধ করা হচ্ছে।"
        SupportedLanguage.TAMIL -> "ஏஜென்ட் நிறுத்தப்படுகிறது."
        SupportedLanguage.TELUGU -> "ఏజెంట్‌ను ఆపుతున్నాను."
        SupportedLanguage.GUJARATI -> "એજન્ટ રોકાઈ રહ્યો છે."
        SupportedLanguage.PUNJABI -> "ਏਜੰਟ ਨੂੰ ਰੋਕਿਆ ਜਾ ਰਿਹਾ ਹੈ।"
        SupportedLanguage.KANNADA -> "ಏಜೆಂಟ್ ಅನ್ನು ನಿಲ್ಲಿಸಲಾಗುತ್ತಿದೆ."
        SupportedLanguage.MALAYALAM -> "ഏജന്റ് നിർത്തുന്നു."
        SupportedLanguage.URDU -> "ایجنٹ کو روکا جا رہا ہے۔"
        SupportedLanguage.ENGLISH -> "Stopping agent."
    }

    fun getActionFailed(error: String, langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "कार्य पूरा नहीं हो सका: $error"
        SupportedLanguage.HINGLISH -> "Task pura nahi ho paya: $error"
        SupportedLanguage.MARATHI -> "कृती पूर्ण होऊ शकली नाही: $error"
        SupportedLanguage.BENGALI -> "কাজটি সম্পন্ন করা যায়নি: $error"
        SupportedLanguage.TAMIL -> "செயலை முடிக்க முடியவில்லை: $error"
        SupportedLanguage.TELUGU -> "కార్యం పూర్తి కాలేదు: $error"
        SupportedLanguage.GUJARATI -> "કાર્ય પૂર્ણ થઈ શક્યું નથી: $error"
        SupportedLanguage.PUNJABI -> "ਕੰਮ ਪੂਰਾ ਨਹੀਂ ਹੋ ਸਕਿਆ: $error"
        SupportedLanguage.KANNADA -> "ಕಾರ್ಯವನ್ನು ಪೂರ್ಣಗೊಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ: $error"
        SupportedLanguage.MALAYALAM -> "പ്രവർത്തനം പൂർത്തിയാക്കാനായില്ല: $error"
        SupportedLanguage.URDU -> "کام مکمل نہیں ہو سکا: $error"
        SupportedLanguage.ENGLISH -> "Task could not be completed: $error"
    }

    fun getTaskCompleted(summary: String, langCode: String): String {
        if (summary.isNotBlank() && summary != "Goal successfully achieved.") {
            return summary
        }
        return when (SupportedLanguage.fromCode(langCode)) {
            SupportedLanguage.HINDI -> "कार्य सफलतापूर्वक पूरा हुआ।"
            SupportedLanguage.HINGLISH -> "Task complete ho gaya."
            SupportedLanguage.MARATHI -> "कार्य यशस्वीरित्या पूर्ण झाले."
            SupportedLanguage.BENGALI -> "কাজটি সফলভাবে সম্পন্ন হয়েছে।"
            SupportedLanguage.TAMIL -> "பணி வெற்றிகரமாக முடிந்தது."
            SupportedLanguage.TELUGU -> "కార్యం విజయవంతంగా పూర్తయింది."
            SupportedLanguage.GUJARATI -> "કાર્ય સફળતાપૂર્વક પૂર્ણ થયું."
            SupportedLanguage.PUNJABI -> "ਕੰਮ ਸਫਲਤਾਪੂਰਵਕ ਪੂਰਾ ਹੋਇਆ।"
            SupportedLanguage.KANNADA -> "ಕಾರ್ಯ ಯಶಸ್ವಿಯಾಗಿ ಪೂರ್ಣಗೊಂಡಿದೆ."
            SupportedLanguage.MALAYALAM -> "പ്രവർത്തനം വിജയകരമായി പൂർത്തിയായി."
            SupportedLanguage.URDU -> "کام کامیابی سے مکمل ہو گیا۔"
            SupportedLanguage.ENGLISH -> "Task completed successfully."
        }
    }

    fun getTaskCompletedFeedback(langCode: String): String = getTaskCompleted("", langCode)

    fun getTaskFailedFeedback(langCode: String): String = getActionFailed("failed", langCode)

    fun getTimeoutFeedback(langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "समय सीमा समाप्त हो गई। क्या मैं दोबारा प्रयास करूँ?"
        SupportedLanguage.HINGLISH -> "Time limit exceed ho gaya. Kya main dobara try karoon?"
        SupportedLanguage.MARATHI -> "वेळ संपली आहे. मी पुन्हा प्रयत्न करू का?"
        else -> "Action timed out. Would you like me to try again?"
    }
}
