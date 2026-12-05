package com.anton.englishclass.learning

import com.anton.englishclass.domain.CefrLevel

data class PronunciationPhrase(
    val id: String,
    val phrase: String,
    val translationRu: String,
    val focus: String,
    val tipRu: String,
)

object PronunciationContent {
    val phrases: List<PronunciationPhrase> = listOf(
        PronunciationPhrase(
            id = "pron_th",
            phrase = "I think this machine is working.",
            translationRu = "Я думаю, эта машина работает.",
            focus = "/θ/ — think, machine, working",
            tipRu = "Кончик языка слегка между зубами, воздух проходит свободно. Не заменяйте /θ/ на /s/ или /f/. Потренируйтесь: think — sink — thick — sick.",
        ),
        PronunciationPhrase(
            id = "pron_dh",
            phrase = "The weather is rather cold today.",
            translationRu = "Погода сегодня довольно холодная.",
            focus = "/ð/ — the, weather, rather",
            tipRu = "Звонкий аналог /θ/: язык между зубами, голос включён. Не произносите /z/ или /d/. Сравните: they — day, then — den.",
        ),
        PronunciationPhrase(
            id = "pron_w_v",
            phrase = "We work with valves and wires.",
            translationRu = "Мы работаем с клапанами и проводами.",
            focus = "/w/ и /v/ — we, work, valves, wires",
            tipRu = "/w/ — губы округлены, зубы не касаются губы. /v/ — верхние зубы касаются нижней губы, голос включён. Не говорите «вэ» вместо we.",
        ),
        PronunciationPhrase(
            id = "pron_i_long",
            phrase = "Please leave the lid on the table.",
            translationRu = "Пожалуйста, оставьте крышку на столе.",
            focus = "/iː/ и /ɪ/ — leave / live, lid",
            tipRu = "/iː/ — долгий, напряжённый звук: leave, need. /ɪ/ — короткий, расслабленный: live, lid, sit. Долгота здесь меняет смысл слова.",
        ),
        PronunciationPhrase(
            id = "pron_calibrate",
            phrase = "I need to calibrate the pressure sensor.",
            translationRu = "Мне нужно откалибровать датчик давления.",
            focus = "Ударение: CA-li-brate, SEN-sor",
            tipRu = "В calibrate ударение на первом слоге: /ˈkælɪbreɪt/. В sensor — на первом: /ˈsensə/. Не делайте все слоги одинаково сильными.",
        ),
        PronunciationPhrase(
            id = "pron_request",
            phrase = "Could you send me the report?",
            translationRu = "Не могли бы вы отправить мне отчёт?",
            focus = "Вежливая интонация и связки",
            tipRu = "Could you звучит как единый блок: /kʊdʒə/. Голос мягко повышается в конце. Вежливая просьба — не приказ.",
        ),
        PronunciationPhrase(
            id = "pron_s_sh",
            phrase = "She sells safety equipment.",
            translationRu = "Она продаёт оборудование для безопасности.",
            focus = "/s/ и /ʃ/ — sells, she, safety",
            tipRu = "/ʃ/ — губы немного вперёд, как при «ш», но мягче: she, shop. /s/ — язык у альвеол, без округления губ: sells, safety.",
        ),
        PronunciationPhrase(
            id = "pron_measure",
            phrase = "The measurement is accurate.",
            translationRu = "Измерение точное.",
            focus = "/e/ и ударение: MEAS-ure-ment, AC-cu-rate",
            tipRu = "Measurement: /ˈmeʒəmənt/, ударение на первый слог. Accurate: /ˈækjərət/, звук /æ/ — между русскими «э» и «а».",
        ),
    )
}

data class OfflineQuestion(val en: String, val ru: String)

data class ConversationScenario(
    val id: String,
    val titleEn: String,
    val titleRu: String,
    val descriptionRu: String,
    val level: CefrLevel,
    val aiTopicEn: String,
    val questions: List<OfflineQuestion>,
)

