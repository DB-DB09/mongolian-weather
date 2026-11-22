package org.mnweather.i18n

import org.mnweather.data.AppLang

/**
 * The "About" pages behind each detail page: what a measure is and what it means for health.
 *
 * Health statements follow the World Health Organization, the US EPA and the US CDC/NIOSH;
 * each page names its sources. Traditional script shows the Cyrillic text: long health advice
 * needs a fluent writer of the script, and wrong advice would be worse than none.
 */
class Explainer(val sections: List<ExplainerSection>, val sources: String)

/** A heading and its paragraphs; lines starting with "•" are shown as a list. */
class ExplainerSection(val heading: String, val body: List<String>, val showMasks: Boolean = false)

enum class Topic { AIR, UV, WIND, HUMIDITY, SUN, PRESSURE, VISIBILITY }

fun explainer(topic: Topic, lang: AppLang): Explainer =
    if (lang == AppLang.ENGLISH) english(topic) else cyrillic(topic)

private fun english(topic: Topic): Explainer = when (topic) {
    Topic.AIR -> Explainer(
        listOf(
            ExplainerSection(
                "What the number means",
                listOf(
                    "The US Air Quality Index (AQI) turns the amounts of several pollutants into one number from 0 to 500. Up to 50 is good. Above 100 the air starts to affect health: first for sensitive people, then for everyone.",
                    "The number shown is for whichever pollutant is worst right now, often fine particles (PM2.5).",
                ),
            ),
            ExplainerSection(
                "What PM2.5 and PM10 are",
                listOf(
                    "PM2.5 are particles 2.5 micrometres across or smaller, about thirty times thinner than a hair. They reach deep into the lungs and can pass into the blood. PM10 are larger particles, such as dust, that mostly stay in the nose, throat and upper airways.",
                    "In Ulaanbaatar, coal and wood burned for heating are a main source in winter, along with traffic. In spring, dust storms raise PM10.",
                ),
            ),
            ExplainerSection(
                "What breathing it does",
                listOf(
                    "Short term: coughing, a sore throat, shortness of breath, and flare-ups of asthma and of heart and lung disease.",
                    "Long term, over months and years: slower lung growth in children, chronic bronchitis, heart disease, stroke and lung cancer. The World Health Organization counts air pollution among the largest environmental risks to health.",
                    "Most at risk: children, older people, pregnant women, and people with asthma or heart or lung disease.",
                ),
            ),
            ExplainerSection(
                "Which mask helps",
                listOf(
                    "Fine particles pass through and around ordinary masks. A respirator rated N95 (USA), KN95 (China) or FFP2 (Europe) filters about 95% of them, but only when it seals to the face.",
                    "Surgical and cloth masks don't seal, so much of the fine dust goes around their edges. They aren't enough for smoke or smog.",
                    "• Choose a size that fits, and press the metal strip around your nose.",
                    "• Check the seal: breathe out hard and feel for air escaping at the edges.",
                    "• A beard stops it sealing.",
                    "• Replace it when it's dirty, damaged or hard to breathe through.",
                    "• Respirators aren't made for young children. People with heart or lung disease should ask a doctor first, because respirators make breathing harder.",
                ),
                showMasks = true,
            ),
            ExplainerSection(
                "Indoors",
                listOf(
                    "On bad days, keep windows closed and, if you can, run an air purifier with a HEPA filter. Smoking indoors and stoves without a chimney make indoor air worse.",
                ),
            ),
        ),
        "Sources: World Health Organization; US EPA; US CDC/NIOSH.",
    )
    Topic.UV -> Explainer(
        listOf(
            ExplainerSection(
                "What the UV index is",
                listOf("A measure of the sun's ultraviolet radiation, the kind that burns skin, on the World Health Organization's scale. From 3 up, protection is needed."),
            ),
            ExplainerSection(
                "In Mongolia",
                listOf("UV gets stronger with altitude, by about 10% for every 1,000 metres, and fresh snow reflects up to 80% of it. A cold, sunny day on the steppe can still burn."),
            ),
            ExplainerSection(
                "What it does",
                listOf(
                    "Short term: sunburn, and snow blindness, a painful burn of the eye's surface.",
                    "Long term: skin ageing, skin cancer and cataracts.",
                ),
            ),
            ExplainerSection(
                "Protection",
                listOf(
                    "• Stay in the shade around midday.",
                    "• Cover up with clothing and a wide-brimmed hat.",
                    "• Wear sunglasses that block UV (marked UV400).",
                    "• Use sunscreen of SPF 30 or more, again every 2 hours and after sweating.",
                ),
            ),
        ),
        "Source: World Health Organization.",
    )
    Topic.WIND -> Explainer(
        listOf(
            ExplainerSection(
                "Speed and direction",
                listOf(
                    "Speed is the average over a few minutes, 10 metres above the ground. Gusts can be much stronger.",
                    "Direction is where the wind comes from: a north wind blows from the north. The arrows in the chart point where it blows to.",
                ),
            ),
            ExplainerSection(
                "In the cold",
                listOf("Wind carries heat away from skin faster, so it feels colder than the temperature. That's the \"feels like\" value."),
            ),
            ExplainerSection(
                "How strong",
                listOf("From about 11 m/s the wind is strong, and from about 17 m/s it's a gale, on the Beaufort scale. In spring, strong winds raise dust storms in the Gobi."),
            ),
        ),
        "Source: World Meteorological Organization (Beaufort scale).",
    )
    Topic.HUMIDITY -> Explainer(
        listOf(
            ExplainerSection(
                "Relative humidity",
                listOf("How much water vapour the air holds compared with the most it could hold at that temperature."),
            ),
            ExplainerSection(
                "Dew point",
                listOf("The temperature the air would have to cool to for dew or frost to form. It shows how much moisture is really in the air: a dew point of −18° means very dry air, whatever the percentage."),
            ),
            ExplainerSection(
                "Indoors",
                listOf("Heated air in winter is often very dry, which dries skin, eyes and throat. Indoors, about 30–50% is comfortable and helps prevent mould."),
            ),
        ),
        "Source: US EPA.",
    )
    Topic.PRESSURE -> Explainer(
        listOf(
            ExplainerSection(
                "Air pressure",
                listOf("The weight of the air above, in hectopascals (hPa). The value is adjusted to sea level so that places at different heights can be compared. Ulaanbaatar, at about 1,350 metres, has a much lower actual pressure."),
            ),
            ExplainerSection(
                "What changes mean",
                listOf("Falling pressure often brings cloud, wind and precipitation. Rising pressure usually brings settled, clear weather. Mongolia's winter high, the Siberian High, is among the strongest on Earth, often above 1,040 hPa."),
            ),
        ),
        "Source: World Meteorological Organization.",
    )
    Topic.VISIBILITY -> Explainer(
        listOf(
            ExplainerSection(
                "Visibility",
                listOf("How far away a large, dark object can be clearly seen. Fog, snow, dust and smog reduce it. Fog, by definition, means visibility under 1 km."),
            ),
        ),
        "Source: World Meteorological Organization.",
    )
    Topic.SUN -> Explainer(
        listOf(
            ExplainerSection(
                "Sunrise and sunset",
                listOf("The moments the top edge of the sun meets the horizon, allowing for the air bending its light. Daylight is the time between them."),
            ),
            ExplainerSection(
                "Through the year",
                listOf("In Ulaanbaatar, daylight runs from about 8 hours 25 minutes at the winter solstice to about 16 hours at the summer solstice."),
            ),
            ExplainerSection(
                "Twilight",
                listOf("It stays light for roughly half an hour before sunrise and after sunset. This is civil twilight."),
            ),
        ),
        "Calculated from the sun's position for each place.",
    )
}

