package com.marwadiuniversity.speaklabelrx1.utils

import com.marwadiuniversity.speaklabelrx1.data.MedicineDatabase

object ClinicalKnowledgeEngine {

    data class MedicineEntry(
        val keywords: List<String>,
        val genericName: String,
        val brandNames: String,
        val category: String,
        val uses: String,
        val adultDose: String,
        val timing: String,
        val sideEffects: String,
        val precautions: String,
        val alternatives: String
    )

    private val MEDICINE_KNOWLEDGE_BASE = listOf(
        MedicineEntry(
            keywords = listOf("paracetamol", "dolo", "crocin", "calpol", "acetaminophen", "fever tablet", "pcm", "pacimol"),
            genericName = "Paracetamol (Acetaminophen) 500mg - 650mg",
            brandNames = "Dolo-650, Crocin Advance, Calpol 650, Pacimol 650, P-650",
            category = "Antipyretic & Analgesic (Fever & Pain Reliever)",
            uses = "Rapidly lowers high fever and relieves mild to moderate pain (headache, body ache, toothache, muscle aches, and viral cold symptoms).",
            adultDose = "500 mg to 650 mg every 4 to 6 hours as needed. Never exceed 4000 mg (4 grams) in a 24-hour window.",
            timing = "Can be taken before or after meals with water. Taking with food minimizes mild stomach discomfort.",
            sideEffects = "Extremely well tolerated at recommended doses. Rare mild skin rash or nausea. Overuse causes severe liver toxicity.",
            precautions = "Do not consume alcohol while taking Paracetamol. Check labels of other cold medicines to avoid accidental double-dosing.",
            alternatives = "Crocin Advance 650, Calpol 650, Pacimol 650. For inflammation and joint pain: Combiflam (Ibuprofen + Paracetamol) or Zerodol-P (Aceclofenac + Paracetamol)."
        ),
        MedicineEntry(
            keywords = listOf("combiflam", "brufen", "ibuprofen", "pain killer", "ibugesic"),
            genericName = "Ibuprofen 400mg (+ Paracetamol 325mg in Combiflam)",
            brandNames = "Combiflam, Brufen 400, Ibugesic-Plus, Flexon",
            category = "NSAID (Non-Steroidal Anti-Inflammatory Drug)",
            uses = "Relieves inflammatory pain, swelling, toothache, arthritis, backache, joint stiffness, and menstrual cramps.",
            adultDose = "Adults: 1 tablet 2 to 3 times daily with food. Do not take continuously for more than 5 days without medical advice.",
            timing = "Strictly AFTER meals with a full glass of water. Never take on an empty stomach to protect your stomach lining.",
            sideEffects = "Stomach irritation, acidity, nausea, or heartburn. Prolonged use risks peptic ulcers.",
            precautions = "Avoid in patients with active gastric ulcers, kidney disease, or in the 3rd trimester of pregnancy. Do not combine with Aspirin.",
            alternatives = "Brufen 400, Zerodol-P (Aceclofenac + Paracetamol), Voveran-50 (Diclofenac), or Paracetamol alone (Dolo-650) for mild non-inflammatory pain."
        ),
        MedicineEntry(
            keywords = listOf("zerodol", "aceclofenac", "zerodol-p", "zerodol-sp", "hifenac", "aceclo"),
            genericName = "Aceclofenac 100mg + Paracetamol 325mg (± Serratiopeptidase)",
            brandNames = "Zerodol-P, Zerodol-SP, Hifenac-P, Aceclo-Plus",
            category = "Potent NSAID & Anti-inflammatory Pain Reliever",
            uses = "Relieves severe joint pain, post-surgical pain, dental extractions, osteoarthritis, sprains, and sports injuries.",
            adultDose = "1 tablet twice daily (morning & evening) after food.",
            timing = "Take strictly AFTER food with plenty of water. Co-prescribing with an antacid like Pantoprazole is recommended.",
            sideEffects = "Epigastric discomfort, dizziness, nausea, or loose stools.",
            precautions = "Do not take on an empty stomach. Not recommended in severe kidney impairment or during pregnancy.",
            alternatives = "Hifenac-P, Combiflam, Voveran-50 (Diclofenac), or Ketorol-DT for acute dental pain."
        ),
        MedicineEntry(
            keywords = listOf("augmentin", "amoxicillin", "novamox", "amoxyclav", "clavulanate", "moxikind", "clavam"),
            genericName = "Amoxicillin 500mg + Potassium Clavulanate 125mg (625mg)",
            brandNames = "Augmentin 625 Duo, Clavam 625, Moxikind-CV 625, Advent 625",
            category = "Broad-Spectrum Penicillin Antibiotic",
            uses = "Treats bacterial infections of the lungs/chest (pneumonia, bronchitis), throat, ears, sinuses, skin, and urinary tract (UTI).",
            adultDose = "1 tablet (625 mg) twice daily (every 12 hours) for 5 to 7 days as prescribed.",
            timing = "Best taken at the start of a meal to enhance absorption and minimize stomach upset.",
            sideEffects = "Mild diarrhea, loose stools, nausea, or abdominal cramps. Taking probiotics (like Sporlac) helps restore gut flora.",
            precautions = "Always finish the FULL prescribed duration even if you feel better. Seek immediate emergency care if allergic hives or wheezing occur.",
            alternatives = "Clavam 625, Moxikind-CV 625, Novamox 500. For penicillin-allergic patients: Azithromycin (Azee 500) or Cefixime (Taxim-O 200)."
        ),
        MedicineEntry(
            keywords = listOf("azithromycin", "azee", "azithral", "zady", "azicip"),
            genericName = "Azithromycin 250mg / 500mg",
            brandNames = "Azee 500, Azithral 500, Zady 500, Azicip 500",
            category = "Macrolide Antibiotic",
            uses = "Treats throat infections (pharyngitis, tonsillitis), bacterial bronchitis, pneumonia, sinusitis, typhoid, and ear infections.",
            adultDose = "Adults: 500 mg once daily for 3 to 5 consecutive days as directed.",
            timing = "Take once daily at the same time, either 1 hour before or 2 hours after meals with water.",
            sideEffects = "Mild nausea, diarrhea, abdominal cramps, or temporary metallic taste.",
            precautions = "Complete the 3 to 5 day course completely. Do not take with aluminium or magnesium antacids simultaneously.",
            alternatives = "Azithral 500, Zady 500. Alternative broad-spectrum antibiotics: Augmentin 625 Duo, Cefixime (Taxim-O 200), or Ciprofloxacin (Ciplox 500)."
        ),
        MedicineEntry(
            keywords = listOf("pantoprazole", "pan", "pan-40", "pan-d", "pantocid", "pantosec", "pantodac"),
            genericName = "Pantoprazole 40mg (± Domperidone 30mg in Pan-D)",
            brandNames = "Pan-40, Pan-D, Pantocid 40, Pantodac, Pantosec",
            category = "Proton Pump Inhibitor (PPI Antacid)",
            uses = "Provides long-lasting relief from acid reflux (GERD), heartburn, morning acidity, stomach ulcers, and protects gut from painkillers.",
            adultDose = "1 tablet/capsule once daily in the morning.",
            timing = "Take 30 to 60 minutes BEFORE breakfast on an empty stomach with a full glass of water.",
            sideEffects = "Generally very well tolerated. Rare mild headache, gas, or mild diarrhea.",
            precautions = "Swallow whole; do not crush or chew delayed-release tablets. Do not discontinue abruptly if taken long-term.",
            alternatives = "Pantocid 40, Pantodac. Equivalent PPI alternatives: Omeprazole (Omez 20), Rabeprazole (Razo 20), Esomeprazole (Nexpro 40). For instant liquid relief: Digene or Gelusil."
        ),
        MedicineEntry(
            keywords = listOf("omez", "omeprazole", "omez-d", "omecid", "omizac"),
            genericName = "Omeprazole 20mg (± Domperidone in Omez-D)",
            brandNames = "Omez 20, Omez-D, Omecid, Omizac",
            category = "Proton Pump Inhibitor (Acid Reducer)",
            uses = "Relieves severe heartburn, indigestion, peptic ulcers, acid reflux, and gas bloating.",
            adultDose = "20 mg once daily before meals.",
            timing = "Take in the morning on an empty stomach 30 minutes before your first meal.",
            sideEffects = "Mild stomach discomfort, flatulence, or headache.",
            precautions = "Avoid spicy, oily, and caffeinated beverages for best acid relief.",
            alternatives = "Pantoprazole (Pan-40, Pantocid), Rabeprazole (Razo 20), Esomeprazole (Nexpro). For fast acidity: Digene syrup or Eno."
        ),
        MedicineEntry(
            keywords = listOf("cetirizine", "cetzine", "alerid", "okacet", "allergy tablet", "zyrtec"),
            genericName = "Cetirizine Hydrochloride 10mg",
            brandNames = "Cetzine 10, Alerid, Okacet, Zyrtec",
            category = "2nd Generation Antihistamine (Anti-Allergic)",
            uses = "Relieves runny nose, continuous sneezing, itchy throat, watery eyes, allergic hives, and insect bites.",
            adultDose = "Adults: 1 tablet (10 mg) once daily, preferably in the evening or at bedtime.",
            timing = "Can be taken with or without food.",
            sideEffects = "Mild drowsiness or sleepiness, dry mouth, or headache in some individuals.",
            precautions = "Avoid driving or operating heavy machinery if feeling sleepy. Avoid combining with alcohol.",
            alternatives = "Alerid, Okacet. Non-drowsy daytime alternative: Allegra (Fexofenadine 120/180). For nighttime allergic asthma/cough: Montair-LC (Levocetirizine + Montelukast)."
        ),
        MedicineEntry(
            keywords = listOf("montair", "montair-lc", "levocetirizine", "montelukast", "levocet", "telekast", "montek"),
            genericName = "Montelukast 10mg + Levocetirizine 5mg",
            brandNames = "Montair-LC, Levocet-M, Telekast-L, Montek-LC",
            category = "Anti-Allergic & Leukotriene Receptor Antagonist",
            uses = "Treats allergic asthma, allergic rhinitis, chronic nighttime cough, chest tightness from allergies, and seasonal pollen allergies.",
            adultDose = "1 tablet once daily at bedtime.",
            timing = "Take at bedtime with or without food. Consistent daily evening timing gives maximum overnight allergy relief.",
            sideEffects = "Mild drowsiness, dry mouth, or vivid dreams in rare instances.",
            precautions = "Not intended for treating sudden acute asthma attacks (use a rescue inhaler like Salbutamol instead).",
            alternatives = "Levocet-M, Montek-LC, Telekast-L. Alternatives for allergic rhinitis: Allegra 120mg (Fexofenadine) or Cetirizine 10mg."
        ),
        MedicineEntry(
            keywords = listOf("allegra", "fexofenadine", "fexo", "fexova"),
            genericName = "Fexofenadine 120mg / 180mg",
            brandNames = "Allegra 120, Allegra 180, Fexova, Fexy",
            category = "Non-Sedating Antihistamine",
            uses = "Provides 24-hour relief from seasonal allergies, hay fever, itchy eyes, skin rashes, and chronic hives with zero drowsiness.",
            adultDose = "120 mg or 180 mg once daily with water.",
            timing = "Take with water. Avoid taking with fruit juices (grapefruit, orange, or apple juice) as they reduce drug absorption.",
            sideEffects = "Very clean profile with almost no sedation. Rare mild headache.",
            precautions = "Safe for daytime workers and drivers who require non-drowsy allergy management.",
            alternatives = "Fexova, Fexy 120. Other antihistamine alternatives: Cetirizine 10mg (Cetzine), Levocetirizine (Levocet 5mg), or Bilastine 20mg."
        ),
        MedicineEntry(
            keywords = listOf("metformin", "glycomet", "sugar tablet", "diabetes tablet", "glucophage"),
            genericName = "Metformin Hydrochloride 500mg / 850mg / 1000mg",
            brandNames = "Glycomet 500, Glycomet-SR, Glucophage, Obimet",
            category = "Biguanide Oral Antidiabetic",
            uses = "First-line medicine to control blood sugar levels in Type 2 Diabetes; also improves insulin sensitivity in PCOS.",
            adultDose = "500 mg to 1000 mg 1 to 2 times daily as tailored by your physician.",
            timing = "Take with or immediately AFTER meals to minimize gastrointestinal symptoms.",
            sideEffects = "Mild nausea, metallic taste, or loose stools during initial weeks. Taking with food helps significantly.",
            precautions = "Monitor blood sugar regularly. Stay hydrated and avoid heavy alcohol consumption.",
            alternatives = "Glycomet-SR, Glucophage. Common combination alternatives: Glimepiride + Metformin (Amaryl M), Sitagliptin + Metformin (Janumet), or Dapagliflozin (Forxiga)."
        ),
        MedicineEntry(
            keywords = listOf("telmisartan", "telma", "telma-40", "telma-h", "bp tablet", "blood pressure", "telmikind"),
            genericName = "Telmisartan 40mg (± Hydrochlorothiazide in Telma-H)",
            brandNames = "Telma 40, Telma-H, Telmikind 40, Micardis, Telpres",
            category = "Angiotensin II Receptor Blocker (Antihypertensive)",
            uses = "Controls high blood pressure (hypertension) and protects kidneys, heart, and blood vessels from cardiovascular damage.",
            adultDose = "1 tablet (40 mg) once daily at the same time each day.",
            timing = "Can be taken with or without food, preferably in the morning.",
            sideEffects = "Mild dizziness, back pain, or fatigue as blood pressure stabilizes.",
            precautions = "Never discontinue blood pressure medicine suddenly. Monitor your BP readings weekly.",
            alternatives = "Telmikind 40, Telpres 40. Alternative BP medicine classes: Amlodipine (Stamlo 5, Amlong), Losartan (Repace 50), or Enalapril (Envas 5)."
        ),
        MedicineEntry(
            keywords = listOf("amlodipine", "stamlo", "amlong", "amlovas"),
            genericName = "Amlodipine 5mg",
            brandNames = "Stamlo 5, Amlong 5, Amlovas 5, Norvasc",
            category = "Calcium Channel Blocker (Antihypertensive)",
            uses = "Treats high blood pressure and prevents chest pain (angina) by relaxing and widening blood vessels.",
            adultDose = "5 mg once daily.",
            timing = "Take once daily with water at a fixed time.",
            sideEffects = "Mild ankle swelling (peripheral edema), flushing, or dizziness upon standing.",
            precautions = "Inform your doctor if pedal or ankle swelling becomes noticeable.",
            alternatives = "Amlong 5, Amlovas 5. Common combination alternatives: Telmisartan + Amlodipine (Telma-AM), or Cilnidipine (Cilacar 10)."
        ),
        MedicineEntry(
            keywords = listOf("meftal", "meftal-spas", "stomach pain tablet", "period pain", "cramp", "cyclopam"),
            genericName = "Mefenamic Acid 250mg + Dicyclomine Hydrochloride 10mg",
            brandNames = "Meftal-Spas, Cyclopam, Spasmo-Proxyvon, Baralgan-M",
            category = "Antispasmodic & Analgesic",
            uses = "Relieves severe abdominal cramps, menstrual pain (dysmenorrhea), intestinal colic, and spasmodic stomach aches.",
            adultDose = "1 tablet 2 to 3 times daily during active pain.",
            timing = "Take strictly with or AFTER food with plenty of water. Do not take on an empty stomach.",
            sideEffects = "Dry mouth, mild dizziness, blurred vision, or drowsiness.",
            precautions = "Do not take for prolonged periods. Consult a gynecologist or physician for recurring severe abdominal pain.",
            alternatives = "Cyclopam, Baralgan-M, Spasmo-Proxyvon. For non-spasmodic gastric burning: Digene syrup or Pan-40."
        ),
        MedicineEntry(
            keywords = listOf("sinarest", "solvin", "cheston", "wikoryl", "cold tablet"),
            genericName = "Paracetamol + Phenylephrine + Chlorpheniramine (CPM)",
            brandNames = "Sinarest, Solvin Cold, Cheston Cold, Wikoryl, Coldact",
            category = "Combination Cold & Sinus Decongestant",
            uses = "Comprehensive relief from common cold, blocked nose, sinus headache, sneezing, runny nose, and feverishness.",
            adultDose = "1 tablet 2 to 3 times daily after meals for 3 to 5 days.",
            timing = "Take after food with warm water.",
            sideEffects = "Mild sleepiness, dry mouth, or lightheadedness.",
            precautions = "Avoid driving after taking. Do not combine with other Paracetamol tablets to prevent overdose.",
            alternatives = "Solvin Cold, Cheston Cold, Wikoryl. Non-drowsy allergy alternative: Allegra 120mg (Fexofenadine). Nasal spray: Otrivin."
        ),
        MedicineEntry(
            keywords = listOf("digene", "gelusil", "eno", "antacid syrup", "mucaine"),
            genericName = "Magnesium Hydroxide + Aluminium Hydroxide + Simethicone",
            brandNames = "Digene Chewable / Syrup, Gelusil, Eno Fruit Salt, Mucaine Gel",
            category = "Fast-Acting Antacid & Antiflatulent",
            uses = "Immediate cooling relief from acute acidity, chest heartburn, sour belching, acid reflux, and stomach gas.",
            adultDose = "Chew 2 tablets or take 10 to 15 ml liquid syrup after meals and at bedtime as needed.",
            timing = "Take 30 to 60 minutes after meals or whenever acid burning occurs.",
            sideEffects = "Very safe. Chalky taste or temporary bowel changes with excessive consumption.",
            precautions = "Allow 2 hours between antacids and antibiotics, as antacids can reduce antibiotic absorption.",
            alternatives = "Gelusil, Mucaine Gel, Eno. Long-acting morning tablet alternatives: Pantoprazole (Pan-40) or Omeprazole (Omez 20)."
        ),
        MedicineEntry(
            keywords = listOf("emeset", "ondansetron", "vomikind", "vomit tablet", "nausea", "ondem"),
            genericName = "Ondansetron 4mg",
            brandNames = "Emeset 4, Vomikind 4, Ondem 4, Zofran",
            category = "5-HT3 Antagonist Antiemetic (Anti-Vomiting)",
            uses = "Prevents and halts nausea and vomiting caused by gastroenteritis, stomach flu, motion sickness, surgery, or medications.",
            adultDose = "1 tablet (4 mg) 1 to 2 times daily as needed.",
            timing = "Take 30 minutes before food or at the onset of nausea with a sip of water.",
            sideEffects = "Mild headache, constipation, or feeling flushed.",
            precautions = "Drink Oral Rehydration Solution (ORS) in sips to avoid dehydration during vomiting episodes.",
            alternatives = "Vomikind 4, Ondem 4. Alternative anti-nausea medicines: Domperidone 10mg (Domstal) or Metoclopramide (Perinorm)."
        ),
        MedicineEntry(
            keywords = listOf("loperamide", "imodium", "loose motion tablet", "diarrhea tablet", "lopamide"),
            genericName = "Loperamide Hydrochloride 2mg",
            brandNames = "Imodium 2, Lopamide, Eldoper",
            category = "Antimotility Antidiarrheal",
            uses = "Slows intestinal transit to control sudden acute diarrhea and reduce loose stool frequency.",
            adultDose = "Adults: Initially take 2 capsules (4 mg), then 1 capsule (2 mg) after each unformed stool. Max 8 capsules (16 mg) daily.",
            timing = "Take with water. Continue drinking plenty of ORS or electrolytes.",
            sideEffects = "Constipation, stomach cramps, or mild drowsiness.",
            precautions = "Do not take if high fever or blood/mucus in stool is present (indicative of invasive bacterial infection).",
            alternatives = "Lopamide, Eldoper. Probiotic gut restorers: Sporlac DS, Econorm. For bacterial diarrhea: Ofloxacin + Ornidazole (Oflox-OZ) as prescribed."
        ),
        MedicineEntry(
            keywords = listOf("cough syrup", "cough", "ascoril", "benadryl", "grilinctus", "alex", "zedex"),
            genericName = "Targeted Cough Formulation (Dry Cough vs Wet Cough)",
            brandNames = "Ascoril-D / Alex / Benadryl DR (Dry Cough), Ascoril-LS / Grilinctus-BM (Wet Cough)",
            category = "Antitussive / Mucolytic Expectorant",
            uses = "• For Dry Cough (tickling, no mucus): Dextromethorphan suppresses throat reflex.\n• For Wet Cough (chest congestion, mucus): Ambroxol + Levosalbutamol + Guaifenesin thins and expels chest phlegm.",
            adultDose = "Adults: 5 ml to 10 ml three times daily using the provided measuring cup.",
            timing = "Take with warm water. Avoid drinking cold beverages immediately after taking syrup.",
            sideEffects = "Mild drowsiness with dry cough syrups; mild hand tremors or palpitations with bronchodilators.",
            precautions = "Choose the right formula: never take a dry cough suppressant for heavy chest phlegm.",
            alternatives = "• Dry Cough Syrups: Ascoril-D, Alex, Benadryl DR, Zedex.\n• Wet Cough Syrups: Ascoril-LS, Grilinctus-BM, Macbery, Asthalin Expectorant.\n• Allergic Cough Tablets: Montair-LC, Levocet-M."
        )
    )

