package ua.sportbook.util

import ua.sportbook.data.model.Category
import ua.sportbook.data.model.DayOfWeek
import ua.sportbook.data.model.SportClass

object SeedData {
    val classes = listOf(
        SportClass(title="Ранкова йога",       description="Розслаблення та розтяжка для початку дня",  category=Category.YOGA,     trainer="Олена Мороз",   dayOfWeek=DayOfWeek.MON, timeStart="07:30", durationMin=60, capacity=15, enrolled=12),
        SportClass(title="Аквааеробіка",        description="Інтенсивне тренування у воді",              category=Category.SWIMMING, trainer="Іван Ковальчук",dayOfWeek=DayOfWeek.MON, timeStart="10:00", durationMin=45, capacity=20, enrolled=18),
        SportClass(title="Бокс для початківців",description="Базова техніка ударів та захисту",          category=Category.BOXING,   trainer="Микола Бойко",  dayOfWeek=DayOfWeek.TUE, timeStart="18:00", durationMin=60, capacity=12, enrolled=8),
        SportClass(title="Пілатес",             description="Зміцнення м'язів кора та постави",          category=Category.PILATES,  trainer="Тетяна Ляш",    dayOfWeek=DayOfWeek.TUE, timeStart="19:30", durationMin=55, capacity=10, enrolled=7),
        SportClass(title="Кросфіт",             description="Функціональний тренінг з власною вагою",    category=Category.CROSSFIT, trainer="Дмитро Ткач",   dayOfWeek=DayOfWeek.WED, timeStart="07:00", durationMin=50, capacity=16, enrolled=16),
        SportClass(title="Фітнес Степ",         description="Аеробне тренування зі степ-платформою",     category=Category.FITNESS,  trainer="Наталя Гриценко",dayOfWeek=DayOfWeek.WED,timeStart="17:00", durationMin=50, capacity=18, enrolled=11),
        SportClass(title="Плавання (дорослі)",   description="Удосконалення техніки плавання",            category=Category.SWIMMING, trainer="Іван Ковальчук",dayOfWeek=DayOfWeek.THU, timeStart="08:00", durationMin=60, capacity=20, enrolled=14),
        SportClass(title="Хатха-йога",           description="Класична йога для всіх рівнів",             category=Category.YOGA,     trainer="Олена Мороз",   dayOfWeek=DayOfWeek.THU, timeStart="19:00", durationMin=75, capacity=15, enrolled=9),
        SportClass(title="Бокс Pro",             description="Просунутий рівень — спаринги та тактика",   category=Category.BOXING,   trainer="Микола Бойко",  dayOfWeek=DayOfWeek.FRI, timeStart="18:30", durationMin=90, capacity=10, enrolled=6),
        SportClass(title="TRX & Функціональний", description="Силові вправи на петлях TRX",               category=Category.CROSSFIT, trainer="Дмитро Ткач",   dayOfWeek=DayOfWeek.FRI, timeStart="07:30", durationMin=45, capacity=14, enrolled=10),
        SportClass(title="Ранкове плавання",      description="Стартові занурення у тиші",                category=Category.SWIMMING, trainer="Світлана Пець", dayOfWeek=DayOfWeek.SAT, timeStart="08:00", durationMin=60, capacity=25, enrolled=20),
        SportClass(title="Power Yoga",            description="Динамічна йога з елементами сили",          category=Category.YOGA,     trainer="Олена Мороз",   dayOfWeek=DayOfWeek.SAT, timeStart="10:00", durationMin=60, capacity=12, enrolled=12),
        SportClass(title="Загальна фізична підготовка", description="Комплексне тренування тіла",          category=Category.FITNESS,  trainer="Василь Кравець",dayOfWeek=DayOfWeek.SUN, timeStart="11:00", durationMin=60, capacity=20, enrolled=5),
        SportClass(title="Пілатес для спини",     description="Спеціальний курс для здоров'я хребта",      category=Category.PILATES,  trainer="Тетяна Ляш",    dayOfWeek=DayOfWeek.SUN, timeStart="12:30", durationMin=55, capacity=8,  enrolled=8),
    )
}