object ConversationContent {
    val scenarios: List<ConversationScenario> = listOf(
        ConversationScenario(
            id = "at_work",
            titleEn = "At Work",
            titleRu = "На работе",
            descriptionRu = "Расскажите о своих обязанностях и типичном дне.",
            level = CefrLevel.A2_PLUS,
            aiTopicEn = "a normal working day at a technical job",
            questions = listOf(
                OfflineQuestion("Hi! What do you do at work?", "Привет! Чем ты занимаешься на работе?"),
                OfflineQuestion("What is the most interesting part of your job?", "Что самое интересное в твоей работе?"),
                OfflineQuestion("How do you usually start your working day?", "Как ты обычно начинаешь рабочий день?"),
                OfflineQuestion("What would you like to improve in your job?", "Что бы ты хотел улучшить в своей работе?"),
            ),
        ),
        ConversationScenario(
            id = "colleagues",
            titleEn = "Talking to Colleagues",
            titleRu = "Разговор с коллегами",
            descriptionRu = "Поприветствуйте коллегу, обсудите планы и попросите помощи.",
            level = CefrLevel.A2_PLUS,
            aiTopicEn = "everyday conversation with colleagues, asking for help and making plans",
            questions = listOf(
                OfflineQuestion("Morning! How are you today?", "Доброе утро! Как ты сегодня?"),
                OfflineQuestion("Are you busy this afternoon? I need a hand with something.", "Ты занят сегодня после обеда? Мне нужна помощь."),
                OfflineQuestion("What are you working on at the moment?", "Над чем ты сейчас работаешь?"),
                OfflineQuestion("Would you like to have lunch together later?", "Хочешь пообедать вместе позже?"),
            ),
        ),
        ConversationScenario(
            id = "troubleshooting",
            titleEn = "Technical Troubleshooting",
            titleRu = "Поиск неисправности",
            descriptionRu = "Опишите проблему, проверьте гипотезы и предложите решение.",
            level = CefrLevel.B1,
            aiTopicEn = "a technical troubleshooting conversation about a machine that stopped working; ask for symptoms, checks and possible causes",
            questions = listOf(
                OfflineQuestion("A machine has stopped working. What do you check first?", "Машина остановилась. Что ты проверяешь в первую очередь?"),
                OfflineQuestion("What are the possible causes of the problem?", "Какие возможные причины проблемы?"),
                OfflineQuestion("Have you found the fault? How did you find it?", "Ты нашёл неисправность? Как ты её нашёл?"),
                OfflineQuestion("How would you explain the solution to a colleague?", "Как бы ты объяснил решение коллеге?"),
            ),
        ),
        ConversationScenario(
            id = "calibration",
            titleEn = "Calibration and Measurements",
            titleRu = "Калибровка и измерения",
            descriptionRu = "Объясните процедуру калибровки и обсудите точность.",
            level = CefrLevel.B1,
            aiTopicEn = "calibration, measurement accuracy and documentation in an industrial setting",
            questions = listOf(
                OfflineQuestion("Could you explain how you calibrate a sensor?", "Не могли бы вы объяснить, как калибруете датчик?"),
                OfflineQuestion("Which instruments do you use for measurements?", "Какие инструменты вы используете для измерений?"),
                OfflineQuestion("What can affect measurement accuracy?", "Что может влиять на точность измерений?"),
                OfflineQuestion("Where do you record the calibration results?", "Где вы записываете результаты калибровки?"),
            ),
        ),
        ConversationScenario(
            id = "restaurant",
            titleEn = "At a Restaurant",
            titleRu = "В ресторане",
            descriptionRu = "Закажите еду, задайте вопросы и вежливо попросите счёт.",
            level = CefrLevel.A2,
            aiTopicEn = "ordering food in a restaurant and asking polite questions",
            questions = listOf(
                OfflineQuestion("Good evening! A table for one or two?", "Добрый вечер! Столик на одного или двоих?"),
                OfflineQuestion("Here is the menu. What would you like to order?", "Вот меню. Что бы вы хотели заказать?"),
                OfflineQuestion("Would you like anything to drink with your meal?", "Хотите что-нибудь выпить к еде?"),
                OfflineQuestion("Would you like to see the dessert menu?", "Хотите посмотреть меню десертов?"),
            ),
        ),
        ConversationScenario(
            id = "shopping",
            titleEn = "Shopping",
            titleRu = "Покупки",
            descriptionRu = "Спросите о размере, цене и наличии товара.",
            level = CefrLevel.A2,
            aiTopicEn = "shopping for clothes or equipment, asking about size, price and availability",
            questions = listOf(
                OfflineQuestion("Hello! Can I help you find something?", "Здравствуйте! Могу помочь что-то найти?"),
                OfflineQuestion("What size are you looking for?", "Какой размер вы ищете?"),
                OfflineQuestion("Would you like to try it on?", "Хотите примерить?"),
                OfflineQuestion("How would you like to pay?", "Как вы хотите оплатить?"),
            ),
        ),
        ConversationScenario(
            id = "travel",
            titleEn = "Travelling",
            titleRu = "Путешествие",
            descriptionRu = "Узнайте информацию о рейсе, багаже и трансфере.",
            level = CefrLevel.A2_PLUS,
            aiTopicEn = "airport and travel situations, asking for information about a flight and luggage",
            questions = listOf(
                OfflineQuestion("Good morning! Where are you travelling today?", "Доброе утро! Куда вы сегодня летите?"),
                OfflineQuestion("Do you have any luggage to check in?", "У вас есть багаж, который нужно сдать?"),
                OfflineQuestion("What time does your flight leave?", "Во сколько вылетает ваш рейс?"),
                OfflineQuestion("How are you getting to your hotel?", "Как вы добираетесь до отеля?"),
            ),
        ),
        ConversationScenario(
            id = "friends",
            titleEn = "Talking with Friends",
            titleRu = "Разговор с друзьями",
            descriptionRu = "Свободный разговор о неделе, планах и интересах.",
            level = CefrLevel.A2_PLUS,
            aiTopicEn = "relaxed conversation between friends about the week, weekend plans and hobbies",
            questions = listOf(
                OfflineQuestion("Hey! How was your week?", "Привет! Как прошла неделя?"),
                OfflineQuestion("What are you doing this weekend?", "Что ты делаешь на этих выходных?"),
                OfflineQuestion("Have you watched or listened to anything good recently?", "Ты недавно смотрел или слушал что-то хорошее?"),
                OfflineQuestion("What would you like to do if you had a free day?", "Что бы ты хотел сделать, если бы у тебя был свободный день?"),
            ),
        ),
        ConversationScenario(
            id = "family",
            titleEn = "Family and Everyday Life",
            titleRu = "Семья и повседневная жизнь",
            descriptionRu = "Расскажите о семье, привычках и распорядке дня.",
            level = CefrLevel.A2,
            aiTopicEn = "family and everyday life, daily routines and household responsibilities",
            questions = listOf(
                OfflineQuestion("Tell me a little about your family.", "Расскажи немного о своей семье."),
                OfflineQuestion("What does a normal evening look like for you?", "Как выглядит твой обычный вечер?"),
                OfflineQuestion("Who usually does the housework in your home?", "Кто обычно делает работу по дому?"),
                OfflineQuestion("How do you spend time together?", "Как вы проводите время вместе?"),
            ),
        ),
        ConversationScenario(
            id = "music",
            titleEn = "Music and Hobbies",
            titleRu = "Музыка и хобби",
            descriptionRu = "Поговорите о любимой музыке, инструментах и концертах.",
            level = CefrLevel.B1,
            aiTopicEn = "music, favourite bands, concerts and hobbies",
            questions = listOf(
                OfflineQuestion("What kind of music do you like?", "Какая музыка тебе нравится?"),
                OfflineQuestion("Is there a song that reminds you of a special moment?", "Есть песня, которая напоминает о важном моменте?"),
                OfflineQuestion("Have you ever been to a live concert?", "Ты когда-нибудь был на живом концерте?"),
                OfflineQuestion("Do you play any musical instrument, or would you like to learn?", "Ты играешь на каком-нибудь инструменте или хотел бы научиться?"),
            ),
        ),
    )

    fun byId(id: String): ConversationScenario? = scenarios.firstOrNull { it.id == id }
}