    /**
     * Answers clinical health & medication questions using deep pharmacological rules.
     */
    fun answerQuestion(rawQuery: String): String {
        val q = rawQuery.lowercase().trim()

        // 1. Direct Drug Match in Knowledge Base (Detailed Clinical Monograph with Alternatives)
        val matchedEntry = MEDICINE_KNOWLEDGE_BASE.firstOrNull { entry ->
            entry.keywords.any { keyword -> q.contains(keyword) }
        }

        if (matchedEntry != null) {
            return formatMedicineResponse(matchedEntry, q)
        }

        // 2. Check MedicineDatabase catalog for OCR/catalog medicines
        val analysis = MedicineDatabase.analyzeMedicineText(q)
        if (analysis.isRecognized) {
            val med = analysis.medicine
            return formatCatalogResponse(med, q)
        }

        // 3. Drug-to-Drug Interactions
        val interactionResponse = checkDrugInteractions(q)
        if (interactionResponse != null) return interactionResponse

        // 4. Pregnancy & Lactation Safety
        if (q.contains("pregnancy") || q.contains("pregnant") || q.contains("breastfeed") || q.contains("nursing") || q.contains("baby")) {
            return checkPregnancySafety(q)
        }

        // 5. Timing, Meals & Food (Before/After food, Morning/Night)
        if (q.contains("when") || q.contains("time") || q.contains("before food") || q.contains("after food") ||
            q.contains("empty stomach") || q.contains("morning") || q.contains("night") || q.contains("food")
        ) {
            return checkFoodAndTiming(q)
        }

        // 6. Side Effects & Adverse Reactions
        if (q.contains("side effect") || q.contains("adverse") || q.contains("reaction") || q.contains("harm") || q.contains("danger")) {
            return checkSideEffects(q)
        }

        // 7. Missed Dose Guidelines
        if (q.contains("missed") || q.contains("forgot") || q.contains("skip") || q.contains("forgotten")) {
            return "If you miss a dose, take it as soon as you remember. However, if it is almost time for your next scheduled dose, skip the missed dose and resume your regular timing. Never take a double dose to compensate."
        }

        // 8. Alcohol & Lifestyle
        if (q.contains("alcohol") || q.contains("beer") || q.contains("wine") || q.contains("drink")) {
            return "Consuming alcohol with medications is generally discouraged. Alcohol increases liver stress with Paracetamol, reduces antibiotic effectiveness, and causes severe drowsiness and dizziness when combined with allergy, pain, or cold medicines."
        }

        // 9. Overdose & Toxicity
        if (q.contains("overdose") || q.contains("too much") || q.contains("extra dose") || q.contains("double dose")) {
            return "Taking more than the prescribed dose can cause serious organ toxicity (such as liver damage with Paracetamol or gastrointestinal bleeding with NSAIDs). Seek emergency medical care or visit the nearest hospital immediately with the medicine package."
        }

        // 10. Symptom-based Triage (Fever, Cold, Acidity, Headache, Cough, etc.) -> Multiple Medicines
        val symptomAdvice = checkSymptomGuidance(q)
        if (symptomAdvice != null) return symptomAdvice

        // 11. Comprehensive clinical fallback
        return "SpeakLabel AI Medical Guidance: For optimal safety, always follow the dosage prescribed on your doctor's slip, take medications at consistent intervals with water, and complete full courses of antibiotics. You can ask me about any specific medicine (e.g., 'What is Dolo 650?', 'When to take Pantoprazole?', 'Medicines for headache', or 'Can I take Paracetamol with Augmentin?')."
    }

