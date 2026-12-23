package com.example.data.words

import com.example.data.model.Difficulty
import com.example.data.model.WordCategory
import com.example.data.model.WordPair

/**
 * Categories 6-10: TECHNOLOGY, JOBS_PROFESSIONS, SCHOOL, NATURE, TRAVEL (75 pairs = 150 unique words).
 */
internal val builtInWordPairsPart2: List<WordPair> = listOf(
    // 6. TECHNOLOGY (15)
    WordPair("tc01", WordCategory.TECHNOLOGY, Difficulty.EASY, "Smartphone", "Tablet", "Telefon", "Tablet"),
    WordPair("tc02", WordCategory.TECHNOLOGY, Difficulty.EASY, "Keyboard", "Mouse", "Tastatura", "Miš"),
    WordPair("tc03", WordCategory.TECHNOLOGY, Difficulty.EASY, "Headphones", "Speaker", "Slušalice", "Zvučnik"),
    WordPair("tc04", WordCategory.TECHNOLOGY, Difficulty.EASY, "Battery", "Charger", "Baterija", "Punjač"),
    WordPair("tc05", WordCategory.TECHNOLOGY, Difficulty.EASY, "Password", "Fingerprint", "Lozinka", "Otisak prsta"),
    WordPair("tc06", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Bluetooth", "Wi-Fi", "Blutut", "Vaj-faj"),
    WordPair("tc07", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Browser", "Search Engine", "Pregledač", "Pretraživač"),
    WordPair("tc08", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Satellite", "Radar", "Satelit", "Radar"),
    WordPair("tc09", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Drone", "Robot", "Dron", "Robot"),
    WordPair("tc10", WordCategory.TECHNOLOGY, Difficulty.NORMAL, "Podcast", "Audiobook", "Podkast", "Audio knjiga"),
    WordPair("tc11", WordCategory.TECHNOLOGY, Difficulty.HARD, "Firewall", "Antivirus", "Fajervol", "Antivirus"),
    WordPair("tc12", WordCategory.TECHNOLOGY, Difficulty.HARD, "Algorithm", "Database", "Algoritam", "Baza podataka"),
    WordPair("tc13", WordCategory.TECHNOLOGY, Difficulty.HARD, "Encryption", "Backup", "Šifrovanje", "Rezervna kopija"),
    WordPair("tc14", WordCategory.TECHNOLOGY, Difficulty.HARD, "Microchip", "Circuit", "Mikročip", "Električno kolo"),
    WordPair("tc15", WordCategory.TECHNOLOGY, Difficulty.HARD, "Server", "Router", "Server", "Ruter"),

    // 7. JOBS_PROFESSIONS (15)
    WordPair("jb01", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Doctor", "Nurse", "Lekar", "Medicinska sestra"),
    WordPair("jb02", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Policeman", "Firefighter", "Policajac", "Vatrogasac"),
    WordPair("jb03", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Chef", "Baker", "Kuvar", "Pekar"),
    WordPair("jb04", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Pilot", "Captain", "Pilot", "Kapetan"),
    WordPair("jb05", WordCategory.JOBS_PROFESSIONS, Difficulty.EASY, "Lawyer", "Judge", "Advokat", "Sudija"),
    WordPair("jb06", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Architect", "Engineer", "Arhitekta", "Inženjer"),
    WordPair("jb07", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Detective", "Journalist", "Detektiv", "Novinar"),
    WordPair("jb08", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Dentist", "Surgeon", "Zubar", "Hirurg"),
    WordPair("jb09", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Pharmacist", "Chemist", "Farmaceut", "Hemičar"),
    WordPair("jb10", WordCategory.JOBS_PROFESSIONS, Difficulty.NORMAL, "Carpenter", "Plumber", "Stolar", "Vodoinstalater"),
    WordPair("jb11", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Diplomat", "Ambassador", "Diplomata", "Ambasador"),
    WordPair("jb12", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Sommelier", "Barista", "Somelijer", "Barista"),
    WordPair("jb13", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Curator", "Archivist", "Kustos", "Arhivar"),
    WordPair("jb14", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Astronomer", "Physicist", "Astronom", "Fizičar"),
    WordPair("jb15", WordCategory.JOBS_PROFESSIONS, Difficulty.HARD, "Translator", "Interpreter", "Prevodilac", "Tumač"),

    // 8. SCHOOL (15)
    WordPair("sc01", WordCategory.SCHOOL, Difficulty.EASY, "School", "Library", "Škola", "Biblioteka"),
    WordPair("sc02", WordCategory.SCHOOL, Difficulty.EASY, "Notebook", "Textbook", "Sveska", "Udžbenik"),
    WordPair("sc03", WordCategory.SCHOOL, Difficulty.EASY, "Pencil", "Pen", "Olovka", "Hemijska"),
    WordPair("sc04", WordCategory.SCHOOL, Difficulty.EASY, "Blackboard", "Chalk", "Tabla", "Kreda"),
    WordPair("sc05", WordCategory.SCHOOL, Difficulty.EASY, "Teacher", "Student", "Učitelj", "Učenik"),
    WordPair("sc06", WordCategory.SCHOOL, Difficulty.NORMAL, "Exam", "Homework", "Ispit", "Domaći zadatak"),
    WordPair("sc07", WordCategory.SCHOOL, Difficulty.NORMAL, "History", "Geography", "Istorija", "Geografija"),
    WordPair("sc08", WordCategory.SCHOOL, Difficulty.NORMAL, "Physics", "Biology", "Fizika", "Biologija"),
    WordPair("sc09", WordCategory.SCHOOL, Difficulty.NORMAL, "Ruler", "Eraser", "Lenjir", "Gumica"),
    WordPair("sc10", WordCategory.SCHOOL, Difficulty.NORMAL, "Dictionary", "Encyclopedia", "Rečnik", "Enciklopedija"),
    WordPair("sc11", WordCategory.SCHOOL, Difficulty.HARD, "Thesis", "Seminar", "Teza", "Seminar"),
    WordPair("sc12", WordCategory.SCHOOL, Difficulty.HARD, "Scholarship", "Diploma", "Stipendija", "Diploma"),
    WordPair("sc13", WordCategory.SCHOOL, Difficulty.HARD, "Laboratory", "Auditorium", "Laboratorija", "Amfiteatar"),
    WordPair("sc14", WordCategory.SCHOOL, Difficulty.HARD, "Curriculum", "Timetable", "Nastavni plan", "Raspored časova"),
    WordPair("sc15", WordCategory.SCHOOL, Difficulty.HARD, "Algebra", "Geometry", "Algebra", "Geometrija"),

    // 9. NATURE (15)
    WordPair("nt01", WordCategory.NATURE, Difficulty.EASY, "Sea", "Lake", "More", "Jezero"),
    WordPair("nt02", WordCategory.NATURE, Difficulty.EASY, "Mountain", "Hill", "Planina", "Brdo"),
    WordPair("nt03", WordCategory.NATURE, Difficulty.EASY, "Forest", "Jungle", "Šuma", "Džungla"),
    WordPair("nt04", WordCategory.NATURE, Difficulty.EASY, "Rain", "Snow", "Kiša", "Sneg"),
    WordPair("nt05", WordCategory.NATURE, Difficulty.EASY, "Sunrise", "Sunset", "Izlazak sunca", "Zalazak sunca"),
    WordPair("nt06", WordCategory.NATURE, Difficulty.NORMAL, "Volcano", "Geyser", "Vulkan", "Gejzir"),
    WordPair("nt07", WordCategory.NATURE, Difficulty.NORMAL, "Desert", "Savanna", "Pustinja", "Savana"),
    WordPair("nt08", WordCategory.NATURE, Difficulty.NORMAL, "Glacier", "Iceberg", "Glečer", "Santa leda"),
    WordPair("nt09", WordCategory.NATURE, Difficulty.NORMAL, "Thunder", "Lightning", "Grmljavina", "Munja"),
    WordPair("nt10", WordCategory.NATURE, Difficulty.NORMAL, "Canyon", "Cave", "Kanjon", "Pećina"),
    WordPair("nt11", WordCategory.NATURE, Difficulty.HARD, "Tundra", "Steppe", "Tundra", "Stepa"),
    WordPair("nt12", WordCategory.NATURE, Difficulty.HARD, "Eclipse", "Comet", "Pomračenje", "Kometa"),
    WordPair("nt13", WordCategory.NATURE, Difficulty.HARD, "Coral", "Reef", "Koral", "Greben"),
    WordPair("nt14", WordCategory.NATURE, Difficulty.HARD, "Mist", "Fog", "Izmaglica", "Magla"),
    WordPair("nt15", WordCategory.NATURE, Difficulty.HARD, "Monsoon", "Hurricane", "Monsun", "Uragan"),

    // 10. TRAVEL (15)
    WordPair("tr01", WordCategory.TRAVEL, Difficulty.EASY, "Beach", "Swimming Pool", "Plaža", "Bazen"),
    WordPair("tr02", WordCategory.TRAVEL, Difficulty.EASY, "Hotel", "Hostel", "Hotel", "Hostel"),
    WordPair("tr03", WordCategory.TRAVEL, Difficulty.EASY, "Passport", "Visa", "Pasoš", "Viza"),
    WordPair("tr04", WordCategory.TRAVEL, Difficulty.EASY, "Suitcase", "Backpack", "Kofer", "Ranac"),
    WordPair("tr05", WordCategory.TRAVEL, Difficulty.EASY, "Airport", "Station", "Aerodrom", "Stanica"),
    WordPair("tr06", WordCategory.TRAVEL, Difficulty.NORMAL, "Cruise", "Ferry", "Krstarenje", "Trajekt"),
    WordPair("tr07", WordCategory.TRAVEL, Difficulty.NORMAL, "Compass", "Map", "Kompas", "Mapa"),
    WordPair("tr08", WordCategory.TRAVEL, Difficulty.NORMAL, "Museum", "Gallery", "Muzej", "Galerija"),
    WordPair("tr09", WordCategory.TRAVEL, Difficulty.NORMAL, "Camping", "Cabin", "Kampovanje", "Brvnara"),
    WordPair("tr10", WordCategory.TRAVEL, Difficulty.NORMAL, "Souvenir", "Postcard", "Suvenir", "Razglednica"),
    WordPair("tr11", WordCategory.TRAVEL, Difficulty.HARD, "Layover", "Jet Lag", "Presedanje", "Džet leg"),
    WordPair("tr12", WordCategory.TRAVEL, Difficulty.HARD, "Itinerary", "Guidebook", "Plan puta", "Vodič"),
    WordPair("tr13", WordCategory.TRAVEL, Difficulty.HARD, "Harbor", "Marina", "Luka", "Marina"),
    WordPair("tr14", WordCategory.TRAVEL, Difficulty.HARD, "Customs", "Security", "Carina", "Kontrola"),
    WordPair("tr15", WordCategory.TRAVEL, Difficulty.HARD, "Expedition", "Safari", "Ekspedicija", "Safari")
)
