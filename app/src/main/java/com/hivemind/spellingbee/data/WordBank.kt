package com.hivemind.spellingbee.data

import java.text.Normalizer

enum class ListCategory {
    SCRIPPS_STUDY,
    ADVANCED_PRACTICE
}

enum class DifficultyTier(
    val id: String,
    val title: String,
    val gradeLabel: String,
    val subtitle: String,
    val basePoints: Int,
    val emoji: String,
    val category: ListCategory
) {
    ONE_BEE(
        id = "1b",
        title = "One Bee (1B)",
        gradeLabel = "150 Words",
        subtitle = "2026–2027 Scripps School Study List · Foundational bee words (75 pts)",
        basePoints = 75,
        emoji = "🐝",
        category = ListCategory.SCRIPPS_STUDY
    ),
    TWO_BEE(
        id = "2b",
        title = "Two Bee (2B)",
        gradeLabel = "150 Words",
        subtitle = "2026–2027 Scripps School Study List · Intermediate challenge words (125 pts)",
        basePoints = 125,
        emoji = "🐝🐝",
        category = ListCategory.SCRIPPS_STUDY
    ),
    THREE_BEE(
        id = "3b",
        title = "Three Bee (3B)",
        gradeLabel = "150 Words",
        subtitle = "2026–2027 Scripps School Study List · Championship-level study words (200 pts)",
        basePoints = 200,
        emoji = "🐝🐝🐝",
        category = ListCategory.SCRIPPS_STUDY
    ),
    RISING_SCHOLAR(
        id = "tier1",
        title = "Rising Scholar",
        gradeLabel = "Grades 7–8",
        subtitle = "Tricky double letters, silent consonants & Greek/Latin roots (100 pts)",
        basePoints = 100,
        emoji = "🍯",
        category = ListCategory.ADVANCED_PRACTICE
    ),
    VARSITY_BEE(
        id = "tier2",
        title = "Varsity Bee",
        gradeLabel = "Grades 9–10",
        subtitle = "Regional bee classics with French, Greek & German origins (150 pts)",
        basePoints = 150,
        emoji = "⚡",
        category = ListCategory.ADVANCED_PRACTICE
    ),
    REGIONAL_CHAMPION(
        id = "tier3",
        title = "Regional Champion",
        gradeLabel = "Grades 11–12",
        subtitle = "Rare loanwords, unusual phonetics & championship vocabulary (225 pts)",
        basePoints = 225,
        emoji = "🏆",
        category = ListCategory.ADVANCED_PRACTICE
    ),
    NATIONAL_LEGEND(
        id = "tier4",
        title = "National Legend",
        gradeLabel = "Scripps Finals",
        subtitle = "Stage-finalist words for fearless spelling prodigies (350 pts)",
        basePoints = 350,
        emoji = "👑",
        category = ListCategory.ADVANCED_PRACTICE
    ),
    ADAPTIVE(
        id = "adaptive",
        title = "Adaptive Ladder",
        gradeLabel = "Dynamic",
        subtitle = "Starts at Rising Scholar and climbs higher as your streak grows!",
        basePoints = 125,
        emoji = "🚀",
        category = ListCategory.ADVANCED_PRACTICE
    );

    companion object {
        val scrippsTiers: List<DifficultyTier> = listOf(ONE_BEE, TWO_BEE, THREE_BEE)

        val advancedPracticeTiers: List<DifficultyTier> = listOf(
            RISING_SCHOLAR,
            VARSITY_BEE,
            REGIONAL_CHAMPION,
            NATIONAL_LEGEND,
            ADAPTIVE
        )

        val fixedAdvancedTiers: List<DifficultyTier> = listOf(
            RISING_SCHOLAR,
            VARSITY_BEE,
            REGIONAL_CHAMPION,
            NATIONAL_LEGEND
        )

        fun fromLevel(level: Int): DifficultyTier = when (level.coerceIn(1, 4)) {
            1 -> RISING_SCHOLAR
            2 -> VARSITY_BEE
            3 -> REGIONAL_CHAMPION
            else -> NATIONAL_LEGEND
        }
    }
}

data class SpellingWord(
    val word: String,
    val partOfSpeech: String,
    val origin: String,
    val definition: String,
    val sentence: String,
    val tip: String,
    val tier: DifficultyTier,
    val alternates: List<String> = emptyList()
) {
    fun spokenSentence(): String = sentence.replace("_____", word)

    fun matchesSpelling(input: String): Boolean {
        val normalizedInput = normalizeSpelling(input)
        if (normalizedInput.isEmpty()) return false
        if (normalizedInput == normalizeSpelling(word)) return true
        return alternates.any { normalizedInput == normalizeSpelling(it) }
    }

    companion object {
        private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()

        fun normalizeSpelling(raw: String): String {
            val trimmed = raw.trim().lowercase().replace(Regex("\\s+"), " ")
            val decomposed = Normalizer.normalize(trimmed, Normalizer.Form.NFD)
            return DIACRITICS_REGEX.replace(decomposed, "")
        }
    }
}