    private fun formatMedicineResponse(med: MedicineEntry, query: String): String {
        val wantsSideEffects = query.contains("side effect") || query.contains("adverse") || query.contains("harm")
        val wantsDose = query.contains("how to take") || query.contains("dose") || query.contains("when") || query.contains("timing") || query.contains("after food") || query.contains("before food")
        val wantsPregnancy = query.contains("pregnant") || query.contains("pregnancy") || query.contains("baby")

        return when {
            wantsSideEffects ->
                "💊 ${med.genericName} (${med.brandNames}):\n• Side Effects: ${med.sideEffects}\n• Precautions: ${med.precautions}\n• Equivalent Brands & Substitutes: ${med.alternatives}"
            wantsDose ->
                "💊 ${med.genericName} (${med.brandNames}):\n• Dosage: ${med.adultDose}\n• Food & Timing: ${med.timing}\n• Safety: ${med.precautions}\n• Equivalent Brands & Alternatives: ${med.alternatives}"
            wantsPregnancy ->
                "💊 ${med.genericName} (${med.brandNames}):\n• Category: ${med.category}\n• Guidance: Consult an OB/GYN before taking during pregnancy or breastfeeding. ${med.precautions}\n• Alternatives: ${med.alternatives}"
            else ->
                "💊 ${med.genericName} (${med.brandNames})\n• Category: ${med.category}\n• Uses: ${med.uses}\n• Dosage: ${med.adultDose}\n• Timing: ${med.timing}\n• Other Equivalent Brands & Alternatives:\n  ${med.alternatives}\n• Safety: ${med.precautions}"
        }
    }

