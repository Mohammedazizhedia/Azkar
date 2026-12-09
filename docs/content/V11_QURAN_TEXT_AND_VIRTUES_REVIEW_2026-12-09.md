# V11 Quran text and attached-virtue review — 2026-12-09

## Scope and baseline

- Repository: `Mohammedazizhedia/Azkar`
- Source: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`
- Source SHA on `main`: `35c0b0caefb298e081153ee68e4408808a1d55f3`
- Exact inventory filter: `note === "قرآن كريم"`
- Inventory result: **119 rows** out of 291 `master_items`.
- This review is separate from PR #62 (the 172-row non-Quran/hadith queue). Mixed Qur'an-plus-hadith rows such as ID 240 are not in this exact-note inventory and are cross-referenced from PR #62.
- This branch is documentation-only. Do not change V11 source text, Qur'an text, importer, or user-facing labels from this review without a separately reviewed proposal.

## Verification standard

1. Verify every displayed ayah against one pinned Uthmani Mushaf text and the exact surah/ayah range. Use the King Fahd Glorious Qur'an Printing Complex (KFGQPC), Ḥafṣ ʿan ʿĀṣim, standard Uthmanic script, release 3.0: https://qurancomplex.gov.sa/fonts/hafs. The publisher describes the included digitally signed Word document as the complete Qur'an in the Uthmanic rasm corresponding to the Madinah Mushaf. Do not silently normalize or edit the canonical text.
2. Separately verify whether the verse range is complete, an excerpt, or has a prefixed/suffixed non-Qur'anic phrase.
3. Separate Qur'anic meaning/context from a claimed special virtue or prescribed use. A verse being Qur'an does not authenticate a special ritual use.
4. Separate permissibility of general recitation/ruqyah from a narrated fixed count, time, or guaranteed result. Counts such as 3, 7, or “once” are not hadith counts unless the cited evidence explicitly establishes them.
5. Keep scholarly tafsir/contextual interpretation distinguishable from a guaranteed effect. A verse describing an event involving Musa, the People of the Cave, Lut, or Dhul-Qarnayn is not automatically a formula guaranteeing the same event for every reciter.
6. Keep hadith grading disagreements visible. “موثوق” can describe the Qur'anic wording, but must not automatically certify every adjacent benefit, count, or ruqyah claim.

## Initial high-priority findings — first review pass

| V11 ID | Finding | Required editorial treatment |
|---:|---|---|
| 1 | Al-Fatiha is Qur'an 1:1–7. Its status as the greatest surah and its use in ruqyah are independently supported by hadith (Bukhari 4474 and 2276; Muslim 2201). | Keep the Qur'anic text and the separately sourced virtue. Do not treat the “once” UI default as a fixed Prophetic count for all uses. |
| 2 | The row displays only al-Baqarah 1–5 but its benefit cites the virtue of taking/reciting **Surah al-Baqarah as a whole** (“أخذها بركة وتركها حسرة”, Muslim 804). | Do not attach the whole-surah virtue to verses 1–5 alone. Either present the full surah as the object of that virtue or state that the five verses are an excerpt and limit their benefit to their meaning. |
| 3–10 | The listed verses (al-Baqarah 7, 18, 20, 102, 137, 165, 171, 251) are Qur'anic passages, but the individual rows assign fixed 3 / 3-or-7 repetition counts and bespoke protection/defeat outcomes without a specific Prophetic count source in the row. | Keep general Qur'an recitation/ruqyah available, but mark these counts as optional personal organization, not Sunnah or established specific effects. Benefits must describe the verse's meaning rather than promise a guaranteed result. |
| 11 | Ayat al-Kursi is correctly identified as al-Baqarah 2:255. The row's “protected from jinn until evening” benefit cites al-Hakim, Nasa'i, and al-Tabarani and al-Albani's grading, but the exact morning/evening report and its route must be distinguished from the stronger bedtime report (Bukhari 5010) and post-obligatory-prayer report. | Keep the verse. Verify the precise cited chain/wording for the morning/evening benefit and do not merge the three distinct contexts/counts. |
| 12 | Al-Baqarah 2:285–286 and the night virtue “كفتاه” are supported by Bukhari 5009 and Muslim 808. The explanatory parenthesis “كفتاه من كل سوء وشر ومن قيام الليل” is tafsir/explanation, not the literal wording of the hadith. | Keep the hadith virtue, but label the parenthetical interpretation as scholarly explanation, not as the matn's exact wording. |
| 13–22 | These passages (Al Imran 26, 54, 126, 139, 160; al-Nisa 45; al-Ma'idah 11; al-An'am 61/103; al-A'raf 46) have generic counts of 1/3 or 3 and benefits framed as protection, victory, concealment, or divine defense. The source rows do not provide specific transmitted counts for those verse selections. | Present them as selected Qur'anic reflections/duas, not as a prescribed quantified wird with guaranteed worldly outcomes. |
| 23 | Al-A'raf 7:117–122 is an established Qur'anic account of Musa's contest with the magicians and is used by scholars in ruqyah. The row's 3-or-7 count and reading over a patient/water are not a fixed count established by the cited Qur'anic text. | May be listed as Qur'an recited in ruqyah; label the count as optional/ruqyah practice, not a Prophetic specification. Avoid the categorical guarantee that it removes every type of eaten/drunk/knotted magic. |
| 24 | Al-A'raf 7:200 commands seeking refuge when provoked by Satan. The row's single count is not itself a prescribed count; the context of seeking refuge is valid. | Keep the meaning/context; present the isti'adha wording and the verse as distinct if needed. Avoid presenting “once” as a special hadith count. |
| 25 | Al-Anfal 8:30 describes the plot against the Prophet and Allah's counter-plan. | The verse is not a general formula promising to nullify every plot when recited. Keep contextual meaning, remove guaranteed-effect phrasing. |
| 26 | At-Tawbah 9:129 is Qur'an, but the seven-times promise “كفاه الله ما أهمه” comes from the separate Abu al-Darda report (Abu Dawud 5081), not from the verse itself. That report is mawquf and has a serious grading dispute (see PR #62, ID 97). | Split the Qur'anic verse from the companion report. Do not label the combined row unqualified “موثوق”; show the report's mawquf status and grading disagreement, or remove the seven-times promise pending second review. |
| 27–35 | Yونس 10:21; Yunus 10:81–82; Hud 11:52; Yusuf 12:64; ar-Ra'd 13:11/42; Ibrahim 14:46; al-Hijr 15:9/17 are meaningful Qur'anic passages, but the rows assign fixed 3/7 counts and specific protection/anti-magic/anti-conspiracy results without a transmitted count or a specific hadith for these exact verse selections. | Keep general recitation/ruqyah as appropriate, but do not turn contextual meanings into guaranteed individual protection. Fixed counts must be removed as Sunnah claims or clearly labelled personal repetition settings. |
| 34–35 | Al-Hijr 15:9 and 15:17 speak about preservation of the Reminder and protection of the heaven. The latter context is not a direct promise that reciting these two verses three times protects an individual from devils. | Correct the benefit description to the verse's context; do not describe the pair as a specific prophetic protection formula without independent evidence. |
| 36 | Al-Isra 17:45–46 describes a veil between the Prophet and those who disbelieve when the Qur'an is recited. Tafsir mentions the context of the Prophet's concealment from Quraysh; it does not establish a universal guaranteed veil for every reciter. | Label the historical/contextual tafsir accurately. Remove the guaranteed protection from attackers/devils and the fixed three-times claim unless independently sourced. |
| 37 | Al-Kahf 18:11 says Allah caused the People of the Cave to be struck upon their ears for years (sleep); it does not say they became invisible to observers. | The row's “آيات الستر والإخفاء عن أعين الظلمة” benefit is not the verse's stated meaning. Correct it to the sleep/People of the Cave context. No fixed three-times count is established. |
| 38–39 | Al-Kahf 18:16 and 18:18–19 describe the youths' withdrawal and their state in the cave. The “concealment” inference is contextual, not a general recitation guarantee. ID 39 also has two alternative counts in one field and duplicated/overlapping benefit prose. | Keep as Qur'anic narrative/dua selections; clarify context, remove guaranteed invisibility, and resolve the mixed count field. |
| 41 | Al-Kahf 18:96 describes Dhul-Qarnayn's barrier between two mountains against Ya'juj and Ma'juj. | It is not a general protective barrier formula for every reciter. Correct the benefit to its narrative context and remove the unsupported count. |
| 42 | Taha 20:69 contains the statement that the magicians' craft is only a magician's plot and that the magician does not succeed. Ibn Baz includes it among verses used in ruqyah. | Keep the ruqyah-use attribution as scholarly practice, but do not state a fixed 3/7 count or guaranteed destruction of every magician's effect as a Prophetic specification. |
| 43 | Al-Anbiya 21:70 is the account of the plot against Ibrahim being made the losers. | Do not promise that reciting it causes every plot to turn against its makers. Remove unsupported fixed count. |
| 44 | Al-Anbiya 21:87 contains the supplication of Dhun-Nun. Tirmidhi 3505 supports the virtue of the supplication in distress. | Keep the authentic/graded hadith virtue with its wording and grade, but do not invent a fixed repetition count. The verse's narrative opening should remain distinguishable from the supplication itself. |
| 45–49 | These selections (al-Hajj 22:38–40; ash-Shu'ara 26:212; al-Qasas 28:11/35; ar-Rum 30:47) describe divine defense, the devils' inability to hear, Musa's support, and the aid given to believers. | Their narrative/theological meaning is sound, but the row-specific claims of an invisible shield, guaranteed victory, or blocking all hostile plans are not established by the verse alone. Counts of three are not established. |
| 50 | **Major mismatched record:** the text is the complete Surah as-Sajdah (32:1–30), but the benefit says “Surah al-Mulk intercedes...” and the source cites Tirmidhi 2892. Tirmidhi 2892 reports that the Prophet did not sleep until reciting **both** “Alif Lam Mim Tanzil” (as-Sajdah) and “Tabarak alladhi biyadihi al-mulk” (al-Mulk). | Correct the benefit to identify the two-surah bedtime practice, and do not attach al-Mulk's independent intercession virtue to as-Sajdah alone. Either include the second surah as a separate linked entry or make the paired practice explicit. |
| 51 | Al-Ahzab 33:56 is the Qur'anic command to send blessings and peace upon the Prophet. | The general command is accurate. Any count of one or “as much as possible” is an app/UI choice, not a fixed verse count. |
| 52–54 | Saba 34:54; Fatir 35:10/43 are verses about the disbelievers' regret, good words rising to Allah, and the consequence of evil plotting. | They do not establish a three-times protective barrier or guaranteed reversal of every plot. Correct benefits to the actual context and label counts optional. |
| 55 | Yasin 36:8–9 is linked in V11 to the Prophet's Hijrah concealment story, but the commonly cited report concerns reciting the **opening of Yasin** (often described as its first verses), not a clean proof that reciting only 36:8–9 three or seven times makes the reciter invisible. The row's benefit repeats this story in several variants. | Verify the exact sira report and recited verse range; do not attribute the entire concealment event to this exact two-verse text or to a three/seven count. Keep the historical account distinct from a guaranteed contemporary effect. |
| 56–59 | Yasin 36:66–67; as-Saffat 37:7; Sad 38:32 and other narrative passages are assigned personal shielding/eye-blinding/vanishing benefits not stated as general recitation promises by their Qur'anic context. In particular, Sad 38:32 concerns Sulayman's attention to the horses and the setting of the sun, not an invisibility formula. | Correct benefits to their actual context; remove unsupported fixed counts and guaranteed effects. |
| 60–68 | Ghafir 40:44–45/51; Fussilat 41:12; az-Zukhruf 43:13–14; al-Fath 48:20/24; al-Qamar 54:37; al-Hadid 57:13; al-Munafiqun 63:8 are Qur'anic passages, but many rows attach three-times counts and individual promises of protection, victory, concealment, or an impermeable barrier. | Verify each passage's immediate context; do not promote an explanatory reflection to a guaranteed personal effect or fixed Sunnah count. ID 63 is separately supported as the travel/ride remembrance by Muslim 1342, and is already covered in PR #62 ID 240 (but its wrapper braces need correction). |
| 69 | Full Surah al-Mulk is correctly present. Its intercession virtue is specifically Tirmidhi 2891 (Abu Hurayrah; Tirmidhi grades it hasan). Tirmidhi 2892 is a different report about reciting both as-Sajdah and al-Mulk before sleep. The grave-punishment wording comes from Tirmidhi 2890, whose grading is disputed/weak in some editions/assessments. | Separate the intercession virtue (2891), paired bedtime practice (2892), and grave-punishment report (2890) with its grading disagreement. Do not cite 2892 as the source for al-Mulk's intercession. |
| 70 | Al-Qalam 68:51–52 is often discussed in tafsir in connection with the evil eye, but the verse itself is not a fixed three-times ruqyah instruction and does not say it independently cancels the evil eye. | Present the tafsir interpretation as interpretation; do not state a prescribed count or a guaranteed anti-eye effect. |
| 71–74 | Al-Jinn 72:9; al-Mutaffifin 83:15; at-Tariq 86:4 and 86:15–17 describe devils' eavesdropping, the disbelievers' veil from their Lord, every soul's guardian, and the disbelievers' plotting. | These are not general personal protection/anti-plot formulas. Correct benefits to their context and remove unsupported three-times claims. |
| 75 | Al-Kafirun 109:1–6 before sleep has a separate report in Abu Dawud 5055/Tirmidhi 3403 describing it as a disavowal of shirk. | Keep the bedtime context with the report and its grade. Do not treat the count as more than the reported single recitation. |
| 76–78 | Al-Ikhlas, al-Falaq, and an-Nas recited three times morning/evening are supported by Abu Dawud 5082 and Tirmidhi 3575. Their recitation before sleep is also supported in a separate report (Bukhari 5017). | Preserve the three-times morning/evening Sunnah and the separate bedtime practice. Do not imply that the same three-times count is prescribed in every listed group (e.g. after each prayer); distinguish after-prayer recitation from morning/evening and bedtime. |
| 196 | Duplicate full Surah al-Mulk record of ID 69. | Consolidate duplicates without losing separate virtue references and their grading differences. |
| 197 | Al-Mulk 67:3–4 is Qur'an, but V11 itself admits that specializing it as ruqyah for the evil eye is ijtihad and that no Prophetic hadith establishes that specialization. The row still sets three repetitions. | Keep any such selection explicitly marked as personal/ijtihadi, not “موثوق” as a special ruqyah formula; remove the fixed count as a Sunnah claim. |

## Initial audit conclusions

- The exact Qur'anic source text has **not yet been cleared by a completed letter-by-letter comparison** against the selected KFGQPC Hafs 3.0 reference. The above is a source/context and editorial-risk pass, not final text clearance.
- Many entries in IDs 3–10, 13–22, 25, 27–35, 37–43, 45–49, 52–68, and 70–74 are selected verses with personal counts and guaranteed-effect language. These need a common editorial rule: recitation is permissible, but fixed count and specific effect are not Sunnah without evidence.
- ID 50 is a clear source/benefit mismatch (as-Sajdah text vs al-Mulk intercession).
- ID 69 cites the wrong Tirmidhi number for the intercession virtue and combines distinct reports; ID 196 duplicates it.
- IDs 26 and 97 share the disputed Abu al-Darda report; keep the disagreement visible.
- IDs 2 and 12 need careful separation between the displayed excerpt and the virtue of the full surah/ayah set.
- IDs 36, 37, 39, 41, 47, 48, 55, 59, 66, 72, and 73 apply context-specific passages to universal protective outcomes without a specific proof for that application.

## Full 119-row inventory (exact filter: note = قرآن كريم)

| ID | Surah/ayah reference in V11 | Current default count |
|---:|---|---|
| 1 | الفاتحة : 1-7 | مَرَّةً وَاحِدَةً |
| 2 | البقرة : 1-5 | مَرَّةً وَاحِدَةً |
| 3 | البقرة : 7 | ثَلَاثَ مَرَّاتٍ |
| 4 | البقرة : 18 | ثَلَاثَ مَرَّاتٍ |
| 5 | البقرة : 20 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 6 | البقرة : 102 | ثَلَاثَ مَرَّاتٍ |
| 7 | البقرة : 137 | ثَلَاثَ مَرَّاتٍ أَوْ سَبْعًا |
| 8 | البقرة : 165 | ثَلَاثَ مَرَّاتٍ |
| 9 | البقرة : 171 | ثَلَاثَ مَرَّاتٍ |
| 10 | البقرة : 251 | مَرَّةً وَاحِدَةً |
| 11 | البقرة : 255 | مَرَّةً وَاحِدَةً |
| 12 | البقرة : 285-286 | مَرَّةً وَاحِدَةً |
| 13 | آل عمران : 26 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 14 | آل عمران : 54 | ثَلَاثَ مَرَّاتٍ |
| 15 | آل عمران : 126 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 16 | آل عمران : 139 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 17 | آل عمران : 160 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 18 | النساء : 45 | ثَلَاثَ مَرَّاتٍ |
| 19 | المائدة : 11 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 20 | الأنعام : 61 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 21 | الأنعام : 103 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 22 | الأعراف : 46 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 23 | الأعراف : 117-122 | ثَلَاثَ مَرَّاتٍ أَوْ سَبْعًا (تُقْرَأُ عَلَى الْمَرِيضِ أَوْ فِي الْمَاءِ) |
| 24 | الأعراف : 200 | مَرَّةً وَاحِدَةً |
| 25 | الأنفال : 30 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 26 | التوبة : 129 | سَبْعَ مَرَّاتٍ |
| 27 | يونس : 21 | ثَلَاثَ مَرَّاتٍ |
| 28 | يونس : 81-82 | ثَلَاثَ مَرَّاتٍ أَوْ سَبْعًا |
| 29 | هود : 52 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 30 | يوسف : 64 | ثَلَاثَ مَرَّاتٍ أَوْ سَبْعًا |
| 31 | الرعد : 11 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 32 | الرعد : 42 | ثَلَاثَ مَرَّاتٍ |
| 33 | إبراهيم : 46 | ثَلَاثَ مَرَّاتٍ |
| 34 | الحجر : 9 | ثَلَاثَ مَرَّاتٍ |
| 35 | الحجر : 17 | ثَلَاثَ مَرَّاتٍ |
| 36 | الإسراء : 45-46 | ثَلَاثَ مَرَّاتٍ |
| 37 | الكهف : 11 | ثَلَاثَ مَرَّاتٍ |
| 38 | الكهف : 16 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 39 | الكهف : 18-19 | ثَلَاثَ مَرَّاتٍ / مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 41 | الكهف : 96 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 42 | طه : 69 | ثَلَاثَ مَرَّاتٍ أَوْ سَبْعًا |
| 43 | الأنبياء : 70 | ثَلَاثَ مَرَّاتٍ |
| 44 | الأنبياء : 87 | مَرَّةً وَاحِدَةً أَوْ يُكَرِّرُهَا |
| 45 | الحج : 38-40 | ثَلَاثَ مَرَّاتٍ |
| 46 | الشعراء : 212 | ثَلَاثَ مَرَّاتٍ |
| 47 | القصص : 11 | ثَلَاثَ مَرَّاتٍ |
| 48 | القصص : 35 | ثَلَاثَ مَرَّاتٍ |
| 49 | الروم : 47 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 50 | السجدة : 1-30 | مَرَّةً وَاحِدَةً قَبْلَ النَّوْمِ |
| 51 | الأحزاب : 56 | مَرَّةً وَاحِدَةً أَوْ مَا تَيَسَّرَ |
| 52 | سبأ : 54 | ثَلَاثَ مَرَّاتٍ |
| 53 | فاطر : 10 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 54 | فاطر : 43 | ثَلَاثَ مَرَّاتٍ |
| 55 | يس : 8-9 | ثَلَاثَ مَرَّاتٍ أَوْ سَبْعًا / ثَلَاثَ مَرَّاتٍ |
| 56 | يس : 66-67 | ثَلَاثَ مَرَّاتٍ |
| 57 | الصافات : 7 | ثَلَاثَ مَرَّاتٍ |
| 58 | الصافات : 98 | ثَلَاثَ مَرَّاتٍ |
| 59 | ص : 32 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 60 | غافر : 44-45 | ثَلَاثَ مَرَّاتٍ |
| 61 | غافر : 51 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 62 | فصلت : 12 | ثَلَاثَ مَرَّاتٍ |
| 63 | الزخرف : 13-14 | مَرَّةً وَاحِدَةً عِنْدَ الرُّكُوبِ |
| 64 | الفتح : 20 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 65 | الفتح : 24 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 66 | القمر : 37 | ثَلَاثَ مَرَّاتٍ |
| 67 | الحديد : 13 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 68 | المنافقون : 8 | ثَلَاثَ مَرَّاتٍ |
| 69 | الملك : 1-30 | مَرَّةً وَاحِدَةً قَبْلَ النَّوْمِ / ثَلَاثَ مَرَّاتٍ |
| 70 | القلم : 51-52 | ثَلَاثَ مَرَّاتٍ |
| 71 | الجن : 9 | ثَلَاثَ مَرَّاتٍ |
| 72 | المطففين : 15 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 73 | الطارق : 4 | مَرَّةً وَاحِدَةً أَوْ ثَلَاثًا |
| 74 | الطارق : 15-17 | ثَلَاثَ مَرَّاتٍ |
| 75 | الكافرون : 1-6 | مَرَّةً وَاحِدَةً ثُمَّ النَّوْمُ عَلَى خَاتِمَتِهَا |
| 76 | الإخلاص : 1-4 | ثَلَاثَ مَرَّاتٍ |
| 77 | الفلق : 1-5 | ثَلَاثَ مَرَّاتٍ |
| 78 | الناس : 1-6 | ثَلَاثَ مَرَّاتٍ |
| 196 | الملك : 1-30 | مَرَّةً وَاحِدَةً قَبْلَ النَّوْمِ |
| 197 | الملك : 3-4 | ثَلَاثَ مَرَّاتٍ |
| 216 | البقرة : 127-128 | مَا تَيَسَّرَ |
| 217 | البقرة : 201 | مَا تَيَسَّرَ |
| 218 | البقرة : 250 | مَا تَيَسَّرَ |
| 219 | آل عمران : 8 | مَا تَيَسَّرَ |
| 220 | آل عمران : 38 | مَا تَيَسَّرَ |
| 221 | إبراهيم : 40 | مَا تَيَسَّرَ |
| 222 | طه : 25-28 | مَا تَيَسَّرَ |
| 223 | طه : 114 | مَا تَيَسَّرَ |
| 224 | الكهف : 10 | مَا تَيَسَّرَ |
| 225 | الفرقان : 74 | مَا تَيَسَّرَ |
| 247 | آل عمران : 135 | مَا تَيَسَّرَ |
| 250 | الحشر : 22-24 | مَا تَيَسَّرَ |
| 264 | البقرة : 285 | مَا تَيَسَّرَ |
| 265 | البقرة : 286 | مَا تَيَسَّرَ |
| 266 | آل عمران : 53 | مَا تَيَسَّرَ |
| 267 | آل عمران : 147 | مَا تَيَسَّرَ |
| 268 | آل عمران : 191-194 | مَا تَيَسَّرَ |
| 269 | الأعراف : 23 | مَا تَيَسَّرَ |
| 270 | الأعراف : 47 | مَا تَيَسَّرَ |
| 271 | الأعراف : 126 | مَا تَيَسَّرَ |
| 272 | الأعراف : 151 | مَا تَيَسَّرَ |
| 273 | يونس : 85-86 | مَا تَيَسَّرَ |
| 274 | هود : 47 | مَا تَيَسَّرَ |
| 275 | يوسف : 101 | مَا تَيَسَّرَ |
| 276 | إبراهيم : 40-41 | مَا تَيَسَّرَ |
| 277 | الأنبياء : 89 | مَا تَيَسَّرَ |
| 278 | المؤمنون : 97-98 | مَا تَيَسَّرَ |
| 279 | المؤمنون : 109 | مَا تَيَسَّرَ |
| 280 | المؤمنون : 118 | مَا تَيَسَّرَ |
| 281 | الفرقان : 65 | مَا تَيَسَّرَ |
| 282 | الشعراء : 83-85 | مَا تَيَسَّرَ |
| 283 | النمل : 19 | مَا تَيَسَّرَ |
| 284 | القصص : 16 | مَا تَيَسَّرَ |
| 285 | العنكبوت : 30 | مَا تَيَسَّرَ |
| 286 | الصافات : 100 | مَا تَيَسَّرَ |
| 287 | غافر : 7-9 | مَا تَيَسَّرَ |
| 288 | الأحقاف : 15 | مَا تَيَسَّرَ |
| 289 | الحشر : 10 | مَا تَيَسَّرَ |
| 290 | الممتحنة : 4 | مَا تَيَسَّرَ |
| 291 | التحريم : 8 | مَا تَيَسَّرَ |

## Remaining work

1. Complete the exact Arabic text comparison for all 119 rows against the selected KFGQPC Hafs 3.0 reference. Distinguish code-point differences, Uthmanic/imla'i spelling, small-letter signs, word-boundary conventions, and excerpt boundaries. Never normalize or rewrite Quranic text in-place.
2. Audit the remaining Qur'anic rows outside IDs 1–78 and 196–197, 216–225, 247, 250, 264–291 for source/benefit/count associations.
3. Cross-reference mixed records in PR #62 (including ID 240) to avoid duplicate or contradictory corrections.
4. Only after a second qualified Qur'an reviewer signs off should any source JSON corrections be proposed in a separate branch.

## Sources and references

- KFGQPC official Hafs 3.0 source, description, and published ZIP checksum: https://qurancomplex.gov.sa/fonts/hafs
- Bukhari 4474 / Fatiha virtue and ruqyah: https://sunnah.com/bukhari:4474 and https://sunnah.com/bukhari:2276
- Muslim 804 / Surah al-Baqarah: https://sunnah.com/muslim:804
- Bukhari 5009 / Muslim 808 / last two verses of al-Baqarah: https://sunnah.com/bukhari:5009 and https://sunnah.com/muslim:808
- Tirmidhi 2891 / al-Mulk intercession: https://sunnah.com/tirmidhi:2891
- Tirmidhi 2892 / as-Sajdah and al-Mulk before sleep: https://sunnah.com/tirmidhi:2892
- Tirmidhi 2890 / grave-punishment report and grading: https://sunnah.com/tirmidhi:2890
- Abu Dawud 5082 / Tirmidhi 3575 / three Quls morning/evening: https://sunnah.com/abudawud:5082 and https://sunnah.com/tirmidhi:3575
- Tirmidhi 3505 / supplication of Dhun-Nun: https://sunnah.com/tirmidhi:3505
- PR #62 / Abu al-Darda report and grading disagreement: https://github.com/Mohammedazizhedia/Azkar/pull/62

## Status

Documentation-only initial pass. No source JSON or runtime code has been changed. Not all 119 texts have yet received exact Uthmani string comparison, and the remaining IDs still need detailed review. No APK/build/device verification is claimed.


## Additional semantic checks — Qur'anic supplication and selection rows (IDs 216–225, 247, 250, 264–291)

| V11 ID | Finding | Required editorial treatment |
|---:|---|---|
| 216 | Al-Baqarah 2:127–128 is the supplication of Ibrahim and Ismail asking acceptance, submission, rites, and repentance. The verse range and description align. | Keep as Qur'anic dua; “ما تيسر” is an open user-selected repetition, not a fixed Sunnah count. |
| 217 | Al-Baqarah 2:201 is a Qur'anic dua and is reported as among the Prophet's most frequent supplications (Bukhari 6389; Muslim 2690). | Keep the hadith association. “ما تيسر” is fine as an open count; do not convert it to a numeric prescribed count. |
| 218 | Al-Baqarah 2:250 is the supplication of Talut's followers at the encounter with Jalut. | Accurate contextual description; no special repeated count is transmitted. |
| 219 | Al Imran 3:8 is a supplication for steadfastness after guidance. | Accurate; no special count or exclusive occasion is established by this verse alone. |
| 220 | Al Imran 3:38 is Zakariya's supplication for good offspring. | Accurate; no fixed count is established. |
| 221 | Ibrahim 14:40 is a supplication for establishing prayer and acceptance. It is repeated as part of the longer passage in ID 276 (14:40–41). | Consolidate or cross-link the overlapping entry; preserve the complete 14:40–41 version as canonical if both verses are intended. |
| 222 | Taha 20:25–28 is Musa's supplication for an expanded chest, ease, and clarity of speech. | Accurate; “ما تيسر” is a flexible recitation setting, not a prescribed number. |
| 223 | Taha 20:114 is “رب زدني علما”. The verse commands the Prophet to ask for increase in knowledge. | Accurate. Present as a Qur'anic supplication/verse, without claiming a special fixed count. |
| 224 | Al-Kahf 18:10 is the supplication of the People of the Cave for mercy and right guidance. | Accurate contextual description; no special count is established. |
| 225 | Al-Furqan 25:74 is the supplication of the servants of the Most Merciful for spouses/offspring as comfort and leadership among the pious. | Accurate; no special count is established. |
| 247 | Al Imran 3:135 describes believers who remember Allah and seek forgiveness after wrongdoing, and do not persist knowingly. It is not itself a direct supplication formula. | Keep as a reflective Qur'anic passage in repentance content, but label it as a verse describing repentance, not as a spoken dua. |
| 250 | Al-Hashr 59:22–24 lists divine names and attributes. | Correct range and thematic description. It is not the same thing as a hadith enumerating exactly 99 names; do not infer such a claim from this passage. |
| 264 | Al-Baqarah 2:285 excerpt “سمعنا وأطعنا غفرانك ربنا وإليك المصير” is part of the full verse, and also appears inside ID 12 (2:285–286). | Mark as an excerpt and cross-link to ID 12; avoid duplicate entries that imply independent special virtue. |
| 265 | Al-Baqarah 2:286 is the final verse of the same passage as ID 12 and is also displayed in full there. | Cross-link or consolidate with ID 12. The special night virtue “كفتاه” is for the two final verses together, not for this verse alone. |
| 266 | Al Imran 3:53 is the supplication of the disciples declaring belief and asking to be recorded among the witnesses. | Accurate; no special count established. |
| 267 | Al Imran 3:147 is a supplication in the account of earlier believers asking forgiveness, firmness, and victory. | Accurate context; no special count established. |
| 268 | Al Imran 3:191–194 contains the supplications of people of understanding after reflecting on creation. | Accurate. The description “خواتيم سورة آل عمران” is broad; it is not the last verses of the surah (the surah ends at 3:200). Use “من أواخر آل عمران” or the exact 191–194 reference. Do not imply a special fixed bedtime/after-prayer count without separate evidence. |
| 269 | Al-A'raf 7:23 is the supplication of Adam and his spouse after the lapse. | Accurate; no special count established. |
| 270 | Al-A'raf 7:47 is the supplication of the People of the Heights, not a general formula attributed to a Prophet. | The benefit is thematically consistent, but identify the speakers correctly. |
| 271 | Al-A'raf 7:126 is the supplication of the magicians after they believed in Musa. | Accurate; no special count established. |
| 272 | Al-A'raf 7:151 is Musa's supplication for forgiveness for himself and his brother and entry into mercy. | Accurate. |
| 273 | Yunus 10:85–86 is the supplication of Musa's people, including reliance on Allah and rescue from the wrongdoing people. | Accurate; no special count established. |
| 274 | Hud 11:47 is Nuh's supplication, asking refuge from asking what he has no knowledge of and seeking forgiveness/mercy. | Accurate. |
| 275 | Yusuf 12:101 is Yusuf's supplication thanking Allah for the kingdom/interpretation and asking to die Muslim and join the righteous. | Accurate. |
| 276 | Ibrahim 14:40–41 includes the same 14:40 verse already listed as ID 221, plus the dua for forgiveness for himself, his parents, and believers. | Keep the longer passage as the canonical record or clearly mark ID 221 as an excerpt; avoid duplicate count/progress tracking if both are presented. |
| 277 | Al-Anbiya 21:89 is Zakariya's supplication not to be left alone/without an heir. | Accurate; no special count established. |
| 278 | Al-Mu'minun 23:97–98 is a Qur'anic supplication seeking refuge from satanic promptings and their presence. | Accurate; the count remains open-ended, not a transmitted fixed number. |
| 279 | Al-Mu'minun 23:109 quotes the prayer of a group of Allah's servants asking forgiveness and mercy. | Accurate; identify it as a Qur'anic supplication quoted in the narrative, not a named individual prayer if no speaker is specified. |
| 280 | Al-Mu'minun 23:118 is a direct supplication for forgiveness and mercy. | Accurate; no special count established. |
| 281 | Al-Furqan 25:65 is the supplication of the servants of the Most Merciful seeking refuge from Hell's punishment. | Accurate. |
| 282 | Ash-Shu'ara 26:83–85 is Ibrahim's supplication for wisdom, joining the righteous, good remembrance, and inheritance of the Garden. | Accurate. |
| 283 | An-Naml 27:19 is Sulayman's supplication for gratitude, righteous action, and entry by Allah's mercy among righteous servants. | Accurate. |
| 284 | Al-Qasas 28:16 is Musa's supplication after acknowledging wrongdoing and asking forgiveness. | Accurate. |
| 285 | Al-Ankabut 29:30 is Lut's supplication for help against the corrupt people. | Accurate; no fixed count established. |
| 286 | As-Saffat 37:100 is Ibrahim's request for a child from among the righteous. | Accurate; no fixed count established. |
| 287 | Ghafir 40:7–9 quotes the angels who bear the Throne asking forgiveness and Paradise for believers and their righteous families. | Accurate. Keep the attribution to the angels, not to a specific human Prophet. |
| 288 | Al-Ahqaf 46:15 is a human supplication about gratitude, righteous action, offspring, repentance, and submission. | Accurate, but it is not explicitly attributed to a named Prophet in the verse; do not invent one. |
| 289 | Al-Hashr 59:10 is the supplication of believers for forgiveness for those who preceded them in faith and for hearts free of rancour. | Accurate. |
| 290 | Al-Mumtahanah 60:4 is the supplication/example of Ibrahim and those with him: reliance, turning to Allah, and return. | Accurate; identify the narrative speakers/context. |
| 291 | At-Tahrim 66:8 is the supplication of believers asking Allah to complete their light and forgive them. | Accurate; no special count established. |

### Findings from the additional supplication rows

- The “ما تيسر” count is a suitable open-ended user setting for these Qur'anic duas, provided the UI does not describe it as a transmitted count.
- IDs 221 and 276 overlap at Ibrahim 14:40; IDs 12, 264, and 265 overlap in al-Baqarah 2:285–286. Cross-link or consolidate to avoid duplicate progress and misleading standalone virtues.
- ID 247 is a descriptive verse about repentance, not itself a supplication.
- ID 268 is 3:191–194, not the literal final verses of Al Imran; adjust the title/description to avoid that imprecision.
- IDs 270, 279, 287, 290, and 291 should retain their correct speaker/context attribution.
- No source text has been edited in this audit.

**Coverage note:** this semantic pass now includes the listed late-range rows. Exact character-by-character comparison of all 119 rows against the selected KFGQPC Hafs 3.0 reference remains a separate pending gate.


## Pinned canonical source and preliminary comparison — 2026-12-09

### Single selected reference

The sole canonical reference selected for this audit is:

- Publisher: King Fahd Glorious Qur'an Printing Complex (KFGQPC).
- Edition: Ḥafṣ ʿan ʿĀṣim al-Kūfī, standard Uthmanic script, release 3.0.
- Official publisher page: https://qurancomplex.gov.sa/fonts/hafs
- Official ZIP artifact: `hafs-3.0.zip`, 827.3 KB.
- Official publisher SHA-256 for the ZIP: `DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29`.
- The publisher states that the ZIP includes a digitally signed Word document containing the complete Qur'an in Uthmanic rasm corresponding to the Madinah Mushaf, and that the computer font was developed by the Complex.
- Riwayah/qira'ah: Ḥafṣ / ʿĀṣim al-Kūfī. Counting system in the derived dataset: Kufi, 6,236 ayahs.

### Available machine-readable extraction and provenance boundary

For an initial programmatic coordinate check, the public `quran-ws/quran-text` project was inspected at commit `c3b19838f0c46adc09be0b6a2c7db337052993a5`, file `data/mushaf/hafs.json`. Its embedded provenance identifies the text as `UthmanicHafs-v-3.0.zip :: UthmanicHafs-v-3.0.docx`, with extracted DOCX SHA-256 `cdec7341b7c684e7b8dd469c4b68988914d2784e924c7e6cbb9cb4b57c24f013`. The file contains 114 surahs and 6,236 ayahs.

Important limitation: the quran-ws source notes say the v3.0 DOCX was obtained from the publisher's portal, but its exact download URL/date were not retained (`origin.recorded=false`). Its extracted DOCX hash is distinct from the official ZIP hash above. The official ZIP could not be downloaded and locally hash-verified in this execution environment. Therefore the extracted corpus is a documented derivative of the selected KFGQPC release, but this execution has **not** independently verified that its ZIP bytes match the official publisher ZIP hash. Do not claim that it has.

### Preliminary V11 comparison performed

- The V11 source on `main` was read without modification; baseline SHA remains `35c0b0caefb298e081153ee68e4408808a1d55f3`.
- All 119 rows whose `note === "قرآن كريم"` were parsed against their bracketed surah/ayah references: **119/119 references resolved; zero rows skipped**.
- A preliminary comparison was run against the KFGQPC-derived Hafs v3.0 word/ayah data. A strict character-for-character comparison is not a valid pass/fail test by itself: V11 contains conventional/imla'i spellings and editorial verse-number wrappers, while the KFGQPC source is Uthmanic rasm with small letters, superscript signs, and different word-boundary conventions.
- Examples of expected orthographic/typographic differences that must not be misreported as Qur'anic wording errors include `الصلاة/الصلوة`, `الحياة/الحيوة`, and joined versus separated `يأيها/يا أيها`. Pronoun signs such as small high waw/yeh and dagger alif also require a documented reading-aware comparison rule.
- Some V11 records contain only a supplication excerpt from a larger referenced ayah range (for example IDs 216–225 and 264–291). Those must be checked as exact in-range excerpts, not compared as though each record contains every word of the full range.
- The first automated pass produced candidate differences, but its orthographic normalization is not yet sufficiently validated to classify those candidates as errors. **No candidate is promoted to a confirmed Qur'anic text error from this preliminary pass.**
- The next exact-text gate is to obtain the official `hafs-3.0.zip` (or the included DOCX) and verify its SHA-256 against the publisher's published checksum; then parse its ayah text and compare every V11 row using a reviewable, lossless mapping that reports (a) exact code-point differences, (b) Uthmanic/imla'i spelling differences, (c) excerpt boundaries, and (d) genuine missing/added/replaced words separately.
- Any diagnostic normalization is comparison-only. It must never rewrite, normalize, or replace Qur'anic text in V11 or the app.

### References

- KFGQPC official Hafs page and release 3.0 checksum: https://qurancomplex.gov.sa/fonts/hafs
- KFGQPC-derived machine-readable Hafs corpus and its provenance: https://github.com/quran-ws/quran-text
- Pinned inspected corpus file: https://github.com/quran-ws/quran-text/blob/c3b19838f0c46adc09be0b6a2c7db337052993a5/data/mushaf/hafs.json
- Provenance notes and the explicit missing-origin limitation: https://github.com/quran-ws/quran-text/blob/c3b19838f0c46adc09be0b6a2c7db337052993a5/docs/sources.md

No V11 source, importer, runtime, UI, or APK was modified by this audit.


## Inventory and source-fingerprint reconciliation — 2026-12-09

The V11 source's presentation-only wrapper update changed the source blob SHA to `35c0b0caefb298e081153ee68e4408808a1d55f3`. It retained all 291 master rows and every non-text field; only Quran wrapper delimiters changed. Arabic wording, diacritics, verse numbers, references, counts, benefits and group memberships were not changed by that formatting pass.

The three audit inventories use different, intentional filters and reconcile as follows:

- **Exact Quran-note filter:** 119 rows where `note === "قرآن كريم"`, including Al-Mulk IDs 69 and 196. Of these, 117 remain in the 288-row content audit ledger; IDs 69/196 are excluded from adhkar and remain in the independent Mushaf route.
- **Mixed Quran-bearing rows:** IDs 40, 240 and 252 contain Quranic text alongside a hadith/dua/other text and do not have the exact note value above. They belong in the hadith/mixed-record queue as well as the Quran-bearing review set; they must not be treated as purely non-Quran content.
- **288-row content audit ledger:** after excluding Al-Mulk IDs 69/196 and technical ID 260, the ledger contains 120 Quran-bearing rows (117 exact-note Quran rows plus mixed IDs 40/240/252) and 168 non-Quran rows.
- **172-row hadith/mixed queue:** the exact-note complement of the 119 Quran rows is 172 rows. It consists of the 168 non-Quran rows, the three mixed Quran-bearing rows (40/240/252), and technical ID 260. ID 260 is retained in the audit queue only for inventory reconciliation and is not a user-facing dhikr.

These are inventory boundaries, not religious verdicts. The review statuses and open editorial issues remain in force; no record is cleared for publication by this reconciliation.
