package com.example.data.remote.gemini

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.db.AIConversationEntity
import com.example.data.local.db.AIDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class WorkerSaathiRepository(private val aiDao: AIDao) {
    private val TAG = "WorkerSaathiAI"

    val chatMessages: Flow<List<AIConversationEntity>> = aiDao.getAllMessages()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun saveUserMessage(text: String) {
        aiDao.insertMessage(AIConversationEntity(text = text, isUser = true))
    }

    suspend fun saveAssistantMessage(text: String) {
        aiDao.insertMessage(AIConversationEntity(text = text, isUser = false))
    }

    suspend fun clearChat() {
        aiDao.clearHistory()
    }

    suspend fun askWorkerSaathi(userPrompt: String, workerName: String, lang: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val systemPrompt = """
                    You are 'Worker Saathi AI', a helpful, polite, and practical assistant for Indian industrial and blue-collar workers (Factory workers, CNC operators, QA inspectors, helpers, welders, drivers, etc.).
                    Speak warmly in $lang (or natural Hindi/Hinglish).
                    Worker name is $workerName.
                    Answer practical questions about salary calculation, double OT rules (Factories Act 1948 section 59 states OT is paid at twice the ordinary rate of wages), ESI benefits, PF passbook, leave application draft to supervisor, safety protocols (PPE), interview preparation, and resume points.
                    Always include a disclaimer for legal/financial advice: 'Yeh jaankari saamanya jaankari ke liye hai, kripya factory HR ya official EPFO/ESIC helpline par verify karein.'
                    Keep answers short, bulleted, clear, and easy to read on mobile.
                """.trimIndent()

                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val jsonPayload = JSONObject().apply {
                    val contentsArray = JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", "$systemPrompt\n\nWorker: $userPrompt"))
                            })
                        })
                    }
                    put("contents", contentsArray)
                }

                val body = jsonPayload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder().url(url).post(body).build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string() ?: ""
                    val rootJson = JSONObject(responseBody)
                    val candidates = rootJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val content = candidates.getJSONObject(0).optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        val reply = parts?.getJSONObject(0)?.optString("text")
                        if (!reply.isNullOrBlank()) {
                            return@withContext reply
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gemini API error, falling back to local worker saathi engine", e)
            }
        }

        // Intelligent Offline Worker Saathi Fallback Engine
        return@withContext generateSmartOfflineWorkerResponse(userPrompt, workerName, lang)
    }

    private fun generateSmartOfflineWorkerResponse(prompt: String, workerName: String, lang: String): String {
        val p = prompt.lowercase()
        return when {
            p.contains("ot") || p.contains("overtime") || p.contains("paisa") || p.contains("rate") -> {
                """
                नमस्ते $workerName भाई! 
                
                📌 **OT (ओवरटाइम) नियम और हिसाब:**
                1. **Double Rate Rule (Factories Act Sec 59):** नियमानुसार सामान्य 8 घंटे की शिफ्ट के बाद काम करने पर प्रति घंटे सामान्य वेतन का 2 गुना (Double Rate) मिलना चाहिए।
                2. **हिसाब का तरीका:**
                   • सामान्य प्रति घंटा दर = (मासिक वेतन ÷ 26 दिन) ÷ 8 घंटे
                   • OT प्रति घंटा दर = सामान्य दर × 2 (या 1.5x)
                   • कुल OT राशि = कुल OT घंटे × OT दर
                
                💡 आप ऐप के **'OT हिसाब'** कैलकुलेटर का उपयोग करके तुरंत सही रकम देख सकते हैं।
                *(यह सामान्य जानकारी है, अपनी कंपनी की HR पॉलिसी से भी मिला लें।)*
                """.trimIndent()
            }
            p.contains("leave") || p.contains("chhutti") || p.contains("supervisor") || p.contains("message") -> {
                """
                नमस्ते $workerName जी, सुपरवाइजर को भेजने के लिए यह मैसेज कॉपी कर सकते हैं:
                
                📝 **छुट्टी का मैसेज (Leave Draft):**
                "सादर प्रणाम सर,
                मैं $workerName, [विभाग/मशीन नंबर]। 
                मुझे [तारीख] को आवश्यक पारिवारिक कार्य/अस्वस्थ होने के कारण 1 दिन का अवकाश चाहिए। 
                कृपया मेरी छुट्टी स्वीकृत करने की कृपा करें। धन्यवाद।"
                
                💡 अपनी तारीख और कारण बदलकर WhatsApp/SMS पर भेज दें।
                """.trimIndent()
            }
            p.contains("qa") || p.contains("quality") || p.contains("inspector") -> {
                """
                नमस्ते $workerName भाई! 
                
                🔍 **QA / QC Inspector बनने के मुख्य बिंदु:**
                1. **मापक यंत्र (Measuring Instruments):** Vernier Caliper, Micrometer, Height Gauge, Dial Indicator और Go/No-Go Gauges चलाना सीखें।
                2. **ड्राइंग रीडिंग (Engineering Drawing):** टॉलरेंस (Tolerance ±0.05mm), सिंबल और डाइमेंशन समझना जरूरी है।
                3. **दस्तावेज़ (Reports):** First Piece Inspection, In-Process Report, CAPA और 5S की बुनियादी जानकारी रखें।
                
                💡 ऐप के **'हुनर और सीख' (Skills)** सेक्शन में QA का पूरा कोर्स उपलब्ध है!
                """.trimIndent()
            }
            p.contains("pf") || p.contains("uan") || p.contains("passbook") -> {
                """
                📌 **PF और UAN से जुड़ी मुख्य जानकारी:**
                1. **UAN (Universal Account Number):** यह 12 अंकों का परमानेंट नंबर होता है जो कंपनी बदल जाने पर भी वही रहता है।
                2. **कटौती (Deduction):** आपके Basic वेतन का 12% आपका कटता है और कंपनी भी 12% जमा करती है (3.67% PF + 8.33% EPS पेंशन)।
                3. **पासबुक चेक:** EPFO की आधिकारिक वेबसाइट (passbook.epfindia.gov.in) या UMANG ऐप से देख सकते हैं।
                
                *(WORKER SINU आपके UAN को सुरक्षित रूप से आपके फोन में सहेजता है।)*
                """.trimIndent()
            }
            p.contains("interview") || p.contains("tayari") || p.contains("job") -> {
                """
                🎯 **इंटरव्यू के 5 महत्वपूर्ण टिप्स:**
                1. **समय पर पहुंचें:** निर्धारित समय से 15 मिनट पहले साफ कपड़ों और सुरक्षा जूते (Safety Shoes) में जाएं।
                2. **दस्तावेज़:** आधार कार्ड, बायोडाटा (Resume), पिछले अनुभव का सर्टिफिकेट और फोटो साथ रखें।
                3. **मशीन ज्ञान:** अपने काम की मशीन, साइकल टाइम, टूलिंग और सेफ्टी रूल्स पर स्पष्ट बोलें।
                4. **हाजिरी और कमिटमेंट:** बताएं कि आप समय के पाबंद हैं और ओवरटाइम में भी सहयोग करते हैं।
                
                शुभकामनाएं $workerName भाई! 👍
                """.trimIndent()
            }
            p.contains("resume") || p.contains("biodata") -> {
                """
                📄 **फ्री रेज़्यूमे (Resume):**
                WORKER SINU में आपका रेज़्यूमे आपके प्रोफाइल से 1-क्लिक में तैयार है!
                
                👉 **'Naukri' -> 'Mera Resume'** पर जाएं, वहां से आप अपना तैयार बायोडाटा देख सकते हैं और सीधे व्हाट्सएप पर किसी भी ठेकेदार या कंपनी को भेज सकते हैं।
                """.trimIndent()
            }
            else -> {
                """
                नमस्ते $workerName भाई! 
                
                मैं आपका डिजिटल साथी हूँ। आप मुझसे पूछ सकते हैं:
                • 💰 **OT और सैलरी** का सही हिसाब
                • 📝 **सुपरवाइजर को छुट्टी** का मैसेज
                • 🔧 **CNC / QA / वेल्डिंग** के इंटरव्यू टिप्स
                • 📄 **फ्री रेज़्यूमे** तैयार करना
                • 🛡️ **सुरक्षा और फैक्ट्री कानून** की जानकारी
                
                बताइए आपकी क्या सहायता करूँ?
                """.trimIndent()
            }
        }
    }
}
