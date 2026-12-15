package com.example.data

import com.example.data.model.StudentRecord

object StudentsData {

  val classes = listOf(
    "Class 12 Chemistry A",
    "Pharm-D Year 2",
    "MBBS Micro Batch 3",
    "B.Tech Petroleum Sem 5"
  )

  val list: List<StudentRecord> = listOf(
    // Class 12 Chemistry A (12 students)
    StudentRecord("s-101", "Amara Okafor", "AO", "Class 12 Chemistry A", 0.95f, 92.4, 28.5, "2 hours ago", mapOf("chem-01-strong-acid-base" to 95, "chem-02-weak-acid-base" to 90, "chem-03-redox-titration" to 92)),
    StudentRecord("s-102", "Elena Rostova", "ER", "Class 12 Chemistry A", 0.88f, 86.0, 22.1, "Yesterday", mapOf("chem-01-strong-acid-base" to 88, "chem-02-weak-acid-base" to 84, "chem-03-redox-titration" to 86)),
    StudentRecord("s-103", "Chen Wei", "CW", "Class 12 Chemistry A", 0.98f, 96.5, 31.0, "30 mins ago", mapOf("chem-01-strong-acid-base" to 98, "chem-02-weak-acid-base" to 95, "chem-03-redox-titration" to 96)),
    StudentRecord("s-104", "Lucas Silva", "LS", "Class 12 Chemistry A", 0.72f, 74.2, 16.4, "3 days ago", mapOf("chem-01-strong-acid-base" to 75, "chem-02-weak-acid-base" to 70, "chem-03-redox-titration" to 78)),
    StudentRecord("s-105", "Zainab Al-Hassan", "ZA", "Class 12 Chemistry A", 0.91f, 89.8, 25.0, "1 day ago", mapOf("chem-01-strong-acid-base" to 92, "chem-02-weak-acid-base" to 88, "chem-03-redox-titration" to 89)),
    StudentRecord("s-106", "Oliver Davies", "OD", "Class 12 Chemistry A", 0.84f, 81.5, 19.8, "4 hours ago", mapOf("chem-01-strong-acid-base" to 85, "chem-02-weak-acid-base" to 80, "chem-03-redox-titration" to 80)),
    StudentRecord("s-107", "Mei-Ling Zhou", "MZ", "Class 12 Chemistry A", 0.96f, 94.0, 29.2, "Today", mapOf("chem-01-strong-acid-base" to 96, "chem-02-weak-acid-base" to 92, "chem-03-redox-titration" to 94)),
    StudentRecord("s-108", "Kavita Patel", "KP", "Class 12 Chemistry A", 0.89f, 87.5, 23.6, "Yesterday", mapOf("chem-01-strong-acid-base" to 88, "chem-02-weak-acid-base" to 85, "chem-03-redox-titration" to 90)),
    StudentRecord("s-109", "Mateo Hernandez", "MH", "Class 12 Chemistry A", 0.65f, 68.0, 14.0, "5 days ago", mapOf("chem-01-strong-acid-base" to 70, "chem-02-weak-acid-base" to 65, "chem-03-redox-titration" to 69)),
    StudentRecord("s-110", "Sophie Dubois", "SD", "Class 12 Chemistry A", 0.93f, 91.2, 26.4, "1 hour ago", mapOf("chem-01-strong-acid-base" to 94, "chem-02-weak-acid-base" to 89, "chem-03-redox-titration" to 91)),
    StudentRecord("s-111", "Tariq Mansour", "TM", "Class 12 Chemistry A", 0.78f, 79.0, 18.2, "2 days ago", mapOf("chem-01-strong-acid-base" to 82, "chem-02-weak-acid-base" to 76, "chem-03-redox-titration" to 79)),
    StudentRecord("s-112", "Hannah Schmidt", "HS", "Class 12 Chemistry A", 0.90f, 88.0, 24.5, "Today", mapOf("chem-01-strong-acid-base" to 90, "chem-02-weak-acid-base" to 86, "chem-03-redox-titration" to 88)),

    // Pharm-D Year 2 (12 students)
    StudentRecord("s-201", "Dr. Ayesha Siddiqui", "AS", "Pharm-D Year 2", 0.97f, 95.8, 34.0, "30 mins ago", mapOf("pharma-01-tablet-dissolution" to 98, "pharma-02-aspirin-synthesis" to 95, "pharma-03-paracetamol-uv" to 94)),
    StudentRecord("s-202", "Benjamin Vance", "BV", "Pharm-D Year 2", 0.85f, 84.5, 21.0, "Yesterday", mapOf("pharma-01-tablet-dissolution" to 86, "pharma-02-aspirin-synthesis" to 82, "pharma-03-paracetamol-uv" to 85)),
    StudentRecord("s-203", "Chiamaka Nnamdi", "CN", "Pharm-D Year 2", 0.92f, 90.0, 27.5, "3 hours ago", mapOf("pharma-01-tablet-dissolution" to 92, "pharma-02-aspirin-synthesis" to 90, "pharma-03-paracetamol-uv" to 88)),
    StudentRecord("s-204", "Daniel Kim", "DK", "Pharm-D Year 2", 0.89f, 88.2, 24.0, "Today", mapOf("pharma-01-tablet-dissolution" to 90, "pharma-02-aspirin-synthesis" to 86, "pharma-03-paracetamol-uv" to 88)),
    StudentRecord("s-205", "Fatima Zahra", "FZ", "Pharm-D Year 2", 0.96f, 94.6, 32.5, "1 hour ago", mapOf("pharma-01-tablet-dissolution" to 96, "pharma-02-aspirin-synthesis" to 93, "pharma-03-paracetamol-uv" to 95)),
    StudentRecord("s-206", "Gabriel Rossi", "GR", "Pharm-D Year 2", 0.76f, 77.0, 17.0, "4 days ago", mapOf("pharma-01-tablet-dissolution" to 80, "pharma-02-aspirin-synthesis" to 74, "pharma-03-paracetamol-uv" to 77)),
    StudentRecord("s-207", "Ibrahim Diallo", "ID", "Pharm-D Year 2", 0.90f, 89.0, 26.0, "Yesterday", mapOf("pharma-01-tablet-dissolution" to 90, "pharma-02-aspirin-synthesis" to 88, "pharma-03-paracetamol-uv" to 89)),
    StudentRecord("s-208", "Jessica Taylor", "JT", "Pharm-D Year 2", 0.88f, 86.8, 23.0, "Today", mapOf("pharma-01-tablet-dissolution" to 88, "pharma-02-aspirin-synthesis" to 85, "pharma-03-paracetamol-uv" to 87)),
    StudentRecord("s-209", "Kenji Takahashi", "KT", "Pharm-D Year 2", 0.94f, 93.0, 30.0, "2 hours ago", mapOf("pharma-01-tablet-dissolution" to 95, "pharma-02-aspirin-synthesis" to 91, "pharma-03-paracetamol-uv" to 93)),
    StudentRecord("s-210", "Leila Moradi", "LM", "Pharm-D Year 2", 0.70f, 72.5, 15.5, "5 days ago", mapOf("pharma-01-tablet-dissolution" to 75, "pharma-02-aspirin-synthesis" to 70, "pharma-03-paracetamol-uv" to 73)),
    StudentRecord("s-211", "Noah Lindholm", "NL", "Pharm-D Year 2", 0.83f, 82.0, 20.0, "2 days ago", mapOf("pharma-01-tablet-dissolution" to 84, "pharma-02-aspirin-synthesis" to 80, "pharma-03-paracetamol-uv" to 82)),
    StudentRecord("s-212", "Priya Sharma", "PS", "Pharm-D Year 2", 0.98f, 97.2, 36.0, "10 mins ago", mapOf("pharma-01-tablet-dissolution" to 98, "pharma-02-aspirin-synthesis" to 96, "pharma-03-paracetamol-uv" to 97)),

    // MBBS Micro Batch 3 (12 students)
    StudentRecord("s-301", "Dr. Alexander Wright", "AW", "MBBS Micro Batch 3", 0.96f, 94.8, 33.0, "1 hour ago", mapOf("micro-01-gram-staining" to 96, "micro-04-kirby-bauer" to 94, "micro-08-mic-broth-dilution" to 95)),
    StudentRecord("s-302", "Beatrice Mensah", "BM", "MBBS Micro Batch 3", 0.91f, 89.2, 25.5, "Today", mapOf("micro-01-gram-staining" to 90, "micro-04-kirby-bauer" to 88, "micro-08-mic-broth-dilution" to 89)),
    StudentRecord("s-303", "Carlos Mendoza", "CM", "MBBS Micro Batch 3", 0.75f, 76.4, 16.8, "3 days ago", mapOf("micro-01-gram-staining" to 78, "micro-04-kirby-bauer" to 75, "micro-08-mic-broth-dilution" to 76)),
    StudentRecord("s-304", "Deepa Nair", "DN", "MBBS Micro Batch 3", 0.94f, 92.5, 29.0, "Yesterday", mapOf("micro-01-gram-staining" to 94, "micro-04-kirby-bauer" to 91, "micro-08-mic-broth-dilution" to 92)),
    StudentRecord("s-305", "Emre Yilmaz", "EY", "MBBS Micro Batch 3", 0.86f, 85.0, 22.0, "2 days ago", mapOf("micro-01-gram-staining" to 86, "micro-04-kirby-bauer" to 84, "micro-08-mic-broth-dilution" to 85)),
    StudentRecord("s-306", "Fiona Gallagher", "FG", "MBBS Micro Batch 3", 0.98f, 97.0, 35.5, "15 mins ago", mapOf("micro-01-gram-staining" to 98, "micro-04-kirby-bauer" to 96, "micro-08-mic-broth-dilution" to 97)),
    StudentRecord("s-307", "Guilherme Santos", "GS", "MBBS Micro Batch 3", 0.82f, 80.5, 19.5, "Yesterday", mapOf("micro-01-gram-staining" to 82, "micro-04-kirby-bauer" to 79, "micro-08-mic-broth-dilution" to 80)),
    StudentRecord("s-308", "Hala Al-Sabah", "HA", "MBBS Micro Batch 3", 0.92f, 91.0, 27.0, "Today", mapOf("micro-01-gram-staining" to 92, "micro-04-kirby-bauer" to 90, "micro-08-mic-broth-dilution" to 91)),
    StudentRecord("s-309", "Isla MacLeod", "IM", "MBBS Micro Batch 3", 0.89f, 87.8, 24.0, "4 hours ago", mapOf("micro-01-gram-staining" to 89, "micro-04-kirby-bauer" to 86, "micro-08-mic-broth-dilution" to 88)),
    StudentRecord("s-310", "Jun-Ho Park", "JP", "MBBS Micro Batch 3", 0.95f, 93.4, 31.0, "2 hours ago", mapOf("micro-01-gram-staining" to 95, "micro-04-kirby-bauer" to 92, "micro-08-mic-broth-dilution" to 93)),
    StudentRecord("s-311", "Klara Novak", "KN", "MBBS Micro Batch 3", 0.68f, 69.5, 14.5, "6 days ago", mapOf("micro-01-gram-staining" to 72, "micro-04-kirby-bauer" to 68, "micro-08-mic-broth-dilution" to 69)),
    StudentRecord("s-312", "Liam O'Connor", "LO", "MBBS Micro Batch 3", 0.87f, 86.2, 23.5, "Yesterday", mapOf("micro-01-gram-staining" to 88, "micro-04-kirby-bauer" to 85, "micro-08-mic-broth-dilution" to 86)),

    // B.Tech Petroleum Sem 5 (12 students)
    StudentRecord("s-401", "Aditya Sengupta", "AS", "B.Tech Petroleum Sem 5", 0.95f, 93.8, 30.5, "Today", mapOf("petro-01-fractional-distillation" to 95, "petro-03-flash-point" to 92, "petro-05-api-gravity" to 94)),
    StudentRecord("s-402", "Bakhtiar Khan", "BK", "B.Tech Petroleum Sem 5", 0.87f, 85.5, 22.4, "Yesterday", mapOf("petro-01-fractional-distillation" to 87, "petro-03-flash-point" to 84, "petro-05-api-gravity" to 86)),
    StudentRecord("s-403", "Chao Xing", "CX", "B.Tech Petroleum Sem 5", 0.93f, 91.5, 28.0, "3 hours ago", mapOf("petro-01-fractional-distillation" to 93, "petro-03-flash-point" to 90, "petro-05-api-gravity" to 92)),
    StudentRecord("s-404", "Dmitri Volkov", "DV", "B.Tech Petroleum Sem 5", 0.74f, 73.0, 15.5, "4 days ago", mapOf("petro-01-fractional-distillation" to 76, "petro-03-flash-point" to 70, "petro-05-api-gravity" to 73)),
    StudentRecord("s-405", "Efe Balogun", "EB", "B.Tech Petroleum Sem 5", 0.90f, 88.0, 25.0, "Today", mapOf("petro-01-fractional-distillation" to 90, "petro-03-flash-point" to 86, "petro-05-api-gravity" to 88)),
    StudentRecord("s-406", "Frederik Jensen", "FJ", "B.Tech Petroleum Sem 5", 0.85f, 84.0, 21.0, "Yesterday", mapOf("petro-01-fractional-distillation" to 85, "petro-03-flash-point" to 82, "petro-05-api-gravity" to 85)),
    StudentRecord("s-407", "Geeta Sundaram", "GS", "B.Tech Petroleum Sem 5", 0.97f, 96.0, 33.0, "1 hour ago", mapOf("petro-01-fractional-distillation" to 97, "petro-03-flash-point" to 95, "petro-05-api-gravity" to 96)),
    StudentRecord("s-408", "Hassan Al-Nuaimi", "HA", "B.Tech Petroleum Sem 5", 0.88f, 87.2, 24.0, "2 days ago", mapOf("petro-01-fractional-distillation" to 88, "petro-03-flash-point" to 85, "petro-05-api-gravity" to 88)),
    StudentRecord("s-409", "Ines Kowalska", "IK", "B.Tech Petroleum Sem 5", 0.79f, 79.5, 18.5, "Yesterday", mapOf("petro-01-fractional-distillation" to 80, "petro-03-flash-point" to 78, "petro-05-api-gravity" to 80)),
    StudentRecord("s-410", "Javier Ortiz", "JO", "B.Tech Petroleum Sem 5", 0.91f, 89.6, 26.5, "Today", mapOf("petro-01-fractional-distillation" to 92, "petro-03-flash-point" to 88, "petro-05-api-gravity" to 89)),
    StudentRecord("s-411", "Kareem Mostafa", "KM", "B.Tech Petroleum Sem 5", 0.69f, 68.5, 14.0, "5 days ago", mapOf("petro-01-fractional-distillation" to 70, "petro-03-flash-point" to 66, "petro-05-api-gravity" to 69)),
    StudentRecord("s-412", "Lars Lindqvist", "LL", "B.Tech Petroleum Sem 5", 0.89f, 88.0, 24.0, "3 hours ago", mapOf("petro-01-fractional-distillation" to 90, "petro-03-flash-point" to 86, "petro-05-api-gravity" to 88))
  )

  fun getByClass(className: String): List<StudentRecord> =
    list.filter { it.className.equals(className, ignoreCase = true) }
}
