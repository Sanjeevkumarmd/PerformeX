package com.performex.app.data

import java.util.Locale

object LocalKnowledgeBase {

    fun getResponse(query: String, language: String = "en"): String {
        val normalizedQuery = query.lowercase(Locale.getDefault()).trim()

        // Helper to check keywords across languages
        fun has(vararg words: String): Boolean = words.any { normalizedQuery.contains(it) }

        return when {
            // Greetings
            // Greetings
            has("hello", "hi", "hey", "namaskara", "namaste") -> {
                when (language) {
                    "kn" -> "🙏 **ನಮಸ್ಕಾರ!** ನಾನು ನಿಮ್ಮ **PerformEx AI** ಸಹಾಯಕ.\n\nನಾನು ನಿಮಗೆ ಹೇಗೆ ಸಹಾಯ ಮಾಡಲಿ? \n• 📋 **ಕೆಲಸಗಳು** (Tasks)\n• 🏖️ **ರಜೆ** (Leaves)\n• 🏢 **ಕಂಪನಿ ಮಾಹಿತಿ** (Company Info)"
                    "hi" -> "🙏 **नमस्ते!** मैं आपका **PerformEx AI** सहायक हूँ।\n\nमैं आपकी कैसे मदद कर सकता हूँ? \n• 📋 **काम** (Tasks)\n• 🏖️ **छुट्टी** (Leaves)\n• 🏢 **कंपनी जानकारी** (Company Info)"
                    else -> "👋 **Hello!** I am your **PerformEx AI** Assistant.\n\nHow can I help you today? \n• 📋 **Tasks**\n• 🏖️ **Leaves**\n• 🏢 **Company Info**"
                }
            }
            
            // Company Info
            // Company Info
            has("company", "performex", "about", "kampani", "baare") -> {
                when (language) {
                    "kn" -> "🏢 **PerformEx** ಒಂದು ಪ್ರಮುಖ *IT ಪರಿಹಾರ* ಕಂಪನಿಯಾಗಿದೆ.\n\n• 🚀 ನಾವು **ಉದ್ಯೋಗಿ ಆದ್ಯತೆ** ಮತ್ತು **AI-ಚಾಲಿತ ಆಲೋಚನೆಗೆ** ಗಮನ ಕೊಡುತ್ತೇವೆ.\n• 🌟 ನಮ್ಮ ಗುರಿ **ಉತ್ತಮತೆ**."
                    "hi" -> "🏢 **PerformEx** एक प्रमुख *IT समाधान* कंपनी है।\n\n• 🚀 हम **कर्मचारी प्रदर्शन** और **AI-चलित अंतर्दृष्टि** पर केंद्रित हैं।\n• 🌟 हमारा लक्ष्य **उत्कृष्टता** है।"
                    else -> "🏢 **PerformEx** is a leading IT solutions provider.\n\n• 🚀 Focused on employee performance and AI-driven insights.\n• 🌟 We strive for excellence in every project."
                }
            }
            
            // CEO
            // CEO
            has("ceo", "founder", "sanjeev", "owner", "maalika", "malik") -> {
                when (language) {
                    "kn" -> "👨‍💼 **ಸಂಜೀವ್** ಅವರು ನಮ್ಮ *CEO* ಮತ್ತು *ಸ್ಥಾಪಕರು*.\n\n• 👁️ ಅವರು ಈ ಸಂಸ್ಥೆಯ **ದೂರದೃಷ್ಟಿಯ ನಾಯಕ**.\n• 💡 ಅವರು ನಮ್ಮ **ಮಾರ್ಗದರ್ಶಕ**."
                    "hi" -> "👨‍💼 **संजीव** हमारे *CEO* और *संस्थापक* हैं।\n\n• 👁️ वह इस कंपनी के **दूरदर्शी नेता** हैं।\n• 💡 वह हमारे **मार्गदर्शक** हैं।"
                    else -> "👨‍💼 **Sanjeev** is our CEO and Founder.\n\n• 👁️ He is the visionary leader behind PerformEx.\n• 💡 He guides our strategic direction."
                }
            }
            
            // Location
            // Location
            has("location", "where", "office", "address", "sthala", "jagah", "pata") -> {
                when (language) {
                    "kn" -> "📍 **ನಮ್ಮ ಕಚೇರಿ**:\n\n• ಟೆಕ್ ಪಾರ್ಕ್, ಬೆಂಗಳೂರು\n• 🇮🇳 ಕರ್ನಾಟಕ, ಭಾರತ\n\nಬನ್ನಿ, ನಮ್ಮನ್ನು ಭೇಟಿ ಮಾಡಿ! 👋"
                    "hi" -> "📍 **हमारा कार्यालय**:\n\n• टेक पार्क, बेंगलुरु\n• 🇮🇳 कर्नाटक, भारत\n\nआइये, हमसे मिलिये! 👋"
                    else -> "📍 **Our Office**:\n\n• Tech Park, Bengaluru\n• 🇮🇳 Karnataka, India\n\nCome visit us! 👋"
                }
            }

            // Leave Balance
            // Leave Balance
            has("leave", "balance", "vacation", "off", "raje", "chutti") -> {
                when (language) {
                    "kn" -> "🏖️ **ರಜೆ ವಿವರ**:\n\n• **'My Leaves'** ವಿಭಾಗದಲ್ಲಿ ನೋಡಿ.\n• ಡ್ಯಾಶ್‌ಬೋರ್ಡ್‌ನಲ್ಲಿ **'Apply Leave'** ಕ್ಲಿಕ್ ಮಾಡಿ."
                    "hi" -> "🏖️ **छुट्टी का विवरण**:\n\n• **'My Leaves'** अनुभाग में देखें।\n• डैशबोर्ड पर **'Apply Leave'** पर क्लिक करें।"
                    else -> "🏖️ **Leave Balance**:\n\n• Check in 'My Leaves' section.\n• To apply, click 'Apply Leave' on the Dashboard."
                }
            }

            // Tasks
            // Tasks
            has("task", "work", "todo", "assign", "kelasa", "karya", "kaam") -> {
                when (language) {
                    "kn" -> "📋 **ಕೆಲಸಗಳು (Tasks)**:\n\n• **'Tasks'** ಟ್ಯಾಬ್‌ನಲ್ಲಿ ನೋಡಿ.\n• ಹೊಸ ಕೆಲಸ ರಚಿಸಲು: **'Create task [Title]'** ಎಂದು ಟೈಪ್ ಮಾಡಿ."
                    "hi" -> "📋 **कार्य (Tasks)**:\n\n• **'Tasks'** टैब में देखें।\n• नया कार्य बनाने के लिए: **'Create task [Title]'** टाइप करें।"
                    else -> "📋 **Tasks**:\n\n• View assigned tasks in the 'Tasks' tab.\n• To add new: Type 'Create task [Title]'."
                }
            }

            // Attendance
            // Attendance
            has("attendance", "clock", "in", "out", "hajiraati", "upasthiti") -> {
                when (language) {
                    "kn" -> "⏱️ **ಹಾಜರಾತಿ**:\n\n• ದಿನಾಲು ಹೋಮ್ ಸ್ಕ್ರೀನ್‌ನಲ್ಲಿ ಹಾಜರಾತಿ ಗುರುತಿಸಲು ಮರೆಯಬೇಡಿ!\n• 🏆 ಇದರಿಂದ ನೀವು **ಬ್ಯಾಡ್ಜ್‌ಗಳನ್ನು** ಗೆಲ್ಲಬಹುದು."
                    "hi" -> "⏱️ **उपस्थिति**:\n\n• रोज़ाना होम स्क्रीन पर अपनी उपस्थिति दर्ज करना न भूलें!\n• 🏆 इससे आप **बैज** जीत सकते हैं।"
                    else -> "⏱️ **Attendance**:\n\n• Don't forget to mark your attendance daily on the Home screen!\n• 🏆 Consistent attendance unlocks badges."
                }
            }

            // AI
            // AI
            has("ai", "smart", "bot", "buddhi") -> {
                when (language) {
                    "kn" -> "🤖 **ನಾನು PerformEx AI!**\n\nನಾನು ನಿಮಗೆ ಸಹಾಯ ಮಾಡಲು ಇಲ್ಲಿದ್ದೇನೆ:\n• 📋 **ಕೆಲಸ** (Tasks)\n• 🏖️ **ರಜೆ** (Leaves)\n• 🏢 **ಕಂಪನಿ ಮಾಹಿತಿ**"
                    "hi" -> "🤖 **मैं PerformEx AI हूँ!**\n\nमैं आपकी मदद करने के लिए यहाँ हूँ:\n• 📋 **काम** (Tasks)\n• 🏖️ **छुट्टी** (Leaves)\n• 🏢 **कंपनी जानकारी**"
                    else -> "🤖 **I am the PerformEx AI!**\n\nI'm here to assist you with:\n• 📱 App Navigation\n• 🏢 Company Queries\n• ⚡ Quick Actions"
                }
            }

            // HR
            // HR
            has("hr", "human", "resource") -> {
                when (language) {
                    "kn" -> "👥 **HR ಸಂಪರ್ಕ**:\n\n• **HR Dashboard** ಗೆ ಹೋಗಿ.\n• ಅಥವಾ **HR ಮ್ಯಾನೇಜರ್** ಅನ್ನು ಸಂಪರ್ಕಿಸಿ."
                    "hi" -> "👥 **HR संपर्क**:\n\n• **HR Dashboard** पर जाएं।\n• या **HR मैनेजर** से संपर्क करें।"
                    else -> "👥 **HR Queries**:\n\n• Please visit the HR Dashboard.\n• Or contact your HR manager directly."
                }
            }

            // Workflows
            has("agile", "scrum", "sprint", "standup", "daily") -> {
                when (language) {
                    "kn" -> "🔄 **Agile Paddhati**:\n\n• 2-vaara sprintgalu.\n• 🕙 Daily stand-up 10 AM ge."
                    "hi" -> "🔄 **Agile Methodology**:\n\n• 2-hafte ke sprints.\n• 🕙 Daily stand-ups 10 AM par."
                    else -> "🔄 **Agile Methodology**:\n\n• We follow Agile.\n• 2-week sprints.\n• 🕙 Daily stand-ups at 10 AM."
                }
            }

            // Git
            has("git", "commit", "repo", "branch", "version") -> {
                when (language) {
                    "kn" -> "🐙 **Git Niyamagalu**:\n\n• 'feat/' athava 'fix/' prefix balasi.\n• 📝 Commit messages spashtavagiirali."
                    "hi" -> "🐙 **Git Niyam**:\n\n• 'feat/' ya 'fix/' prefix ka upyog karein.\n• 📝 Commit messages spasht honi chahiye."
                    else -> "🐙 **Git Standards**:\n\n• Use 'feat/' or 'fix/' for branches.\n• Squash commits before merging.\n• 📝 Write clear commit messages."
                }
            }

            // Tech Stack
            has("tech", "stack", "kotlin", "compose", "firebase", "tantragnana") -> {
                when (language) {
                    "kn" -> "💻 **Namma Tech Stack**:\n\n• 📱 Android: Kotlin\n• 🎨 UI: Jetpack Compose\n• 🔥 Backend: Firebase"
                    "hi" -> "💻 **Hamara Tech Stack**:\n\n• 📱 Android: Kotlin\n• 🎨 UI: Jetpack Compose\n• 🔥 Backend: Firebase"
                    else -> "💻 **Our Tech Stack**:\n\n• 📱 Android: Kotlin\n• 🎨 UI: Jetpack Compose\n• 🔥 Backend: Firebase"
                }
            }

            // Claims
            has("claim", "expense", "reimbursement", "money", "kharchu", "bill", "vetan") -> {
                when (language) {
                    "kn" -> "💰 **Kharchu Claim**:\n\n• HR Dashboard > Claims ge hogi.\n• 🧾 Bill upload maadi."
                    "hi" -> "💰 **Kharch Claim**:\n\n• HR Dashboard > Claims par jayein.\n• 🧾 Bill upload karein."
                    else -> "💰 **Expense Claims**:\n\n• Go to HR Dashboard > Claims.\n• 🧾 Upload your bills and submit."
                }
            }

            // Meeting
            has("meeting", "room", "book", "sabhe") -> {
                when (language) {
                    "kn" -> "📅 **Meeting Room**:\n\n• 'Office' tab ge hogi.\n• 30 nimisha munche book maadi."
                    "hi" -> "📅 **Meeting Room**:\n\n• 'Office' tab par jayein.\n• 30 minute pehle book karein."
                    else -> "📅 **Meeting Rooms**:\n\n• Book under the 'Office' tab.\n• Ensure you book 30 mins in advance."
                }
            }

            // Salary
            has("salary", "credit", "pay", "date", "sambala", "pagaar") -> {
                when (language) {
                    "kn" -> "💵 **Sambala**:\n\n• Prathi tingala koneya kelasa dinadandu credit aaguttade."
                    "hi" -> "💵 **Salary**:\n\n• Har mahine ke aakhri kaam ke din credit hoti hai."
                    else -> "💵 **Salary**:\n\n• Credited on the last working day of every month."
                }
            }

            // Wifi
            has("wifi", "internet", "password", "net") -> {
                when (language) {
                    "kn" -> "📶 **Office Wi-Fi**:\n\n• Network: 'PerformEx_Guest'\n• 🔑 Password: 'Excellence2026'"
                    "hi" -> "📶 **Office Wi-Fi**:\n\n• Network: 'PerformEx_Guest'\n• 🔑 Password: 'Excellence2026'"
                    else -> "📶 **Office Wi-Fi**:\n\n• Network: 'PerformEx_Guest'\n• 🔑 Password: 'Excellence2026'"
                }
            }

            // Fallback
            else -> {
                when (language) {
                    "kn" -> "😕 **ಕ್ಷಮಿಸಿ**:\n\nನನಗೆ ಅದು ಅರ್ಥವಾಗಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಇದರ ಬಗ್ಗೆ ಕೇಳಿ:\n• 📋 **ಕೆಲಸ** (Tasks)\n• 🏖️ **ರಜೆ** (Leaves)\n• 🏢 **ಕಂಪನಿ**"
                    "hi" -> "😕 **माफ़ कीजिये**:\n\nमुझे वह समझ नहीं आया। कृपया इसके बारे में पूछें:\n• 📋 **काम** (Tasks)\n• 🏖️ **छुट्टी** (Leaves)\n• 🏢 **कंपनी**"
                    else -> "😕 **I'm sorry**:\n\nI'm currently in offline mode. Please try asking about:\n• 📋 Leaves\n• 📋 Tasks\n• 🏢 Company Info"
                }
            }
        }
    }
}
