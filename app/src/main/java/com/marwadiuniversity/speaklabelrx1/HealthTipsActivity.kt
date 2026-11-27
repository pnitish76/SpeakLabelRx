package com.marwadiuniversity.speaklabelrx1

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityHealthTipsBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class HealthTipsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHealthTipsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHealthTipsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        setupChips()

        // Clicking tips reads aloud in the selected language with bouncy feedback
        binding.cardTip1.applyBouncyClick {
            AnimationHelper.scalePop(binding.cardTip1)
            speakTip(1)
        }
        binding.cardTip2.applyBouncyClick {
            AnimationHelper.scalePop(binding.cardTip2)
            speakTip(2)
        }
        binding.cardTip3.applyBouncyClick {
            AnimationHelper.scalePop(binding.cardTip3)
            speakTip(3)
        }
        binding.cardTip4.applyBouncyClick {
            AnimationHelper.scalePop(binding.cardTip4)
            speakTip(4)
        }
        binding.cardTip5.applyBouncyClick {
            AnimationHelper.scalePop(binding.cardTip5)
            speakTip(5)
        }
    }

    private fun startEntranceAnimations() {
        val tips = listOf(
            binding.cardTip1,
            binding.cardTip2,
            binding.cardTip3,
            binding.cardTip4,
            binding.cardTip5
        )
        AnimationHelper.animateStaggeredCascade(
            views = tips,
            initialDelay = 100L,
            stepDelay = 65L,
            translationDistanceDp = 20f
        )
    }

    private fun setupChips() {
        val chips = listOf(binding.chipGeneral, binding.chipSafety, binding.chipStorage)
        fun selectCategory(selected: TextView, cat: String) {
            chips.forEach {
                it.setBackgroundResource(R.drawable.bg_tab_pill_inactive)
                it.setTextColor(Color.parseColor("#64748B"))
                it.paint.isFakeBoldText = false
            }
            selected.setBackgroundResource(R.drawable.bg_tab_pill_active)
            selected.setTextColor(Color.WHITE)
            selected.paint.isFakeBoldText = true
            AnimationHelper.scalePop(selected)

            when (cat) {
                "General" -> {
                    animateTipVisibility(binding.cardTip1, true)
                    animateTipVisibility(binding.cardTip2, true)
                    animateTipVisibility(binding.cardTip3, true)
                    animateTipVisibility(binding.cardTip4, true)
                    animateTipVisibility(binding.cardTip5, true)
                }
                "Safety" -> {
                    animateTipVisibility(binding.cardTip1, false)
                    animateTipVisibility(binding.cardTip2, true)
                    animateTipVisibility(binding.cardTip3, false)
                    animateTipVisibility(binding.cardTip4, true)
                    animateTipVisibility(binding.cardTip5, false)
                }
                "Storage" -> {
                    animateTipVisibility(binding.cardTip1, false)
                    animateTipVisibility(binding.cardTip2, false)
                    animateTipVisibility(binding.cardTip3, true)
                    animateTipVisibility(binding.cardTip4, false)
                    animateTipVisibility(binding.cardTip5, true)
                }
            }
        }

        binding.chipGeneral.applyBouncyClick { selectCategory(binding.chipGeneral, "General") }
        binding.chipSafety.applyBouncyClick { selectCategory(binding.chipSafety, "Safety") }
        binding.chipStorage.applyBouncyClick { selectCategory(binding.chipStorage, "Storage") }
    }

    private fun animateTipVisibility(view: View, show: Boolean) {
        if (show) {
            if (view.visibility != View.VISIBLE) {
                view.visibility = View.VISIBLE
                view.alpha = 0f
                view.translationY = 16f
                view.animate().alpha(1f).translationY(0f).setDuration(220).start()
            }
        } else {
            if (view.visibility == View.VISIBLE) {
                view.animate().alpha(0f).translationY(16f).setDuration(180).withEndAction {
                    view.visibility = View.GONE
                }.start()
            }
        }
    }

    private fun speakTip(tipNumber: Int) {
        val lang = TtsManager.currentLanguage
        val speechText = when (tipNumber) {
            1 -> when (lang) {
                "Hindi" -> "दवाइयाँ समय पर लें। रिमाइंडर सेट करें और कभी भी खुराक न छोड़ें।"
                "Gujarati" -> "દવાઓ સમયસર લો. રીમાઇન્ડર સેટ કરો અને ક્યારેય ડોઝ ચૂકશો નહીં."
                "Bengali" -> "সময়মতো ওষুধ খান। অনুস্মারক সেট করুন এবং কখনও ডোজ মিস করবেন না।"
                "Marathi" -> "औषधे वेळेवर घ्या. स्मरणपत्रे सेट करा आणि कधीही डोस चुकवू नका."
                "Tamil" -> "மருந்துகளை சரியான நேரத்தில் எடுத்துக் கொள்ளுங்கள். நினைவூட்டல்களை அமைத்து எந்த மருந்தையும் தவறவிடாதீர்கள்."
                else -> "Take medicines on time. Set reminders and never miss a dose."
            }
            2 -> when (lang) {
                "Hindi" -> "दवाइयों का पूरा कोर्स पूरा करें, विशेषकर एंटीबायोटिक्स का।"
                "Gujarati" -> "સંપૂર્ણ કોર્સ પૂરો કરો, ખાસ કરીને એન્ટિબાયોટિક્સ."
                "Bengali" -> "সম্পূর্ণ কোর্স শেষ করুন, বিশেষ করে অ্যান্টিবায়োটিক।"
                "Marathi" -> "संपूर्ण कोर्स पूर्ण करा, विशेषतः अँटीबायोटिक्स."
                "Tamil" -> "முழு படிப்பையும் முடிக்கவும், குறிப்பாக நுண்ணுயிர் எதிர்ப்பிகள்."
                else -> "Complete the full course, especially antibiotics."
            }
            3 -> when (lang) {
                "Hindi" -> "दवाइयों को सही ढंग से रखें। ठंडी और सूखी जगह पर रखें।"
                "Gujarati" -> "દવાઓ યોગ્ય રીતે સંગ્રહિત કરો. ઠંડી, સૂકી જગ્યાએ રાખો."
                "Bengali" -> "ওষুধ সঠিকভাবে সংরক্ষণ করুন। একটি শীতল, শুকনো জায়গায় রাখুন।"
                "Marathi" -> "औषधे योग्य प्रकारे साठवा. थंड, कोरड्या जागी ठेवा."
                "Tamil" -> "மருந்துகளை முறையாக சேமிக்கவும். குளிர்ந்த, உலர்ந்த இடத்தில் வைக்கவும்."
                else -> "Store medicines properly. Keep in a cool, dry place."
            }
            4 -> when (lang) {
                "Hindi" -> "खुद से दवा न लें। हमेशा डॉक्टर से सलाह लें।"
                "Gujarati" -> "જાતે દવા ન લો. હંમેશા ડૉક્ટરની સલાહ લો."
                "Bengali" -> "নিজে নিজে ওষুধ খাবেন না। সর্বদা ডাক্তারের পরামর্শ নিন।"
                "Marathi" -> "स्वतःहून औषध घेऊ नका. नेहमी डॉक्टरांचा सल्ला घ्या."
                "Tamil" -> "சுயமாக மருந்து உட்கொள்ள வேண்டாம். எப்போதும் மருத்துவரை அணுகவும்."
                else -> "Do not self-medicate. Always consult a doctor."
            }
            5 -> when (lang) {
                "Hindi" -> "बच्चों की पहुँच से दूर रखें। दवाइयों को सुरक्षित रखें।"
                "Gujarati" -> "બાળકોથી દૂર રાખો. દવાઓ સુરક્ષિત રીતે સંગ્રહિત કરો."
                "Bengali" -> "শিশুদের থেকে দূরে রাখুন। ওষুধ নিরাপদে সংরক্ষণ করুন।"
                "Marathi" -> "मुलांपासून दूर ठेवा. औषधे सुरक्षित ठेवा."
                "Tamil" -> "குழந்தைகளிடமிருந்து தள்ளி வைக்கவும். மருந்துகளை பாதுகாப்பாக சேமிக்கவும்."
                else -> "Keep away from children. Store medicines safely."
            }
            else -> "Health tip."
        }

        TtsManager.speak(this, speechText)
    }
}