private fun cyrillic(topic: Topic): Explainer = when (topic) {
    Topic.AIR -> Explainer(
        listOf(
            ExplainerSection(
                "Тоо юуг илэрхийлдэг вэ",
                listOf(
                    "АНУ-ын агаарын чанарын индекс (AQI) хэд хэдэн бохирдуулагчийн хэмжээг 0–500 хүртэлх нэг тоонд шилжүүлдэг. 50 хүртэл сайн. 100-аас дээш эрүүл мэндэд нөлөөлж эхэлнэ: эхлээд мэдрэг хүмүүст, дараа нь бүх хүнд.",
                    "Харуулж буй тоо нь яг одоо хамгийн их байгаа бохирдуулагчийнх бөгөөд ихэвчлэн нарийн ширхэгт тоосонцор (PM2.5) байдаг.",
                ),
            ),
            ExplainerSection(
                "PM2.5 ба PM10 гэж юу вэ",
                listOf(
                    "PM2.5 нь 2.5 микрометр ба түүнээс жижиг тоосонцор бөгөөд үснээс 30 орчим дахин нарийн. Уушгины гүнд хүрч, цусанд ч нэвтэрч чаддаг. PM10 нь тоос шороо мэт томхон тоосонцор бөгөөд ихэвчлэн хамар, хоолой, амьсгалын дээд замд үлддэг.",
                    "Улаанбаатарт өвлийн улиралд халаалтад түлдэг нүүрс, түлээ нь тээврийн хэрэгслийн хамт гол эх үүсвэр болдог. Хавар шороон шуурга PM10-ыг нэмэгдүүлдэг.",
                ),
            ),
            ExplainerSection(
                "Амьсгалахад үзүүлэх нөлөө",
                listOf(
                    "Богино хугацаанд: ханиалгах, хоолой өвдөх, амьсгаадах, мөн астма, зүрх, уушгины өвчин сэдрэх.",
                    "Удаан хугацаанд, сар, жилээр: хүүхдийн уушгины өсөлт удаашрах, архаг бронхит, зүрхний өвчин, цус харвалт, уушгины хорт хавдар. Дэлхийн эрүүл мэндийн байгууллага агаарын бохирдлыг эрүүл мэндийн байгаль орчны хамгийн том эрсдэлүүдийн нэгд тооцдог.",
                    "Хамгийн эмзэг нь: хүүхэд, ахмад настан, жирэмсэн эх, астма, зүрх, уушгины өвчтэй хүмүүс.",
                ),
            ),
            ExplainerSection(
                "Ямар маск тусалдаг вэ",
                listOf(
                    "Нарийн тоосонцор энгийн маскаар болон түүний захаар нэвтэрдэг. N95 (АНУ), KN95 (Хятад) эсвэл FFP2 (Европ) зэрэглэлтэй респиратор тэдгээрийн 95 орчим хувийг шүүдэг, гэхдээ зөвхөн нүүрэнд нягт таарсан үед.",
                    "Мэс заслын болон даавуун маск нүүрэнд нягт наалддаггүй тул нарийн тоосны ихэнх нь захаар нь ордог. Утаа, униарт хангалтгүй.",
                    "• Тохирох хэмжээг сонгож, хамрын төмөр туузыг хамартаа дарж тааруулна.",
                    "• Нягт эсэхийг шалгах: хүчтэй амьсгал гаргаж, захаар агаар гарч байгаа эсэхийг мэдэрнэ.",
                    "• Сахалтай бол нягт таарахгүй.",
                    "• Бохирдсон, гэмтсэн эсвэл амьсгалахад хүнд болсон бол солино.",
                    "• Респиратор бага насны хүүхдэд зориулагдаагүй. Зүрх, уушгины өвчтэй хүмүүс амьсгалахад хүндрэл учруулдаг тул эхлээд эмчээс зөвлөгөө аваарай.",
                ),
                showMasks = true,
            ),
            ExplainerSection(
                "Гэр дотор",
                listOf(
                    "Агаар муу өдөр цонхоо хааж, боломжтой бол HEPA шүүлтүүртэй агаар цэвэршүүлэгч ажиллуулаарай. Гэр дотор тамхи татах, яндангүй зуух дотоод агаарыг улам муутгадаг.",
                ),
            ),
        ),
        "Эх сурвалж: Дэлхийн эрүүл мэндийн байгууллага; АНУ-ын EPA; АНУ-ын CDC/NIOSH.",
    )
    Topic.UV -> Explainer(
        listOf(
            ExplainerSection(
                "Хэт ягаан туяаны индекс",
                listOf("Арьсыг түлдэг нарны хэт ягаан туяаг Дэлхийн эрүүл мэндийн байгууллагын хэмжүүрээр илэрхийлдэг. 3 ба түүнээс дээш үед хамгаалалт хэрэгтэй."),
            ),
            ExplainerSection(
                "Монголд",
                listOf("Хэт ягаан туяа өндөрлөгт хүчтэй: 1000 метр тутамд 10 орчим хувиар нэмэгддэг. Шинэ цас түүний 80 хүртэлх хувийг ойлгодог. Тиймээс хүйтэн нартай өдөр ч тал нутагт арьс түлэгдэж болно."),
            ),
            ExplainerSection(
                "Нөлөө",
                listOf(
                    "Богино хугацаанд: нарны түлэгдэлт, цасны сохрол (нүдний гадаргуу түлэгдэх).",
                    "Удаан хугацаанд: арьс хөгшрөх, арьсны хорт хавдар, нүдний болор цайх (катаракт).",
                ),
            ),
            ExplainerSection(
                "Хамгаалалт",
                listOf(
                    "• Үд дунд сүүдэрт байх.",
                    "• Хувцас, өргөн хүрээтэй малгай өмсөх.",
                    "• Хэт ягаан туяа шүүдэг нарны шил (UV400) зүүх.",
                    "• SPF 30 ба түүнээс дээш нарны тос түрхэж, 2 цаг тутам болон хөлрөсний дараа дахин түрхэх.",
                ),
            ),
        ),
        "Эх сурвалж: Дэлхийн эрүүл мэндийн байгууллага.",
    )
    Topic.WIND -> Explainer(
        listOf(
            ExplainerSection(
                "Хурд ба чиглэл",
                listOf(
                    "Хурд нь газраас 10 метрийн өндөрт хэдэн минутын дундаж. Түр зуурын салхи үүнээс хамаагүй хүчтэй байж болно.",
                    "Чиглэл нь салхи хаанаас үлээж буйг заана: хойд салхи хойноос үлээнэ. Графикийн сумнууд салхи хаашаа үлээж буйг заана.",
                ),
            ),
            ExplainerSection(
                "Хүйтэнд",
                listOf("Салхи арьснаас дулааныг хурдан зөөдөг тул температураасаа илүү хүйтэн мэдрэгддэг. Энэ нь \"мэдрэгдэх\" температур юм."),
            ),
            ExplainerSection(
                "Хүч",
                listOf("Бофортын хэмжүүрээр 11 м/с орчмоос салхи хүчтэй, 17 м/с орчмоос шуурга болно. Хавар Говьд хүчтэй салхи шороон шуурга босгодог."),
            ),
        ),
        "Эх сурвалж: Дэлхийн цаг уурын байгууллага (Бофортын хэмжүүр).",
    )
    Topic.HUMIDITY -> Explainer(
        listOf(
            ExplainerSection(
                "Харьцангуй чийгшил",
                listOf("Тухайн температурт агаарт багтах дээд хэмжээтэй харьцуулахад агаарт хэр их усны уур байгааг заана."),
            ),
            ExplainerSection(
                "Шүүдэр цэг",
                listOf("Агаар хэдэн хэм хүртэл хөрвөл шүүдэр, цан тогтохыг заана. Энэ нь агаарт бодитоор хэр их чийг байгааг харуулдаг: −18° шүүдэр цэг бол хувь хэд ч байсан маш хуурай агаар."),
            ),
            ExplainerSection(
                "Гэр дотор",
                listOf("Өвөл халаалттай агаар ихэвчлэн маш хуурай байдаг нь арьс, нүд, хоолойг хатаадаг. Гэр дотор 30–50% нь тав тухтай бөгөөд хөгц үүсэхээс сэргийлдэг."),
            ),
        ),
        "Эх сурвалж: АНУ-ын EPA.",
    )
    Topic.PRESSURE -> Explainer(
        listOf(
            ExplainerSection(
                "Агаарын даралт",
                listOf("Дээрх агаарын жин бөгөөд гектопаскалаар (hPa) хэмждэг. Өөр өөр өндөрт буй газруудыг харьцуулах боломжтой болгох үүднээс далайн түвшинд шилжүүлсэн утгыг харуулна. 1350 орчим метрийн өндөрт орших Улаанбаатарын бодит даралт үүнээс хамаагүй бага."),
            ),
            ExplainerSection(
                "Өөрчлөлт юу гэсэн үг вэ",
                listOf("Даралт буурах нь ихэвчлэн үүл, салхи, хур тунадас авчирдаг. Өсөх нь ихэвчлэн тогтуун, цэлмэг цаг агаар авчирдаг. Монголд өвөл тогтдог Сибирийн антициклон дэлхийн хамгийн хүчтэйн нэг бөгөөд ихэвчлэн 1040 hPa-аас давдаг."),
            ),
        ),
        "Эх сурвалж: Дэлхийн цаг уурын байгууллага.",
    )
    Topic.VISIBILITY -> Explainer(
        listOf(
            ExplainerSection(
                "Үзэгдэх орчин",
                listOf("Том, бараан биетийг хэр хол зайнаас тод харж болохыг заана. Манан, цас, тоос шороо, утаа униар үүнийг багасгадаг. Манан гэдэг нь тодорхойлолтоор үзэгдэх орчин 1 км-ээс бага байхыг хэлнэ."),
            ),
        ),
        "Эх сурвалж: Дэлхийн цаг уурын байгууллага.",
    )
    Topic.SUN -> Explainer(
        listOf(
            ExplainerSection(
                "Нар мандах, жаргах",
                listOf("Агаар мандал гэрлийг хугалдгийг тооцож, нарны дээд зах тэнгэрийн хаяанд хүрэх мөч. Өдрийн урт нь тэдгээрийн хоорондох хугацаа."),
            ),
            ExplainerSection(
                "Жилийн туршид",
                listOf("Улаанбаатарт өдрийн урт өвлийн туйлд 8 цаг 25 орчим минут, зуны туйлд 16 цаг орчим байдаг."),
            ),
            ExplainerSection(
                "Үүр, бүрэнхий",
                listOf("Нар мандахаас өмнө болон жаргасны дараа хагас цаг орчим гэгээтэй байдаг. Үүнийг иргэний бүрэнхий гэдэг."),
            ),
        ),
        "Байршил бүрийн нарны байрлалаас тооцоолсон.",
    )
}
