package com.example.data.words

import com.example.data.model.Difficulty
import com.example.data.model.GameMode
import com.example.data.model.PromptQuestion
import com.example.data.model.QuestionTheme
import com.example.data.model.WordCategory
import kotlin.random.Random

/**
 * Curated, natural, spoken-aloud party-game questions for the Guided Gameplay System.
 * Every one of the 15 built-in word categories has 10 category-specific questions written
 * to fit EVERY word in that category (zero silly/irrelevant prompts like asking a city's smell
 * or whether a famous person fits in a pocket).
 * Universal safe questions serve only as fallback (e.g. for custom words or exhausted pools).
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
        // ---------------- SAFE UNIVERSAL FALLBACKS (for CUSTOM words or ultra-long matches) ----------------
        // Note: overly object-specific/absurd prompts are flagged imposter=false, undercover=false
        // so they are never picked randomly during gameplay.
        u("l01", QuestionTheme.LOCATIONS, Difficulty.EASY, "Gde bi se ovo najčešće srelo?", "Where would you normally encounter this?"),
        u("l02", QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li se ovo češće vezuje za zatvoren ili otvoren prostor?", "Is this tied more to indoors or outdoors?"),
        u("l03", QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li se ovo češće vezuje za grad ili za selo?", "Is this tied more to the city or the countryside?"),
        u("l04", QuestionTheme.LOCATIONS, Difficulty.EASY, "Na kom mestu bi bilo najčudnije da ovo sretneš?", "What place would be the strangest to encounter this in?", undercover = false, imposter = false),
        u("l05", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li ovo više pripada svakodnevici ili posebnim prilikama?", "Does this belong more to everyday life or special occasions?"),
        u("l06", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li je ovo poznato svuda ili samo u nekim krajevima?", "Is this well known everywhere or only in certain regions?"),
        u("l07", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li bi ovo pre očekivao na odmoru ili na poslu?", "Would you expect this more on vacation or at work?"),
        u("l08", QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Na kakvom događaju bi se ovo najviše uklapalo?", "At what kind of event would this fit best?"),

        u("e01", QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo često u tvojoj svakodnevici?", "How often does this come up in your everyday life?"),
        u("e02", QuestionTheme.EVERYDAY, Difficulty.EASY, "Kada si poslednji put imao veze sa ovim?", "When was the last time you came across this?"),
        u("e03", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li je ovo više za dan ili za noć?", "Is this more suited for daytime or nighttime?"),
        u("e04", QuestionTheme.EVERYDAY, Difficulty.EASY, "U kom godišnjem dobu ti ovo najviše odgovara?", "Which season suits this the best?"),
        u("e05", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li se ovo češće pominje radnim danom ili vikendom?", "Does this come up more on weekdays or weekends?"),
        u("e06", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko je ovo uobičajeno kod tvoje porodice?", "How common is this in your family?"),
        u("e07", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Da li se o ovome često priča u društvu?", "Do people talk about this often when hanging out?"),
        u("e08", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Šta ljude najčešće iznervira u vezi sa ovim?", "What annoys people the most about this?"),
        u("e09", QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li je ovo više za jutro ili za veče?", "Is this better in the morning or evening?"),
        u("e10", QuestionTheme.EVERYDAY, Difficulty.NORMAL, "U kom raspoloženju najčešće pomisliš na ovo?", "What mood are you in when this comes to mind?"),

        u("p01", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo više vole deca ili odrasli?", "Do kids or adults usually prefer this?"),
        u("p02", QuestionTheme.PREFERENCES, Difficulty.EASY, "Koliko ti je ovo lično drago, od jedan do deset?", "From one to ten, how much do you like this?"),
        u("p03", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi ovo preporučio prijatelju iz inostranstva?", "Would you recommend this to a friend from abroad?"),
        u("p04", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Ko bi za ovim stolom najviše voleo ovo?", "Who at this table would appreciate this the most?"),
        u("p05", QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo bolje u društvu ili nasamo?", "Is this better with company or alone?"),
        u("p06", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li se ovo ljudima odmah svidi ili treba vremena?", "Do people like this right away or does it grow on them?"),
        u("p07", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li je ovo precenjeno ili potcenjeno?", "Is this overrated or underrated?"),
        u("p08", QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Kakva osoba bi ovo verovatno izbegavala?", "What kind of person would probably avoid this?"),

        u("h01", QuestionTheme.HABITS, Difficulty.EASY, "Koliko često se sa ovim susrećeš u toku godine?", "How often do you come across this in a year?"),
        u("h02", QuestionTheme.HABITS, Difficulty.NORMAL, "Da li je ovo u tvom životu često ili retkost?", "Is this common or rare in your life?"),
        u("h03", QuestionTheme.HABITS, Difficulty.EASY, "Da li ovo više zahteva strpljenje ili brzinu?", "Does this require patience or speed?"),
        u("h04", QuestionTheme.HABITS, Difficulty.NORMAL, "Da li se ljudi na ovo lako naviknu?", "Do people get used to this easily?"),
        u("h05", QuestionTheme.HABITS, Difficulty.HARD, "Koja mala stvar ovde ume da pokvari utisak?", "What small detail can ruin the impression here?"),
        u("h06", QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko često ovo spominju tvoji prijatelji?", "How often do your friends mention this?"),

        u("s01", QuestionTheme.USES, Difficulty.EASY, "Da li je ovo više neophodno ili više za uživanje?", "Is this mostly essential or mostly for enjoyment?"),
        u("s02", QuestionTheme.USES, Difficulty.NORMAL, "Da li bi ovo bolje poslužilo početniku ili iskusnoj osobi?", "Does this fit a beginner or an experienced person better?"),
        u("s03", QuestionTheme.USES, Difficulty.NORMAL, "Koliko truda ili vremena ovo obično zahteva?", "How much effort or time does this usually take?"),
        u("s04", QuestionTheme.USES, Difficulty.EASY, "Da li je ovo više za opuštanje ili za akciju?", "Is this more about relaxing or action?"),
        u("s05", QuestionTheme.USES, Difficulty.NORMAL, "Da li je ovo nešto što se lako deli sa drugima?", "Is this easy to share with others?"),
        u("s06", QuestionTheme.USES, Difficulty.HARD, "Šta je najvažnije znati o ovome na prvi pogled?", "What is the most important thing to know about this at first glance?"),

        u("a01", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Šta ti prvo padne na pamet kada čuješ ovu reč?", "What is the first thing you think of when you hear this?"),
        u("a02", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Koju boju prvo povezuješ sa ovim?", "What color do you first associate with this?"),
        u("a03", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koji osećaj ovo najčešće budi?", "What feeling does this usually spark?"),
        u("a04", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li je ovo više moderno ili tradicionalno?", "Does this feel more modern or traditional?"),
        u("a05", QuestionTheme.ASSOCIATIONS, Difficulty.HARD, "Šta je potpuno suprotno od ovoga?", "What feels like the complete opposite of this?"),
        u("a06", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li ovo povezuješ više sa odmorom ili obavezom?", "Do you link this more with rest or duty?"),
        u("a07", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li ovo ostavlja jak prvi utisak?", "Does this leave a strong first impression?"),
        u("a08", QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Kojim jednim pridevom bi ovo opisao?", "Which single adjective describes this best?"),
        u("a09", QuestionTheme.ASSOCIATIONS, Difficulty.HARD, "Na koju deceniju ili epohu te ovo podseća?", "Which decade or era does this remind you of?"),
        u("a10", QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li ovo zvuči ozbiljno ili opušteno?", "Does this feel serious or laid-back?"),

        u("i01", QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Šta je najzanimljivija stvar kod ovoga?", "What is the most interesting thing about this?"),
        u("i02", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kako bi ovo u jednoj rečenici objasnio detetu?", "How would you explain this to a child in one sentence?"),
        u("i03", QuestionTheme.IMAGINATIVE, Difficulty.HARD, "Kako bi ovo izgledalo u dalekoj budućnosti?", "How would this look far in the future?"),
        u("i04", QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Šta je prva stvar koju stranac primeti kod ovoga?", "What is the first thing a foreigner notices about this?"),

        u("y01", QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Šta bi se desilo kada bi ovo nestalo?", "What would happen if this disappeared?"),
        u("y02", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko bi ti bilo teško bez ovoga mesec dana?", "How hard would a month without this be?"),
        u("y03", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi se zbog ovoga ljudi složili ili posvađali?", "Would this make people agree or debate?"),
        u("y04", QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da moraš ovo da opišeš jednom asocijacijom, koja bi bila?", "If you had to give one quick association, what would it be?"),
        u("y05", QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Šta bi promenio kod ovoga da možeš?", "What would you change about this if you could?"),

        // ---------------- 1. FOOD_DRINKS (10) ----------------
        c("qf01", WordCategory.FOOD_DRINKS, QuestionTheme.EVERYDAY, Difficulty.EASY, "U kom delu dana ti ovo najviše prija?", "What time of day does this hit the best?"),
        c("qf02", WordCategory.FOOD_DRINKS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo bolje za doručak, ručak ili večeru?", "Is this better for breakfast, lunch, or dinner?"),
        c("qf03", WordCategory.FOOD_DRINKS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li ovo povezuješ sa toplim ili hladnim?", "Do you associate this with hot or cold?"),
        c("qf04", WordCategory.FOOD_DRINKS, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko često ovo dolazi na red kod tebe tokom nedelje?", "How often does this come up for you in a week?"),
        c("qf05", WordCategory.FOOD_DRINKS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo više vole oni koji biraju slatko ili slano?", "Do sweet lovers or savory lovers prefer this more?"),
        c("qf06", WordCategory.FOOD_DRINKS, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li ovo češće vezuješ za kuću ili za izlazak?", "Do you tie this more to home or going out?"),
        c("qf07", WordCategory.FOOD_DRINKS, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li je ovo više za svakodnevicu ili za posebnu priliku?", "Is this more everyday or for a special occasion?"),
        c("qf08", WordCategory.FOOD_DRINKS, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li je ovo bolje kad je brzo ili kad se dugo uživa?", "Is this better quick or savored slowly?"),
        c("qf09", WordCategory.FOOD_DRINKS, QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Da li bi ovo izabrao kad si jako gladan ili za merak?", "Would you pick this when starving or just to enjoy?"),
        c("qf10", WordCategory.FOOD_DRINKS, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "U koju zemlju te ovo odmah mislima vodi?", "Which country does this immediately remind you of?"),

        // ---------------- 2. ANIMALS (10) ----------------
        c("qa01", WordCategory.ANIMALS, QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Da li bi se usudio da priđeš ovome na metar?", "Would you dare get within a meter of this?"),
        c("qa02", WordCategory.ANIMALS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li je ovo poznato po brzini ili po mirnoći?", "Is this known more for speed or calmness?"),
        c("qa03", WordCategory.ANIMALS, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li bi ovo moglo da živi u gradu ili samo u divljini?", "Could this live in a city or only in the wild?"),
        c("qa04", WordCategory.ANIMALS, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko je opasno sresti ovo u prirodi?", "How dangerous is it to meet this in nature?"),
        c("qa05", WordCategory.ANIMALS, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko buke ovo obično pravi?", "How noisy is this usually?"),
        c("qa06", WordCategory.ANIMALS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo kod ljudi budi simpatiju ili strah?", "Does this spark affection or fear in people?"),
        c("qa07", WordCategory.ANIMALS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Koja veličina je najbliža ovome — malo, srednje ili ogromno?", "What size fits this best: small, medium, or huge?"),
        c("qa08", WordCategory.ANIMALS, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li ovo vezuješ više za kopno, vodu ili vazduh?", "Do you link this more to land, water, or air?"),
        c("qa09", WordCategory.ANIMALS, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Gde bi dete najlakše moglo da vidi ovo?", "Where would a child most likely see this?"),
        c("qa10", WordCategory.ANIMALS, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Da li je ovo više samotnjak ili živi u grupi?", "Is this more of a loner or a group creature?"),

        // ---------------- 3. SPORTS (10) ----------------
        c("qs01", WordCategory.SPORTS, QuestionTheme.USES, Difficulty.NORMAL, "Da li je ovde važnija snaga ili taktika?", "Is strength or strategy more important here?"),
        c("qs02", WordCategory.SPORTS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo više pratiš uživo ili na ekranu?", "Do you follow this more live or on screen?"),
        c("qs03", WordCategory.SPORTS, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li se ovo češće vezuje za zatvoren ili otvoren teren?", "Is this tied more to indoor or outdoor venues?"),
        c("qs04", WordCategory.SPORTS, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko često se o ovome priča u sportskim vestima?", "How often does this show up in sports news?"),
        c("qs05", WordCategory.SPORTS, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Šta ovde najviše podiže napetost kod publike?", "What raises the tension the most for spectators here?"),
        c("qs06", WordCategory.SPORTS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo više vezuješ za timski duh ili za pojedinca?", "Do you link this more to teamwork or individuals?"),
        c("qs07", WordCategory.SPORTS, QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li je ovo popularnije leti ili zimi?", "Is this more popular in summer or winter?"),
        c("qs08", WordCategory.SPORTS, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi prosečan gledalac lako razumeo pravila oko ovoga?", "Would a casual viewer easily understand this?"),
        c("qs09", WordCategory.SPORTS, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko strpljenja je potrebno kad je ovo u igri?", "How much patience does this require?"),
        c("qs10", WordCategory.SPORTS, QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Da li se uz ovo čuje buka navijača ili potpuna tišina?", "Does this bring roaring crowds or total silence?"),

        // ---------------- 4. MOVIES_TV (10) ----------------
        c("qm01", WordCategory.MOVIES_TV, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo više vezuješ za bioskop ili za kauč kod kuće?", "Do you tie this more to the cinema or the couch at home?"),
        c("qm02", WordCategory.MOVIES_TV, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Kakva emocija se najčešće vezuje za ovo?", "What emotion is most tied to this?"),
        c("qm03", WordCategory.MOVIES_TV, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li ovo traži punu pažnju ili ide i opušteno?", "Does this demand full focus or work casually?"),
        c("qm04", WordCategory.MOVIES_TV, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo bolje iskusiti u društvu ili sam?", "Is this better experienced with friends or alone?"),
        c("qm05", WordCategory.MOVIES_TV, QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li ovo češće primetiš pre, tokom ili na kraju gledanja?", "Do you notice this before, during, or after watching?"),
        c("qm06", WordCategory.MOVIES_TV, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li je ovo više ozbiljno ili zabavno?", "Is this more serious or entertaining?"),
        c("qm07", WordCategory.MOVIES_TV, QuestionTheme.USES, Difficulty.NORMAL, "Koliko je ovo bitno za dobar utisak o filmu?", "How important is this for a great movie impression?"),
        c("qm08", WordCategory.MOVIES_TV, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta bi publika najviše zamerila kada bi ovo bilo loše?", "What would audiences complain about if this were done poorly?"),
        c("qm09", WordCategory.MOVIES_TV, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovo više pamte mlađe ili starije generacije?", "Do younger or older audiences care about this more?"),
        c("qm10", WordCategory.MOVIES_TV, QuestionTheme.IMAGINATIVE, Difficulty.EASY, "U kom žanru se ovo najčešće javlja?", "Which genre does this show up in the most?"),

        // ---------------- 5. MUSIC (10) ----------------
        c("qmu01", WordCategory.MUSIC, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li ovo više vezuješ za glasno ili za tiho?", "Do you associate this more with loud or quiet?"),
        c("qmu02", WordCategory.MUSIC, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li bi se ovo uklopilo na velikom nastupu?", "Would this fit at a big live performance?"),
        c("qmu03", WordCategory.MUSIC, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovo dolazi više do izražaja uživo ili na snimku?", "Does this shine more live or on a recording?"),
        c("qmu04", WordCategory.MUSIC, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li ovo povezuješ sa vožnjom i putovanjem?", "Do you connect this with driving or traveling?"),
        c("qmu05", WordCategory.MUSIC, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li ovo zvuči više klasično ili moderno?", "Does this feel more classic or modern?"),
        c("qmu06", WordCategory.MUSIC, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo češće podiže raspoloženje ili smiruje?", "Does this more often energize or calm people?"),
        c("qmu07", WordCategory.MUSIC, QuestionTheme.USES, Difficulty.NORMAL, "Koliko vežbe i talenta ovo obično zahteva?", "How much practice and skill does this usually take?"),
        c("qmu08", WordCategory.MUSIC, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko često bi ovo sreo na proslavi ili slavlju?", "How often would you encounter this at a celebration?"),
        c("qmu09", WordCategory.MUSIC, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Da li ovo više pripada sali za koncerte ili ulici?", "Does this belong more in a concert hall or on the street?"),
        c("qmu10", WordCategory.MUSIC, QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Koliko bi se muzika promenila bez ovoga?", "How different would music feel without this?"),

        // ---------------- 6. TECHNOLOGY (10) ----------------
        c("qt01", WordCategory.TECHNOLOGY, QuestionTheme.HABITS, Difficulty.EASY, "Koliko često se na ovo oslanjaš u toku dana?", "How often do you rely on this during the day?"),
        c("qt02", WordCategory.TECHNOLOGY, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Šta prvo primetiš kada ovo ne radi kako treba?", "What do you notice first when this stops working properly?"),
        c("qt03", WordCategory.TECHNOLOGY, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li bi starija generacija lako razumela čemu ovo služi?", "Would older generations easily grasp what this is for?"),
        c("qt04", WordCategory.TECHNOLOGY, QuestionTheme.HYPOTHETICAL, Difficulty.HARD, "Da li bi ovo moglo uskoro da zastari ili zameni nečim novim?", "Could this soon become outdated or replaced?"),
        c("qt05", WordCategory.TECHNOLOGY, QuestionTheme.USES, Difficulty.EASY, "Da li ovo služi više za posao ili za zabavu?", "Is this used more for work or for fun?"),
        c("qt06", WordCategory.TECHNOLOGY, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li ovo možeš da držiš u ruci ili je više nevidljivo?", "Can you hold this in your hand or is it mostly invisible?"),
        c("qt07", WordCategory.TECHNOLOGY, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko brzo bi ti zafalilo da ovo nestane na jedan dan?", "How quickly would you miss this if it vanished for a day?"),
        c("qt08", WordCategory.TECHNOLOGY, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li se ovo češće sreće kod kuće ili na poslu?", "Do you encounter this more at home or at work?"),
        c("qt09", WordCategory.TECHNOLOGY, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Koliko je ovo važno za bezbednost ili privatnost?", "How important is this for safety or privacy?"),
        c("qt10", WordCategory.TECHNOLOGY, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Koliko je ovo bilo nezamislivo pre trideset godina?", "How unimaginable was this thirty years ago?"),

        // ---------------- 7. JOBS_PROFESSIONS (10) ----------------
        c("qj01", WordCategory.JOBS_PROFESSIONS, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo zanimanje stresno na dnevnom nivou?", "How stressful is this job on a daily basis?"),
        c("qj02", WordCategory.JOBS_PROFESSIONS, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li ova osoba obično nosi uniformu ili posebnu odeću?", "Does this person usually wear a uniform or special attire?"),
        c("qj03", WordCategory.JOBS_PROFESSIONS, QuestionTheme.USES, Difficulty.NORMAL, "Da li se u ovom poslu više radi sa ljudima ili sa stvarima?", "Does this job involve more people or things?"),
        c("qj04", WordCategory.JOBS_PROFESSIONS, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi voleo da radiš ovaj posao u noćnoj smeni?", "Would you want to do this job on a night shift?"),
        c("qj05", WordCategory.JOBS_PROFESSIONS, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li se ovaj posao obavlja više unutra ili na terenu?", "Is this job done more indoors or out in the field?"),
        c("qj06", WordCategory.JOBS_PROFESSIONS, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko godina školovanja obično traži ovaj posao?", "How many years of training does this usually take?"),
        c("qj07", WordCategory.JOBS_PROFESSIONS, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li deca često sanjaju da se bave ovim kad porastu?", "Do kids often dream of doing this when they grow up?"),
        c("qj08", WordCategory.JOBS_PROFESSIONS, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koja osobina je najvažnija da bi neko bio dobar u ovome?", "What trait matters most to be great at this job?"),
        c("qj09", WordCategory.JOBS_PROFESSIONS, QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "U kom trenutku života ti je ova osoba najpotrebnija?", "At what moment do people need this person the most?"),
        c("qj10", WordCategory.JOBS_PROFESSIONS, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Da li se ovaj posao češće radi u miru ili pod pritiskom?", "Is this job done more calmly or under pressure?"),

        // ---------------- 8. SCHOOL (10) ----------------
        c("qsc01", WordCategory.SCHOOL, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li učenici ovo obično vole ili jedva čekaju da prođe?", "Do students usually enjoy this or dread it?"),
        c("qsc02", WordCategory.SCHOOL, QuestionTheme.USES, Difficulty.NORMAL, "Da li ovo više traži pamćenje ili praktičan rad?", "Does this demand memorization or hands-on practice?"),
        c("qsc03", WordCategory.SCHOOL, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko ti je ovo korisno i posle završetka škole?", "How useful is this after finishing school?"),
        c("qsc04", WordCategory.SCHOOL, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li ovo češće vezuješ za učionicu ili za učenje kod kuće?", "Do you tie this more to the classroom or studying at home?"),
        c("qsc05", WordCategory.SCHOOL, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li te ovo podseća više na početak ili na kraj školske godine?", "Does this remind you more of the start or end of the school year?"),
        c("qsc06", WordCategory.SCHOOL, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li se oko ovoga često stvara stres pred ocene?", "Does this often cause stress before grading?"),
        c("qsc07", WordCategory.SCHOOL, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li si kao učenik imao lep ili naporan odnos prema ovome?", "As a student, was your experience with this pleasant or tough?"),
        c("qsc08", WordCategory.SCHOOL, QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li ovo srećeš već u osnovnoj školi ili tek kasnije?", "Do you encounter this in primary school or later on?"),
        c("qsc09", WordCategory.SCHOOL, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta bi se desilo kada bi ovo nestalo iz školskog sistema?", "What would change if this disappeared from schools?"),
        c("qsc10", WordCategory.SCHOOL, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Da li je ovo više vezano za brojeve, reči ili prostor?", "Does this relate more to numbers, words, or space?"),

        // ---------------- 9. NATURE (10) ----------------
        c("qn01", WordCategory.NATURE, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Koliko je bezbedno biti u blizini ovoga bez pripreme?", "How safe is it to be near this without preparation?"),
        c("qn02", WordCategory.NATURE, QuestionTheme.EVERYDAY, Difficulty.EASY, "Kakvu garderobu bi obukao za susret sa ovim?", "What kind of clothing fits encountering this?"),
        c("qn03", WordCategory.NATURE, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li te ovo više opušta ili te pomalo plaši?", "Does this relax you more or intimidate you a bit?"),
        c("qn04", WordCategory.NATURE, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Za koje godišnje doba ovo najviše vezuješ?", "Which season do you link this to the most?"),
        c("qn05", WordCategory.NATURE, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li ovo lako vidiš u našem kraju ili moraš daleko da putuješ?", "Can you see this nearby or do you need to travel far?"),
        c("qn06", WordCategory.NATURE, QuestionTheme.HABITS, Difficulty.NORMAL, "Da li ovo traje kratko ili je tu stalno?", "Does this last briefly or is it always there?"),
        c("qn07", WordCategory.NATURE, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li ovo više vezuješ za tišinu ili za jak zvuk?", "Do you tie this more to silence or loud sound?"),
        c("qn08", WordCategory.NATURE, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovo najlepše izgleda danju ili u sumrak?", "Does this look best in broad daylight or at dusk?"),
        c("qn09", WordCategory.NATURE, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta bi prvo uradio da te ovo iznenadi napolju?", "What would you do first if this caught you off guard outside?"),
        c("qn10", WordCategory.NATURE, QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Da li bi ovo stavio na razglednicu ili izbegao?", "Would this belong on a postcard or would you avoid it?"),

        // ---------------- 10. TRAVEL (10) ----------------
        c("qtr01", WordCategory.TRAVEL, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko unapred se obično spremaš za ovo?", "How far in advance do you usually prepare for this?"),
        c("qtr02", WordCategory.TRAVEL, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Šta ljude najviše iznervira u vezi sa ovim na putu?", "What annoys travelers the most about this?"),
        c("qtr03", WordCategory.TRAVEL, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo bolje na putovanju sa porodicom ili društvom?", "Is this better when traveling with family or friends?"),
        c("qtr04", WordCategory.TRAVEL, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li ovo češće doživiš na moru, u gradu ili na planini?", "Does this happen more at the sea, city, or mountains?"),
        c("qtr05", WordCategory.TRAVEL, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li te ovo podseća na početak ili na kraj putovanja?", "Does this remind you of the start or end of a trip?"),
        c("qtr06", WordCategory.TRAVEL, QuestionTheme.USES, Difficulty.NORMAL, "Da li ovo više štedi vreme ili novac, ili stvara uspomene?", "Is this about saving time, money, or making memories?"),
        c("qtr07", WordCategory.TRAVEL, QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li ovo imaš na svakom putovanju ili samo na dalekim?", "Does this happen on every trip or only long ones?"),
        c("qtr08", WordCategory.TRAVEL, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovo više vole avanturisti ili oni koji vole komfor?", "Do adventurers or comfort-seekers prefer this?"),
        c("qtr09", WordCategory.TRAVEL, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta se desi ako ovo krene po zlu dok si u inostranstvu?", "What happens if this goes wrong abroad?"),
        c("qtr10", WordCategory.TRAVEL, QuestionTheme.IMAGINATIVE, Difficulty.EASY, "Da li te ovo asocira na žurbu ili na opuštanje?", "Do you associate this with rushing or relaxing?"),

        // ---------------- 11. CITIES_PLACES (10) ----------------
        c("qcp01", WordCategory.CITIES_PLACES, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Šta bi prvo fotografisao kada dođeš ovde?", "What would you photograph first upon arriving here?"),
        c("qcp02", WordCategory.CITIES_PLACES, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Kolika je ovde gužva tokom vikenda?", "How crowded does it get here on weekends?"),
        c("qcp03", WordCategory.CITIES_PLACES, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li se ovo lakše obilazi peške ili prevozom?", "Is this easier to explore on foot or by transit?"),
        c("qcp04", WordCategory.CITIES_PLACES, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi radije došao ovde danju ili uveče?", "Would you rather visit here during the day or evening?"),
        c("qcp05", WordCategory.CITIES_PLACES, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li ovo više odiše istorijom ili modernim životom?", "Does this feel more historic or modern?"),
        c("qcp06", WordCategory.CITIES_PLACES, QuestionTheme.HYPOTHETICAL, Difficulty.EASY, "Koliko vremena ti je potrebno da ovo lepo obiđeš?", "How long would you need to properly see this?"),
        c("qcp07", WordCategory.CITIES_PLACES, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovde češće dolaze turisti ili lokalci?", "Do tourists or locals show up here more?"),
        c("qcp08", WordCategory.CITIES_PLACES, QuestionTheme.EVERYDAY, Difficulty.EASY, "Kakva atmosfera ovde vlada — mirna ili živahna?", "What vibe fits this place: peaceful or lively?"),
        c("qcp09", WordCategory.CITIES_PLACES, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li je ovo bliže vodi, zelenilu ili velikim zgradama?", "Is this closer to water, greenery, or tall buildings?"),
        c("qcp10", WordCategory.CITIES_PLACES, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Po kom jednom detalju bi odmah prepoznao ovo mesto?", "By which one detail would you recognize this place right away?"),

        // ---------------- 12. HOME_EVERYDAY (10) ----------------
        c("qhe01", WordCategory.HOME_EVERYDAY, QuestionTheme.LOCATIONS, Difficulty.EASY, "U kom delu stana ili kuće bi ovo najčešće bilo?", "Which part of a home does this usually belong in?"),
        c("qhe02", WordCategory.HOME_EVERYDAY, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko često ovo dolazi u kontakt sa vodom ili prljavštinom?", "How often does this deal with water or mess?"),
        c("qhe03", WordCategory.HOME_EVERYDAY, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Koliko bi ti brzo zafalilo da nestane iz kuće?", "How quickly would you miss this if it vanished from home?"),
        c("qhe04", WordCategory.HOME_EVERYDAY, QuestionTheme.HABITS, Difficulty.EASY, "Da li ovo koristiš ujutru, uveče ili kad god zatreba?", "Do you use this in the morning, evening, or anytime?"),
        c("qhe05", WordCategory.HOME_EVERYDAY, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo važnije za udobnost ili za praktičnost?", "Is this more about comfort or practicality?"),
        c("qhe06", WordCategory.HOME_EVERYDAY, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Da li je ovo obično mekano ili tvrdo?", "Is this usually soft or hard?"),
        c("qhe07", WordCategory.HOME_EVERYDAY, QuestionTheme.EVERYDAY, Difficulty.NORMAL, "Koliko je ovo lako zameniti novim ako se pokvari ili istroši?", "How easy is it to replace if it breaks or wears out?"),
        c("qhe08", WordCategory.HOME_EVERYDAY, QuestionTheme.LOCATIONS, Difficulty.NORMAL, "Da li bi ovo gosti odmah primetili kad uđu u stan?", "Would guests notice this right away when visiting?"),
        c("qhe09", WordCategory.HOME_EVERYDAY, QuestionTheme.USES, Difficulty.EASY, "Da li se ovo češće deli sa ukućanima ili svako ima svoje?", "Is this shared by the household or does everyone have their own?"),
        c("qhe10", WordCategory.HOME_EVERYDAY, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Po čemu znaš da je vreme da se ovo sredi ili zameni?", "How do you tell it is time to fix or replace this?"),

        // ---------------- 13. CARS_TRANSPORT (10) ----------------
        c("qct01", WordCategory.CARS_TRANSPORT, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo vezano za duga putovanja u odnosu na gradsku vožnju?", "Is this tied more to long trips or city commuting?"),
        c("qct02", WordCategory.CARS_TRANSPORT, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Koliko je ovo bučno u saobraćaju?", "How loud is this in traffic?"),
        c("qct03", WordCategory.CARS_TRANSPORT, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li je ovde važnija brzina ili sigurnost?", "Is speed or safety more important here?"),
        c("qct04", WordCategory.CARS_TRANSPORT, QuestionTheme.LOCATIONS, Difficulty.EASY, "Da li ovo pripada gradu, auto-putu, vodi ili nebu?", "Does this belong to cities, highways, water, or the sky?"),
        c("qct05", WordCategory.CARS_TRANSPORT, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko često se prosečan čovek susreće sa ovim?", "How often does an average person deal with this?"),
        c("qct06", WordCategory.CARS_TRANSPORT, QuestionTheme.USES, Difficulty.EASY, "Da li ovo pomaže kad je špic ili je tad baš najveći stres?", "Does this help during rush hour or cause the biggest stress?"),
        c("qct07", WordCategory.CARS_TRANSPORT, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Šta najviše ide na živce vozačima ili putnicima u vezi sa ovim?", "What frustrates drivers or passengers most about this?"),
        c("qct08", WordCategory.CARS_TRANSPORT, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li je ovo više za svakodnevnu potrebu ili za luksuz?", "Is this more for daily need or luxury?"),
        c("qct09", WordCategory.CARS_TRANSPORT, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li bi ovo lakše koristio početnik ili iskusan vozač?", "Is this easier for a beginner or an experienced driver?"),
        c("qct10", WordCategory.CARS_TRANSPORT, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kako bi se ovo promenilo po jakoj kiši ili snegu?", "How does this change in heavy rain or snow?"),

        // ---------------- 14. FAMOUS_PEOPLE (10) ----------------
        c("qfp01", WordCategory.FAMOUS_PEOPLE, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Po kojoj osobini je ova ličnost najpoznatija?", "What trait made this figure most famous?"),
        c("qfp02", WordCategory.FAMOUS_PEOPLE, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "O čemu bi pričao sa ovom osobom na kafi?", "What would you talk about with this person over coffee?"),
        c("qfp03", WordCategory.FAMOUS_PEOPLE, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovu ličnost više cene mlađi ili stariji?", "Do younger or older people admire this figure more?"),
        c("qfp04", WordCategory.FAMOUS_PEOPLE, QuestionTheme.LOCATIONS, Difficulty.EASY, "U kom delu sveta je ova osoba najviše ostavila trag?", "In which part of the world did this person leave the biggest mark?"),
        c("qfp05", WordCategory.FAMOUS_PEOPLE, QuestionTheme.EVERYDAY, Difficulty.EASY, "Da li se o ovoj osobi uči u školi ili se češće pominje u kulturi?", "Do you learn about this person in school or pop culture?"),
        c("qfp06", WordCategory.FAMOUS_PEOPLE, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li te ova ličnost više asocira na umetnost, nauku ili moć?", "Do you link this figure more to art, science, or power?"),
        c("qfp07", WordCategory.FAMOUS_PEOPLE, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi se ova osoba lako snašla u današnjem svetu?", "Would this person easily adapt to today's world?"),
        c("qfp08", WordCategory.FAMOUS_PEOPLE, QuestionTheme.HABITS, Difficulty.NORMAL, "Kakav stil života se vezuje za ovu ličnost?", "What kind of lifestyle is tied to this figure?"),
        c("qfp09", WordCategory.FAMOUS_PEOPLE, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li ovu ličnost ljudi više pamte po genijalnosti ili po karakteru?", "Is this figure remembered more for genius or character?"),
        c("qfp10", WordCategory.FAMOUS_PEOPLE, QuestionTheme.IMAGINATIVE, Difficulty.HARD, "Koju današnju aplikaciju ili stvar bi ova osoba odmah zavolela?", "What modern invention would this person love instantly?"),

        // ---------------- 15. BALKAN (10) ----------------
        c("qbk01", WordCategory.BALKAN, QuestionTheme.ASSOCIATIONS, Difficulty.EASY, "Šta bi stranac prvo primetio kod ovoga?", "What would a foreigner notice first about this?"),
        c("qbk02", WordCategory.BALKAN, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko je ovo neizbežno kad se okupi familija ili ekipa?", "How unavoidable is this when family or friends gather?"),
        c("qbk03", WordCategory.BALKAN, QuestionTheme.HYPOTHETICAL, Difficulty.NORMAL, "Da li bi ovo moglo postati hit i daleko van Balkana?", "Could this become a hit far beyond the Balkans?"),
        c("qbk04", WordCategory.BALKAN, QuestionTheme.PREFERENCES, Difficulty.EASY, "Da li je ovo više vezano za tradiciju ili za današnju svakodnevicu?", "Is this tied more to tradition or everyday life today?"),
        c("qbk05", WordCategory.BALKAN, QuestionTheme.ASSOCIATIONS, Difficulty.NORMAL, "Da li je ovo lepše doživeti leti ili zimi?", "Is this nicer to experience in summer or winter?"),
        c("qbk06", WordCategory.BALKAN, QuestionTheme.LOCATIONS, Difficulty.EASY, "U kom delu regiona bi ovo prvo očekivao?", "In which part of the region would you expect this first?"),
        c("qbk07", WordCategory.BALKAN, QuestionTheme.HABITS, Difficulty.NORMAL, "Koliko često se oko ovoga vode rasprave čija je verzija najbolja?", "How often do people argue whose version of this is best?"),
        c("qbk08", WordCategory.BALKAN, QuestionTheme.PREFERENCES, Difficulty.NORMAL, "Da li ovo više vole domaći ljudi ili turisti?", "Do locals or tourists appreciate this more?"),
        c("qbk09", WordCategory.BALKAN, QuestionTheme.EVERYDAY, Difficulty.EASY, "Koliko te ovo podseća na detinjstvo ili porodične priče?", "How much does this remind you of childhood or family stories?"),
        c("qbk10", WordCategory.BALKAN, QuestionTheme.IMAGINATIVE, Difficulty.NORMAL, "Kojim jednim osećajem bi ovo predstavio nekome ko nikad nije bio ovde?", "Which one feeling captures this for someone who has never visited?")
    )

    /**
     * Picks [count] distinct questions strictly tailored to the word's actual [category],
     * [mode], and [difficulty]. For every built-in category, ALL question slots prioritize
     * category-specific prompts so questions always make logical sense for the secret word.
     * Falls back to safe universal prompts only if the category pool is completely exhausted
     * (or for [WordCategory.CUSTOM] where the theme is user-defined).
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
                GameMode.CLASSIC_IMPOSTER -> q.worksForImposter
            }
        }

        val diffMatch: (PromptQuestion) -> Boolean = { q ->
            difficulty == Difficulty.ALL || q.difficulty == difficulty
        }

        val isSpecificCategory = category != WordCategory.MIXED && category != WordCategory.CUSTOM
        val selected = mutableListOf<PromptQuestion>()
        val usedNow = usedQuestionIds.toMutableSet()
        val usedThemes = mutableSetOf<QuestionTheme>()

        fun pickNext(): PromptQuestion {
            val selectedIds = selected.map { it.id }.toSet()

            // 1. Always prefer unused category-specific questions for the actual secret word category
            val unusedCategoryPool = if (isSpecificCategory) {
                modeFiltered.filter { it.category == category && it.id !in usedNow }
            } else emptyList()

            // 2. Once all unused category-specific questions have been played (or for CUSTOM / MIXED),
            //    use unused safe universal questions so questions stay sensible without repeating.
            val unusedUniversalPool = modeFiltered.filter { it.category == null && it.id !in usedNow }

            // 3. Only after every unused matching question is exhausted, reuse category-specific ones
            //    not already shown in the current round.
            val anyCategoryPool = if (isSpecificCategory) {
                modeFiltered.filter { it.category == category && it.id !in selectedIds }
            } else emptyList()

            val primary = when {
                unusedCategoryPool.isNotEmpty() -> unusedCategoryPool
                unusedUniversalPool.isNotEmpty() -> unusedUniversalPool
                anyCategoryPool.isNotEmpty() -> anyCategoryPool
                else -> modeFiltered.filterNot { it.id in selectedIds }.ifEmpty { allQuestions }
            }

            // Prefer diverse themes first, then matching difficulty inside the chosen relevant pool
            val byTheme = primary.filterNot { it.theme in usedThemes }.ifEmpty { primary }
            val byDiff = byTheme.filter(diffMatch).ifEmpty { byTheme }
            return byDiff[random.nextInt(byDiff.size)]
        }

        repeat(safeCount) {
            val chosen = pickNext()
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
            mode = GameMode.CLASSIC_IMPOSTER,
            difficulty = Difficulty.ALL,
            count = 2,
            usedQuestionIds = usedQuestionIds,
            random = random
        )
        return picked[0] to picked[1]
    }
}