object WordBank {
    val advancedWords: List<SpellingWord> = listOf(
        // ==================== TIER 1: RISING SCHOLAR (Grades 7–8) ====================
        SpellingWord("accommodate", "verb", "Latin", "To provide lodging or sufficient space for; to adapt to someone's needs.", "The newly renovated treehouse could easily _____ all five friends.", "Remember: it's big enough to hold TWO C's and TWO M's!", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("bureaucracy", "noun", "French", "A system of government or organization with many complicated rules and departments.", "Getting a permit for the neighborhood parade took weeks of _____.", "Starts with 'bureau' (French for desk/office) + 'cracy' (rule).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("camouflage", "noun", "French", "Colors or patterns that help an animal or object blend into its surroundings.", "The leaf-tailed gecko's _____ made it nearly invisible on the bark.", "Ends in '-flage' from French 'camoufler' (to disguise).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("conscience", "noun", "Latin", "An inner sense of what is right and wrong in one's conduct.", "Her _____ nudged her to return the extra change to the cashier.", "Think 'con-' (with) + 'science' (knowing) — literally knowing with yourself.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("entrepreneur", "noun", "French", "A person who organizes and starts a new business, taking on financial risk.", "At just ten years old, the young _____ launched a dog-walking service.", "French 'entre-' (between) + 'preneur' (taker) — watch the '-eur' ending.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("exaggerate", "verb", "Latin", "To represent something as larger, better, or worse than it really is.", "Grandpa likes to _____ the size of the fish he caught every summer.", "Double G, single R: ex-AG-ger-ate.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("fluorescent", "adjective", "Latin", "Glowing brightly when exposed to light or radiation; vividly bright.", "The science museum's mineral room glowed with _____ rocks.", "Remember 'fluo-' (from fluorite, U before O) + '-rescent' (SC).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("guarantee", "noun", "Old French", "A formal promise or assurance that certain conditions will be fulfilled.", "The skateboard came with a two-year _____ against broken wheels.", "Starts with 'gua-' (like guard) and ends with double E.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("hierarchy", "noun", "Greek", "A system in which people or things are ranked one above another by status.", "Honeybees live in a strict _____ led by a single queen.", "I before E ('hier-' meaning sacred) + '-archy' (rule).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("hypocrisy", "noun", "Greek", "Pretending to hold beliefs or virtues that one does not actually practice.", "Telling everyone to recycle while tossing cans in the trash is pure _____.", "Starts with 'hypo-' (under) and ends with '-isy' (not '-acy').", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("indispensable", "adjective", "Latin", "Absolutely necessary; impossible to do without.", "A good compass is _____ when hiking deep in the backcountry.", "Ends in '-able' (not '-ible'): in-dis-pens-ABLE.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("kaleidoscope", "noun", "Greek", "A tube with mirrors and colored glass that creates shifting symmetrical patterns.", "Every twist of the _____ revealed a brand-new stained-glass star.", "Greek 'kalos' (beautiful) + 'eidos' (form) + 'scope' (to view).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("labyrinth", "noun", "Greek", "A complicated, irregular network of passages or paths; a maze.", "The ancient palace beneath Crete was famous for its twisting _____.", "Notice the Y in the middle: lab-Y-rinth.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("maintenance", "noun", "French", "The process of keeping something in good working condition.", "Regular _____ keeps the roller coaster running smoothly and safely.", "Even though it comes from 'maintain', the middle is '-ten-', not '-tain-'!", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("millennium", "noun", "Latin", "A period of one thousand years.", "The ancient redwood tree has stood in the forest for more than a _____.", "Double L, double N: mille (1,000) + annum (year).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("mischievous", "adjective", "Old French", "Playfully causing minor trouble or teasing.", "The _____ raccoon figured out how to unlatch the cooler.", "Only THREE syllables: mis-chie-vous (no 'i' after the 'v'!).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("necessary", "adjective", "Latin", "Required to be done, achieved, or present; essential.", "A sturdy helmet is _____ before riding down the mountain trail.", "A shirt has one Collar (C) and two Sleeves (S): ne-C-e-SS-ary.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("nuisance", "noun", "Old French", "A person, thing, or circumstance causing inconvenience or annoyance.", "The buzzing mosquito inside the tent was a tiny but mighty _____.", "Starts with 'nui-' (U before I) from French 'nuire' (to harm).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("occurrence", "noun", "Latin", "An incident, event, or the fact of something happening.", "A total solar eclipse is a rare and unforgettable _____.", "Double C and double R, ending in '-ence'.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("parliament", "noun", "Old French", "The highest lawmaking assembly in countries like the United Kingdom or Canada.", "Tourists gathered outside _____ to hear Big Ben chime at noon.", "Don't forget the silent A: par-LIA-ment (from French 'parler', to speak).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("perseverance", "noun", "Latin", "Continued effort to do or achieve something despite difficulties.", "With steady _____, she finally nailed the tricky piano concerto.", "It's '-ver-ance' (not '-veer-'), ending in '-ance'.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("phenomenon", "noun", "Greek", "A remarkable fact, event, or occurrence observed in nature or society.", "The Northern Lights are a breathtaking natural _____.", "Greek 'ph' for F, and ends in '-on' (plural is phenomena).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("pneumonia", "noun", "Greek", "An infection that inflames the air sacs in one or both lungs.", "Rest and medicine helped him recover quickly from _____.", "Starts with a silent P from Greek 'pneumon' (lung/breath).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("privilege", "noun", "Latin", "A special right, advantage, or honor granted to a person or group.", "Meeting the astronaut after her spacewalk was an incredible _____.", "No D! Ends in '-ilege' (Latin 'privus' + 'lex', private law).", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("questionnaire", "noun", "French", "A set of printed or written questions used for a survey or study.", "Students filled out a short _____ to vote on the new school mascot.", "Double N in the middle and '-aire' at the end.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("renaissance", "noun", "French", "A revival of or renewed interest in art, learning, and culture.", "Leonardo da Vinci was one of the greatest minds of the _____.", "French for 'rebirth': re-nai-SS-ance.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("rhythm", "noun", "Greek", "A strong, regular, repeated pattern of movement or sound.", "The drummer kept a steady _____ that got the whole crowd clapping.", "Rhythm Helps Your Two Hips Move!", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("silhouette", "noun", "French", "The dark shape and outline of someone or something visible against a lighter background.", "At sunset, the castle's _____ looked magical against the orange sky.", "Watch the silent H and double T: sil-H-ou-e-TT-e.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("surveillance", "noun", "French", "Close observation, especially of a place or person for security.", "The museum installed extra _____ cameras around the diamond exhibit.", "French 'sur-' (over) + 'veiller' (to watch): double L, '-ance'.", DifficultyTier.RISING_SCHOLAR),
        SpellingWord("vengeance", "noun", "Old French", "Punishment inflicted in return for a wrong or injury.", "The comic book villain vowed _____ after his robot was dismantled.", "Keep the E after G to make it soft: ven-GE-ance.", DifficultyTier.RISING_SCHOLAR),

        // ==================== TIER 2: VARSITY BEE (Grades 9–10) ====================
        SpellingWord("acquiesce", "verb", "Latin", "To accept or agree to something reluctantly, without protest.", "After hearing her well-researched argument, the coach had to _____.", "Starts with 'acqui-' (like acquire) + '-esce' (SC).", DifficultyTier.VARSITY_BEE),
        SpellingWord("anachronism", "noun", "Greek", "Something placed in a time period where it does not belong.", "A medieval knight wearing a digital smartwatch would be a funny _____.", "Greek 'ana-' (against) + 'chronos' (time).", DifficultyTier.VARSITY_BEE),
        SpellingWord("bougainvillea", "noun", "French", "A climbing tropical plant with bright papery magenta or orange blossoms.", "Vibrant pink _____ cascaded over the whitewashed garden wall.", "Named after explorer Louis de Bougainville + '-ea' at the end.", DifficultyTier.VARSITY_BEE),
        SpellingWord("cacophony", "noun", "Greek", "A harsh, discordant mixture of loud sounds.", "When the orchestra tuned up all at once, the hall filled with a wild _____.", "Greek 'kakos' (bad) + 'phone' (sound), spelled with C's.", DifficultyTier.VARSITY_BEE),
        SpellingWord("chauffeur", "noun", "French", "A person employed to drive a private or hired car.", "The uniformed _____ opened the limousine door for the visiting author.", "Double F and French '-eur' ending (originally meant 'stoker').", DifficultyTier.VARSITY_BEE),
        SpellingWord("chrysanthemum", "noun", "Greek", "A brightly colored autumn garden flower with many layered petals.", "Each golden _____ brightened the front porch in October.", "Greek 'chrysos' (gold) + 'anthemon' (flower): CH-R-Y-S.", DifficultyTier.VARSITY_BEE),
        SpellingWord("connoisseur", "noun", "French", "An expert judge in matters of taste, art, or fine food.", "As a true chocolate _____, Maya could identify cocoa origins in one bite.", "Double N, double S, and '-eur' at the end.", DifficultyTier.VARSITY_BEE),
        SpellingWord("dachshund", "noun", "German", "A short-legged, long-bodied dog breed originally bred to hunt badgers.", "The energetic _____ sprinted across the yard on tiny legs.", "German 'Dachs' (badger) + 'Hund' (dog).", DifficultyTier.VARSITY_BEE),
        SpellingWord("diaphragm", "noun", "Greek", "The dome-shaped muscle beneath the lungs that helps you breathe.", "Singers learn to support long notes using their _____.", "Silent G before the M: dia-phra-GM.", DifficultyTier.VARSITY_BEE),
        SpellingWord("ecclesiastical", "adjective", "Greek", "Relating to a church or its clergy and architecture.", "The historian studied _____ stained-glass windows from the 1300s.", "Double C, single L, double S: ec-cle-si-as-ti-cal.", DifficultyTier.VARSITY_BEE),
        SpellingWord("ephemeral", "adjective", "Greek", "Lasting for a very short time; fleeting.", "Morning dew on a spiderweb is _____ and vanishes as soon as the sun rises.", "Greek 'epi-' (on) + 'hemera' (day) — lasting only a day.", DifficultyTier.VARSITY_BEE),
        SpellingWord("esophagus", "noun", "Greek", "The muscular tube that carries food from the throat to the stomach.", "In biology class, we traced how food travels down the _____.", "Uses 'ph' for the F sound and ends in '-gus'.", DifficultyTier.VARSITY_BEE),
        SpellingWord("euphemism", "noun", "Greek", "A mild or polite expression used in place of a harsher or blunter one.", "Saying the goldfish 'went to a big ocean in the sky' is a gentle _____.", "Greek 'eu-' (good) + 'pheme' (speech).", DifficultyTier.VARSITY_BEE),
        SpellingWord("idiosyncrasy", "noun", "Greek", "A unique, quirky habit or mannerism peculiar to an individual.", "Sharpening three pencils before every math test was his favorite _____.", "Watch the Y in '-syn-' and '-asy' (not '-acy') at the end!", DifficultyTier.VARSITY_BEE),
        SpellingWord("lieutenant", "noun", "French", "A deputy or commissioned officer rank in the military or police.", "The _____ briefed the rescue team before the helicopter lifted off.", "French 'lieu' (place) + 'tenant' (holding): L-I-E-U-tenant.", DifficultyTier.VARSITY_BEE),
        SpellingWord("magnanimous", "adjective", "Latin", "Very generous and forgiving, especially toward a rival or someone less powerful.", "The chess champion was _____ in victory, praising her opponent's bold strategy.", "Latin 'magnus' (great) + 'animus' (spirit).", DifficultyTier.VARSITY_BEE),
        SpellingWord("maneuver", "noun", "French", "A skillful, carefully planned movement or series of moves.", "The pilot executed a smooth _____ to land in the crosswind.", "American spelling: man-EU-ver (E before U).", DifficultyTier.VARSITY_BEE),
        SpellingWord("melancholy", "noun", "Greek", "A feeling of deep, thoughtful sadness or pensiveness.", "A gentle _____ lingered on the last evening of summer camp.", "CH makes a K sound: mel-an-CH-oly.", DifficultyTier.VARSITY_BEE),
        SpellingWord("mnemonic", "noun", "Greek", "A memory device, such as a rhyme or acronym, used to remember facts.", "Using a clever _____ helped her memorize all the planets in seconds.", "Starts with a silent M from Greek 'mnemon' (mindful).", DifficultyTier.VARSITY_BEE),
        SpellingWord("nomenclature", "noun", "Latin", "A formal system of choosing names for things in science or another field.", "Botanists use Latin _____ so scientists worldwide share the same plant names.", "Latin 'nomen' (name) + 'clatura' (calling).", DifficultyTier.VARSITY_BEE),
        SpellingWord("onomatopoeia", "noun", "Greek", "A word that phonetically imitates the sound it describes, like 'buzz' or 'sizzle'.", "Comic books are packed with _____ like 'kaboom' and 'whoosh'.", "Break it in two: onomato- + poeia (P-O-E-I-A).", DifficultyTier.VARSITY_BEE),
        SpellingWord("paraphernalia", "noun", "Greek", "Miscellaneous equipment or gear needed for a particular activity.", "The closet overflowed with camping _____ like lanterns, ropes, and canteens.", "Para- + pher- + nalia (notice the 'ph' and '-alia').", DifficultyTier.VARSITY_BEE),
        SpellingWord("pharaoh", "noun", "Egyptian/Greek", "A ruler in ancient Egypt.", "Archaeologists uncovered a golden chariot buried with the young _____.", "A before O at the end: phar-A-O-H.", DifficultyTier.VARSITY_BEE),
        SpellingWord("plagiarism", "noun", "Latin", "Presenting someone else's words or ideas as your own without credit.", "Citing your sources properly is the best way to avoid _____.", "Remember the '-iar-' in the middle: plag-IAR-ism.", DifficultyTier.VARSITY_BEE),
        SpellingWord("pseudonym", "noun", "Greek", "A fictitious name used by an author; a pen name.", "Samuel Clemens wrote his famous novels under the _____ Mark Twain.", "Silent P: Greek 'pseudes' (false) + 'onyma' (name).", DifficultyTier.VARSITY_BEE),
        SpellingWord("reconnaissance", "noun", "French", "Preliminary surveying or scouting of an area to gather information.", "The rover performed _____ on Mars before choosing a drilling site.", "Double N, double S: re-co-NN-ai-SS-ance.", DifficultyTier.VARSITY_BEE),
        SpellingWord("sacrilegious", "adjective", "Latin", "Disrespectful toward something regarded as sacred.", "To serious pizza fans, microwaving a fresh Neapolitan pie feels _____.", "Tricky vowel swap! It is NOT 'religious' — it's sac-RI-LE-gious (I then E).", DifficultyTier.VARSITY_BEE),
        SpellingWord("soliloquy", "noun", "Latin", "A speech in a play where a character speaks their inner thoughts aloud while alone.", "The actor delivered Shakespeare's famous _____ to a hushed theater.", "Latin 'solus' (alone) + 'loqui' (to speak): ends in '-loquy'.", DifficultyTier.VARSITY_BEE),
        SpellingWord("ubiquitous", "adjective", "Latin", "Present, appearing, or found everywhere.", "Pigeons are _____ in almost every major city park.", "Latin 'ubique' (everywhere) + '-tous': u-biq-ui-tous.", DifficultyTier.VARSITY_BEE),
        SpellingWord("zephyr", "noun", "Greek", "A soft, gentle, refreshing breeze, especially from the west.", "A cool evening _____ rustled the sails of the docked boats.", "Z + E + PH + Y + R — named for Zephyrus, Greek god of the west wind.", DifficultyTier.VARSITY_BEE),

        // ==================== TIER 3: REGIONAL CHAMPION (Grades 11–12) ====================
        SpellingWord("bourgeoisie", "noun", "French", "The middle class, historically associated with merchants and property owners.", "In history class, we discussed the rise of the _____ in 18th-century France.", "Bour- + geois (G-E-O-I-S) + -ie.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("chiaroscuro", "noun", "Italian", "The dramatic use of strong contrasts between light and dark in art.", "Rembrandt mastered _____ to make faces glow out of shadowy backgrounds.", "Italian 'chiaro' (bright) + 'oscuro' (dark), sharing the 'o'.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("cynosure", "noun", "Greek", "A person or thing that serves as the center of attention or admiration.", "The glowing meteorite display was the _____ of the entire science fair.", "Starts with 'cyno-' (Greek for dog, from the Little Dipper's tail) + '-sure'.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("doppelganger", "noun", "German", "An unrelated look-alike or ghostly double of a living person.", "Everyone gasped when the new transfer student looked like Leo's exact _____.", "German 'Doppel' (double) + 'Ganger' (walker).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("effervescent", "adjective", "Latin", "Giving off fizzy bubbles; or lively, enthusiastic, and bubbly in personality.", "Her _____ energy turned even a rainy Monday into a celebration.", "Double F, '-vesc-' with SC: ef-fer-ve-SC-ent.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("equanimity", "noun", "Latin", "Calmness and composure, especially in a difficult or stressful situation.", "She handled the surprise tiebreaker question with remarkable _____.", "Latin 'aequus' (even) + 'animus' (mind): equ-an-im-ity.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("garrulous", "adjective", "Latin", "Excessively talkative, especially about trivial matters.", "The _____ parrot chattered nonstop whenever guests walked into the lobby.", "Double R, '-ulous': gar-RU-lous.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("hemorrhage", "noun", "Greek", "A heavy, rapid escape of blood from a ruptured blood vessel.", "Emergency doctors trained for years to stop a severe _____ quickly.", "Greek 'hemo-' (blood) + double R + H: hemo-RRH-age.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("hieroglyphics", "noun", "Greek", "An ancient Egyptian writing system that used pictorial symbols.", "The Rosetta Stone unlocked the mystery of ancient Egyptian _____.", "Hiero- (sacred) + glyph- (carving) + -ics.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("ignominious", "adjective", "Latin", "Deserving or causing public disgrace or shame; humiliating.", "Tripping right before the finish line was an _____ end to an otherwise great race.", "Ig-no-min-ious (from Latin 'in-' + 'nomen', loss of good name).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("intransigent", "adjective", "Spanish/Latin", "Unwilling or refusing to change one's views or compromise.", "Both sides remained _____ until a clever compromise broke the deadlock.", "In-tran-si-gent (ends in '-gent', not '-jant').", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("juxtaposition", "noun", "Latin/French", "Placing two contrasting things side by side to highlight their differences.", "The _____ of the glass skyscraper beside the 400-year-old cottage looked striking.", "Latin 'juxta' (next to) + 'position'.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("loquacious", "adjective", "Latin", "Tending to talk a great deal; chatty and wordy.", "Our _____ tour guide knew three fun stories about every statue in town.", "Latin 'loqui' (to speak) + '-acious'.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("malfeasance", "noun", "Old French", "Wrongdoing or dishonest conduct, especially by a public official.", "The investigative reporter uncovered financial _____ at city hall.", "Mal- (bad) + feas- (doing, from French 'faire') + -ance.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("obsequious", "adjective", "Latin", "Obedient or flattering to an excessive or overly eager degree.", "The _____ butler bowed three times every time the duke sneezed.", "Ob-se-QU-ious (don't miss the U after Q!).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("ophthalmology", "noun", "Greek", "The branch of medicine concerned with the study and treatment of eye disorders.", "After learning how lenses work, she became fascinated by _____.", "Starts with 'oph-th-' (PH then TH!) from Greek 'ophthalmos' (eye).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("perspicacious", "adjective", "Latin", "Having a ready insight into and keen understanding of complex things.", "The _____ detective spotted the missing clue in less than a minute.", "Per-spi-CA-cious (from Latin 'perspicere', to see through).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("prestidigitation", "noun", "French", "Magic tricks performed as entertainment; nimble sleight of hand.", "With dazzling _____, the magician pulled three silver coins from thin air.", "Presti- (nimble) + digit- (finger) + -ation!", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("pusillanimous", "adjective", "Latin", "Showing a lack of courage or determination; timid.", "The _____ knight hid behind his horse at the sight of a tiny field mouse.", "Latin 'pusillus' (very small) + 'animus' (spirit): double L.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("quixotic", "adjective", "Spanish", "Exceedingly idealistic, unrealistic, and impractical.", "Building a cardboard submarine to cross the Atlantic was a charmingly _____ idea.", "Named after Don Quixote — spelled with an X!", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("recalcitrant", "adjective", "Latin", "Having an obstinately uncooperative attitude toward authority or rules.", "The _____ mule refused to budge an inch until offered a crunchy apple.", "Re-cal-ci-trant (literally 'kicking back with the heel').", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("schadenfreude", "noun", "German", "Pleasure derived from someone else's misfortune.", "He tried not to feel _____ when the boastful rival dropped his ice cream cone.", "German 'Schaden' (harm) + 'Freude' (joy).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("sesquipedalian", "adjective", "Latin", "Given to using very long words; or describing a word that is a foot and a half long.", "Her _____ vocabulary amazed everyone at the robotics presentation.", "Sesqui- (one and a half) + ped- (foot) + -alian!", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("soporific", "adjective", "Latin", "Tending to induce drowsiness or sleep.", "The steady hum of rain on the tin roof had a _____ effect.", "Latin 'sopor' (deep sleep) + '-ific'.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("synecdoche", "noun", "Greek", "A figure of speech in which a part represents the whole, like 'all hands on deck'.", "Calling a car 'a nice set of wheels' is an everyday example of _____.", "Syn-ec-do-che (CH sounds like K, final E is pronounced!).", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("terpsichorean", "adjective", "Greek", "Relating to dancing.", "The ballet troupe earned a standing ovation for its _____ brilliance.", "Named after Terpsichore, Greek Muse of dance: terp-si-CHOR-ean.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("triskaidekaphobia", "noun", "Greek", "Extreme superstition regarding or fear of the number thirteen.", "Because of _____, some old skyscrapers skip labeling the thirteenth floor.", "Tris (3) + kai (and) + deka (10) + phobia (fear)!", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("verisimilitude", "noun", "Latin", "The appearance of being true, real, or believable.", "Historical costumes and authentic slang gave the movie remarkable _____.", "Veri- (truth) + simil- (similar) + -itude.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("vicissitude", "noun", "Latin", "A change of circumstances or fortune, typically an unwelcome or unexpected one.", "Through every _____ of the voyage, the crew stayed optimistic.", "Single C, double S: vi-C-i-SS-itude.", DifficultyTier.REGIONAL_CHAMPION),
        SpellingWord("worcestershire", "noun", "English", "A savory fermented condiment sauce originally created in Worcester, England.", "Chef Mia added a dash of _____ sauce to give the stew extra depth.", "Wor-ces-ter-shire (looks way longer than it sounds!).", DifficultyTier.REGIONAL_CHAMPION),

        // ==================== TIER 4: NATIONAL LEGEND (Scripps Finals) ====================
        SpellingWord("appoggiatura", "noun", "Italian", "A musical grace note that delays the main note and takes part of its time value.", "The violinist added a delicate _____ that made the melody sing.", "Double P, double G, then '-iatura': ap-pog-gia-tura.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("autochthonous", "adjective", "Greek", "Indigenous or native to a place rather than descended from migrants.", "Biologists cataloged the island's _____ ferns before the volcano erupted.", "Greek 'auto-' (self) + 'chthon' (earth): watch 'chth'!", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("bdellium", "noun", "Greek/Hebrew", "A fragrant gum resin obtained from certain trees, used in ancient perfumes.", "Ancient trade caravans carried frankincense, myrrh, and _____ across the desert.", "Starts with a rare silent B before D: B-D-ellium.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("bouillabaisse", "noun", "French", "A rich, spicy Provençal fish stew traditionally made in Marseille.", "The harbor café was famous for its saffron-scented _____.", "Bouil-la-baisse (double L, double S, '-aisse').", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("cymotrichous", "adjective", "Greek", "Having wavy hair.", "Anthropologists use the term _____ to describe naturally wavy hair.", "Greek 'kyma' (wave, spelled cymo-) + 'trich-' (hair) + '-ous'.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("eleemosynary", "adjective", "Greek", "Relating to or dependent on charity; charitable.", "The foundation supported _____ programs that donated books to rural schools.", "Starts with E-L-E-E (double E!) + mosynary (with a Y).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("eudaemonic", "adjective", "Greek", "Conducive to deep happiness, flourishing, and well-being.", "Philosophers argue that helping others brings _____ fulfillment.", "Greek 'eu-' (good) + 'daimon' (spirit): watch the '-ae-'!", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("feuilleton", "noun", "French", "A section of a European newspaper devoted to light literature, art, and criticism.", "Many classic 19th-century novels were first published chapter by chapter in a _____.", "French 'feuille' (leaf/sheet): f-e-u-i-l-l-e-t-o-n.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("heiligenschein", "noun", "German", "A bright halo of light seen around the shadow of one's head on dewy grass.", "Walking across the sunlit meadow at dawn, she spotted a glowing _____ around her shadow.", "German 'heiligen' (saint's) + 'Schein' (glow/halo).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("knaidel", "noun", "Yiddish", "A light, fluffy matzo-meal dumpling traditionally served in soup.", "Each steaming bowl of broth held a perfectly tender _____.", "2013 Scripps winning word! Silent K, '-ai-', ends in '-del'.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("laodicean", "adjective", "Greek", "Lukewarm or half-hearted, especially regarding beliefs or politics.", "Her _____ applause made it clear she wasn't impressed by the magic trick.", "Named after ancient Laodicea: L-A-O-D-I-C-E-A-N.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("logorrhea", "noun", "Greek", "A tendency to extreme, unstoppable talkativeness or wordiness.", "Excited about dinosaurs, Timmy suffered a joyful burst of _____.", "Logo- (word) + double R + H + -ea (just like diarrhea).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("millefeuille", "noun", "French", "A classic French pastry made of crisp puff pastry layers and sweet cream.", "The bakery window displayed a powdered-sugar _____ with fresh raspberries.", "French for 'thousand leaves': mille + feuille.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("myrmecophilous", "adjective", "Greek", "Fond of or living in a mutually helpful relationship with ants.", "Certain blue butterflies are _____ and rely on ants to protect their caterpillars.", "Myrmeco- (ant) + phil- (loving) + -ous.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("nunatak", "noun", "Inuit", "An isolated peak of rock projecting above the surface of an ice sheet or glacier.", "Arctic explorers used the jagged _____ as a landmark across the white expanse.", "2014 Scripps word from Greenlandic Inuit: nu-na-tak.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("odalisque", "noun", "French/Turkish", "A historical female attendant in a royal Ottoman palace, often depicted in 19th-century paintings.", "Art students sketched the intricate textiles in the museum's famous _____ portrait.", "Ends in French '-isque': oda-lisque.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("pococurante", "adjective", "Italian", "Indifferent, nonchalant, or caring very little.", "The cat gave a _____ yawn even while fireworks crackled outside.", "Italian 'poco' (little) + 'curante' (caring).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("prospicience", "noun", "Latin", "The act of looking forward; foresight.", "With wise _____, the town planted shade trees decades before the park opened.", "Pro- + spic- (look) + -ience (I before E).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("psammophile", "noun", "Greek", "An organism, such as a plant or lizard, that thrives in sandy habitats.", "The dune-dwelling beetle is a hardy _____ built for desert heat.", "Silent P + double M: psammo- (sand) + phile (lover).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("scherenschnitte", "noun", "German", "The traditional Swiss and German art of intricate paper cutting.", "Using tiny scissors, the artist crafted a delicate forest scene in _____.", "German 'Scheren' (scissors) + 'Schnitte' (cuts): double T!", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("sitzfleisch", "noun", "German", "The patience and endurance to sit still and persevere through a long task.", "Finishing a 2,000-piece jigsaw puzzle takes serious _____.", "German 'Sitz' (sit) + 'Fleisch' (flesh): E before I in '-fleisch'.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("stichomythia", "noun", "Greek", "Rapid-fire dialogue in a play where two characters speak in alternating single lines.", "The witty _____ between the two rivals kept the audience laughing.", "Sticho- (line of verse) + myth- (speech) + -ia.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("succedaneum", "noun", "Latin", "A substitute, especially for a medicine or ingredient.", "When out of buttermilk, yogurt makes an excellent _____ in pancakes.", "2001 Scripps winning word! Double C, single D, ends in '-aneum'.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("ursprache", "noun", "German", "A hypothetical ancestral parent language from which later languages evolved.", "Linguists reconstructed the _____ that gave rise to both Latin and Sanskrit.", "2008 Scripps word: German 'ur-' (original) + 'Sprache' (language).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("vichyssoise", "noun", "French", "A creamy soup made of pureed leeks, potatoes, and cream, usually served chilled.", "On the hot summer afternoon, a bowl of chilled _____ was delicious.", "Vichy + double S + '-oise': vichy-ss-oise.", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("weltschmerz", "noun", "German", "A feeling of melancholy and world-weariness caused by comparing the real world to an ideal one.", "The teenage poet wrote dramatic verses overflowing with _____.", "German 'Welt' (world) + 'Schmerz' (pain).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("xanthophyll", "noun", "Greek", "A yellow pigment found in leaves that becomes visible in autumn.", "As green chlorophyll fades in fall, _____ turns birch leaves bright gold.", "Xantho- (yellow) + phyll (leaf, double L!).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("ytterbium", "noun", "Swedish", "A soft, silvery rare-earth chemical element used in lasers and atomic clocks.", "Element 70 on the periodic table is _____, named after a village in Sweden.", "Starts with Y + double T + '-erbium' (named after Ytterby).", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("zyzzyva", "noun", "New Latin", "A genus of tropical American weevils — often the very last word in English dictionaries.", "Curiosity led her to flip to the final page of the dictionary and discover _____.", "Z-Y-Z-Z-Y-V-A — three Z's and two Y's!", DifficultyTier.NATIONAL_LEGEND),
        SpellingWord("chiaroscurist", "noun", "Italian", "An artist who specializes in dramatic light-and-shadow contrast.", "The museum celebrated Caravaggio as a revolutionary _____.", "Chiaroscuro minus the final O + '-ist'.", DifficultyTier.NATIONAL_LEGEND)
    )

    val allWords: List<SpellingWord> =
        OneBeeList.words + TwoBeeList.words + ThreeBeeList.words + advancedWords

    fun wordsForTier(tier: DifficultyTier): List<SpellingWord> = when (tier) {
        DifficultyTier.ONE_BEE -> OneBeeList.words
        DifficultyTier.TWO_BEE -> TwoBeeList.words
        DifficultyTier.THREE_BEE -> ThreeBeeList.words
        DifficultyTier.ADAPTIVE -> advancedWords
        else -> advancedWords.filter { it.tier == tier }
    }
}
