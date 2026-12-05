package com.anton.englishclass.learning

import com.anton.englishclass.domain.CefrLevel

data class ListeningLine(
    val speaker: String,
    val en: String,
    val ru: String,
)

data class ListeningQuestion(
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationRu: String,
)

data class ListeningWord(
    val word: String,
    val translationRu: String,
    val ipa: String,
)

data class ListeningExercise(
    val id: String,
    val titleEn: String,
    val titleRu: String,
    val level: CefrLevel,
    val contextRu: String,
    val lines: List<ListeningLine>,
    val questions: List<ListeningQuestion>,
    val vocabulary: List<ListeningWord>,
) {
    fun fullTranscript(): String = lines.joinToString("\n") { "${it.speaker}: ${it.en}" }
    fun spokenText(): String = lines.joinToString(". ") { it.en }
}

object ListeningContent {
    val exercises: List<ListeningExercise> = listOf(
        ListeningExercise(
            id = "listening_morning_plant",
            titleEn = "A Morning at the Plant",
            titleRu = "Утро на заводе",
            level = CefrLevel.A2_PLUS,
            contextRu = "Техник и руководитель обсуждают начало смены. Слушайте имена, время и действия.",
            lines = listOf(
                ListeningLine("Supervisor", "Good morning, Alex. How are you today?", "Доброе утро, Алекс. Как ты сегодня?"),
                ListeningLine("Alex", "Morning. I'm fine, thanks. I'm a little tired after the night shift.", "Доброе утро. Я в порядке, спасибо. Немного устал после ночной смены."),
                ListeningLine("Supervisor", "I understand. Can you check the pressure sensor first?", "Понимаю. Можешь сначала проверить датчик давления?"),
                ListeningLine("Alex", "Sure. I checked it yesterday, but I'll test it again.", "Конечно. Я проверял его вчера, но проверю ещё раз."),
                ListeningLine("Supervisor", "Thanks. We have a meeting at ten, so please send me the result before nine thirty.", "Спасибо. У нас совещание в десять, поэтому пришли мне результат до девяти тридцати."),
                ListeningLine("Alex", "No problem. I'll send it by email as soon as I finish.", "Без проблем. Отправлю по электронной почте, как только закончу."),
            ),
            questions = listOf(
                ListeningQuestion(
                    "What is Alex's first task?",
                    listOf("Check the pressure sensor", "Repair a pump", "Call a customer"),
                    "Check the pressure sensor",
                    "Руководитель просит: Can you check the pressure sensor first?",
                ),
                ListeningQuestion(
                    "When is the meeting?",
                    listOf("At 9:30", "At 10:00", "At 10:30"),
                    "At 10:00",
                    "В диалоге: We have a meeting at ten.",
                ),
                ListeningQuestion(
                    "What should Alex do before 9:30?",
                    listOf("Send the result by email", "Start the night shift", "Meet the customer"),
                    "Send the result by email",
                    "Руководитель просит прислать результат до 9:30.",
                ),
            ),
            vocabulary = listOf(
                ListeningWord("pressure sensor", "датчик давления", "/ˈpreʃə ˈsensə/"),
                ListeningWord("night shift", "ночная смена", "/naɪt ʃɪft/"),
                ListeningWord("by email", "по электронной почте", "/baɪ ˈiːmeɪl/"),
                ListeningWord("as soon as", "как только", "/əz suːn əz/"),
            ),
        ),
        ListeningExercise(
            id = "listening_faulty_sensor",
            titleEn = "The Faulty Sensor",
            titleRu = "Неисправный датчик",
            level = CefrLevel.B1,
            contextRu = "Два коллеги выясняют причину ошибки датчика. Обратите внимание на Present Perfect и Past Simple.",
            lines = listOf(
                ListeningLine("Maria", "Have you looked at the temperature readings from line two?", "Ты смотрел показания температуры со второй линии?"),
                ListeningLine("Tom", "Yes, I checked them an hour ago. The sensor is giving strange values.", "Да, я проверял их час назад. Датчик выдаёт странные значения."),
                ListeningLine("Maria", "Strange how? Too high or too low?", "Странные как? Слишком высокие или слишком низкие?"),
                ListeningLine("Tom", "They jump from 20 to 80 degrees, then back to 20.", "Они прыгают с 20 до 80 градусов, а потом обратно до 20."),
                ListeningLine("Maria", "That sounds like a loose connection. Have you checked the cable?", "Похоже на плохой контакт. Ты проверял кабель?"),
                ListeningLine("Tom", "Not yet. I wanted to look at the logs first.", "Ещё нет. Сначала я хотел посмотреть журналы."),
                ListeningLine("Maria", "Let's check the cable together. If it's loose, we can fix it quickly.", "Давай проверим кабель вместе. Если он ослаблен, мы сможем быстро это исправить."),
            ),
            questions = listOf(
                ListeningQuestion(
                    "What is wrong with the sensor?",
                    listOf("The values jump between 20 and 80", "It is completely off", "It shows only low values"),
                    "The values jump between 20 and 80",
                    "Tom говорит: They jump from 20 to 80 degrees.",
                ),
                ListeningQuestion(
                    "What does Maria suspect?",
                    listOf("A loose connection", "A software update", "A broken pump"),
                    "A loose connection",
                    "Maria предполагает: That sounds like a loose connection.",
                ),
                ListeningQuestion(
                    "Has Tom checked the cable?",
                    listOf("Yes, an hour ago", "No, not yet", "He will check it tomorrow"),
                    "No, not yet",
                    "Tom отвечает: Not yet. I wanted to look at the logs first.",
                ),
            ),
            vocabulary = listOf(
                ListeningWord("reading", "показание", "/ˈriːdɪŋ/"),
                ListeningWord("loose connection", "плохой контакт", "/luːs kəˈnekʃən/"),
                ListeningWord("log", "журнал событий", "/lɒɡ/"),
                ListeningWord("faulty", "неисправный", "/ˈfɔːlti/"),
            ),
        ),
        ListeningExercise(
            id = "listening_restaurant",
            titleEn = "At the Restaurant",
            titleRu = "В ресторане",
            level = CefrLevel.A2,
            contextRu = "Заказ в ресторане. Слушайте, что заказывает гость и сколько это стоит.",
            lines = listOf(
                ListeningLine("Waiter", "Good evening. Are you ready to order?", "Добрый вечер. Вы готовы сделать заказ?"),
                ListeningLine("Guest", "Yes, please. I'd like the tomato soup and the grilled chicken.", "Да, пожалуйста. Я хотел бы томатный суп и курицу на гриле."),
                ListeningLine("Waiter", "Would you like anything to drink?", "Хотите что-нибудь выпить?"),
                ListeningLine("Guest", "Just water, please. Still water.", "Просто воду, пожалуйста. Без газа."),
                ListeningLine("Waiter", "Of course. Would you like a dessert?", "Конечно. Хотите десерт?"),
                ListeningLine("Guest", "Not now, thank you. Maybe later.", "Пока нет, спасибо. Может быть, позже."),
                ListeningLine("Waiter", "That's twelve pounds fifty, but you can pay at the end.", "Это двенадцать фунтов пятьдесят, но вы можете заплатить в конце."),
            ),
            questions = listOf(
                ListeningQuestion(
                    "What does the guest order?",
                    listOf("Tomato soup and grilled chicken", "Fried fish and salad", "Pizza and coffee"),
                    "Tomato soup and grilled chicken",
                    "Гость говорит: I'd like the tomato soup and the grilled chicken.",
                ),
                ListeningQuestion(
                    "What does the guest want to drink?",
                    listOf("Coffee", "Water", "Tea"),
                    "Water",
                    "Гость просит: Just water, please. Still water.",
                ),
                ListeningQuestion(
                    "When can the guest pay?",
                    listOf("At the end", "Before dinner", "At the entrance"),
                    "At the end",
                    "Официант говорит: you can pay at the end.",
                ),
            ),
            vocabulary = listOf(
                ListeningWord("I'd like", "я хотел бы", "/aɪd laɪk/"),
                ListeningWord("still water", "вода без газа", "/stɪl ˈwɔːtə/"),
                ListeningWord("dessert", "десерт", "/dɪˈzɜːt/"),
                ListeningWord("at the end", "в конце", "/ət ði end/"),
            ),
        ),
        ListeningExercise(
            id = "listening_airport",
            titleEn = "At the Airport",
            titleRu = "В аэропорту",
            level = CefrLevel.A2_PLUS,
            contextRu = "Пассажир узнаёт информацию о рейсе. Найдите номер выхода и причину задержки.",
            lines = listOf(
                ListeningLine("Passenger", "Excuse me, where does flight BA 205 leave from?", "Извините, откуда вылетает рейс BA 205?"),
                ListeningLine("Agent", "Flight BA 205 now leaves from gate 14.", "Рейс BA 205 теперь вылетает из выхода 14."),
                ListeningLine("Passenger", "Has the departure time changed?", "Время вылета изменилось?"),
                ListeningLine("Agent", "Yes, it is delayed by thirty minutes. The new departure time is 18:30.", "Да, рейс задержан на тридцать минут. Новое время вылета — 18:30."),
                ListeningLine("Passenger", "Do I need to go through security again?", "Мне нужно снова проходить досмотр?"),
                ListeningLine("Agent", "No, you don't. But please go to gate 14 as soon as possible.", "Нет, не нужно. Но, пожалуйста, подойдите к выходу 14 как можно скорее."),
            ),
            questions = listOf(
                ListeningQuestion(
                    "Which gate is the flight using?",
                    listOf("Gate 14", "Gate 40", "Gate 18"),
                    "Gate 14",
                    "Агент говорит: Flight BA 205 now leaves from gate 14.",
                ),
                ListeningQuestion(
                    "Why is the flight delayed?",
                    listOf("It is not explained", "The weather is bad", "The gate is closed"),
                    "It is not explained",
                    "Причина задержки не названа — только новое время.",
                ),
                ListeningQuestion(
                    "What is the new departure time?",
                    listOf("18:00", "18:30", "19:30"),
                    "18:30",
                    "The new departure time is 18:30.",
                ),
            ),
            vocabulary = listOf(
                ListeningWord("departure", "вылет, отправление", "/dɪˈpɑːtʃə/"),
                ListeningWord("delay", "задержка", "/dɪˈleɪ/"),
                ListeningWord("gate", "выход на посадку", "/ɡeɪt/"),
                ListeningWord("security", "досмотр, охрана", "/sɪˈkjʊərəti/"),
            ),
        ),
        ListeningExercise(
            id = "listening_music",
            titleEn = "Talking About Music",
            titleRu = "Разговор о музыке",
            level = CefrLevel.B1,
            contextRu = "Друзья обсуждают концерт и любимую музыку. Обратите внимание на естественные разговорные фразы.",
            lines = listOf(
                ListeningLine("Ben", "Did you go to the concert on Saturday?", "Ты ходил на концерт в субботу?"),
                ListeningLine("Kate", "Yes, it was amazing. The band played for almost three hours.", "Да, было потрясающе. Группа играла почти три часа."),
                ListeningLine("Ben", "I wanted to go, but I had to work. Was the audience big?", "Я хотел пойти, но мне пришлось работать. Публика была большая?"),
                ListeningLine("Kate", "The place was full. They played my favourite song at the end.", "Место было заполнено. В конце они сыграли мою любимую песню."),
                ListeningLine("Ben", "Nice. I've been listening to their new album all week.", "Здорово. Я всю неделю слушаю их новый альбом."),
                ListeningLine("Kate", "Me too. The lyrics are a bit strange, but the tunes are great.", "Я тоже. Текст немного странный, но мелодии отличные."),
                ListeningLine("Ben", "Let's go to their next concert together.", "Давай пойдём на их следующий концерт вместе."),
            ),
            questions = listOf(
                ListeningQuestion(
                    "Why didn't Ben go to the concert?",
                    listOf("He had to work", "He didn't like the band", "The tickets were expensive"),
                    "He had to work",
                    "Ben говорит: I had to work.",
                ),
                ListeningQuestion(
                    "What does Kate think about the lyrics?",
                    listOf("They are strange", "They are the best part", "They are in another language"),
                    "They are strange",
                    "Kate говорит: The lyrics are a bit strange, but the tunes are great.",
                ),
                ListeningQuestion(
                    "What do they decide to do?",
                    listOf("Go to the next concert together", "Listen to an old album", "Start a band"),
                    "Go to the next concert together",
                    "Ben предлагает: Let's go to their next concert together.",
                ),
            ),
            vocabulary = listOf(
                ListeningWord("amazing", "потрясающий", "/əˈmeɪzɪŋ/"),
                ListeningWord("audience", "публика", "/ˈɔːdiəns/"),
                ListeningWord("lyrics", "текст песни", "/ˈlɪrɪks/"),
                ListeningWord("tune", "мелодия", "/tjuːn/"),
            ),
        ),
        ListeningExercise(
            id = "listening_night_shift",
            titleEn = "The Night Shift",
            titleRu = "Ночная смена",
            level = CefrLevel.B1,
            contextRu = "Короткий рассказ технике о ночной смене. Прослушайте историю и восстановите последовательность событий.",
            lines = listOf(
                ListeningLine("Narrator", "Last Friday, I started my night shift at ten in the evening.", "В прошлую пятницу я начал ночную смену в десять вечера."),
                ListeningLine("Narrator", "Everything was normal until two in the morning.", "Всё было нормально до двух часов ночи."),
                ListeningLine("Narrator", "Suddenly, the alarm on line three went off.", "Внезапно сработала сигнализация на третьей линии."),
                ListeningLine("Narrator", "I checked the display, but the error message was not clear.", "Я проверил дисплей, но сообщение об ошибке было непонятным."),
                ListeningLine("Narrator", "I looked at the pressure readings and noticed they were falling quickly.", "Я посмотрел на показания давления и заметил, что они быстро падают."),
                ListeningLine("Narrator", "Then I found a small leak in a pipe. I stopped the line and called the supervisor.", "Потом я нашёл небольшую утечку в трубе. Я остановил линию и вызвал руководителя."),
                ListeningLine("Narrator", "By four in the morning, we had repaired the pipe and restarted the system.", "К четырём утра мы отремонтировали трубу и перезапустили систему."),
                ListeningLine("Narrator", "It was a long night, but the next shift started on time.", "Это была долгая ночь, но следующая смена началась вовремя."),
            ),
            questions = listOf(
                ListeningQuestion(
                    "What went off at two in the morning?",
                    listOf("The alarm on line three", "The lights in the office", "The fire alarm"),
                    "The alarm on line three",
                    "В рассказе: the alarm on line three went off.",
                ),
                ListeningQuestion(
                    "What was the cause of the problem?",
                    listOf("A small leak in a pipe", "A broken computer", "A power failure"),
                    "A small leak in a pipe",
                    "Рассказчик нашёл небольшую утечку в трубе.",
                ),
                ListeningQuestion(
                    "When did they restart the system?",
                    listOf("By four in the morning", "At ten in the evening", "At two in the morning"),
                    "By four in the morning",
                    "By four in the morning, we had repaired the pipe and restarted the system.",
                ),
                ListeningQuestion(
                    "What happened at the end?",
                    listOf("The next shift started on time", "The system failed again", "The supervisor went home"),
                    "The next shift started on time",
                    "Последняя фраза: the next shift started on time.",
                ),
            ),
            vocabulary = listOf(
                ListeningWord("go off", "сработать (о сигнализации)", "/ɡəʊ ɒf/"),
                ListeningWord("leak", "утечка", "/liːk/"),
                ListeningWord("pipe", "труба", "/paɪp/"),
                ListeningWord("supervisor", "руководитель", "/ˈsuːpəvaɪzə/"),
            ),
        ),
    )

    fun byId(id: String): ListeningExercise? = exercises.firstOrNull { it.id == id }
}
