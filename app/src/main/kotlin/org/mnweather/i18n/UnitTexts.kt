package org.mnweather.i18n

import org.mnweather.data.AppLang

/** Which measure a [unitExplanation] is for. */
enum class UnitTopic { TEMPERATURE, WIND, PRESSURE, VISIBILITY, PRECIPITATION }

/**
 * What each unit is and where it's used, for the Units page. Like the weather guide, traditional
 * script shows the Cyrillic text: longer prose needs a fluent writer of the script.
 */
fun unitExplanation(topic: UnitTopic, lang: AppLang): String = if (lang == AppLang.ENGLISH) {
    when (topic) {
        UnitTopic.TEMPERATURE -> "°C (Celsius) is used in Mongolia and most of the world: water freezes at 0° and boils at 100°. " +
            "°F (Fahrenheit) is used in the United States: water freezes at 32° and boils at 212°. At −40° the two scales meet."
        UnitTopic.WIND -> "Mongolian forecasts give wind in metres per second. km/h is used on European road signs and forecasts, " +
            "mph in the US and UK, and knots (nautical miles per hour) at sea and in aviation. A breeze that keeps leaves moving is " +
            "about 3–5 m/s; from about 15 m/s, walking against the wind is hard."
        UnitTopic.PRESSURE -> "hPa (hectopascal) is the international unit, the same as the millibar. mmHg is how high a column of " +
            "mercury rises in a barometer, long used in Mongolia and Russia; inHg is the same in inches, used in the US. Normal " +
            "sea-level pressure is 1013 hPa."
        UnitTopic.VISIBILITY -> "How far you can see clearly. A mile is 1.609 km. In fog, visibility falls below 1 km (0.6 mi)."
        UnitTopic.PRECIPITATION -> "1 mm of rain means a litre of water fell on every square metre. An inch is 25.4 mm. Snow is " +
            "measured as the water it melts to: 1 mm of that is roughly 1 cm of fresh snow, though dry Mongolian snow can be fluffier."
    }
} else {
    when (topic) {
        UnitTopic.TEMPERATURE -> "°C (Цельсий)-ийг Монгол болон дэлхийн ихэнх оронд хэрэглэдэг: ус 0°-т хөлдөж, 100°-т буцалдаг. " +
            "°F (Фаренгейт)-ийг АНУ-д хэрэглэдэг: ус 32°-т хөлдөж, 212°-т буцалдаг. −40°-т хоёр хэмжүүр тэнцдэг."
        UnitTopic.WIND -> "Монголын цаг агаарын мэдээнд салхийг секундэд метрээр (м/с) өгдөг. км/ц-ийг Европын замын тэмдэг, " +
            "мэдээнд, миль/ц-ийг АНУ, Их Британид, зангилааг (цагт далайн миль) далай, нисэхэд хэрэглэдэг. Модны навч хөдөлгөх " +
            "сэвшээ салхи 3–5 м/с орчим; 15 орчим м/с-ээс салхины эсрэг алхахад хэцүү болдог."
        UnitTopic.PRESSURE -> "hPa (гектопаскаль) нь олон улсын нэгж бөгөөд миллибартай тэнцүү. Мм м.у.б нь барометрийн мөнгөн усны " +
            "багана хэр өндөр өргөгдөхийг заадаг бөгөөд Монгол, Орост удаан хэрэглэж ирсэн; inHg нь үүнтэй адил, инчээр, АНУ-д " +
            "хэрэглэдэг. Далайн түвшний хэвийн даралт 1013 hPa."
        UnitTopic.VISIBILITY -> "Хэр хол тод харагдахыг заана. 1 миль = 1.609 км. Манантай үед үзэгдэх орчин 1 км-ээс (0.6 миль) доош буурдаг."
        UnitTopic.PRECIPITATION -> "1 мм бороо гэдэг нь квадрат метр бүрт нэг литр ус унасан гэсэн үг. 1 инч = 25.4 мм. Цасыг " +
            "хайлуулсан усаар нь хэмждэг: түүний 1 мм нь шинэ цасны 1 см орчим, гэхдээ Монголын хуурай цас илүү хөвсгөр байж болно."
    }
}