    private fun formatCatalogResponse(med: com.marwadiuniversity.speaklabelrx1.data.Medicine, query: String): String {
        return "💊 ${med.brand} (${med.name})\n• Uses: ${med.uses}\n• Typical Dose: ${med.dose} (${med.frequency}, ${med.duration})\n• Timing: ${med.instructions}. ${med.generalDose}\n• Manufacturer: ${med.manufacturer}."
    }

    private fun checkDrugInteractions(q: String): String? {
        val hasParacetamol = q.contains("paracetamol") || q.contains("dolo") || q.contains("crocin") || q.contains("calpol")
        val hasAmoxicillin = q.contains("amoxicillin") || q.contains("novamox") || q.contains("augmentin")
        val hasIbuprofen = q.contains("ibuprofen") || q.contains("combiflam") || q.contains("brufen")
        val hasPantoprazole = q.contains("pantoprazole") || q.contains("pan") || q.contains("omez") || q.contains("antacid")
        val hasAspirin = q.contains("aspirin") || q.contains("ecosprin")
        val hasAzithromycin = q.contains("azithromycin") || q.contains("azee")

        if (hasParacetamol && hasAmoxicillin) {
            return "Yes, Paracetamol and Amoxicillin can safely be taken together. Paracetamol addresses fever and pain while Amoxicillin treats the bacterial infection. Take Paracetamol after meals."
        }
        if (hasParacetamol && hasIbuprofen) {
            return "Paracetamol and Ibuprofen work through different mechanisms and are frequently combined (as in Combiflam). However, avoid exceeding the maximum daily dose and always take after food."
        }
        if (hasIbuprofen && hasAspirin) {
            return "⚠️ Caution: Combining Ibuprofen with Aspirin is NOT recommended. Both are NSAIDs, and co-administration substantially elevates the risk of severe gastric ulceration and stomach bleeding."
        }
        if (hasPantoprazole && (hasAmoxicillin || hasAzithromycin)) {
            return "Pantoprazole and antibiotics are frequently co-prescribed. Pantoprazole protects your stomach lining from antibiotic-induced gastritis. Take Pantoprazole 30 minutes before breakfast."
        }
        if (hasPantoprazole && hasIbuprofen) {
            return "Taking Pantoprazole with Ibuprofen is a very common protective combination. Pantoprazole guards the gastric mucosa against NSAID-induced acidity and stomach irritation."
        }
        return null
    }

