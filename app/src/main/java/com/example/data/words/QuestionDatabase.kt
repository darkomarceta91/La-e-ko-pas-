package com.example.data.words

import com.example.data.model.Difficulty
import com.example.data.model.GameMode
import com.example.data.model.PromptQuestion
import com.example.data.model.QuestionTheme
import com.example.data.model.WordCategory
import kotlin.random.Random

/**
 * 168 original, natural, spoken-aloud party-game questions for the Guided Gameplay System.
 * Covers all 8 themes (everyday situations, preferences, habits, locations, uses, associations,
 * imaginative situations, hypothetical scenarios) and all 15 word categories.
 * Zero questions contain secret words or reveal roles.
 */
object QuestionDatabase {

    private fun u(
        id: String,
        theme: QuestionTheme,
        difficulty: Difficulty,
        sr: String,
        en: String,
        undercover: Boolean = true,
        imposter: Boolean = true
    ) = PromptQuestion(
        id = id,
        category = null,
        textSr = sr,
        textEn = en,
        theme = theme,
        difficulty = difficulty,
        worksForUndercover = undercover,
        worksForImposter = imposter
    )

    private fun c(
        id: String,
        category: WordCategory,
        theme: QuestionTheme,
        difficulty: Difficulty,
        sr: String,
        en: String,
        undercover: Boolean = true,
        imposter: Boolean = true
    ) = PromptQuestion(
        id = id,
        category = category,
        textSr = sr,
        textEn = en,
        theme = theme,
        difficulty = difficulty,
        worksForUndercover = undercover,
        worksForImposter = imposter
    )

