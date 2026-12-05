package com.anton.englishclass.learning

import com.anton.englishclass.domain.CefrLevel

data class VocabularyCategory(
    val key: String,
    val titleEn: String,
    val titleRu: String,
)

object VocabularyCategories {
    val all: List<VocabularyCategory> = listOf(
        VocabularyCategory("everyday", "Everyday English", "Повседневный английский"),
        VocabularyCategory("work", "Work & Professional", "Работа и профессия"),
        VocabularyCategory("technology", "Technology & Computers", "Технологии и компьютеры"),
        VocabularyCategory("music", "Music & Entertainment", "Музыка и развлечения"),
        VocabularyCategory("travel", "Travel & Transport", "Путешествия и транспорт"),
        VocabularyCategory("family", "Family & Daily Life", "Семья и быт"),
        VocabularyCategory("food", "Food & Restaurants", "Еда и рестораны"),
        VocabularyCategory("communication", "Communication", "Общение"),
    )

    fun titleRu(key: String): String = all.firstOrNull { it.key == key }?.titleRu ?: key
    fun titleEn(key: String): String = all.firstOrNull { it.key == key }?.titleEn ?: key
}

object VocabularyContent {
    val words: List<VocabularySeed> = listOf(
        // Everyday English
        VocabularySeed(
            "everyday_actually", "everyday", CefrLevel.A2, "actually", "на самом деле, вообще-то", "/ˈæktʃuəli/",
            "Actually, I don't use this tool very often.", "На самом деле, я не очень часто использую этот инструмент.",
            "Используется, чтобы уточнить или слегка возразить. Не переводится как «актуально».",
            "in fact, as a matter of fact",
        ),
        VocabularySeed(
            "everyday_probably", "everyday", CefrLevel.A2, "probably", "вероятно, наверное", "/ˈprɒbəbli/",
            "The fault is probably in the connection.", "Вероятно, неисправность в соединении.",
            "Для предположения с высокой степенью уверенности. Ставится перед основным глаголом.",
            "perhaps, maybe, likely",
        ),
        VocabularySeed(
            "everyday_quite", "everyday", CefrLevel.A2, "quite", "довольно, вполне", "/kwaɪt/",
            "The instructions are quite clear.", "Инструкции довольно понятные.",
            "Quite + прилагательное = «довольно». Не путать с quiet — тихий.",
            "fairly, rather, pretty",
        ),
        VocabularySeed(
            "everyday_borrow", "everyday", CefrLevel.A2, "borrow", "брать взаймы, одалживать у кого-то", "/ˈbɒrəʊ/",
            "Can I borrow your multimeter for five minutes?", "Можно я возьму твой мультиметр на пять минут?",
            "Borrow — взять у другого. Lend — дать другому.",
            "lend, loan, use temporarily",
        ),
        VocabularySeed(
            "everyday_lend", "everyday", CefrLevel.A2, "lend", "давать взаймы, одалживать кому-то", "/lend/",
            "I can lend you my tools, but please return them today.", "Я могу одолжить тебе инструменты, но, пожалуйста, верни их сегодня.",
            "Lend someone something — дать другому. Не говорят «borrow me».",
            "borrow, give temporarily",
        ),
        VocabularySeed(
            "everyday_comfortable", "everyday", CefrLevel.A2, "comfortable", "удобный, комфортный", "/ˈkʌmftəbl/",
            "These safety shoes are comfortable enough for a long shift.", "Эти защитные ботинки достаточно удобны для долгой смены.",
            "Может описывать одежду, мебель, условия работы и самочувствие.",
            "uncomfortable, convenient, cozy",
        ),
        VocabularySeed(
            "everyday_available", "everyday", CefrLevel.A2_PLUS, "available", "доступный, свободный", "/əˈveɪləbl/",
            "The engineer is available after 2 p.m.", "Инженер свободен после 14:00.",
            "О человеке — свободен; о товаре или ресурсе — доступен.",
            "unavailable, free, accessible",
        ),
        VocabularySeed(
            "everyday_get_used_to", "everyday", CefrLevel.B1, "get used to", "привыкать к", "/ɡet juːst tə/",
            "It took me a month to get used to the night shift.", "Мне понадобился месяц, чтобы привыкнуть к ночной смене.",
            "После get used to нужен -ing: get used to working. Не путать с used to do (раньше делал).",
            "adjust to, adapt to, be used to",
        ),
        VocabularySeed(
            "everyday_run_out_of", "everyday", CefrLevel.A2_PLUS, "run out of", "закончиться, исчерпать запас", "/rʌn aʊt əv/",
            "We ran out of fuses during the test.", "У нас закончились предохранители во время проверки.",
            "Фразовый глагол: субъект теряет запас чего-либо. Часто используется на работе.",
            "use up, be out of, exhaust",
        ),
        VocabularySeed(
            "everyday_look_forward_to", "everyday", CefrLevel.B1, "look forward to", "с нетерпением ждать", "/lʊk ˈfɔːwəd tə/",
            "I look forward to working with your team.", "Я с нетерпением жду работы с вашей командой.",
            "После to нужен -ing: look forward to meeting you. Часто в письмах.",
            "anticipate, await, be excited about",
        ),

        // Work and professional English
        VocabularySeed(
            "work_deadline", "work", CefrLevel.A2_PLUS, "deadline", "срок сдачи, дедлайн", "/ˈdedlaɪn/",
            "The deadline for the calibration report is Friday.", "Срок сдачи отчёта о калибровке — пятница.",
            "Конкретный срок, к которому задача должна быть выполнена.",
            "due date, time limit, target date",
        ),
        VocabularySeed(
            "work_task", "work", CefrLevel.A2, "task", "задача", "/tɑːsk/",
            "My first task today is to check the pressure sensor.", "Моя первая задача сегодня — проверить датчик давления.",
            "Небольшая конкретная работа. Work — более общее понятие.",
            "job, assignment, duty",
        ),
        VocabularySeed(
            "work_report", "work", CefrLevel.A2, "report", "отчёт, доклад", "/rɪˈpɔːt/",
            "I sent the inspection report to my supervisor.", "Я отправил отчёт о проверке руководителю.",
            "Документ с результатами или официальное сообщение.",
            "summary, document, record",
        ),
        VocabularySeed(
            "work_schedule", "work", CefrLevel.A2_PLUS, "schedule", "график, расписание", "/ˈʃedjuːl/",
            "My schedule changes every week.", "Мой график меняется каждую неделю.",
            "В США произносят /ˈskedʒuːl/. В британском варианте — /ˈʃedjuːl/.",
            "timetable, plan, roster",
        ),
        VocabularySeed(
            "work_colleague", "work", CefrLevel.A2, "colleague", "коллега", "/ˈkɒliːɡ/",
            "My colleague helped me find the fault.", "Мой коллега помог мне найти неисправность.",
            "Человек, с которым вы работаете. Colleague — нейтрально и профессионально.",
            "coworker, teammate, workmate",
        ),
        VocabularySeed(
            "work_shift", "work", CefrLevel.A2, "shift", "смена", "/ʃɪft/",
            "I work the night shift twice a week.", "Я работаю в ночную смену дважды в неделю.",
            "Рабочий период: day shift, night shift, morning shift.",
            "work period, rotation",
        ),
        VocabularySeed(
            "work_supervisor", "work", CefrLevel.A2_PLUS, "supervisor", "руководитель, начальник", "/ˈsuːpəvaɪzə/",
            "Ask your supervisor before changing the setting.", "Спросите руководителя перед изменением настройки.",
            "Тот, кто контролирует работу и может давать указания.",
            "manager, team lead, foreman",
        ),
        VocabularySeed(
            "work_responsible", "work", CefrLevel.A2_PLUS, "responsible for", "ответственный за", "/rɪˈspɒnsəbl fɔː/",
            "I'm responsible for equipment calibration.", "Я отвечаю за калибровку оборудования.",
            "Ответственность за задачу или область. Не говорят «responsible of».",
            "in charge of, accountable for",
        ),
        VocabularySeed(
            "work_improve", "work", CefrLevel.A2_PLUS, "improve", "улучшать, совершенствовать", "/ɪmˈpruːv/",
            "We need to improve the maintenance process.", "Нам нужно улучшить процесс обслуживания.",
            "Становиться лучше или делать лучше.",
            "develop, upgrade, enhance",
        ),
        VocabularySeed(
            "work_overtime", "work", CefrLevel.A2_PLUS, "overtime", "сверхурочная работа", "/ˈəʊvətaɪm/",
            "I worked three hours of overtime yesterday.", "Вчера я отработал три часа сверхурочно.",
            "Время после обычной смены, обычно оплачивается отдельно.",
            "extra hours, after-hours work",
        ),

        // Technology and computers
        VocabularySeed(
            "tech_device", "technology", CefrLevel.A2, "device", "устройство, прибор", "/dɪˈvaɪs/",
            "This device measures temperature and pressure.", "Этот прибор измеряет температуру и давление.",
            "Любое техническое устройство. Не путать с devise — придумывать.",
            "instrument, unit, gadget",
        ),
        VocabularySeed(
            "tech_software", "technology", CefrLevel.A2, "software", "программное обеспечение", "/ˈsɒftweə/",
            "The software must be updated before use.", "Программное обеспечение нужно обновить перед использованием.",
            "Неисчисляемое существительное: software, без «a software».",
            "program, application, app",
        ),
        VocabularySeed(
            "tech_hardware", "technology", CefrLevel.A2_PLUS, "hardware", "аппаратное обеспечение, железо", "/ˈhɑːdweə/",
            "The problem is in the hardware, not in the software.", "Проблема в аппаратном обеспечении, а не в программе.",
            "Физические компоненты компьютера или системы.",
            "equipment, components, physical parts",
        ),
        VocabularySeed(
            "tech_network", "technology", CefrLevel.A2, "network", "сеть", "/ˈnetwɜːk/",
            "The controller is not connected to the network.", "Контроллер не подключён к сети.",
            "Может быть компьютерная сеть или сеть устройств.",
            "connection, system, infrastructure",
        ),
        VocabularySeed(
            "tech_update", "technology", CefrLevel.A2_PLUS, "update", "обновление; обновлять", "/ˈʌpdeɪt/",
            "The update fixed the connection error.", "Обновление исправило ошибку соединения.",
            "Как существительное — обновление; как глагол — update /ʌpˈdeɪt/.",
            "upgrade, patch, refresh",
        ),
        VocabularySeed(
            "tech_backup", "technology", CefrLevel.A2_PLUS, "backup", "резервная копия", "/ˈbækʌp/",
            "Make a backup before you change the configuration.", "Сделайте резервную копию перед изменением конфигурации.",
            "Копия данных для восстановления. Backup — существительное; back up — глагол.",
            "copy, reserve, snapshot",
        ),
        VocabularySeed(
            "tech_troubleshoot", "technology", CefrLevel.B1, "troubleshoot", "искать и устранять неисправности", "/ˈtrʌblʃuːt/",
            "We troubleshoot the system step by step.", "Мы ищем неисправности в системе шаг за шагом.",
            "Практически ваш основной рабочий глагол. От него: troubleshooting.",
            "diagnose, investigate, debug",
        ),
        VocabularySeed(
            "tech_install", "technology", CefrLevel.A2, "install", "устанавливать", "/ɪnˈstɔːl/",
            "Install the driver before you connect the device.", "Установите драйвер перед подключением устройства.",
            "Software или оборудование. Installation — установка.",
            "set up, mount, configure",
        ),
        VocabularySeed(
            "tech_password", "technology", CefrLevel.A2, "password", "пароль", "/ˈpɑːswɜːd/",
            "I forgot my password and had to reset it.", "Я забыл пароль и мне пришлось его сбросить.",
            "Слово password — одно слово, ударение на первый слог.",
            "passcode, credentials, login",
        ),
        VocabularySeed(
            "tech_keyboard", "technology", CefrLevel.A2, "keyboard", "клавиатура", "/ˈkiːbɔːd/",
            "The keyboard is not responding.", "Клавиатура не отвечает.",
            "Key + board. Похожие слова: keypad, shortcut, input.",
            "keypad, input device",
        ),

        // Music and entertainment
        VocabularySeed(
            "music_playlist", "music", CefrLevel.A2, "playlist", "плейлист", "/ˈpleɪlɪst/",
            "I made a playlist for long calibration shifts.", "Я составил плейлист для долгих смен с калибровкой.",
            "Список песен для прослушивания.",
            "track list, queue, mix",
        ),
        VocabularySeed(
            "music_concert", "music", CefrLevel.A2, "concert", "концерт", "/ˈkɒnsət/",
            "We went to a concert on Saturday.", "В субботу мы ходили на концерт.",
            "At a concert — на концерте. Не «on the concert».",
            "show, live performance, gig",
        ),
        VocabularySeed(
            "music_lyrics", "music", CefrLevel.A2_PLUS, "lyrics", "текст песни", "/ˈlɪrɪks/",
            "I don't understand the lyrics, but I like the tune.", "Я не понимаю текст, но мне нравится мелодия.",
            "Обычно во множественном числе: the lyrics of the song.",
            "words, text, verse",
        ),
        VocabularySeed(
            "music_tune", "music", CefrLevel.A2, "tune", "мелодия, настроить", "/tjuːn/",
            "That tune is stuck in my head.", "Эта мелодия застряла у меня в голове.",
            "Как существительное — мелодия; как глагол — настраивать (tune a guitar).",
            "melody, song, pitch",
        ),
        VocabularySeed(
            "music_perform", "music", CefrLevel.A2_PLUS, "perform", "выступать, исполнять", "/pəˈfɔːm/",
            "The band will perform at the festival.", "Группа выступит на фестивале.",
            "О музыке, спектакле или публичном выступлении.",
            "play, act, present",
        ),
        VocabularySeed(
            "music_audience", "music", CefrLevel.A2_PLUS, "audience", "публика, аудитория", "/ˈɔːdiəns/",
            "The audience liked the new song.", "Публике понравилась новая песня.",
            "Люди, которые смотрят или слушают выступление.",
            "listeners, spectators, crowd",
        ),
        VocabularySeed(
            "music_instrument", "music", CefrLevel.A2, "instrument", "музыкальный инструмент", "/ˈɪnstrəmənt/",
            "Can you play any musical instrument?", "Ты умеешь играть на каком-нибудь музыкальном инструменте?",
            "Play the guitar/piano — с артиклем the.",
            "tool, device, guitar",
        ),
        VocabularySeed(
            "music_record", "music", CefrLevel.B1, "record", "записывать; запись", "/rɪˈkɔːd/",
            "We recorded the whole session on my laptop.", "Мы записали всю сессию на мой ноутбук.",
            "Глагол: record /rɪˈkɔːd/. Существительное: record /ˈrekɔːd/.",
            "capture, tape, save",
        ),
        VocabularySeed(
            "music_sound", "music", CefrLevel.A2, "sound", "звук; звучать", "/saʊnd/",
            "That sound may indicate a mechanical problem.", "Этот звук может указывать на механическую проблему.",
            "Полезно при диагностике: a strange sound, a clicking sound.",
            "noise, tone, audio",
        ),
        VocabularySeed(
            "music_favourite", "music", CefrLevel.A2, "favourite", "любимый", "/ˈfeɪvərɪt/",
            "My favourite band is from Manchester.", "Моя любимая группа из Манчестера.",
            "Британское написание favourite; американское favorite.",
            "best-loved, preferred, top",
        ),

        // Travel and transport
        VocabularySeed(
            "travel_journey", "travel", CefrLevel.A2_PLUS, "journey", "путешествие, поездка", "/ˈdʒɜːni/",
            "The journey to the plant takes two hours.", "Дорога до завода занимает два часа.",
            "Journey — процесс поездки; trip — поездка с целью; travel — путешествия в целом.",
            "trip, route, travel",
        ),
        VocabularySeed(
            "travel_flight", "travel", CefrLevel.A2, "flight", "авиарейс, полёт", "/flaɪt/",
            "My flight was delayed by two hours.", "Мой рейс задержали на два часа.",
            "Flight — рейс. Fly — летать.",
            "plane, departure, route",
        ),
        VocabularySeed(
            "travel_luggage", "travel", CefrLevel.A2, "luggage", "багаж", "/ˈlʌɡɪdʒ/",
            "I only have hand luggage with me.", "У меня с собой только ручная кладь.",
            "Неисчисляемое: luggage, not luggages. A piece of luggage.",
            "baggage, bags, suitcase",
        ),
        VocabularySeed(
            "travel_boarding_pass", "travel", CefrLevel.A2_PLUS, "boarding pass", "посадочный талон", "/ˈbɔːdɪŋ pɑːs/",
            "Show your boarding pass at the gate.", "Покажите посадочный талон у выхода на посадку.",
            "Документ для посадки на самолёт.",
            "ticket, pass, gate pass",
        ),
        VocabularySeed(
            "travel_departure", "travel", CefrLevel.A2_PLUS, "departure", "отправление, вылет", "/dɪˈpɑːtʃə/",
            "The departure gate has changed.", "Выход на посадку изменился.",
            "Противоположность — arrival. Departure time = время отправления.",
            "leaving, takeoff, exit",
        ),
        VocabularySeed(
            "travel_arrive", "travel", CefrLevel.A2, "arrive", "прибывать", "/əˈraɪv/",
            "We arrived at the airport early.", "Мы приехали в аэропорт рано.",
            "Arrive at a place / arrive in a city or country. Не «arrive to».",
            "reach, get to, land",
        ),
        VocabularySeed(
            "travel_ticket", "travel", CefrLevel.A2, "ticket", "билет", "/ˈtɪkɪt/",
            "I booked the ticket online.", "Я забронировал билет онлайн.",
            "Для транспорта, мероприятия или поездки.",
            "pass, fare, booking",
        ),
        VocabularySeed(
            "travel_passport", "travel", CefrLevel.A2, "passport", "паспорт", "/ˈpɑːspɔːt/",
            "Check that your passport is still valid.", "Проверьте, что ваш паспорт ещё действителен.",
            "Документ для международных поездок.",
            "ID, document, travel document",
        ),
        VocabularySeed(
            "travel_delay", "travel", CefrLevel.A2_PLUS, "delay", "задержка; задерживать", "/dɪˈleɪ/",
            "There is a 30-minute delay on the train.", "Поезд задерживается на 30 минут.",
            "Delay — существительное и глагол. Delayed — задержанный.",
            "hold-up, postpone, late",
        ),
        VocabularySeed(
            "travel_book", "travel", CefrLevel.A2_PLUS, "book", "бронировать", "/bʊk/",
            "I need to book a hotel near the plant.", "Мне нужно забронировать отель рядом с заводом.",
            "Book = бронировать. Booking = бронирование.",
            "reserve, schedule, arrange",
        ),

        // Family and daily activities
        VocabularySeed(
            "family_relatives", "family", CefrLevel.A2, "relatives", "родственники", "/ˈrelətɪvz/",
            "My relatives live in another city.", "Мои родственники живут в другом городе.",
            "Члены семьи, не только родители и дети.",
            "family members, relations, kin",
        ),
        VocabularySeed(
            "family_childhood", "family", CefrLevel.A2_PLUS, "childhood", "детство", "/ˈtʃaɪldhʊd/",
            "I spent my childhood in a small town.", "Я провёл детство в маленьком городе.",
            "Child + hood. In childhood = в детстве.",
            "early years, youth",
        ),
        VocabularySeed(
            "family_housework", "family", CefrLevel.A2, "housework", "работа по дому", "/ˈhaʊswɜːk/",
            "We share the housework at home.", "Дома мы делим работу по дому.",
            "Неисчисляемое: do housework, без артикля.",
            "chores, cleaning, household tasks",
        ),
        VocabularySeed(
            "family_neighbourhood", "family", CefrLevel.A2_PLUS, "neighbourhood", "район, окрестности", "/ˈneɪbəhʊd/",
            "The neighbourhood is quiet and safe.", "Район тихий и безопасный.",
            "Американское написание neighborhood.",
            "area, district, community",
        ),
        VocabularySeed(
            "family_wedding", "family", CefrLevel.A2, "wedding", "свадьба", "/ˈwedɪŋ/",
            "My sister's wedding is next month.", "Свадьба моей сестры в следующем месяце.",
            "Get married = жениться/выходить замуж; wedding = свадьба.",
            "marriage, ceremony, celebration",
        ),
        VocabularySeed(
            "family_bring_up", "family", CefrLevel.B1, "bring up", "воспитывать (ребёнка)", "/brɪŋ ʌp/",
            "She was brought up by her grandparents.", "Её воспитывали бабушка и дедушка.",
            "Фразовый глагол с объектом в середине: bring children up / bring them up.",
            "raise, care for, educate",
        ),
        VocabularySeed(
            "family_look_after", "family", CefrLevel.A2, "look after", "заботиться, присматривать", "/lʊk ˈɑːftə/",
            "I look after my dog and my plants.", "Я забочусь о своей собаке и растениях.",
            "Заботиться о человеке, животном или вещи.",
            "take care of, care for, watch",
        ),
        VocabularySeed(
            "family_spend_time", "family", CefrLevel.A2, "spend time", "проводить время", "/spend taɪm/",
            "I spend time with my family at weekends.", "По выходным я провожу время с семьёй.",
            "Spend time + with someone / on something / doing something.",
            "pass time, hang out, devote time",
        ),
        VocabularySeed(
            "family_grown_up", "family", CefrLevel.A2_PLUS, "grown-up", "взрослый", "/ˈɡrəʊnʌp/",
            "My children are already grown-up.", "Мои дети уже взрослые.",
            "Как прилагательное — взрослый; как существительное — взрослый человек.",
            "adult, mature, older",
        ),
        VocabularySeed(
            "family_daily_routine", "family", CefrLevel.A2_PLUS, "daily routine", "распорядок дня", "/ˈdeɪli ruːˈtiːn/",
            "My daily routine starts with a cup of coffee.", "Мой распорядок дня начинается с чашки кофе.",
            "Повседневные действия в определённом порядке.",
            "schedule, habits, day-to-day life",
        ),

        // Food and restaurants
        VocabularySeed(
            "food_menu", "food", CefrLevel.A2, "menu", "меню", "/ˈmenjuː/",
            "Could I see the menu, please?", "Можно мне посмотреть меню?",
            "Меню в ресторане или список функций в программе — тоже menu.",
            "list, options, carte",
        ),
        VocabularySeed(
            "food_order", "food", CefrLevel.A2, "order", "заказывать; заказ", "/ˈɔːdə/",
            "I'd like to order the soup and a coffee.", "Я хотел бы заказать суп и кофе.",
            "Order food = заказывать еду. I'd like = вежливая форма.",
            "request, choose, ask for",
        ),
        VocabularySeed(
            "food_bill", "food", CefrLevel.A2, "bill", "счёт", "/bɪl/",
            "Could we have the bill, please?", "Можно нам счёт, пожалуйста?",
            "В американском английском чаще check.",
            "check, invoice, total",
        ),
        VocabularySeed(
            "food_tip", "food", CefrLevel.A2, "tip", "чаевые; совет", "/tɪp/",
            "We left a small tip for the waiter.", "Мы оставили небольшие чаевые официанту.",
            "Tip = чаевые или полезный совет. Контекст подскажет.",
            "gratuity, advice, hint",
        ),
        VocabularySeed(
            "food_delicious", "food", CefrLevel.A2, "delicious", "очень вкусный", "/dɪˈlɪʃəs/",
            "The soup was absolutely delicious.", "Суп был абсолютно восхитителен.",
            "Сильнее, чем tasty. Обычно о еде и напитках.",
            "tasty, wonderful, good",
        ),
        VocabularySeed(
            "food_spicy", "food", CefrLevel.A2, "spicy", "острый (о еде)", "/ˈspaɪsi/",
            "Is this dish spicy or mild?", "Это блюдо острое или не очень?",
            "Spicy — с пряностями/острый. Sharp — острый (о ноже).",
            "hot, peppery, seasoned",
        ),
        VocabularySeed(
            "food_boiled", "food", CefrLevel.A2, "boiled", "вареный", "/bɔɪld/",
            "I'll have boiled potatoes and chicken.", "Я буду варёную картошку и курицу.",
            "Boil — кипятить/варить. Boiled egg = варёное яйцо.",
            "cooked, steamed, poached",
        ),
        VocabularySeed(
            "food_fried", "food", CefrLevel.A2, "fried", "жареный", "/fraɪd/",
            "Fried food is not always healthy.", "Жареная еда не всегда полезная.",
            "Fry — жарить. Fried rice, fried eggs.",
            "grilled, cooked, sautéed",
        ),
        VocabularySeed(
            "food_dessert", "food", CefrLevel.A2, "dessert", "десерт", "/dɪˈzɜːt/",
            "Would you like some dessert?", "Хотите десерт?",
            "Dessert — десерт; desert — пустыня. Ударение в dessert на второй слог.",
            "sweet, pudding, cake",
        ),
        VocabularySeed(
            "food_vegetarian", "food", CefrLevel.A2_PLUS, "vegetarian", "вегетарианский; вегетарианец", "/ˌvedʒəˈteəriən/",
            "They have a good vegetarian option on the menu.", "У них в меню есть хорошее вегетарианское блюдо.",
            "Vegetarian — без мяса. Vegan — без продуктов животного происхождения.",
            "meat-free, plant-based, vegan",
        ),

        // Communication and social situations
        VocabularySeed(
            "comm_apologize", "communication", CefrLevel.A2_PLUS, "apologize", "извиняться", "/əˈpɒlədʒaɪz/",
            "I apologize for the delay.", "Я извиняюсь за задержку.",
            "Apologize for something / to someone. Не «apologize you».",
            "say sorry, express regret",
        ),
        VocabularySeed(
            "comm_explain", "communication", CefrLevel.A2, "explain", "объяснять", "/ɪkˈspleɪn/",
            "Could you explain how this sensor works?", "Не могли бы вы объяснить, как работает этот датчик?",
            "Explain something to someone. Не «explain me».",
            "describe, clarify, show",
        ),
        VocabularySeed(
            "comm_suggest", "communication", CefrLevel.A2_PLUS, "suggest", "предлагать, советовать", "/səˈdʒest/",
            "I suggest checking the connection first.", "Я предлагаю сначала проверить соединение.",
            "Suggest + -ing или suggest that + clause. Не «suggest me».",
            "recommend, propose, advise",
        ),
        VocabularySeed(
            "comm_agree", "communication", CefrLevel.A2, "agree", "соглашаться", "/əˈɡriː/",
            "I agree with your plan.", "Я согласен с вашим планом.",
            "Agree with a person/idea; agree to a proposal; agree on a decision.",
            "consent, accept, approve",
        ),
        VocabularySeed(
            "comm_disagree", "communication", CefrLevel.A2_PLUS, "disagree", "не соглашаться", "/ˌdɪsəˈɡriː/",
            "I'm afraid I disagree with that approach.", "Боюсь, я не согласен с таким подходом.",
            "Вежливое несогласие часто начинают с I'm afraid или I see your point, but…",
            "oppose, differ, object",
        ),
        VocabularySeed(
            "comm_interrupt", "communication", CefrLevel.B1, "interrupt", "перебивать", "/ˌɪntəˈrʌpt/",
            "Sorry to interrupt, but the machine has stopped.", "Извините, что перебиваю, но машина остановилась.",
            "Interrupt someone — перебить. Вежливая форма: Sorry to interrupt.",
            "cut in, break in, disturb",
        ),
        VocabularySeed(
            "comm_polite", "communication", CefrLevel.A2_PLUS, "polite", "вежливый", "/pəˈlaɪt/",
            "It is polite to say thank you when you receive help.", "Вежливо сказать спасибо, когда тебе помогают.",
            "Polite — вежливый; politely — вежливо.",
            "courteous, respectful, kind",
        ),
        VocabularySeed(
            "comm_misunderstanding", "communication", CefrLevel.B1, "misunderstanding", "недопонимание", "/ˌmɪsʌndəˈstændɪŋ/",
            "There was a misunderstanding about the deadline.", "Произошло недопонимание насчёт срока.",
            "Misunderstanding between people; misunderstand — неправильно понять.",
            "confusion, mistake, misinterpretation",
        ),
        VocabularySeed(
            "comm_keep_in_touch", "communication", CefrLevel.B1, "keep in touch", "поддерживать связь", "/kiːp ɪn tʌtʃ/",
            "Let's keep in touch after the project.", "Давайте поддерживать связь после проекта.",
            "Неформальная фраза в письмах и разговорах.",
            "stay in contact, communicate",
        ),
        VocabularySeed(
            "comm_get_in_touch", "communication", CefrLevel.B1, "get in touch", "связаться", "/ɡet ɪn tʌtʃ/",
            "Please get in touch if you have any questions.", "Пожалуйста, свяжитесь со мной, если у вас есть вопросы.",
            "Get in touch with someone = связаться с кем-то.",
            "contact, reach out, call",
        ),
    )
}