    private fun checkPregnancySafety(q: String): String {
        return when {
            q.contains("paracetamol") || q.contains("dolo") || q.contains("crocin") ->
                "Paracetamol is considered the safest first-line pain and fever reliever during pregnancy when used at the lowest effective dose for short durations. Always keep your doctor informed."
            q.contains("ibuprofen") || q.contains("combiflam") || q.contains("aspirin") || q.contains("nsaid") ->
                "⚠️ Ibuprofen and Aspirin are generally NOT recommended during pregnancy, particularly during the third trimester, due to risks of premature closure of fetal ductus arteriosus and labor complications."
            q.contains("amoxicillin") || q.contains("penicillin") ->
                "Amoxicillin has a favorable safety profile (Category B) and is widely prescribed when indicated for maternal bacterial infections. Never self-medicate."
            else ->
                "Medications during pregnancy or breastfeeding should only be taken under direct guidance from your OB/GYN to ensure safety for both mother and fetus."
        }
    }

    private fun checkFoodAndTiming(q: String): String {
        return when {
            q.contains("pantoprazole") || q.contains("pan") || q.contains("omez") || q.contains("rabeprazole") || q.contains("acidity") ->
                "Acid-reducing PPIs (Pantoprazole, Omeprazole, Rabeprazole) must be taken 30 to 60 minutes BEFORE breakfast on an empty stomach with a full glass of water."
            q.contains("cetirizine") || q.contains("cetzine") || q.contains("montair") || q.contains("allergy") ->
                "Allergy medicines like Cetirizine and Montair-LC are best taken once daily at bedtime/night, as they provide overnight symptom relief and prevent daytime drowsiness."
            q.contains("statin") || q.contains("atorva") || q.contains("cholesterol") ->
                "Cholesterol medicines (Statins like Atorvastatin) are most effective when taken in the evening or at bedtime, matching the liver's natural nocturnal cholesterol production."
            q.contains("ibuprofen") || q.contains("combiflam") || q.contains("zerodol") || q.contains("diclofenac") || q.contains("pain") ->
                "Pain relievers and NSAIDs (Combiflam, Zerodol, Brufen) must ALWAYS be taken AFTER meals with water to shield your stomach lining from irritation."
            else ->
                "General Rule: Pain relievers and antibiotics are taken AFTER food to protect the stomach. Acid reducers (PPIs) are taken BEFORE meals on an empty stomach. Allergy and cholesterol pills are best taken at bedtime."
        }
    }

