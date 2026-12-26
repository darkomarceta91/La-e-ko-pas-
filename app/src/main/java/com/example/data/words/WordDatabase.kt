package com.example.data.words

import com.example.data.CustomWordCategory
import com.example.data.CustomWordPairItem
import com.example.data.Difficulty
import com.example.data.WordCategory
import com.example.data.WordPair
import kotlin.random.Random

object WordDatabase {
    private fun wp(
        id: String,
        category: WordCategory,
        difficulty: Difficulty,
        civilianEn: String,
        altEn: String,
        civilianSr: String,
        altSr: String,
    ) = WordPair(
        id = id,
        category = category,
        difficulty = difficulty,
        civilianEn = civilianEn,
        altEn = altEn,
        civilianSr = civilianSr,
        altSr = altSr,
    )

    val builtInPairs: List<WordPair> = listOf(
        // 1. FOOD_DRINKS (15)
        wp("fd01", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Coffee", "Tea", "Kafa", "Čaj"),
        wp("fd02", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Pizza", "Pasta", "Pica", "Pasta"),
        wp("fd03", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Burger", "Sandwich", "Burger", "Sendvič"),
        wp("fd04", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Apple", "Pear", "Jabuka", "Kruška"),
        wp("fd05", WordCategory.FOOD_DRINKS, Difficulty.EASY, "Chocolate", "Caramel", "Čokolada", "Karamela"),
        wp("fd06", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Restaurant", "Cafe", "Restoran", "Kafić"),
        wp("fd07", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Pancake", "Waffle", "Palačinka", "Vafl"),
        wp("fd08", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Sushi", "Ramen", "Suši", "Ramen"),
        wp("fd09", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Honey", "Jam", "Med", "Džem"),
        wp("fd10", WordCategory.FOOD_DRINKS, Difficulty.NORMAL, "Steak", "Ribs", "Odrezak", "Rebarca"),
        wp("fd11", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Truffle", "Caviar", "Tartuf", "Kavijar"),
        wp("fd12", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Basil", "Oregano", "Bosiljak", "Origano"),
        wp("fd13", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Cheddar", "Mozzarella", "Čedar", "Mocarela"),
        wp("fd14", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Espresso", "Cappuccino", "Espreso", "Kapućino"),
        wp("fd15", WordCategory.FOOD_DRINKS, Difficulty.HARD, "Risotto", "Paella", "Rižoto", "Paelja"),

        // 2. ANIMALS (15)
        wp("an01", WordCategory.ANIMALS, Difficulty.EASY, "Dog", "Cat", "Pas", "Mačka"),
        wp("an02", WordCategory.ANIMALS, Difficulty.EASY, "Wolf", "Fox", "Vuk", "Lisica"),
        wp("an03", WordCategory.ANIMALS, Difficulty.EASY, "Dolphin", "Whale", "Delfin", "Kit"),
        wp("an04", WordCategory.ANIMALS, Difficulty.EASY, "Eagle", "Hawk", "Orao", "Jastreb"),
        wp("an05", WordCategory.ANIMALS, Difficulty.EASY, "Tiger", "Leopard", "Tigar", "Leopard"),
        wp("an06", WordCategory.ANIMALS, Difficulty.NORMAL, "Penguin", "Seal", "Pingvin", "Foka"),
        wp("an07", WordCategory.ANIMALS, Difficulty.NORMAL, "Octopus", "Squid", "Hobotnica", "Lignja"),
        wp("an08", WordCategory.ANIMALS, Difficulty.NORMAL, "Camel", "Llama", "Kamila", "Lama"),
        wp("an09", WordCategory.ANIMALS, Difficulty.NORMAL, "Butterfly", "Moth", "Leptir", "Moljac"),
        wp("an10", WordCategory.ANIMALS, Difficulty.NORMAL, "Alligator", "Crocodile", "Aligator", "Krokodil"),
        wp("an11", WordCategory.ANIMALS, Difficulty.HARD, "Cheetah", "Panther", "Gepard", "Panter"),
        wp("an12", WordCategory.ANIMALS, Difficulty.HARD, "Hedgehog", "Porcupine", "Jež", "Bodljikavo prase"),
        wp("an13", WordCategory.ANIMALS, Difficulty.HARD, "Chameleon", "Iguana", "Kameleon", "Iguana"),
        wp("an14", WordCategory.ANIMALS, Difficulty.HARD, "Raven", "Crow", "Gavran", "Vrana"),
        wp("an15", WordCategory.ANIMALS, Difficulty.HARD, "Bison", "Buffalo", "Bizon", "Bivo"),

        // 3. SPORTS (15)
        wp("sp01", WordCategory.SPORTS, Difficulty.EASY, "Football", "Basketball", "Fudbal", "Košarka"),
        wp("sp02", WordCategory.SPORTS, Difficulty.EASY, "Tennis", "Badminton", "Tenis", "Badminton"),
        wp("sp03", WordCategory.SPORTS, Difficulty.EASY, "Boxing", "Wrestling", "Boks", "Rvanje"),
        wp("sp04", WordCategory.SPORTS, Difficulty.EASY, "Skiing", "Snowboard", "Skijanje", "Snoubord"),
        wp("sp05", WordCategory.SPORTS, Difficulty.EASY, "Swimming", "Diving", "Plivanje", "Skokovi u vodu"),
        wp("sp06", WordCategory.SPORTS, Difficulty.NORMAL, "Marathon", "Sprint", "Maraton", "Sprint"),
        wp("sp07", WordCategory.SPORTS, Difficulty.NORMAL, "Referee", "Coach", "Arbitar", "Trener"),
        wp("sp08", WordCategory.SPORTS, Difficulty.NORMAL, "Trophy", "Medal", "Trofej", "Medalja"),
        wp("sp09", WordCategory.SPORTS, Difficulty.NORMAL, "Stadium", "Arena", "Stadion", "Arena"),
        wp("sp10", WordCategory.SPORTS, Difficulty.NORMAL, "Volleyball", "Handball", "Odbojka", "Rukomet"),
        wp("sp11", WordCategory.SPORTS, Difficulty.HARD, "Fencing", "Archery", "Mačevanje", "Streličarstvo"),
        wp("sp12", WordCategory.SPORTS, Difficulty.HARD, "Penalty", "Offside", "Penal", "Ofsajd"),
        wp("sp13", WordCategory.SPORTS, Difficulty.HARD, "Triathlon", "Decathlon", "Triatlon", "Desetoboj"),
        wp("sp14", WordCategory.SPORTS, Difficulty.HARD, "Rowing", "Kayaking", "Veslanje", "Kajak"),
        wp("sp15", WordCategory.SPORTS, Difficulty.HARD, "Chess", "Poker", "Šah", "Poker"),

        // 4. MOVIES_TV (15)
        wp("mv01", WordCategory.MOVIES_TV, Difficulty.EASY, "Cinema", "Theater", "Bioskop", "Pozorište"),
        wp("mv02", WordCategory.MOVIES_TV, Difficulty.EASY, "Actor", "Director", "Glumac", "Reditelj"),
        wp("mv03", WordCategory.MOVIES_TV, Difficulty.EASY, "Comedy", "Sitcom", "Komedija", "Sitkom"),
        wp("mv04", WordCategory.MOVIES_TV, Difficulty.EASY, "Thriller", "Horror", "Triler", "Horor"),
        wp("mv05", WordCategory.MOVIES_TV, Difficulty.EASY, "Popcorn", "Nachos", "Kokice", "Naćosi"),
        wp("mv06", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Sequel", "Prequel", "Nastavak", "Prednastavak"),
        wp("mv07", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Trailer", "Teaser", "Trejler", "Tizer"),
        wp("mv08", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Oscar", "Emmy", "Oskar", "Emi"),
        wp("mv09", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Documentary", "Biography", "Dokumentarac", "Biografija"),
        wp("mv10", WordCategory.MOVIES_TV, Difficulty.NORMAL, "Subtitles", "Dubbing", "Titlovi", "Sinhronizacija"),
        wp("mv11", WordCategory.MOVIES_TV, Difficulty.HARD, "Cliffhanger", "Plot Twist", "Napeti kraj", "Preokret"),
        wp("mv12", WordCategory.MOVIES_TV, Difficulty.HARD, "Stuntman", "Extra", "Kaskader", "Statista"),
        wp("mv13", WordCategory.MOVIES_TV, Difficulty.HARD, "Soundtrack", "Score", "Muzika iz filma", "Filmska partitura"),
        wp("mv14", WordCategory.MOVIES_TV, Difficulty.HARD, "Screenplay", "Storyboard", "Scenario", "Storibord"),
        wp("mv15", WordCategory.MOVIES_TV, Difficulty.HARD, "Monologue", "Dialogue", "Monolog", "Dijalog"),

        // 5. MUSIC (15)
        wp("mu01", WordCategory.MUSIC, Difficulty.EASY, "Guitar", "Piano", "Gitara", "Klavir"),
        wp("mu02", WordCategory.MUSIC, Difficulty.EASY, "Violin", "Cello", "Violina", "Violončelo"),
        wp("mu03", WordCategory.MUSIC, Difficulty.EASY, "Drums", "Tambourine", "Bubnjevi", "Daire"),
        wp("mu04", WordCategory.MUSIC, Difficulty.EASY, "Concert", "Festival", "Koncert", "Festival"),
        wp("mu05", WordCategory.MUSIC, Difficulty.EASY, "Singer", "Composer", "Pevač", "Kompozitor"),
        wp("mu06", WordCategory.MUSIC, Difficulty.NORMAL, "Saxophone", "Trumpet", "Saksofon", "Truba"),
        wp("mu07", WordCategory.MUSIC, Difficulty.NORMAL, "Rock", "Jazz", "Rok", "Džez"),
        wp("mu08", WordCategory.MUSIC, Difficulty.NORMAL, "Vinyl", "Cassette", "Vinil ploča", "Kaseta"),
        wp("mu09", WordCategory.MUSIC, Difficulty.NORMAL, "Choir", "Orchestra", "Hor", "Orkestar"),
        wp("mu10", WordCategory.MUSIC, Difficulty.NORMAL, "Microphone", "Amplifier", "Mikrofon", "Pojačalo"),
        wp("mu11", WordCategory.MUSIC, Difficulty.HARD, "Harmony", "Melody", "Harmonija", "Melodija"),
        wp("mu12", WordCategory.MUSIC, Difficulty.HARD, "Acoustic", "Electric", "Akustično", "Električno"),
        wp("mu13", WordCategory.MUSIC, Difficulty.HARD, "Metronome", "Tempo", "Metronom", "Tempo"),
        wp("mu14", WordCategory.MUSIC, Difficulty.HARD, "Encore", "Overture", "Bis", "Uvertira"),
        wp("mu15", WordCategory.MUSIC, Difficulty.HARD, "Accordion", "Harmonica", "Harmonika", "Usna harmonika"),

        // 6. TECHNOLOGY (15)
        wp("tc01", WordCategory.TECHNOLOGY, Difficulty.EASY, "Smartphone", "Tablet", "Telefon", "Tablet"),
        wp("tc02", WordCategory.TECHNOLOGY, Difficulty.EASY, "Keyboard", "Mouse", "Tastatura", "Miš"),
        wp("tc03", WordCategory.TECHNOLOGY, Difficulty.EASY, "Headphones", "Speaker", "Slušalice", "Zvučnik"),
        wp("tc04", WordCategory.TECHNOLOGY, Difficulty.EASY, "Battery", "Charger", "Baterija", "Punjač"),
        wp("tc05", WordCategory.TECHNOLOGY, Difficulty.EASY, "Password", "Fingerprint", "Lozinka", "Otisak prsta"),
        wp("tc06", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Bluetooth", "Wi-Fi", "Blutut", "Vaj-faj"),
        wp("tc07", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Browser", "Search Engine", "Pregledač", "Pretraživač"),
        wp("tc08", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Satellite", "Radar", "Satelit", "Radar"),
        wp("tc09", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Drone", "Robot", "Dron", "Robot"),
        wp("tc10", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Podcast", "Audiobook", "Podkast", "Audio knjiga"),
        wp("tc11", WordCategory.TECHNOLOGY, Difficulty.HARD, "Firewall", "Antivirus", "Fajervol", "Antivirus"),
        wp("tc12", WordCategory.TECHNOLOGY, Difficulty.HARD, "Algorithm", "Database", "Algoritam", "Baza podataka"),
        wp("tc13", WordCategory.TECHNOLOGY, Difficulty.HARD, "Encryption", "Backup", "Šifrovanje", "Rezervna kopija"),
        wp("tc14", WordCategory.TECHNOLOGY, Difficulty.HARD, "Microchip", "Circuit", "Mikročip", "Električno kolo"),
        wp("tc15", WordCategory.TECHNOLOGY, Difficulty.HARD, "Server", "Router", "Server", "Ruter"),

        // 7. JOBS_PROFESSIONS (15)
        wp("jb01", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Doctor", "Nurse", "Lekar", "Medicinska sestra"),
        wp("jb02", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Policeman", "Firefighter", "Policajac", "Vatrogasac"),
        wp("jb03", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Chef", "Baker", "Kuvar", "Pekar"),
        wp("jb04", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Pilot", "Captain", "Pilot", "Kapetan"),
        wp("jb05", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Lawyer", "Judge", "Advokat", "Sudija"),
        wp("jb06", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Architect", "Engineer", "Arhitekta", "Inženjer"),
        wp("jb07", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Detective", "Journalist", "Detektiv", "Novinar"),
        wp("jb08", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Dentist", "Surgeon", "Zubar", "Hirurg"),
        wp("jb09", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Pharmacist", "Chemist", "Farmaceut", "Hemičar"),
        wp("jb10", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Carpenter", "Plumber", "Stolar", "Vodoinstalater"),
        wp("jb11", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Diplomat", "Ambassador", "Diplomata", "Ambasador"),
        wp("jb12", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Sommelier", "Barista", "Somelijer", "Barista"),
        wp("jb13", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Curator", "Archivist", "Kustos", "Arhivar"),
        wp("jb14", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Astronomer", "Physicist", "Astronom", "Fizičar"),
        wp("jb15", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Translator", "Interpreter", "Prevodilac", "Tumač"),

        // 8. SCHOOL (15)
        wp("sc01", WordCategory.SCHOOL, Difficulty.EASY, "School", "Library", "Škola", "Biblioteka"),
        wp("sc02", WordCategory.SCHOOL, Difficulty.EASY, "Notebook", "Textbook", "Sveska", "Udžbenik"),
        wp("sc03", WordCategory.SCHOOL, Difficulty.EASY, "Pencil", "Pen", "Olovka", "Hemijska"),
        wp("sc04", WordCategory.SCHOOL, Difficulty.EASY, "Blackboard", "Chalk", "Tabla", "Kreda"),
        wp("sc05", WordCategory.SCHOOL, Difficulty.EASY, "Teacher", "Student", "Učitelj", "Učenik"),
        wp("sc06", WordCategory.SCHOOL, Difficulty.NORMAL, "Exam", "Homework", "Ispit", "Domaći zadatak"),
        wp("sc07", WordCategory.SCHOOL, Difficulty.NORMAL, "History", "Geography", "Istorija", "Geografija"),
        wp("sc08", WordCategory.SCHOOL, Difficulty.NORMAL, "Physics", "Biology", "Fizika", "Biologija"),
        wp("sc09", WordCategory.SCHOOL, Difficulty.NORMAL, "Ruler", "Eraser", "Lenjir", "Gumica"),
        wp("sc10", WordCategory.SCHOOL, Difficulty.NORMAL, "Dictionary", "Encyclopedia", "Rečnik", "Enciklopedija"),
        wp("sc11", WordCategory.SCHOOL, Difficulty.HARD, "Thesis", "Seminar", "Teza", "Seminar"),
        wp("sc12", WordCategory.SCHOOL, Difficulty.HARD, "Scholarship", "Diploma", "Stipendija", "Diploma"),
        wp("sc13", WordCategory.SCHOOL, Difficulty.HARD, "Laboratory", "Auditorium", "Laboratorija", "Amfiteatar"),
        wp("sc14", WordCategory.SCHOOL, Difficulty.HARD, "Curriculum", "Timetable", "Nastavni plan", "Raspored časova"),
        wp("sc15", WordCategory.SCHOOL, Difficulty.HARD, "Algebra", "Geometry", "Algebra", "Geometrija"),

        // 9. NATURE (15)
        wp("nt01", WordCategory.NATURE, Difficulty.EASY, "Sea", "Lake", "More", "Jezero"),
        wp("nt02", WordCategory.NATURE, Difficulty.EASY, "Mountain", "Hill", "Planina", "Brdo"),
        wp("nt03", WordCategory.NATURE, Difficulty.EASY, "Forest", "Jungle", "Šuma", "Džungla"),
        wp("nt04", WordCategory.NATURE, Difficulty.EASY, "Rain", "Snow", "Kiša", "Sneg"),
        wp("nt05", WordCategory.NATURE, Difficulty.EASY, "Sunrise", "Sunset", "Izlazak sunca", "Zalazak sunca"),
        wp("nt06", WordCategory.NATURE, Difficulty.NORMAL, "Volcano", "Geyser", "Vulkan", "Gejzir"),
        wp("nt07", WordCategory.NATURE, Difficulty.NORMAL, "Desert", "Savanna", "Pustinja", "Savana"),
        wp("nt08", WordCategory.NATURE, Difficulty.NORMAL, "Glacier", "Iceberg", "Glečer", "Santa leda"),
        wp("nt09", WordCategory.NATURE, Difficulty.NORMAL, "Thunder", "Lightning", "Grmljavina", "Munja"),
        wp("nt10", WordCategory.NATURE, Difficulty.NORMAL, "Canyon", "Cave", "Kanjon", "Pećina"),
        wp("nt11", WordCategory.NATURE, Difficulty.HARD, "Tundra", "Steppe", "Tundra", "Stepa"),
        wp("nt12", WordCategory.NATURE, Difficulty.HARD, "Eclipse", "Comet", "Pomračenje", "Kometa"),
        wp("nt13", WordCategory.NATURE, Difficulty.HARD, "Coral", "Reef", "Koral", "Greben"),
        wp("nt14", WordCategory.NATURE, Difficulty.HARD, "Mist", "Fog", "Izmaglica", "Magla"),
        wp("nt15", WordCategory.NATURE, Difficulty.HARD, "Monsoon", "Hurricane", "Monsun", "Uragan"),

        // 10. TRAVEL (15)
        wp("tr01", WordCategory.TRAVEL, Difficulty.EASY, "Beach", "Swimming Pool", "Plaža", "Bazen"),
        wp("tr02", WordCategory.TRAVEL, Difficulty.EASY, "Hotel", "Hostel", "Hotel", "Hostel"),
        wp("tr03", WordCategory.TRAVEL, Difficulty.EASY, "Passport", "Visa", "Pasoš", "Viza"),
        wp("tr04", WordCategory.TRAVEL, Difficulty.EASY, "Suitcase", "Backpack", "Kofer", "Ranac"),
        wp("tr05", WordCategory.TRAVEL, Difficulty.EASY, "Airport", "Station", "Aerodrom", "Stanica"),
        wp("tr06", WordCategory.TRAVEL, Difficulty.NORMAL, "Cruise", "Ferry", "Krstarenje", "Trajekt"),
        wp("tr07", WordCategory.TRAVEL, Difficulty.NORMAL, "Compass", "Map", "Kompas", "Mapa"),
        wp("tr08", WordCategory.TRAVEL, Difficulty.NORMAL, "Museum", "Gallery", "Muzej", "Galerija"),
        wp("tr09", WordCategory.TRAVEL, Difficulty.NORMAL, "Camping", "Cabin", "Kampovanje", "Brvnara"),
        wp("tr10", WordCategory.TRAVEL, Difficulty.NORMAL, "Souvenir", "Postcard", "Suvenir", "Razglednica"),
        wp("tr11", WordCategory.TRAVEL, Difficulty.HARD, "Layover", "Jet Lag", "Presedanje", "Džet leg"),
        wp("tr12", WordCategory.TRAVEL, Difficulty.HARD, "Itinerary", "Guidebook", "Plan puta", "Vodič"),
        wp("tr13", WordCategory.TRAVEL, Difficulty.HARD, "Harbor", "Marina", "Luka", "Marina"),
        wp("tr14", WordCategory.TRAVEL, Difficulty.HARD, "Customs", "Security", "Carina", "Kontrola"),
        wp("tr15", WordCategory.TRAVEL, Difficulty.HARD, "Expedition", "Safari", "Ekspedicija", "Safari"),

        // 11. CITIES_PLACES (15)
        wp("cp01", WordCategory.CITIES_PLACES, Difficulty.EASY, "Paris", "Rome", "Pariz", "Rim"),
        wp("cp02", WordCategory.CITIES_PLACES, Difficulty.EASY, "London", "Dublin", "London", "Dablin"),
        wp("cp03", WordCategory.CITIES_PLACES, Difficulty.EASY, "Hospital", "Pharmacy", "Bolnica", "Apoteka"),
        wp("cp04", WordCategory.CITIES_PLACES, Difficulty.EASY, "Tokyo", "Seoul", "Tokio", "Seul"),
        wp("cp05", WordCategory.CITIES_PLACES, Difficulty.EASY, "New York", "Chicago", "Njujork", "Čikago"),
        wp("cp06", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Vienna", "Prague", "Beč", "Prag"),
        wp("cp07", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Venice", "Florence", "Venecija", "Firenca"),
        wp("cp08", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Lisbon", "Madrid", "Lisabon", "Madrid"),
        wp("cp09", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Park", "Square", "Park", "Gradski trg"),
        wp("cp10", WordCategory.CITIES_PLACES, Difficulty.NORMAL, "Market", "Mall", "Pijaca", "Tržni centar"),
        wp("cp11", WordCategory.CITIES_PLACES, Difficulty.HARD, "Monaco", "Andorra", "Monako", "Andora"),
        wp("cp12", WordCategory.CITIES_PLACES, Difficulty.HARD, "Zurich", "Geneva", "Cirih", "Ženeva"),
        wp("cp13", WordCategory.CITIES_PLACES, Difficulty.HARD, "Kyoto", "Osaka", "Kjoto", "Osaka"),
        wp("cp14", WordCategory.CITIES_PLACES, Difficulty.HARD, "Cathedral", "Monastery", "Katedrala", "Manastir"),
        wp("cp15", WordCategory.CITIES_PLACES, Difficulty.HARD, "Boulevard", "Alley", "Bulevar", "Uličica"),

        // 12. HOME_EVERYDAY (15)
        wp("he01", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Shower", "Bath", "Tuš", "Kada"),
        wp("he02", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Sofa", "Armchair", "Trosed", "Fotelja"),
        wp("he03", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Pillow", "Blanket", "Jastuk", "Ćebe"),
        wp("he04", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Mirror", "Window", "Ogledalo", "Prozor"),
        wp("he05", WordCategory.HOME_EVERYDAY, Difficulty.EASY, "Umbrella", "Raincoat", "Kišobran", "Kabanica"),
        wp("he06", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Wallet", "Purse", "Novčanik", "Tašna"),
        wp("he07", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Balcony", "Terrace", "Balkon", "Terasa"),
        wp("he08", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Candle", "Lamp", "Sveća", "Lampa"),
        wp("he09", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Key", "Padlock", "Ključ", "Katanac"),
        wp("he10", WordCategory.HOME_EVERYDAY, Difficulty.NORMAL, "Scissors", "Knife", "Makaze", "Nož"),
        wp("he11", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Curtain", "Blinds", "Zavesa", "Roletna"),
        wp("he12", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Napkin", "Towel", "Salveta", "Peškir"),
        wp("he13", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Attic", "Basement", "Tavan", "Podrum"),
        wp("he14", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Hourglass", "Sundial", "Peščani sat", "Sunčani sat"),
        wp("he15", WordCategory.HOME_EVERYDAY, Difficulty.HARD, "Porcelain", "Crystal", "Porcelan", "Kristal"),

        // 13. CARS_TRANSPORT (15)
        wp("ct01", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Car", "Bicycle", "Automobil", "Bicikl"),
        wp("ct02", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Airplane", "Helicopter", "Avion", "Helikopter"),
        wp("ct03", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Bus", "Tram", "Autobus", "Tramvaj"),
        wp("ct04", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Train", "Subway", "Voz", "Metro"),
        wp("ct05", WordCategory.CARS_TRANSPORT, Difficulty.EASY, "Motorcycle", "Scooter", "Motocikl", "Skuter"),
        wp("ct06", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Taxi", "Limousine", "Taksi", "Limuzina"),
        wp("ct07", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Truck", "Van", "Kamion", "Kombi"),
        wp("ct08", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Yacht", "Sailboat", "Jahta", "Jedrilica"),
        wp("ct09", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Highway", "Bridge", "Autoput", "Most"),
        wp("ct10", WordCategory.CARS_TRANSPORT, Difficulty.NORMAL, "Elevator", "Escalator", "Lift", "Pokretne stepenice"),
        wp("ct11", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Clutch", "Brake", "Kvačilo", "Kočnica"),
        wp("ct12", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Convertible", "Sedan", "Kabriolet", "Limuzina sport"),
        wp("ct13", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Dashboard", "Steering Wheel", "Instrument tabla", "Volan"),
        wp("ct14", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Roundabout", "Crossroad", "Kružni tok", "Raskrsnica"),
        wp("ct15", WordCategory.CARS_TRANSPORT, Difficulty.HARD, "Fuel", "Hybrid", "Gorivo", "Hibrid"),

        // 14. FAMOUS_PEOPLE (15)
        wp("fp01", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Einstein", "Newton", "Ajnštajn", "Njutn"),
        wp("fp02", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Mozart", "Beethoven", "Mocart", "Betoven"),
        wp("fp03", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Picasso", "Van Gogh", "Pikaso", "Van Gog"),
        wp("fp04", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Tesla", "Edison", "Tesla", "Edison"),
        wp("fp05", WordCategory.FAMOUS_PEOPLE, Difficulty.EASY, "Shakespeare", "Tolstoy", "Šekspir", "Tolstoj"),
        wp("fp06", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Cleopatra", "Nefertiti", "Kleopatra", "Nefertiti"),
        wp("fp07", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Da Vinci", "Michelangelo", "Da Vinči", "Mikelanđelo"),
        wp("fp08", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Napoleon", "Caesar", "Napoleon", "Cezar"),
        wp("fp09", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Elvis", "Sinatra", "Elvis", "Sinatra"),
        wp("fp10", WordCategory.FAMOUS_PEOPLE, Difficulty.NORMAL, "Chaplin", "Hitchcock", "Čaplin", "Hičkok"),
        wp("fp11", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Plato", "Aristotle", "Platon", "Aristotel"),
        wp("fp12", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Vivaldi", "Chopin", "Vivaldi", "Šopen"),
        wp("fp13", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Curie", "Pasteur", "Kiri", "Paster"),
        wp("fp14", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Dali", "Monet", "Dali", "Mone"),
        wp("fp15", WordCategory.FAMOUS_PEOPLE, Difficulty.HARD, "Marco Polo", "Magellan", "Marko Polo", "Magelan"),

        // 15. BALKAN (15)
        wp("bk01", WordCategory.BALKAN, Difficulty.EASY, "Belgrade", "Novi Sad", "Beograd", "Novi Sad"),
        wp("bk02", WordCategory.BALKAN, Difficulty.EASY, "Zagreb", "Sarajevo", "Zagreb", "Sarajevo"),
        wp("bk03", WordCategory.BALKAN, Difficulty.EASY, "Burek", "Gibanica", "Burek", "Gibanica"),
        wp("bk04", WordCategory.BALKAN, Difficulty.EASY, "Cevapi", "Pljeskavica", "Ćevapi", "Pljeskavica"),
        wp("bk05", WordCategory.BALKAN, Difficulty.EASY, "Ajvar", "Kajmak", "Ajvar", "Kajmak"),
        wp("bk06", WordCategory.BALKAN, Difficulty.NORMAL, "Sarma", "Stuffed Pepper", "Sarma", "Punjena paprika"),
        wp("bk07", WordCategory.BALKAN, Difficulty.NORMAL, "Rakija", "Pelinkovac", "Rakija", "Pelinkovac"),
        wp("bk08", WordCategory.BALKAN, Difficulty.NORMAL, "Kolo", "Tamburica", "Kolo", "Tamburica"),
        wp("bk09", WordCategory.BALKAN, Difficulty.NORMAL, "Kopaonik", "Zlatibor", "Kopaonik", "Zlatibor"),
        wp("bk10", WordCategory.BALKAN, Difficulty.NORMAL, "Danube", "Sava", "Dunav", "Sava"),
        wp("bk11", WordCategory.BALKAN, Difficulty.HARD, "Kalemegdan", "Petrovaradin", "Kalemegdan", "Petrovaradin"),
        wp("bk12", WordCategory.BALKAN, Difficulty.HARD, "Baklava", "Tulumba", "Baklava", "Tulumba"),
        wp("bk13", WordCategory.BALKAN, Difficulty.HARD, "Dubrovnik", "Kotor", "Dubrovnik", "Kotor"),
        wp("bk14", WordCategory.BALKAN, Difficulty.HARD, "Skadarlija", "Bascarsija", "Skadarlija", "Baščaršija"),
        wp("bk15", WordCategory.BALKAN, Difficulty.HARD, "Slava", "Bozic", "Slava", "Božić"),
    )

    val selectableCategories: List<WordCategory> = WordCategory.entries

    fun toWordPairs(
        customCategories: List<CustomWordCategory>,
        customItems: List<CustomWordPairItem>,
    ): List<WordPair> {
        val enabledIds = customCategories.filter { it.enabled }.map { it.id }.toSet()
        return customItems
            .filter { it.categoryId in enabledIds && it.wordA.isNotBlank() && it.wordB.isNotBlank() }
            .map {
                WordPair(
                    id = "custom_${it.id}",
                    category = WordCategory.CUSTOM,
                    difficulty = it.difficulty,
                    civilianEn = it.wordA.trim(),
                    altEn = it.wordB.trim(),
                    civilianSr = it.wordA.trim(),
                    altSr = it.wordB.trim(),
                    isCustom = true,
                    customCategoryId = it.categoryId,
                )
            }
    }

    fun selectWordPair(
        category: WordCategory,
        difficulty: Difficulty,
        mixCustomWords: Boolean,
        customCategories: List<CustomWordCategory>,
        customItems: List<CustomWordPairItem>,
        usedWordIds: Set<String>,
    ): WordPair {
        val customPairs = toWordPairs(customCategories, customItems)
        val basePool = when (category) {
            WordCategory.CUSTOM -> if (customPairs.isNotEmpty()) customPairs else builtInPairs
            WordCategory.MIXED -> if (mixCustomWords) builtInPairs + customPairs else builtInPairs
            else -> {
                val catBuiltIn = builtInPairs.filter { it.category == category }
                if (mixCustomWords) catBuiltIn + customPairs else catBuiltIn
            }
        }
        val difficultyFiltered = if (difficulty == Difficulty.ALL) {
            basePool
        } else {
            basePool.filter { it.difficulty == difficulty }.ifEmpty { basePool }
        }
        val unused = difficultyFiltered.filter { it.id !in usedWordIds }
        val pool = unused.ifEmpty { difficultyFiltered.ifEmpty { builtInPairs } }
        return pool[Random.nextInt(pool.size)]
    }
}
