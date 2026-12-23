package com.example.data.words

import com.example.data.model.Difficulty
import com.example.data.model.WordCategory
import com.example.data.model.WordPair

/**
 * Categories 1-5: FOOD_DRINKS, ANIMALS, SPORTS, MOVIES_TV, MUSIC (75 pairs = 150 unique words).
 */
internal val builtInWordPairsPart1: List<WordPair> = listOf(
    // 1. FOOD_DRINKS (15)
    WordPair("fd01", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Coffee", "Tea", "Kafa", "Čaj"),
    WordPair("fd02", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Pizza", "Pasta", "Pica", "Pasta"),
    WordPair("fd03", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Burger", "Sandwich", "Burger", "Sendvič"),
    WordPair("fd04", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Apple", "Pear", "Jabuka", "Kruška"),
    WordPair("fd05", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Chocolate", "Caramel", "Čokolada", "Karamela"),
    WordPair("fd06", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Restaurant", "Cafe", "Restoran", "Kafić"),
    WordPair("fd07", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Pancake", "Waffle", "Palačinka", "Vafl"),
    WordPair("fd08", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Sushi", "Ramen", "Suši", "Ramen"),
    WordPair("fd09", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Honey", "Jam", "Med", "Džem"),
    WordPair("fd10", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Steak", "Ribs", "Odrezak", "Rebarca"),
    WordPair("fd11", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Truffle", "Caviar", "Tartuf", "Kavijar"),
    WordPair("fd12", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Basil", "Oregano", "Bosiljak", "Origano"),
    WordPair("fd13", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Cheddar", "Mozzarella", "Čedar", "Mocarela"),
    WordPair("fd14", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Espresso", "Cappuccino", "Espreso", "Kapućino"),
    WordPair("fd15", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Risotto", "Paella", "Rižoto", "Paelja"),

    // 2. ANIMALS (15)
    WordPair("an01", WordCategory.ANIMALS, Difficulty.EASY, "Dog", "Cat", "Pas", "Mačka"),
    WordPair("an02", WordCategory.ANIMALS, Difficulty.EASY, "Wolf", "Fox", "Vuk", "Lisica"),
    WordPair("an03", WordCategory.ANIMALS, Difficulty.EASY, "Dolphin", "Whale", "Delfin", "Kit"),
    WordPair("an04", WordCategory.ANIMALS, Difficulty.EASY, "Eagle", "Hawk", "Orao", "Jastreb"),
    WordPair("an05", WordCategory.ANIMALS, Difficulty.EASY, "Tiger", "Leopard", "Tigar", "Leopard"),
    WordPair("an06", WordCategory.ANIMALS, Difficulty.NORMAL, "Penguin", "Seal", "Pingvin", "Foka"),
    WordPair("an07", WordCategory.ANIMALS, Difficulty.NORMAL, "Octopus", "Squid", "Hobotnica", "Lignja"),
    WordPair("an08", WordCategory.ANIMALS, Difficulty.NORMAL, "Camel", "Llama", "Kamila", "Lama"),
    WordPair("an09", WordCategory.ANIMALS, Difficulty.NORMAL, "Butterfly", "Moth", "Leptir", "Moljac"),
    WordPair("an10", WordCategory.ANIMALS, Difficulty.NORMAL, "Alligator", "Crocodile", "Aligator", "Krokodil"),
    WordPair("an11", WordCategory.ANIMALS, Difficulty.HARD, "Cheetah", "Panther", "Gepard", "Panter"),
    WordPair("an12", WordCategory.ANIMALS, Difficulty.HARD, "Hedgehog", "Porcupine", "Jež", "Bodljikavo prase"),
    WordPair("an13", WordCategory.ANIMALS, Difficulty.HARD, "Chameleon", "Iguana", "Kameleon", "Iguana"),
    WordPair("an14", WordCategory.ANIMALS, Difficulty.HARD, "Raven", "Crow", "Gavran", "Vrana"),
    WordPair("an15", WordCategory.ANIMALS, Difficulty.HARD, "Bison", "Buffalo", "Bizon", "Bivo"),

    // 3. SPORTS (15)
    WordPair("sp01", WordCategory.SPORTS, Difficulty.EASY, "Football", "Basketball", "Fudbal", "Košarka"),
    WordPair("sp02", WordCategory.SPORTS, Difficulty.EASY, "Tennis", "Badminton", "Tenis", "Badminton"),
    WordPair("sp03", WordCategory.SPORTS, Difficulty.EASY, "Boxing", "Wrestling", "Boks", "Rvanje"),
    WordPair("sp04", WordCategory.SPORTS, Difficulty.EASY, "Skiing", "Snowboard", "Skijanje", "Snoubord"),
    WordPair("sp05", WordCategory.SPORTS, Difficulty.EASY, "Swimming", "Diving", "Plivanje", "Skokovi u vodu"),
    WordPair("sp06", WordCategory.SPORTS, Difficulty.NORMAL, "Marathon", "Sprint", "Maraton", "Sprint"),
    WordPair("sp07", WordCategory.SPORTS, Difficulty.NORMAL, "Referee", "Coach", "Arbitar", "Trener"),
    WordPair("sp08", WordCategory.SPORTS, Difficulty.NORMAL, "Trophy", "Medal", "Trofej", "Medalja"),
    WordPair("sp09", WordCategory.SPORTS, Difficulty.NORMAL, "Stadium", "Arena", "Stadion", "Arena"),
    WordPair("sp10", WordCategory.SPORTS, Difficulty.NORMAL, "Volleyball", "Handball", "Odbojka", "Rukomet"),
    WordPair("sp11", WordCategory.SPORTS, Difficulty.HARD, "Fencing", "Archery", "Mačevanje", "Streličarstvo"),
    WordPair("sp12", WordCategory.SPORTS, Difficulty.HARD, "Penalty", "Offside", "Penal", "Ofsajd"),
    WordPair("sp13", WordCategory.SPORTS, Difficulty.HARD, "Triathlon", "Decathlon", "Triatlon", "Desetoboj"),
    WordPair("sp14", WordCategory.SPORTS, Difficulty.HARD, "Rowing", "Kayaking", "Veslanje", "Kajak"),
    WordPair("sp15", WordCategory.SPORTS, Difficulty.HARD, "Chess", "Poker", "Šah", "Poker"),

    // 4. MOVIES_TV (15)
    WordPair("mv01", WordCategory.MOVIES_TV, Difficulty.EASY, "Cinema", "Theater", "Bioskop", "Pozorište"),
    WordPair("mv02", WordCategory.MOVIES_TV, Difficulty.EASY, "Actor", "Director", "Glumac", "Reditelj"),
    WordPair("mv03", WordCategory.MOVIES_TV, Difficulty.EASY, "Comedy", "Sitcom", "Komedija", "Sitkom"),
    WordPair("mv04", WordCategory.MOVIES_TV, Difficulty.EASY, "Thriller", "Horror", "Triler", "Horor"),
    WordPair("mv05", WordCategory.MOVIES_TV, Difficulty.EASY, "Popcorn", "Nachos", "Kokice", "Naćosi"),
    WordPair("mv06", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Sequel", "Prequel", "Nastavak", "Prednastavak"),
    WordPair("mv07", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Trailer", "Teaser", "Trejler", "Tizer"),
    WordPair("mv08", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Oscar", "Emmy", "Oskar", "Emi"),
    WordPair("mv09", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Documentary", "Biography", "Dokumentarac", "Biografija"),
    WordPair("mv10", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Subtitles", "Dubbing", "Titlovi", "Sinhronizacija"),
    WordPair("mv11", WordCategory.MOVIES_TV, Difficulty.HARD, "Cliffhanger", "Plot Twist", "Napeti kraj", "Preokret"),
    WordPair("mv12", WordCategory.MOVIES_TV, Difficulty.HARD, "Stuntman", "Extra", "Kaskader", "Statista"),
    WordPair("mv13", WordCategory.MOVIES_TV, Difficulty.HARD, "Soundtrack", "Score", "Muzika iz filma", "Filmska partitura"),
    WordPair("mv14", WordCategory.MOVIES_TV, Difficulty.HARD, "Screenplay", "Storyboard", "Scenario", "Storibord"),
    WordPair("mv15", WordCategory.MOVIES_TV, Difficulty.HARD, "Monologue", "Dialogue", "Monolog", "Dijalog"),

    // 5. MUSIC (15)
    WordPair("mu01", WordCategory.MUSIC, Difficulty.EASY, "Guitar", "Piano", "Gitara", "Klavir"),
    WordPair("mu02", WordCategory.MUSIC, Difficulty.EASY, "Violin", "Cello", "Violina", "Violončelo"),
    WordPair("mu03", WordCategory.MUSIC, Difficulty.EASY, "Drums", "Tambourine", "Bubnjevi", "Daire"),
    WordPair("mu04", WordCategory.MUSIC, Difficulty.EASY, "Concert", "Festival", "Koncert", "Festival"),
    WordPair("mu05", WordCategory.MUSIC, Difficulty.EASY, "Singer", "Composer", "Pevač", "Kompozitor"),
    WordPair("mu06", WordCategory.MUSIC, Difficulty.NORMAL, "Saxophone", "Trumpet", "Saksofon", "Truba"),
    WordPair("mu07", WordCategory.MUSIC, Difficulty.NORMAL, "Rock", "Jazz", "Rok", "Džez"),
    WordPair("mu08", WordCategory.MUSIC, Difficulty.NORMAL, "Vinyl", "Cassette", "Vinil ploča", "Kaseta"),
    WordPair("mu09", WordCategory.MUSIC, Difficulty.NORMAL, "Choir", "Orchestra", "Hor", "Orkestar"),
    WordPair("mu10", WordCategory.MUSIC, Difficulty.NORMAL, "Microphone", "Amplifier", "Mikrofon", "Pojačalo"),
    WordPair("mu11", WordCategory.MUSIC, Difficulty.HARD, "Harmony", "Melody", "Harmonija", "Melodija"),
    WordPair("mu12", WordCategory.MUSIC, Difficulty.HARD, "Acoustic", "Electric", "Akustično", "Električno"),
    WordPair("mu13", WordCategory.MUSIC, Difficulty.HARD, "Metronome", "Tempo", "Metronom", "Tempo"),
    WordPair("mu14", WordCategory.MUSIC, Difficulty.HARD, "Encore", "Overture", "Bis", "Uvertira"),
    WordPair("mu15", WordCategory.MUSIC, Difficulty.HARD, "Accordion", "Harmonica", "Harmonika", "Usna harmonika")
)