    private fun checkSideEffects(q: String): String {
        return "Common medication side effects include mild stomach upset, nausea, headache, or mild drowsiness. To minimize side effects, always take doses after meals (unless instructed empty stomach) and stay hydrated. If you develop a skin rash, facial swelling, or breathing difficulty, discontinue immediately and seek emergency medical care."
    }

    private fun checkSymptomGuidance(q: String): String? {
        return when {
            q.contains("fever") || q.contains("temperature") || q.contains("chills") ->
                "🌡️ Multiple Medicine Choices For Fever:\n\n" +
                "1. Standard Fever Relief (Paracetamol 650mg):\n" +
                "   • Popular Brands: Dolo-650, Crocin Advance, Calpol 650, P-650\n" +
                "   • Dose: 1 tablet every 4-6 hours with water.\n\n" +
                "2. Fever with Severe Body Pain / Inflammation:\n" +
                "   • Popular Brands: Combiflam (Ibuprofen + Paracetamol) or Zerodol-P\n" +
                "   • Dose: Take strictly after food.\n\n" +
                "3. Fever with Cold, Sneezing & Blocked Nose:\n" +
                "   • Popular Brands: Sinarest, Solvin Cold, Cheston Cold, Wikoryl\n\n" +
                "4. Pediatric / Children (Syrups):\n" +
                "   • Popular Brands: Calpol 250 Pead suspension or Crocin DS syrup (consult pediatrician for weight-based dose)."

            q.contains("headache") || q.contains("migraine") || q.contains("head ache") ->
                "💆 Multiple Medicine Choices For Headache:\n\n" +
                "1. Mild to Moderate Tension Headache:\n" +
                "   • Popular Brands: Dolo-650, Crocin Advance, Pacimol 650 (Paracetamol)\n\n" +
                "2. Throbbing, Muscular or Severe Headache:\n" +
                "   • Popular Brands: Combiflam (Ibuprofen + Paracetamol) or Brufen 400 (after meals)\n\n" +
                "3. Sinus Headache with Congestion:\n" +
                "   • Popular Brands: Sinarest, Saridon, or Solvin Cold\n\n" +
                "4. Headache Caused by Gas / Acidity:\n" +
                "   • Popular Brands: Digene syrup + Pantoprazole (Pan-40) taken before meals."

            q.contains("acidity") || q.contains("heartburn") || q.contains("gas") || q.contains("acid reflux") ->
                "🔥 Multiple Medicine Choices For Acidity & GERD:\n\n" +
                "1. Instant Fast-Acting Antacids (Liquid / Chewables):\n" +
                "   • Popular Brands: Digene syrup, Gelusil, Mucaine Gel, Eno Fruit Salt\n" +
                "   • Timing: Take 30-60 mins after meals or during active burning.\n\n" +
                "2. Long-Acting Daily PPI Tablets (Morning):\n" +
                "   • Popular Brands: Pantoprazole (Pan-40, Pantocid), Omeprazole (Omez 20), Rabeprazole (Razo 20), Esomeprazole (Nexpro 40)\n" +
                "   • Timing: Take 30 mins before breakfast on an empty stomach.\n\n" +
                "3. Acidity with Bloating, Nausea or Vomiting:\n" +
                "   • Popular Brands: Pan-D, Omez-D, Rabekind-D (combined with Domperidone)."

            q.contains("cold") || q.contains("sneeze") || q.contains("runny nose") || q.contains("blocked nose") ->
                "🤧 Multiple Medicine Choices For Cold & Allergy:\n\n" +
                "1. Non-Drowsy Daytime Allergy Relief:\n" +
                "   • Popular Brands: Allegra 120mg / 180mg (Fexofenadine), Fexova\n\n" +
                "2. Nighttime Allergic Sneezing & Runny Nose:\n" +
                "   • Popular Brands: Cetirizine 10mg (Cetzine, Alerid, Okacet) or Montair-LC (Levocetirizine + Montelukast)\n\n" +
                "3. All-in-One Cold, Fever & Sinus Relief:\n" +
                "   • Popular Brands: Sinarest, Solvin Cold, Cheston Cold, Wikoryl\n\n" +
                "4. Severe Nasal Congestion (Sprays):\n" +
                "   • Popular Brands: Otrivin Nasal Spray (max 3 days) or Saline Nasal Drops."

            q.contains("cough") ->
                "🗣️ Multiple Medicine Choices For Cough:\n\n" +
                "1. For Dry Cough (Tickling in throat, no phlegm/mucus):\n" +
                "   • Popular Brands: Ascoril-D, Alex, Benadryl DR, Zedex\n" +
                "   • Active Ingredient: Dextromethorphan (cough suppressant).\n\n" +
                "2. For Wet / Productive Cough (Chest congestion, thick phlegm):\n" +
                "   • Popular Brands: Ascoril-LS, Grilinctus-BM, Macbery, Asthalin Expectorant\n" +
                "   • Active Ingredient: Ambroxol + Levosalbutamol + Guaifenesin (thins and expels mucus).\n\n" +
                "3. For Allergic Nighttime Cough:\n" +
                "   • Popular Brands: Montair-LC, Levocet-M (tablets taken at bedtime)."

            q.contains("stomach pain") || q.contains("stomach ache") || q.contains("abdominal pain") || q.contains("cramp") ->
                "🩹 Multiple Medicine Choices For Stomach Pain:\n\n" +
                "1. For Spasms, Colic & Menstrual Cramps:\n" +
                "   • Popular Brands: Meftal-Spas, Cyclopam, Baralgan-M, Spasmo-Proxyvon (take strictly after food)\n\n" +
                "2. For Gastric Acid Burn & Stomach Ulcer Pain:\n" +
                "   • Popular Brands: Digene syrup, Mucaine Gel, Pan-40, Gelusil\n\n" +
                "3. For Infection-Related Stomach Ache (Food Poisoning / Diarrhea):\n" +
                "   • Popular Brands: Oflox-OZ, Norflox-TZ (antibacterial + antiprotozoal) plus ORS."

            q.contains("vomit") || q.contains("nausea") || q.contains("motion sickness") ->
                "🤢 Multiple Medicine Choices For Vomiting & Nausea:\n\n" +
                "1. Primary Antiemetic (Fast control):\n" +
                "   • Popular Brands: Ondansetron 4mg (Emeset 4, Vomikind 4, Ondem 4)\n\n" +
                "2. Gastric Motility & Nausea Reliever:\n" +
                "   • Popular Brands: Domperidone 10mg (Domstal, Motilium) or Metoclopramide (Perinorm)\n\n" +
                "3. Dehydration Prevention (Essential):\n" +
                "   • Popular Brands: ORS (Electral / Prolyte) in small, frequent sips."

            q.contains("diarrhea") || q.contains("loose motion") || q.contains("dysentery") ->
                "💧 Multiple Medicine Choices For Diarrhea & Loose Motions:\n\n" +
                "1. Critical Hydration (First Step):\n" +
                "   • Popular Brands: Electral ORS, Prolyte, W.H.O. formula electrolytes\n\n" +
                "2. Stool Slowing Antimotility (Non-infectious diarrhea only):\n" +
                "   • Popular Brands: Loperamide 2mg (Imodium, Lopamide, Eldoper)\n\n" +
                "3. Gut Restoration & Probiotics:\n" +
                "   • Popular Brands: Sporlac DS, Econorm 250mg, Darolac\n\n" +
                "4. Infectious / Bacterial Diarrhea (Doctor-prescribed):\n" +
                "   • Popular Brands: Oflox-OZ, Zenflox-OZ, Norflox-TZ."

            q.contains("body ache") || q.contains("back pain") || q.contains("joint pain") || q.contains("muscle pain") ->
                "🦴 Multiple Medicine Choices For Body & Joint Pain:\n\n" +
                "1. Inflammatory & Muscle Ache:\n" +
                "   • Popular Brands: Combiflam, Brufen 400 (after meals)\n\n" +
                "2. Severe Joint, Dental or Orthopedic Pain:\n" +
                "   • Popular Brands: Zerodol-P, Zerodol-SP, Voveran-50\n\n" +
                "3. Muscle Spasm & Stiffness:\n" +
                "   • Popular Brands: Myoril 4mg, Flexon-MR (Thiocolchicoside + Paracetamol)\n\n" +
                "4. External Pain Relieving Gels / Sprays:\n" +
                "   • Popular Brands: Volini Gel, Moov Spray, Omnigel."

            q.contains("throat") || q.contains("sore throat") || q.contains("tonsil") ->
                "🧣 Multiple Medicine Choices For Sore Throat:\n\n" +
                "1. Soothing Lozenges & Sprays:\n" +
                "   • Popular Brands: Strepsils, Cofsils, Vicks VapoDrops\n\n" +
                "2. Pain & Swelling Relief:\n" +
                "   • Popular Brands: Paracetamol (Dolo 650) or Combiflam (after food)\n\n" +
                "3. Antiseptic Gargle:\n" +
                "   • Popular Brands: Betadine 2% Gargle or warm salt water\n\n" +
                "4. Bacterial Throat Infection (Prescription Antibiotics):\n" +
                "   • Popular Brands: Azithromycin (Azee 500) or Augmentin 625 Duo."

            else -> null
        }
    }
}