    val allQuestions: List<PromptQuestion> = listOf(
        // ---------------- UNIVERSAL: LOCATIONS (14) ----------------
        u("l01", QuestionTheme.LOCATIONS, Difficulty.EASY, "Gde bi ovo najčešće pronašao?", "Where would you normally find this?"),
        u("l02", QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li je ovo češće kod kuće ili napolju?", "Would you rather see this at home or outside?"),
        u("l03", QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li se ovo češće vezuje za grad ili za selo?", "Is this tied more to the city or the countryside?"),
        u("l04", QuestionTheme.LOCATIONS, Difficulty.EASY, "Na kom mestu bi bilo najčudnije da ovo vidiš?", "What place would be the strangest to see this in?"),
        u("l05", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li ovo pripada zatvorenom ili otvorenom prostoru?", "Does this belong indoors or outdoors?"),
        u("l06", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "U kojoj državi bi ovo bilo posebno poznato?", "In which country would this be especially famous?"),
        u("l07", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li bi ovo očekivao na odmoru ili na poslu?", "Would you expect this on vacation or at work?"),
        u("l08", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Na kakvom događaju bi se ovo najviše uklapalo?", "At what kind of event would this fit best?"),
        u("l09", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li se ovo nalazi u svakom kraju ili samo ponegde?", "Can you find this everywhere or only in certain places?"),
        u("l10", QuestionTheme.LOCATIONS, Difficulty.HARD, "U kom delu sveta ovo ima potpuno drugačije značenje?", "In what part of the world would this feel totally different?"),
        u("l11", QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li bi ovo lakše našao u maloj prodavnici ili tržnom centru?", "Would you more likely find this in a small shop or a mall?"),
        u("l12", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li ovo radije srećeš u centru grada ili u mirnoj ulici?", "Do you encounter this downtown or on a quiet street?"),
        u("l13", QuestionTheme.LOCATIONS, Difficulty.HARD, "Koji deo zgrade ili prostora ovo najbolje opisuje?", "Which area of a building or space suits this best?"),
        u("l14", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li je ovo bliže vodi, planini ili asfaltu?", "Is this closer to water, mountains, or pavement?"),

        // ---------------- UNIVERSAL: EVERYDAY SITUATIONS (15) ----------------
        u("e01", QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo često u tvojoj svakodnevici?", "How often does this appear in your everyday life?"),
        u("e02", QuestionTheme.EVERYDAY, Difficulty.EASY, "Kada si poslednji put imao veze sa ovim?", "When was the last time you came across this?"),
        u("e03", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li je ovo više za dan ili za noć?", "Is this more suited for daytime or nighttime?"),
        u("e04", QuestionTheme.EVERYDAY, Difficulty.EASY, "U kom godišnjem dobu ti ovo najviše prija?", "Which season fits this the best?"),
        u("e05", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li ovo češće doživiš radnim danom ili vikendom?", "Do you experience this more on weekdays or weekends?"),
        u("e06", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko je ovo uobičajeno kod tvoje porodice?", "How common is this in your family?"),
        u("e07", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Da li se o ovome često priča u društvu?", "Do people talk about this often when hanging out?"),
        u("e08", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko vremena obično traje susret sa ovim?", "How long does an encounter with this usually last?"),
        u("e09", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Šta ljude najčešće iznervira u vezi sa ovim?", "What annoys people the most about this?"),
        u("e10", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko bi ovo koštalo u proseku?", "How expensive is this on average?"),
        u("e11", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li je ovo više za jutro ili za veče?", "Is this better in the morning or evening?"),
        u("e12", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "U kom raspoloženju najčešće posežeš za ovim?", "What mood are you in when this comes up?"),
        u("e13", QuestionTheme.EVERYDAY, Difficulty.HARD, "Koju situaciju iz života ovo najtačnije oslikava?", "Which real-life situation captures this best?"),
        u("e14", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Da li je ovo lakše rešiti sam ili uz pomoć drugoga?", "Is this easier to handle alone or with help?"),
        u("e15", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li bi se ovome obradovao u ponedeljak ujutru?", "Would you be happy to see this on a Monday morning?"),

        // ---------------- UNIVERSAL: PREFERENCES (14) ----------------
        u("p01", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo više vole deca ili odrasli?", "Do kids or adults usually prefer this?"),
        u("p02", QuestionTheme.PREFERENCES, Difficulty.EASY, "Koliko ti je ovo lično drago, od jedan do deset?", "From one to ten, how much do you like this?"),
        u("p03", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi ovo preporučio prijatelju iz inostranstva?", "Would you recommend this to a friend from abroad?"),
        u("p04", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovo više biraš glavom ili srcem?", "Do you choose this more with your head or your heart?"),
        u("p05", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Ko bi za ovim stolom najviše uživao u ovome?", "Who at this table would enjoy this the most?"),
        u("p06", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo bolje u velikom društvu ili nasamo?", "Is this better in a big group or alone?"),
        u("p07", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li bi ovo poklonio nekome za rođendan?", "Would you give this as a birthday gift?"),
        u("p08", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li se ovo ljudima odmah svidi ili treba vremena?", "Do people like this right away or does it grow on them?"),
        u("p09", QuestionTheme.PREFERENCES, Difficulty.HARD, "Šta bi te nateralo da ovo zavoliš još više?", "What would make you appreciate this even more?"),
        u("p10", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li je ovo precenjeno ili potcenjeno?", "Is this overrated or underrated?"),
        u("p11", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi radije birao luksuznu ili jednostavnu verziju ovoga?", "Would you pick a luxury or simple version of this?"),
        u("p12", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Kakva osoba bi ovo verovatno izbegavala?", "What kind of person would probably avoid this?"),
        u("p13", QuestionTheme.PREFERENCES, Difficulty.HARD, "Šta bi bio najgori mogući izbor umesto ovoga?", "What would be the worst substitute for this?"),
        u("p14", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi ovo izabrao pre ili posle dobrog odmora?", "Would you choose this before or after a good rest?"),

        // ---------------- UNIVERSAL: HABITS (13) ----------------
        u("h01", QuestionTheme.HABITS, Difficulty.EASY, "Koliko često ti se ovo dešava tokom meseca?", "How often does this happen in a month?"),
        u("h02", QuestionTheme.HABITS, Difficulty.NORMAL, "Da li je ovo kod tebe navika ili retkost?", "Is this a habit for you or a rarity?"),
        u("h03", QuestionTheme.HABITS, Difficulty.NORMAL, "Da li se za ovo spremaš unapred ili ideš spontano?", "Do you plan ahead for this or do it spontaneously?"),
        u("h04", QuestionTheme.HABITS, Difficulty.NORMAL, "Šta ljudi obično rade odmah pre ovoga?", "What do people usually do right before this?"),
        u("h05", QuestionTheme.HABITS, Difficulty.NORMAL, "Šta ljudi najčešće rade odmah posle ovoga?", "What do people usually do right after this?"),
        u("h06", QuestionTheme.HABITS, Difficulty.EASY, "Da li ovo zahteva strpljenje ili brzinu?", "Does this require patience or speed?"),
        u("h07", QuestionTheme.HABITS, Difficulty.NORMAL, "Da li se na ovo lako navučeš?", "Is this easy to get hooked on?"),
        u("h08", QuestionTheme.HABITS, Difficulty.HARD, "Koja mala greška ovde svima kvari utisak?", "What small mistake ruins this for everyone?"),
        u("h09", QuestionTheme.HABITS, Difficulty.EASY, "Da li je ovo deo tvoje rutine ili posebnih prilika?", "Is this part of your routine or special occasions?"),
        u("h10", QuestionTheme.HABITS, Difficulty.NORMAL, "Da li ovo češće odlažeš ili jedva čekaš?", "Do you usually postpone this or look forward to it?"),
        u("h11", QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko često ovo spominju tvoji prijatelji?", "How often do your friends mention this?"),
        u("h12", QuestionTheme.HABITS, Difficulty.HARD, "Po čemu se tvoj pristup ovome razlikuje od drugih?", "How does your approach to this differ from others?"),
        u("h13", QuestionTheme.HABITS, Difficulty.EASY, "Da li se ovo radi brzo ili polako?", "Is this usually done quickly or slowly?"),

        // ---------------- UNIVERSAL: USES (14) ----------------
        u("s01", QuestionTheme.USES, Difficulty.EASY, "Kada bi ovo bilo najkorisnije?", "When would this be most useful?"),
        u("s02", QuestionTheme.USES, Difficulty.EASY, "Ko bi ovo najčešće koristio?", "Who would use this most often?"),
        u("s03", QuestionTheme.USES, Difficulty.NORMAL, "Koji problem ovo najbolje rešava?", "What problem does this solve best?"),
        u("s04", QuestionTheme.USES, Difficulty.NORMAL, "Koliko je ovo lako naučiti ili savladati?", "How easy is it to learn or handle this?"),
        u("s05", QuestionTheme.USES, Difficulty.NORMAL, "Da li ovo pomaže uštedeti vreme ili živce?", "Does this save time or nerves?"),
        u("s06", QuestionTheme.USES, Difficulty.NORMAL, "Da li je ovo korisnije leti ili zimi?", "Is this more useful in summer or winter?"),
        u("s07", QuestionTheme.USES, Difficulty.HARD, "Na koji neobičan način bi se ovo moglo iskoristiti?", "What unusual way could someone use this?"),
        u("s08", QuestionTheme.USES, Difficulty.EASY, "Da li je ovo neophodno ili više za uživanje?", "Is this essential or mostly for pleasure?"),
        u("s09", QuestionTheme.USES, Difficulty.NORMAL, "Kome ovo nikada ne bi preporučio?", "Who would you never recommend this to?"),
        u("s10", QuestionTheme.USES, Difficulty.NORMAL, "Koliko prostora ili energije ovo zahteva?", "How much space or energy does this require?"),
        u("s11", QuestionTheme.USES, Difficulty.EASY, "Da li se ovo lako deli sa drugima?", "Is this easy to share with others?"),
        u("s12", QuestionTheme.USES, Difficulty.HARD, "Koja veština najviše pomaže uz ovo?", "Which skill helps the most with this?"),
        u("s13", QuestionTheme.USES, Difficulty.NORMAL, "Da li bi ovo bolje poslužilo početniku ili iskusnoj osobi?", "Does this serve a beginner or an expert better?"),
        u("s14", QuestionTheme.USES, Difficulty.EASY, "Da li je ovo korisnije na putovanju ili kod kuće?", "Is this more useful while traveling or at home?"),

        // ---------------- UNIVERSAL: ASSOCIATIONS (15) ----------------
        u("a01", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Šta ti prvo padne na pamet kada čuješ ovo?", "What is the first thing you think of when you hear this?"),
        u("a02", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Sa čime ovo najviše povezuješ?", "What do you associate with this the most?"),
        u("a03", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Koju boju prvo zamisliš uz ovo?", "What color comes to mind first with this?"),
        u("a04", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koji zvuk povezuješ sa ovim?", "What sound do you associate with this?"),
        u("a05", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koji miris te odmah podseti na ovo?", "What scent reminds you of this?"),
        u("a06", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koji osećaj ovo najčešće budi?", "What feeling does this usually spark?"),
        u("a07", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li je ovo moderno ili tradicionalno?", "Does this feel more modern or traditional?"),
        u("a08", QuestionTheme.ASSOCIATIONS, Difficulty.HARD, "Šta je potpuno suprotno od ovoga?", "What feels like the complete opposite of this?"),
        u("a09", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koja pesma ili žanr bi išli uz ovo?", "What song or genre fits the mood of this?"),
        u("a10", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koji film bi se savršeno složio sa ovim?", "What movie mood matches this best?"),
        u("a11", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li ovo povezuješ sa odmorom ili obavezom?", "Do you link this with relaxation or duty?"),
        u("a12", QuestionTheme.ASSOCIATIONS, Difficulty.HARD, "Koji je najčešći mit o ovome?", "What is a common misconception about this?"),
        u("a13", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li ovo ostavlja jak prvi utisak?", "Does this leave a strong first impression?"),
        u("a14", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Kojim jednim pridevom bi ovo opisao?", "Which single adjective describes this best?"),
        u("a15", QuestionTheme.ASSOCIATIONS, Difficulty.HARD, "Na koju deceniju ili epohu te ovo najviše podseća?", "Which decade or era does this remind you of?"),

        // ---------------- UNIVERSAL: IMAGINATIVE SITUATIONS (14) ----------------
        u("i01", QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Šta bi bilo čudno ili neobično kod ovoga?", "What would be strange about this?"),
        u("i02", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kako bi ovo objasnio nekome iz prošlog veka?", "How would you explain this to someone from a century ago?"),
        u("i03", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kako bi ovo objasnio vanzemaljcu?", "How would you explain this to an alien?"),
        u("i04", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Šta bi pisalo na reklami za ovo?", "What would a billboard ad for this say?"),
        u("i05", QuestionTheme.IMAGINATIVE, Difficulty.HARD, "Da je ovo lik u filmu, kakvu bi ulogu imalo?", "If this were a movie character, what role would it play?"),
        u("i06", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Da ovo može da govori, šta bi prvo reklo?", "If this could talk, what would it say first?"),
        u("i07", QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Da li bi ovo bio dobar naziv za restoran ili kafić?", "Would this be a cool name for a cafe or restaurant?"),
        u("i08", QuestionTheme.IMAGINATIVE, Difficulty.HARD, "Kako bi ovo izgledalo u dalekoj budućnosti?", "How would this look far in the future?"),
        u("i09", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kada bi ovo imalo supermoć, koja bi to bila?", "If this had a superpower, what would it be?"),
        u("i10", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Šta bi se desilo da ovo bude deset puta veće?", "What if this were ten times larger?"),
        u("i11", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Šta bi se desilo da ovo stane u džep?", "What if this could fit in your pocket?"),
        u("i12", QuestionTheme.IMAGINATIVE, Difficulty.HARD, "Koju tajnu bi ovo krilo od ljudi?", "What secret would this be hiding from people?"),
        u("i13", QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Da li bi ovo preživelo u crtanom filmu?", "Would this feel right at home in a cartoon?"),
        u("i14", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kako bi izgledao festival posvećen ovome?", "What would a festival celebrating this look like?"),

        // ---------------- UNIVERSAL: HYPOTHETICAL SCENARIOS (14) ----------------
        u("y01", QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Šta bi se desilo kada bi ovo nestalo?", "What would happen if this disappeared?"),
        u("y02", QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Da li bi ovo poneo na pusto ostrvo?", "Would you bring this to a desert island?"),
        u("y03", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko bi ti lako bilo da živiš bez ovoga mesec dana?", "How easy would it be to live without this for a month?"),
        u("y04", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta bi se desilo ako bi sa ovim preterao?", "What happens if you overdo this?"),
        u("y05", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi ovo sačuvao u vremenskoj kapsuli?", "Would you seal this in a time capsule?"),
        u("y06", QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Šta bi promenio kod ovoga da imaš čarobni štapić?", "If you had a magic wand, what would you change about this?"),
        u("y07", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi se zbog ovoga posvađao u društvu?", "Could this start a friendly argument in a group?"),
        u("y08", QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Da li bi ovo platio duplo više ako nema alternative?", "Would you pay double for this if there were no alternative?"),
        u("y09", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta bi uradio da na ovo naletiš sasvim slučajno?", "What would you do if you ran into this completely by chance?"),
        u("y10", QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Kada bi ovo bilo zabranjeno zakonom, kako bi reagovao?", "If this became illegal tomorrow, how would you react?"),
        u("y11", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da moraš ovo da opišeš u dve sekunde, na šta bi stavio fokus?", "If you had two seconds to hint at this, what would you focus on?"),
        u("y12", QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Da li bi ovo zadržao kao uspomenu?", "Would you keep this as a souvenir?"),
        u("y13", QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Koja bi bila najluđa situacija u kojoj bi ti ovo spasilo dan?", "What is the wildest scenario where this saves your day?"),
        u("y14", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi radije imao previše ili premalo ovoga?", "Would you rather have way too much or way too little of this?"),

        // ---------------- CATEGORY-SPECIFIC (55 questions across all 15 categories) ----------------
        // FOOD_DRINKS (6)
        c("qf01", WordCategory.FOOD_DRINKS, QuestionTheme.EVERYDAY, Difficulty.EASY, "U kom delu dana ovo najviše prija?", "What time of day does this hit the best?"),
        c("qf02", WordCategory.FOOD_DRINKS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi ovo poslužio gostima na večeri?", "Would you serve this to dinner guests?"),
        c("qf03", WordCategory.FOOD_DRINKS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li je ovo bolje toplo ili hladno?", "Is this best enjoyed hot or cold?"),
        c("qf04", WordCategory.FOOD_DRINKS, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li ovo lakše praviš kod kuće ili naručuješ?", "Do you more often make this at home or order it?"),
        c("qf05", WordCategory.FOOD_DRINKS, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko je ovo uredno ili neuredno dok se konzumira?", "How messy is this while enjoying it?"),
        c("qf06", WordCategory.FOOD_DRINKS, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Kakav ukus ili aroma ovde dominiraju?", "Which flavor or aroma stands out most here?"),

        // ANIMALS (5)
        c("qa01", WordCategory.ANIMALS, QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Da li bi se usudio da ovo pomaziš?", "Would you dare to pet this?"),
        c("qa02", WordCategory.ANIMALS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li je ovo brzo ili sporo?", "Is this fast or slow?"),
        c("qa03", WordCategory.ANIMALS, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li bi ovo moglo da živi u stanu?", "Could this realistically live in an apartment?"),
        c("qa04", WordCategory.ANIMALS, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko je opasno sresti ovo u prirodi?", "How dangerous would it be to meet this in the wild?"),
        c("qa05", WordCategory.ANIMALS, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko buke ovo obično pravi?", "How noisy is this usually?"),

        // SPORTS (5)
        c("qs01", WordCategory.SPORTS, QuestionTheme.USES, Difficulty.NORMAL, "Da li je ovde važnija snaga ili taktika?", "Is strength or strategy more important here?"),
        c("qs02", WordCategory.SPORTS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi ovo radije gledao uživo ili na ekranu?", "Would you rather watch this live or on screen?"),
        c("qs03", WordCategory.SPORTS, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li se ovo odvija unutra ili napolju?", "Does this happen indoors or outdoors?"),
        c("qs04", WordCategory.SPORTS, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko opreme je potrebno za početak?", "How much gear do you need to get started?"),
        c("qs05", WordCategory.SPORTS, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Šta najviše podiže adrenalin ovde?", "What creates the biggest adrenaline rush here?"),

        // MOVIES_TV (4)
        c("qm01", WordCategory.MOVIES_TV, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo najbolje gledati sam ili u društvu?", "Is this best watched alone or with friends?"),
        c("qm02", WordCategory.MOVIES_TV, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Kakva emocija ostaje posle ovoga?", "What emotion lingers afterwards?"),
        c("qm03", WordCategory.MOVIES_TV, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li ovo zahteva punu koncentraciju?", "Does this demand your full attention?"),
        c("qm04", WordCategory.MOVIES_TV, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li bi ovo ponovo pogledao za godinu dana?", "Would you rewatch this a year later?"),

        // MUSIC (4)
        c("qmu01", WordCategory.MUSIC, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li je ovo glasno ili nežno?", "Is this usually loud or gentle?"),
        c("qmu02", WordCategory.MUSIC, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li bi ovo čuo na proslavi?", "Would you expect to hear this at a celebration?"),
        c("qmu03", WordCategory.MUSIC, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovo zvuči bolje uživo?", "Does this sound better live?"),
        c("qmu04", WordCategory.MUSIC, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li bi ovo slušao dok putuješ?", "Would you play this while traveling?"),

        // TECHNOLOGY (4)
        c("qt01", WordCategory.TECHNOLOGY, QuestionTheme.HABITS, Difficulty.EASY, "Koliko često ovo koristiš tokom dana?", "How often do you use this in a day?"),
        c("qt02", WordCategory.TECHNOLOGY, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Šta najviše nervira kad ovo prestane da radi?", "What is most frustrating when this stops working?"),
        c("qt03", WordCategory.TECHNOLOGY, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li bi starija generacija lako ovo savladala?", "Would older generations easily figure this out?"),
        c("qt04", WordCategory.TECHNOLOGY, QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Da li bi ovo uskoro moglo da zastari?", "Could this become outdated soon?"),

        // JOBS_PROFESSIONS (4)
        c("qj01", WordCategory.JOBS_PROFESSIONS, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo stresno na dnevnom nivou?", "How stressful is this on a daily basis?"),
        c("qj02", WordCategory.JOBS_PROFESSIONS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li je za ovo potrebna uniforma?", "Does this usually involve a uniform?"),
        c("qj03", WordCategory.JOBS_PROFESSIONS, QuestionTheme.USES, Difficulty.NORMAL, "Da li se ovde više radi sa ljudima ili stvarima?", "Does this involve working more with people or things?"),
        c("qj04", WordCategory.JOBS_PROFESSIONS, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi voleo da radiš ovo noću?", "Would you want to do this on a night shift?"),

        // SCHOOL (3)
        c("qsc01", WordCategory.SCHOOL, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo učenicima omiljeno ili mrsko?", "Do students usually love or dread this?"),
        c("qsc02", WordCategory.SCHOOL, QuestionTheme.USES, Difficulty.NORMAL, "Da li ovo više traži pamćenje ili razumevanje?", "Does this demand memory or understanding?"),
        c("qsc03", WordCategory.SCHOOL, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko je ovo korisno posle školovanja?", "How useful is this after graduating?"),

        // NATURE (3)
        c("qn01", WordCategory.NATURE, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Koliko je bezbedno biti ovde bez vodiča?", "How safe is it to experience this without a guide?"),
        c("qn02", WordCategory.NATURE, QuestionTheme.EVERYDAY, Difficulty.EASY, "Kakvu garderobu bi poneo za ovo?", "What clothing would you wear for this?"),
        c("qn03", WordCategory.NATURE, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ti ovo više prija po suncu ili po kiši?", "Does this feel better in sunshine or rain?"),

        // TRAVEL (3)
        c("qtr01", WordCategory.TRAVEL, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko unapred ovo obično planiraš?", "How far in advance do you plan this?"),
        c("qtr02", WordCategory.TRAVEL, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Šta ljudi najčešće zaborave kad je ovo u pitanju?", "What do people most often forget for this?"),
        c("qtr03", WordCategory.TRAVEL, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo bolje sa porodicom ili prijateljima?", "Is this better with family or friends?"),

        // CITIES_PLACES (3)
        c("qcp01", WordCategory.CITIES_PLACES, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Šta bi prvo fotografisao ovde?", "What is the first thing you would photograph here?"),
        c("qcp02", WordCategory.CITIES_PLACES, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Da li je ovde gužva tokom vikenda?", "Is it crowded here on weekends?"),
        c("qcp03", WordCategory.CITIES_PLACES, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li se ovo lakše obilazi peške ili prevozom?", "Is this easier to explore on foot or by transit?"),

        // HOME_EVERYDAY (3)
        c("qhe01", WordCategory.HOME_EVERYDAY, QuestionTheme.LOCATIONS, Difficulty.EASY, "U kojoj prostoriji bi ovo najčešće stajalo?", "Which room would this usually belong in?"),
        c("qhe02", WordCategory.HOME_EVERYDAY, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko brzo se ovo troši ili prlja?", "How quickly does this wear out or get messy?"),
        c("qhe03", WordCategory.HOME_EVERYDAY, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko bi ti brzo zafalilo da nestane iz kuće?", "How quickly would you miss it if it vanished from home?"),

        // CARS_TRANSPORT (3)
        c("qct01", WordCategory.CARS_TRANSPORT, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo udobno za duža putovanja?", "How comfortable is this for long trips?"),
        c("qct02", WordCategory.CARS_TRANSPORT, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koliko je ovo bučno u saobraćaju?", "How loud is this in traffic?"),
        c("qct03", WordCategory.CARS_TRANSPORT, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li je ovde važnija brzina ili sigurnost?", "Is speed or safety more important here?"),

        // FAMOUS_PEOPLE (3)
        c("qfp01", WordCategory.FAMOUS_PEOPLE, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Po kojoj osobini je ova ličnost najpoznatija?", "What trait made this figure most famous?"),
        c("qfp02", WordCategory.FAMOUS_PEOPLE, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "O čemu bi pričao sa njom na kafi?", "What would you talk about with them over coffee?"),
        c("qfp03", WordCategory.FAMOUS_PEOPLE, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovu ličnost više vole mlađi ili stariji?", "Do younger or older people admire this figure more?"),

        // BALKAN (3)
        c("qbk01", WordCategory.BALKAN, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Šta bi stranac prvo primetio kod ovoga?", "What would a foreigner notice first about this?"),
        c("qbk02", WordCategory.BALKAN, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo neizbežno na porodičnom okupljanju?", "How unavoidable is this at a family gathering?"),
        c("qbk03", WordCategory.BALKAN, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi ovo moglo postati popularno svuda u svetu?", "Could this become popular around the whole world?")
    )

    /**
     * Intelligently picks [count] distinct questions suited to the category, mode, and difficulty,
     * spreading them across different question themes and never repeating [usedQuestionIds].
     */
    fun selectGuidedQuestions(
        category: WordCategory,
        mode: GameMode,
        difficulty: Difficulty,
        count: Int,
        usedQuestionIds: Set<String> = emptySet(),
        random: Random = Random.Default
    ): List<PromptQuestion> {
        val safeCount = count.coerceAtLeast(1)

        val modeFiltered = allQuestions.filter { q ->
            when (mode) {
                GameMode.UNDERCOVER -> q.worksForUndercover
                GameMode.CLASSIC_IMPOSTER, GameMode.QUESTION_MODE -> q.worksForImposter
            }
        }

        val diffMatch: (PromptQuestion) -> Boolean = { q ->
            difficulty == Difficulty.ALL || q.difficulty == difficulty
        }

        val selected = mutableListOf<PromptQuestion>()
        val usedNow = usedQuestionIds.toMutableSet()
        val usedThemes = mutableSetOf<QuestionTheme>()

        fun pickNext(preferCategory: Boolean): PromptQuestion {
            val basePool = modeFiltered.filterNot { it.id in usedNow }
                .ifEmpty { allQuestions.filterNot { it.id in selected.map { s -> s.id }.toSet() } }
                .ifEmpty { allQuestions }

            val catPool = if (preferCategory && category != WordCategory.MIXED && category != WordCategory.CUSTOM) {
                basePool.filter { it.category == category }
            } else emptyList()

            val primary = catPool.ifEmpty { basePool }
            val byDiff = primary.filter(diffMatch).ifEmpty { primary }
            val byTheme = byDiff.filterNot { it.theme in usedThemes }.ifEmpty { byDiff }
            return byTheme[random.nextInt(byTheme.size)]
        }

        repeat(safeCount) { idx ->
            // Mix category-specific and universal questions with diverse themes
            val preferCategory = idx == 0 || (idx == safeCount - 1 && random.nextFloat() < 0.6f)
            val chosen = pickNext(preferCategory = preferCategory)
            selected += chosen
            usedNow += chosen.id
            usedThemes += chosen.theme
        }

        return selected
    }

    /**
     * Kept for backwards compatibility with earlier callers/tests.
     */
    fun pickTwoQuestions(
        category: WordCategory,
        usedQuestionIds: Set<String> = emptySet(),
        random: Random = Random.Default
    ): Pair<PromptQuestion, PromptQuestion> {
        val picked = selectGuidedQuestions(
            category = category,
            mode = GameMode.QUESTION_MODE,
            difficulty = Difficulty.ALL,
            count = 2,
            usedQuestionIds = usedQuestionIds,
            random = random
        )
        return picked[0] to picked[1]
    }
}
