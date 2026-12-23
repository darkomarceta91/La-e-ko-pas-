package com.example.data.words

import com.example.data.model.Difficulty
import com.example.data.model.WordCategory
import com.example.data.model.WordPair

/**
 * Categories 11-15: CITIES_PLACES, HOME_EVERYDAY, CARS_TRANSPORT, FAMOUS_PEOPLE, BALKAN (75 pairs = 150 unique words).
 */
internal val builtInWordPairsPart3: List<WordPair> = listOf(
    // 11. CITIES_PLACES (15)
    WordPair("cp01", WordCategory.CITIES_PLACES, Difficulty.EASY, "Paris", "Rome", "Pariz", "Rim"),
    WordPair("cp02", WordCategory.CITIES_PLACES, Difficulty.EASY, "London", "Dublin", "London", "Dablin"),
    WordPair("cp03", WordCategory.CITIES_PLACES, Difficulty.EASY, "Hospital", "Pharmacy", "Bolnica", "Apoteka"),
    WordPair("cp04", WordCategory.CITIES_PLACES, Difficulty.EASY, "Tokyo", "Seoul", "Tokio", "Seul"),
    WordPair("cp05", WordCategory.CITIES_PLACES, Difficulty.EASY, "New York", "Chicago", "Njujork", "Čikago"),
    WordPair("cp06", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Vienna", "Prague", "Beč", "Prag"),
    WordPair("cp07", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Venice", "Florence", "Venecija", "Firenca"),
    WordPair("cp08", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Lisbon", "Madrid", "Lisabon", "Madrid"),
    WordPair("cp09", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Park", "Square", "Park", "Gradski trg"),
    WordPair("cp10", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Market", "Mall", "Pijaca", "Tržni centar"),
    WordPair("cp11", WordCategory.CITIES_PLACES, Difficulty.HARD, "Monaco", "Andorra", "Monako", "Andora"),
    WordPair("cp12", WordCategory.CITIES_PLACES, Difficulty.HARD, "Zurich", "Geneva", "Cirih", "Ženeva"),
    WordPair("cp13", WordCategory.CITIES_PLACES, Difficulty.HARD, "Kyoto", "Osaka", "Kjoto", "Osaka"),
    WordPair("cp14", WordCategory.CITIES_PLACES, Difficulty.HARD, "Cathedral", "Monastery", "Katedrala", "Manastir"),
    WordPair("cp15", WordCategory.CITIES_PLACES, Difficulty.HARD, "Boulevard", "Alley", "Bulevar", "Uličica"),

    // 12. HOME_EVERYDAY (15)
    WordPair("he01", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Shower", "Bath", "Tuš", "Kada"),
    WordPair("he02", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Sofa", "Armchair", "Trosed", "Fotelja"),
    WordPair("he03", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Pillow", "Blanket", "Jastuk", "Ćebe"),
    WordPair("he04", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Mirror", "Window", "Ogledalo", "Prozor"),
    WordPair("he05", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Umbrella", "Raincoat", "Kišobran", "Kabanica"),
    WordPair("he06", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Wallet", "Purse", "Novčanik", "Tašna"),
    WordPair("he07", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Balcony", "Terrace", "Balkon", "Terasa"),
    WordPair("he08", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Candle", "Lamp", "Sveća", "Lampa"),
    WordPair("he09", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Key", "Padlock", "Ključ", "Katanac"),
    WordPair("he10", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Scissors", "Knife", "Makaze", "Nož"),
    WordPair("he11", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Curtain", "Blinds", "Zavesa", "Roletna"),
    WordPair("he12", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Napkin", "Towel", "Salveta", "Peškir"),
    WordPair("he13", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Attic", "Basement", "Tavan", "Podrum"),
    WordPair("he14", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Hourglass", "Sundial", "Peščani sat", "Sunčani sat"),
    WordPair("he15", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Porcelain", "Crystal", "Porcelan", "Kristal"),

    // 13. CARS_TRANSPORT (15)
    WordPair("ct01", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Car", "Bicycle", "Automobil", "Bicikl"),
    WordPair("ct02", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Airplane", "Helicopter", "Avion", "Helikopter"),
    WordPair("ct03", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Bus", "Tram", "Autobus", "Tramvaj"),
    WordPair("ct04", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Train", "Subway", "Voz", "Metro"),
    WordPair("ct05", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Motorcycle", "Scooter", "Motocikl", "Skuter"),
    WordPair("ct06", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Taxi", "Limousine", "Taksi", "Limuzina"),
    WordPair("ct07", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Truck", "Van", "Kamion", "Kombi"),
    WordPair("ct08", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Yacht", "Sailboat", "Jahta", "Jedrilica"),
    WordPair("ct09", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Highway", "Bridge", "Autoput", "Most"),
    WordPair("ct10", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Elevator", "Escalator", "Lift", "Pokretne stepenice"),
    WordPair("ct11", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Clutch", "Brake", "Kvačilo", "Kočnica"),
    WordPair("ct12", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Convertible", "Sedan", "Kabriolet", "Limuzina sport"),
    WordPair("ct13", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Dashboard", "Steering Wheel", "Instrument tabla", "Volan"),
    WordPair("ct14", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Roundabout", "Crossroad", "Kružni tok", "Raskrsnica"),
    WordPair("ct15", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Fuel", "Hybrid", "Gorivo", "Hibrid"),

    // 14. FAMOUS_PEOPLE (15)
    WordPair("fp01", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Einstein", "Newton", "Ajnštajn", "Njutn"),
    WordPair("fp02", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Mozart", "Beethoven", "Mocart", "Betoven"),
    WordPair("fp03", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Picasso", "Van Gogh", "Pikaso", "Van Gog"),
    WordPair("fp04", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Tesla", "Edison", "Tesla", "Edison"),
    WordPair("fp05", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Shakespeare", "Tolstoy", "Šekspir", "Tolstoj"),
    WordPair("fp06", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Cleopatra", "Nefertiti", "Kleopatra", "Nefertiti"),
    WordPair("fp07", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Da Vinci", "Michelangelo", "Da Vinči", "Mikelanđelo"),
    WordPair("fp08", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Napoleon", "Caesar", "Napoleon", "Cezar"),
    WordPair("fp09", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Elvis", "Sinatra", "Elvis", "Sinatra"),
    WordPair("fp10", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Chaplin", "Hitchcock", "Čaplin", "Hičkok"),
    WordPair("fp11", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Plato", "Aristotle", "Platon", "Aristotel"),
    WordPair("fp12", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Vivaldi", "Chopin", "Vivaldi", "Šopen"),
    WordPair("fp13", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Curie", "Pasteur", "Kiri", "Paster"),
    WordPair("fp14", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Dali", "Monet", "Dali", "Mone"),
    WordPair("fp15", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Marco Polo", "Magellan", "Marko Polo", "Magelan"),

    // 15. BALKAN (15)
    WordPair("bk01", WordCategory.BALKAN, Difficulty.EASY, "Belgrade", "Novi Sad", "Beograd", "Novi Sad"),
    WordPair("bk02", WordCategory.BALKAN, Difficulty.EASY, "Zagreb", "Sarajevo", "Zagreb", "Sarajevo"),
    WordPair("bk03", WordCategory.BALKAN, Difficulty.EASY, "Burek", "Gibanica", "Burek", "Gibanica"),
    WordPair("bk04", WordCategory.BALKAN, Difficulty.EASY, "Cevapi", "Pljeskavica", "Ćevapi", "Pljeskavica"),
    WordPair("bk05", WordCategory.BALKAN, Difficulty.EASY, "Ajvar", "Kajmak", "Ajvar", "Kajmak"),
    WordPair("bk06", WordCategory.BALKAN, Difficulty.NORMAL, "Sarma", "Stuffed Pepper", "Sarma", "Punjena paprika"),
    WordPair("bk07", WordCategory.BALKAN, Difficulty.NORMAL, "Rakija", "Pelinkovac", "Rakija", "Pelinkovac"),
    WordPair("bk08", WordCategory.BALKAN, Difficulty.NORMAL, "Kolo", "Tamburica", "Kolo", "Tamburica"),
    WordPair("bk09", WordCategory.BALKAN, Difficulty.NORMAL, "Kopaonik", "Zlatibor", "Kopaonik", "Zlatibor"),
    WordPair("bk10", WordCategory.BALKAN, Difficulty.NORMAL, "Danube", "Sava", "Dunav", "Sava"),
    WordPair("bk11", WordCategory.BALKAN, Difficulty.HARD, "Kalemegdan", "Petrovaradin", "Kalemegdan", "Petrovaradin"),
    WordPair("bk12", WordCategory.BALKAN, Difficulty.HARD, "Baklava", "Tulumba", "Baklava", "Tulumba"),
    WordPair("bk13", WordCategory.BALKAN, Difficulty.HARD, "Dubrovnik", "Kotor", "Dubrovnik", "Kotor"),
    WordPair("bk14", WordCategory.BALKAN, Difficulty.HARD, "Skadarlija", "Bascarsija", "Skadarlija", "Baščaršija"),
    WordPair("bk15", WordCategory.BALKAN, Difficulty.HARD, "Slava", "Bozic", "Slava", "Božić")
)
