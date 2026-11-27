package org.mnweather.i18n

import org.mnweather.data.AppLang

/**
 * The "About" pages behind each detail page, and the weather guide's own topics: what a
 * measure is, what it means for health, and what to do.
 *
 * Health statements follow the World Health Organization, the US EPA, the US CDC/NIOSH,
 * the US National Weather Service and Environment and Climate Change Canada; each page
 * names its sources. Traditional script shows the Cyrillic text: long health advice
 * needs a fluent writer of the script, and wrong advice would be worse than none.
 */
class Explainer(val sections: List<ExplainerSection>, val sources: String)

/** A heading and its paragraphs; lines starting with "•" are shown as a list. */
class ExplainerSection(val heading: String, val body: List<String>, val picture: ExplainerPicture? = null)

/** Pictures drawn in code above a section's text. */
enum class ExplainerPicture {
    /** A sealing respirator beside a leaky surgical mask. */
    MASKS,
    /** A hair beside PM10 and PM2.5 particles, to scale. */
    PM_SIZES,
    /** A high and a low, with the wind turning around each. */
    HIGH_LOW,
    /** A long shadow under a low sun, a short one under a high sun. */
    SHADOW_RULE,
    /** Summer comfort by dew point, after the US National Weather Service. */
    DEW_POINT,
    /** The six US AQI levels with their ranges and colors. */
    AQI_SCALE,
    /** The five UV index levels with their ranges and colors. */
    UV_SCALE,
    /** How fast exposed skin can freeze at each wind chill. */
    FROSTBITE,
    /** Three layers of clothing, numbered as in the text. */
    LAYERS,
}

/** The first seven match the detail pages; the rest are only in the weather guide. */
enum class Topic { AIR, UV, WIND, HUMIDITY, SUN, PRESSURE, VISIBILITY, COLD_HEAT, PRECIPITATION, HAZARDS, FORECAST }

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
                "What to do at each level",
                listOf(
                    "• Good: a fine day to be outside.",
                    "• Moderate: people who are unusually sensitive to air pollution should consider shorter, easier activity outdoors.",
                    "• Unhealthy for sensitive groups: children, older people and people with heart or lung disease should make outdoor activity shorter and easier.",
                    "• Unhealthy: sensitive groups should avoid long or hard activity outdoors; everyone else should cut it down.",
                    "• Very unhealthy: sensitive groups should avoid all physical activity outdoors; everyone else should avoid long or hard activity.",
                    "• Hazardous: everyone should avoid all physical activity outdoors.",
                ),
                ExplainerPicture.AQI_SCALE,
            ),
            ExplainerSection(
                "What PM2.5 and PM10 are",
                listOf(
                    "PM2.5 are particles 2.5 micrometres across or smaller, about thirty times thinner than a hair. They reach deep into the lungs and can pass into the blood. PM10 are larger particles, such as dust, that mostly stay in the nose, throat and upper airways.",
                    "In Ulaanbaatar, coal and wood burned for heating are a main source in winter, along with traffic. In spring, dust storms raise PM10.",
                ),
                ExplainerPicture.PM_SIZES,
            ),
            ExplainerSection(
                "Other pollutants in the index",
                listOf(
                    "The index also covers ozone, nitrogen dioxide, sulphur dioxide and carbon monoxide. The number shown is whichever of them is worst.",
                    "• Ozone (O₃) forms from traffic and factory fumes in strong sunshine, so it is highest on sunny summer afternoons. It irritates the airways.",
                    "• Nitrogen dioxide (NO₂) comes mostly from vehicle exhausts and is highest along busy roads.",
                    "• Sulphur dioxide (SO₂) comes from burning coal. It narrows the airways, especially in people with asthma.",
                    "• Carbon monoxide (CO) comes from incomplete burning. Outdoors it rarely reaches harmful levels, but indoors it can kill (see below).",
                ),
            ),
            ExplainerSection(
                "How clean is clean enough",
                listOf(
                    "In 2021 the World Health Organization set its guidelines for fine particles (PM2.5) at an average of 5 µg/m³ over a year and 15 µg/m³ over a day; for PM10, 15 and 45 µg/m³.",
                    "No level is known to be completely harmless: the lower, the better. On bad winter days, Ulaanbaatar's PM2.5 can be many times the daily guideline.",
                ),
            ),
            ExplainerSection(
                "Why winter air is worst",
                listOf(
                    "On calm winter nights, cold air settles in the Tuul valley under a layer of warmer air. Smoke from stoves can't rise through it and collects near the ground. That's why the air is usually worst on winter evenings and mornings, from December to February, and clears when the wind picks up.",
                ),
            ),
            ExplainerSection(
                "Spring dust storms",
                listOf(
                    "From March to May, strong winds lift dust from the Gobi and the dry steppe. PM10 can rise sharply within an hour, and you may not be able to see far.",
                    "• Stay indoors and close windows and doors.",
                    "• If you must go out, a well-fitting respirator and glasses protect your lungs and eyes.",
                    "• When driving, slow down, turn on your headlights, and stop somewhere safe if you can't see.",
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
                "Exercise on smoggy days",
                listOf(
                    "During exercise you breathe faster and deeper, often through the mouth, so more particles reach the lungs.",
                    "• Move workouts indoors, or make them shorter and easier.",
                    "• In winter the air is usually cleanest around midday and early afternoon, when the sun warms the ground and the trapped layer mixes. It is worst in the evening and early morning.",
                    "• Keep away from busy roads, where traffic fumes add to the smoke.",
                    "• Stop and rest if you get chest pain, wheezing or unusual shortness of breath.",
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
                ExplainerPicture.MASKS,
            ),
            ExplainerSection(
                "Indoors",
                listOf(
                    "On bad days, keep windows closed and, if you can, run an air purifier with a HEPA filter. Smoking indoors and stoves without a chimney make indoor air worse.",
                ),
            ),
            ExplainerSection(
                "Carbon monoxide from stoves",
                listOf(
                    "A coal or wood stove that burns badly gives off carbon monoxide, a gas you can't see or smell. It causes headache, dizziness, weakness, nausea, vomiting, chest pain and confusion, and can kill people in their sleep.",
                    "• Keep the chimney clear, and don't close its damper while the fire is still burning.",
                    "• A carbon monoxide alarm warns you in time.",
                    "• If you suspect it, get everyone into fresh air at once and call 103 for an ambulance.",
                ),
            ),
        ),
        "Sources: World Health Organization (incl. 2021 air quality guidelines); US EPA; US CDC/NIOSH.",
    )
    Topic.UV -> Explainer(
        listOf(
            ExplainerSection(
                "What the UV index is",
                listOf("A measure of the sun's ultraviolet radiation, the kind that burns skin, on the World Health Organization's scale. From 3 up, protection is needed."),
            ),
            ExplainerSection(
                "The scale",
                listOf(
                    "• Low (0–2): no protection needed for most people.",
                    "• Moderate (3–5) and high (6–7): seek shade at midday, and wear a hat, sunglasses and sunscreen.",
                    "• Very high (8–10) and extreme (11+): avoid being outside around midday; unprotected skin burns quickly.",
                ),
                ExplainerPicture.UV_SCALE,
            ),
            ExplainerSection(
                "When it is strongest",
                listOf(
                    "UV is strongest in the hours around solar noon, which in Ulaanbaatar is about 12:40 to 13:10 all year. Roughly 11:00 to 15:00 is when protection matters most.",
                    "It is also strongest from late spring to summer, when the sun climbs highest: May to August in Mongolia.",
                    "• A simple check: if your shadow is shorter than you are, the UV is strong. Find shade.",
                ),
                ExplainerPicture.SHADOW_RULE,
            ),
            ExplainerSection(
                "In Mongolia",
                listOf("UV gets stronger with altitude, by about 10% for every 1,000 metres, and fresh snow reflects up to 80% of it. A cold, sunny day on the steppe can still burn."),
            ),
            ExplainerSection(
                "On snow and in the mountains",
                listOf(
                    "Fresh snow reflects up to 80% of UV, so the eyes get it from below as well as from above. Snow blindness shows up hours later: painful, gritty, watering eyes and blurred sight.",
                    "• Wear wrap-around sunglasses or snow goggles, even on cloudy days.",
                    "• If it happens, rest the eyes in a dark room and see a doctor. It usually heals within a few days.",
                ),
            ),
            ExplainerSection(
                "Clouds don't stop it",
                listOf("Up to 80% of UV passes through light cloud, so a hazy or lightly cloudy day can burn as easily as a clear one."),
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
            ExplainerSection(
                "Using sunscreen well",
                listOf(
                    "• Choose a broad-spectrum sunscreen, which blocks both UVA and UVB.",
                    "• Use enough: about a teaspoon for the face and neck, and 30–35 ml for an adult's whole body.",
                    "• Put it on 15–20 minutes before going out, and again every 2 hours and after swimming or sweating.",
                    "• Sunscreen is for when you can't avoid the sun, not a reason to stay out longer.",
                ),
            ),
            ExplainerSection(
                "Children",
                listOf(
                    "Children's skin burns more easily, and sunburn in childhood raises the risk of skin cancer later in life.",
                    "• Keep babies under 6 months out of direct sun: use shade, clothing and a hat. Ask a doctor before using sunscreen on them.",
                    "• For older children, add sunscreen to clothing, hats and shade.",
                ),
            ),
            ExplainerSection(
                "Skin, eyes and medicines",
                listOf(
                    "Fair skin burns fastest, but UV damages darker skin too, and everyone's eyes are at risk.",
                    "Some medicines make skin burn much faster, among them some antibiotics (such as doxycycline) and some acne and heart medicines. Check the leaflet or ask a pharmacist.",
                ),
            ),
            ExplainerSection(
                "Vitamin D",
                listOf("The skin makes vitamin D in sunlight, but little is needed: in summer, 5 to 15 minutes of sun on the hands, face and arms two or three times a week is enough for most people."),
            ),
        ),
        "Sources: World Health Organization; US Food and Drug Administration.",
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
                "What each speed feels like",
                listOf(
                    "• Under 2 m/s: calm. Smoke rises almost straight up.",
                    "• 2–5 m/s: you feel it on your face, and leaves rustle.",
                    "• 6–10 m/s: dust and loose paper blow about, and small branches sway.",
                    "• 11–17 m/s: strong. Large branches move, and walking into it is hard.",
                    "• 18–24 m/s: gale. Twigs break off trees, and roofs can be damaged.",
                    "• 25 m/s and more: storm. Trees come down and buildings are damaged.",
                ),
            ),
            ExplainerSection(
                "In the cold",
                listOf("Wind carries heat away from skin faster, so it feels colder than the temperature. That's the \"feels like\" value. See \"Cold and heat\" in the weather guide."),
            ),
            ExplainerSection(
                "Dust storms",
                listOf(
                    "In spring, from March to May, strong winds over the dry Gobi and steppe raise dust storms. Visibility can drop below 1 km within minutes.",
                    "• Stay indoors, and close the windows and the ger's roof flap.",
                    "• Outside, an N95 or KN95 respirator and goggles protect the lungs and eyes.",
                    "• Drivers should slow down with lights on, or stop well off the road.",
                    "• Sudden spring storms have caught herders far from home: check the forecast before going out with the herd or on a long trip.",
                ),
            ),
        ),
        "Sources: World Meteorological Organization (Beaufort scale); US EPA.",
    )
    Topic.HUMIDITY -> Explainer(
        listOf(
            ExplainerSection(
                "Relative humidity",
                listOf("How much water vapour the air holds compared with the most it could hold at that temperature."),
            ),
            ExplainerSection(
                "Why the percentage changes through the day",
                listOf(
                    "Relative humidity depends on temperature. As the air cools at night, the same moisture is a bigger share of what the air can hold. So the percentage is highest around dawn and lowest in the afternoon, even when the amount of water in the air hasn't changed.",
                ),
            ),
            ExplainerSection(
                "Dew point",
                listOf("The temperature the air would have to cool to for dew or frost to form. It shows how much moisture is really in the air: a dew point of −18° means very dry air, whatever the percentage."),
            ),
            ExplainerSection(
                "Dew point and comfort",
                listOf(
                    "In summer the dew point tells you how muggy it will feel better than the percentage does (US National Weather Service):",
                    "• Up to about 13°: dry and comfortable.",
                    "• 13–18°: getting sticky, with muggy evenings.",
                    "• Above 18°: oppressive.",
                    "Mongolia's summer dew points are usually low, one reason its heat feels drier than Beijing's or Seoul's.",
                ),
                ExplainerPicture.DEW_POINT,
            ),
            ExplainerSection(
                "In the heat",
                listOf("Humid air slows the evaporation of sweat, the body's way of cooling down. So heat feels worse, and is more dangerous, when it's humid."),
            ),
            ExplainerSection(
                "Indoors",
                listOf(
                    "Heated air in winter is often very dry, which dries skin, eyes and throat. Indoors, about 30–50% is comfortable.",
                    "Above about 60% for long, mould grows. Water running down cold windows in winter is a sign the room is too humid for its cold surfaces: air the room briefly.",
                ),
            ),
            ExplainerSection(
                "Winter air indoors",
                listOf(
                    "Air at −30° holds very little water. Brought inside and warmed to 22°, the same air would have a relative humidity of less than 3%. Cooking, washing, plants and people add moisture, but heated rooms in an Ulaanbaatar winter often stay well below 30%.",
                ),
            ),
            ExplainerSection(
                "What dry air does",
                listOf(
                    "Dry skin and chapped lips, itchy eyes, a dry throat, nosebleeds and static shocks.",
                    "• A humidifier helps. Clean it as the maker says, because standing water grows mould and germs.",
                    "• Drying laundry indoors and bowls of water add a little moisture.",
                    "• Use moisturiser and lip balm, and drink enough water.",
                    "• Aim for 30–50%; above that, mould becomes a risk.",
                ),
            ),
            ExplainerSection(
                "Ice fog",
                listOf(
                    "In deep cold, water vapour from chimneys, cars, power stations and even people's breath freezes straight into tiny ice crystals that hang in the air. This ice fog is uncommon above −30° and almost always forms near −45° where there's a source of moisture (American Meteorological Society). In Ulaanbaatar it mixes with smoke and makes winter smog thicker.",
                ),
            ),
        ),
        "Sources: US EPA; US National Weather Service (dew point and comfort); American Meteorological Society (ice fog).",
    )
    Topic.PRESSURE -> Explainer(
        listOf(
            ExplainerSection(
                "Air pressure",
                listOf("The weight of the air above, in hectopascals (hPa). The value is adjusted to sea level so that places at different heights can be compared."),
            ),
            ExplainerSection(
                "What changes mean",
                listOf("Falling pressure often brings cloud, wind and precipitation. Rising pressure usually brings settled, clear weather. Mongolia's winter high, the Siberian High, is among the strongest on Earth, often above 1,040 hPa."),
            ),
            ExplainerSection(
                "Highs and lows",
                listOf(
                    "In a high (anticyclone), air sinks and warms, which dries it out, so skies are usually clear and winds light. In the Northern Hemisphere the wind turns clockwise around a high, spreading outward.",
                    "In a low (cyclone), air rises and cools, so its moisture forms cloud and often rain or snow. The wind turns anticlockwise around a low, drawing inward, and blows harder the faster the pressure changes across the map.",
                ),
                ExplainerPicture.HIGH_LOW,
            ),
            ExplainerSection(
                "Reading the trend",
                listOf(
                    "The change over the last few hours says more than the number itself.",
                    "• Steady: the weather is likely to stay much as it is.",
                    "• Falling slowly: a change is coming, often cloud and wind within a day.",
                    "• Falling fast, several hPa in three hours: expect strong wind and a quick change of weather.",
                    "• Rising: the weather is clearing and settling. A fast rise can bring a short spell of strong, gusty wind.",
                ),
            ),
            ExplainerSection(
                "A world record in Mongolia",
                listOf(
                    "The highest sea-level pressure on record at a station above 750 metres, 1,089.1 hPa, was measured at Tosontsengel in Zavkhan on 30 December 2004 (World Meteorological Organization). Cold, dense air pooling in the basins of western Mongolia under the Siberian High produces such extremes.",
                    "Adjusting a very cold, high station's pressure to sea level inflates the value somewhat, which is why the WMO keeps such stations in a category of their own.",
                ),
            ),
            ExplainerSection(
                "At altitude",
                listOf("Ulaanbaatar is about 1,350 metres high, where the actual pressure is around 860 hPa: each breath holds about 15% less air than at sea level. Most people don't notice, but visitors may get out of breath sooner for the first few days."),
            ),
            ExplainerSection(
                "Cooking at altitude",
                listOf(
                    "Lower pressure lowers the boiling point: in Ulaanbaatar water boils at about 95–96° instead of 100°. Food cooks a little more slowly, so pasta, rice and meat need longer.",
                ),
            ),
            ExplainerSection(
                "Pressure and how you feel",
                listOf(
                    "Some people with migraine or joint pain say changes in the weather set them off. Studies have found a link for some people, but the evidence is mixed and the effect, if any, is small.",
                ),
            ),
        ),
        "Sources: World Meteorological Organization (incl. its weather and climate extremes archive); US National Weather Service.",
    )
    Topic.VISIBILITY -> Explainer(
        listOf(
            ExplainerSection(
                "Visibility",
                listOf("How far away a large, dark object can be clearly seen. Fog, snow, dust and smog reduce it."),
            ),
            ExplainerSection(
                "What the distances mean",
                listOf(
                    "• Over 10 km: clear.",
                    "• 1–10 km: reduced by mist, haze or smoke.",
                    "• Under 1 km: fog, by definition, or thick dust or snow.",
                    "• Under about 400 m: dense fog, dangerous for driving.",
                ),
            ),
            ExplainerSection(
                "Ice fog",
                listOf("In very hard frost, below about −30°, water vapour from chimneys, cars and people freezes straight into tiny ice crystals. With the smoke trapped in the valley, this can hide Ulaanbaatar's streets on winter mornings."),
            ),
            ExplainerSection(
                "Driving in poor visibility",
                listOf(
                    "• Slow down and leave much more distance to the car ahead.",
                    "• Use dipped headlights and fog lights. High beams reflect off fog and make it harder to see.",
                ),
            ),
        ),
        "Sources: World Meteorological Organization; US National Weather Service.",
    )
    Topic.SUN -> Explainer(
        listOf(
            ExplainerSection(
                "Sunrise and sunset",
                listOf("The moments the top edge of the sun meets the horizon, allowing for the air bending its light. Daylight is the time between them."),
            ),
            ExplainerSection(
                "Through the year",
                listOf("In Ulaanbaatar, daylight runs from about 8 hours 25 minutes at the winter solstice to about 16 hours at the summer solstice. The Earth's axis is tilted by 23.4°, so in winter the northern half leans away from the sun."),
            ),
            ExplainerSection(
                "Midday comes late",
                listOf("The sun is highest at solar noon. In Ulaanbaatar that is between about 12:40 and 13:10, not 12:00, because the clock follows a time zone centred further east."),
            ),
            ExplainerSection(
                "Twilight",
                listOf("It stays light for roughly half an hour before sunrise and after sunset. This is civil twilight."),
            ),
        ),
        "Calculated from the sun's position for each place.",
    )
    Topic.COLD_HEAT -> Explainer(
        listOf(
            ExplainerSection(
                "Feels like",
                listOf("\"Feels like\" combines the temperature with wind, humidity and sunshine into what the air feels like on skin. In the cold, wind makes it feel colder; in the heat, humidity makes it feel hotter."),
            ),
            ExplainerSection(
                "Frostbite",
                listOf(
                    "The colder it feels with the wind, the sooner bare skin freezes. Down to −27° frostbite is unlikely, though hours outside still risk hypothermia. From −28°, exposed skin can freeze in 10 to 30 minutes, and from −55° in under 2 minutes.",
                    "Signs: first redness or pain; then white or greyish-yellow skin that feels unusually firm or waxy, and numbness. Ears, nose, cheeks, chin, fingers and toes go first.",
                    "• Get somewhere warm, and warm the area with warm, not hot, water or with body heat, for example fingers in the armpits.",
                    "• Don't rub or massage it.",
                    "• Don't warm it at a stove or fire: numb skin burns easily.",
                    "• See a doctor.",
                ),
                ExplainerPicture.FROSTBITE,
            ),
            ExplainerSection(
                "Hypothermia",
                listOf(
                    "When the body loses heat faster than it makes it, its temperature falls below 35°. Signs: shivering, exhaustion, confusion, fumbling hands, memory loss, slurred speech and drowsiness. Babies may have bright red, cold skin and very little energy.",
                    "• Call 103 for an ambulance.",
                    "• Move the person somewhere warm and take off wet clothing.",
                    "• Warm the centre of the body first, the chest, neck, head and groin, with blankets or skin-to-skin contact.",
                    "• Warm drinks help if they are awake, but no alcohol.",
                ),
            ),
            ExplainerSection(
                "Dressing for the cold",
                listOf(
                    "Several layers keep you warmer than one thick one, and you can take one off before you sweat.",
                    "• 1. Next to the skin: wool or synthetic underwear. Not cotton, which holds sweat and chills you.",
                    "• 2. In the middle: something warm, such as fleece, wool or down.",
                    "• 3. Outside: a layer that keeps out wind and snow.",
                    "• Add a hat, a scarf over the face, mittens (warmer than gloves) and warm, waterproof boots.",
                    "• Alcohol makes you feel warmer but makes the body lose heat faster.",
                ),
                ExplainerPicture.LAYERS,
            ),
            ExplainerSection(
                "Heat",
                listOf(
                    "Heat exhaustion: heavy sweating, cold, pale and clammy skin, a fast, weak pulse, nausea, cramps, tiredness, dizziness, headache, fainting. Move somewhere cool, loosen clothing, put cool, wet cloths on the body and sip water. Get help if they vomit, or it gets worse or lasts over an hour.",
                    "Heat stroke is an emergency: a body temperature of 39.4° or more, hot, red skin, a fast, strong pulse, confusion or fainting. Call 103, move them somewhere cool and cool them down. Don't give them anything to drink.",
                    "• Drink water through the day, and rest in the shade around midday.",
                    "• Never leave a child or an animal in a parked car.",
                ),
            ),
        ),
        "Sources: US CDC; Environment and Climate Change Canada (wind chill).",
    )
    Topic.PRECIPITATION -> Explainer(
        listOf(
            ExplainerSection(
                "Chance of precipitation",
                listOf("The chance that at least a little rain or snow, about 0.1 mm, falls where you are during that hour or day. 30% means that 3 times out of 10 in weather like this, some falls. It says nothing about how much or for how long."),
            ),
            ExplainerSection(
                "Amounts",
                listOf(
                    "1 mm means 1 litre of water on each square metre.",
                    "• Light rain: up to 2.5 mm an hour.",
                    "• Moderate: 2.5–7.6 mm an hour.",
                    "• Heavy: over 7.6 mm an hour.",
                    "For snow, 1 mm of water makes roughly 1 cm of fresh snow, and more when it's very cold and the snow is dry and powdery.",
                ),
            ),
            ExplainerSection(
                "In Mongolia",
                listOf(
                    "Most of the year's rain falls in summer, from June to August, while winters are dry.",
                    "Short, heavy summer downpours can send floods down dry riverbeds and gullies, including in Ulaanbaatar's ger districts. Never camp or park in a dry riverbed.",
                ),
            ),
            ExplainerSection(
                "Thunderstorms",
                listOf(
                    "When thunder roars, go indoors: lightning can strike up to about 16 km from a storm.",
                    "• Safe: a building with wiring and plumbing, or a car with a metal roof and the windows closed.",
                    "• Not safe: tents and small shelters, including a ger without a lightning rod.",
                    "• If you're caught outside, get off hills and ridges, away from lone trees, water, wire fences and power lines. On the open steppe, a person on a horse may be the tallest thing around.",
                    "• Wait 30 minutes after the last thunder before going out again.",
                ),
            ),
        ),
        "Sources: US National Weather Service; American Meteorological Society; Open-Meteo.",
    )
    Topic.HAZARDS -> Explainer(
        listOf(
            ExplainerSection(
                "Dzud",
                listOf(
                    "A winter disaster in which livestock can't reach or find enough grass and die in large numbers. It often follows a dry summer that left little hay.",
                    "• White dzud: snow too deep to graze through.",
                    "• Black dzud: no snow at all, so no water for the animals.",
                    "• Iron dzud: a thaw then a freeze seals the pasture under ice.",
                    "• Cold dzud: long spells of extreme cold.",
                    "Forecasts of heavy snow and long cold spells give herders time to prepare fodder and shelter.",
                ),
            ),
            ExplainerSection(
                "Blizzards",
                listOf(
                    "Snow with strong wind, mostly in late winter and spring, can bring visibility close to zero.",
                    "• Don't set out when one is forecast.",
                    "• If you're stuck in a car, stay with it. Run the engine for about 10 minutes an hour for heat, with a window slightly open and the exhaust pipe clear of snow, so carbon monoxide can't build up.",
                ),
            ),
            ExplainerSection(
                "Dust storms",
                listOf("In spring; see \"Wind\". Stay indoors, and outside wear an N95 or KN95 respirator and goggles."),
            ),
            ExplainerSection(
                "Flash floods and thunderstorms",
                listOf("In summer; see \"Precipitation\". Keep out of dry riverbeds, and go indoors when you hear thunder."),
            ),
            ExplainerSection(
                "Extreme cold and heat",
                listOf("Winter nights in northern valleys can fall below −40°, and summer days in the Gobi can pass 40°. See \"Cold and heat\"."),
            ),
            ExplainerSection(
                "Ice",
                listOf(
                    "Packed snow and thin ice make roads and pavements slippery all winter, worst around 0°, when the surface is wet.",
                    "• Walk slowly with short steps and your weight over your feet, and keep your hands out of your pockets.",
                    "• Drive gently: brake, steer and speed up softly, and leave much more distance.",
                ),
            ),
        ),
        "Sources: United Nations OCHA and FAO (dzud); US National Weather Service; US CDC.",
    )
    Topic.FORECAST -> Explainer(
        listOf(
            ExplainerSection(
                "How a forecast is made",
                listOf(
                    "Supercomputers start from millions of measurements, from weather stations, balloons, satellites and aircraft, and work out how the atmosphere will change using the laws of physics. These are weather models. Centres around the world run their own, such as ECMWF in Europe, DWD in Germany and NOAA in the United States.",
                    "Open-Meteo picks the best of these models for each place. NAMEM's forecasts are made by Mongolia's own forecasters. AccuWeather makes its own forecasts.",
                ),
            ),
            ExplainerSection(
                "How far ahead to trust it",
                listOf(
                    "• Up to 5 days: right about 90% of the time.",
                    "• 7 days: about 80%.",
                    "• 10 days and more: only about half the time. Use these days for the trend: warmer or colder, wetter or drier.",
                    "Temperatures are easier to forecast than the exact time and place of a shower.",
                ),
            ),
            ExplainerSection(
                "Why it can differ from your street",
                listOf(
                    "Models divide the land into squares several kilometres across, and give one value for each. Valleys, hills and the city itself change the weather inside a square. On calm winter nights, cold air pools in valleys such as Ulaanbaatar's, so it can be colder there than forecast.",
                    "Check again closer to the time: forecasts are updated several times a day.",
                ),
            ),
        ),
        "Sources: US NOAA; ECMWF; Open-Meteo.",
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
                "Түвшин бүрт юу хийх вэ",
                listOf(
                    "• Сайн: гадаа байхад тохиромжтой өдөр.",
                    "• Дунд: агаарын бохирдолд онцгой мэдрэг хүмүүс гадаа хийх үйл ажиллагаагаа богиносгож, хөнгөвчлөх талаар бодоорой.",
                    "• Эмзэг бүлэгт хортой: хүүхэд, ахмад настан, зүрх, уушгины өвчтэй хүмүүс гадаа хийх үйл ажиллагаагаа богиносгож, хөнгөвчлөөрэй.",
                    "• Хортой: эмзэг бүлэг гадаа удаан эсвэл хүнд ачаалалтай үйл ажиллагаанаас зайлсхийж, бусад нь багасгаарай.",
                    "• Маш хортой: эмзэг бүлэг гадаа ямар ч биеийн хүчний ажил хийхээс зайлсхийж, бусад нь удаан эсвэл хүнд ачаалалтай үйл ажиллагаанаас зайлсхийгээрэй.",
                    "• Аюултай: хүн бүр гадаа ямар ч биеийн хүчний ажил хийхээс зайлсхийгээрэй.",
                ),
                ExplainerPicture.AQI_SCALE,
            ),
            ExplainerSection(
                "PM2.5 ба PM10 гэж юу вэ",
                listOf(
                    "PM2.5 нь 2.5 микрометр ба түүнээс жижиг тоосонцор бөгөөд үснээс 30 орчим дахин нарийн. Уушгины гүнд хүрч, цусанд ч нэвтэрч чаддаг. PM10 нь тоос шороо мэт томхон тоосонцор бөгөөд ихэвчлэн хамар, хоолой, амьсгалын дээд замд үлддэг.",
                    "Улаанбаатарт өвлийн улиралд халаалтад түлдэг нүүрс, түлээ нь тээврийн хэрэгслийн хамт гол эх үүсвэр болдог. Хавар шороон шуурга PM10-ыг нэмэгдүүлдэг.",
                ),
                ExplainerPicture.PM_SIZES,
            ),
            ExplainerSection(
                "Индексэд орох бусад бохирдуулагч",
                listOf(
                    "Индекс нь мөн озон, азотын давхар исэл, хүхрийн давхар исэл, нүүрстөрөгчийн дутуу ислийг хамардаг. Харуулж буй тоо нь эдгээрийн хамгийн их нь.",
                    "• Озон (O₃) тээврийн хэрэгсэл, үйлдвэрийн утаанаас хурц нарны гэрэлд үүсдэг тул зуны нартай үдээс хойш хамгийн их байдаг. Амьсгалын замыг цочроодог.",
                    "• Азотын давхар исэл (NO₂) голдуу автомашины яндангаас гардаг бөгөөд их хөдөлгөөнтэй замын дагуу хамгийн их байдаг.",
                    "• Хүхрийн давхар исэл (SO₂) нүүрс шатаахад үүсдэг. Амьсгалын замыг нарийсгадаг, ялангуяа астматай хүмүүст.",
                    "• Нүүрстөрөгчийн дутуу исэл (CO, угаарын хий) бүрэн бус шаталтаас үүсдэг. Гадаа хортой хэмжээнд хүрэх нь ховор ч гэр дотор амь насанд аюултай (доороос үзнэ үү).",
                ),
            ),
            ExplainerSection(
                "Хэр цэвэр байвал хангалттай вэ",
                listOf(
                    "Дэлхийн эрүүл мэндийн байгууллага 2021 онд нарийн ширхэгт тоосонцрын (PM2.5) удирдамжийг жилийн дунджаар 5 µg/m³, хоногийн дунджаар 15 µg/m³ гэж тогтоосон; PM10-ынх 15 ба 45 µg/m³.",
                    "Огт хоргүй түвшин мэдэгдээгүй: бага байх тусмаа сайн. Өвлийн муу өдрүүдэд Улаанбаатарын PM2.5 хоногийн удирдамжаас хэд дахин их байж болдог.",
                ),
            ),
            ExplainerSection(
                "Өвөл агаар яагаад хамгийн муу байдаг вэ",
                listOf(
                    "Салхигүй өвлийн шөнө хүйтэн агаар Туулын хөндийд дулаан агаарын давхаргын доор тунадаг. Зуухны утаа түүнийг нэвтэлж дээшилж чадахгүй тул газрын ойролцоо хуримтлагддаг. Тиймээс агаар 12-р сараас 2-р сарын хооронд, өвлийн орой, өглөө хамгийн муу байдаг бөгөөд салхи босоход цэвэрширдэг.",
                ),
            ),
            ExplainerSection(
                "Хаврын шороон шуурга",
                listOf(
                    "3-аас 5-р сард хүчтэй салхи говь, хуурай хээрээс шороо босгодог. PM10 нэг цагийн дотор огцом өсч, хол харагдахаа больж болно.",
                    "• Гэртээ байж, цонх, хаалгаа хаагаарай.",
                    "• Гарах шаардлагатай бол сайн таарсан респиратор, нүдний шил уушиг, нүдийг тань хамгаална.",
                    "• Жолоо барьж байвал хурдаа сааруулж, гэрлээ асааж, харагдахгүй бол аюулгүй газар зогсоорой.",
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
                "Утаатай өдөр дасгал хийх",
                listOf(
                    "Дасгал хийх үед амьсгал түргэсч, гүнзгийрч, ихэвчлэн амаараа амьсгалдаг тул уушгинд илүү олон тоосонцор хүрдэг.",
                    "• Дасгалаа гэр дотор хийх, эсвэл богиносгож, хөнгөвчлөөрэй.",
                    "• Өвөл агаар ихэвчлэн үд дунд болон үдээс хойш эрт хамгийн цэвэр байдаг: нар газрыг дулаацуулж, дарагдсан давхарга холилддог. Орой болон өглөө эрт хамгийн муу.",
                    "• Их хөдөлгөөнтэй замаас хол байгаарай: тэнд машины утаа нэмэгддэг.",
                    "• Цээжээр өвдөх, амьсгал шахах, ер бусын амьсгаадалт гарвал зогсож амраарай.",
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
                ExplainerPicture.MASKS,
            ),
            ExplainerSection(
                "Гэр дотор",
                listOf(
                    "Агаар муу өдөр цонхоо хааж, боломжтой бол HEPA шүүлтүүртэй агаар цэвэршүүлэгч ажиллуулаарай. Гэр дотор тамхи татах, яндангүй зуух дотоод агаарыг улам муутгадаг.",
                ),
            ),
            ExplainerSection(
                "Зуухны угаарын хий",
                listOf(
                    "Муу шатаж буй нүүрс, түлээний зуух нүдэнд харагдахгүй, үнэргүй угаарын хий (дутуу исэл) ялгаруулдаг. Энэ нь толгой өвдөх, толгой эргэх, сульдах, дотор муухайрах, бөөлжих, цээж өвдөх, ухаан балартахад хүргэж, унтаж буй хүнийг амь насаар хохироож болно.",
                    "• Яндангаа цэвэр байлгаж, гал бүрэн унтраагүй байхад яндангийн хаалтыг бүү хаа.",
                    "• Угаарын хийн мэдрэгч дохиолол цаг тухайд нь сэрэмжлүүлнэ.",
                    "• Сэжиг төрвөл бүх хүнийг нэн даруй цэвэр агаарт гаргаж, 103 дугаарт түргэн тусламж дуудаарай.",
                ),
            ),
        ),
        "Эх сурвалж: Дэлхийн эрүүл мэндийн байгууллага (2021 оны агаарын чанарын удирдамж); АНУ-ын EPA; АНУ-ын CDC/NIOSH.",
    )
    Topic.UV -> Explainer(
        listOf(
            ExplainerSection(
                "Хэт ягаан туяаны индекс",
                listOf("Арьсыг түлдэг нарны хэт ягаан туяаг Дэлхийн эрүүл мэндийн байгууллагын хэмжүүрээр илэрхийлдэг. 3 ба түүнээс дээш үед хамгаалалт хэрэгтэй."),
            ),
            ExplainerSection(
                "Хэмжүүр",
                listOf(
                    "• Бага (0–2): ихэнх хүнд хамгаалалт шаардлагагүй.",
                    "• Дунд (3–5) ба өндөр (6–7): үд дунд сүүдэрт байж, малгай, нарны шил, нарны тос хэрэглээрэй.",
                    "• Маш өндөр (8–10) ба хэт өндөр (11+): үд дунд гадаа байхаас зайлсхий. Хамгаалалтгүй арьс хурдан түлэгддэг.",
                ),
                ExplainerPicture.UV_SCALE,
            ),
            ExplainerSection(
                "Хэзээ хамгийн хүчтэй вэ",
                listOf(
                    "Хэт ягаан туяа нарны жинхэнэ үд дундын орчимд хамгийн хүчтэй байдаг. Улаанбаатарт энэ нь жилийн турш 12:40–13:10 орчимд таардаг. Тиймээс 11:00-ээс 15:00 цагийн хооронд хамгаалалт хамгийн чухал.",
                    "Мөн нар хамгийн өндөрт мандах хаврын сүүлээс зун хүртэл, Монголд 5-аас 8-р сард хамгийн хүчтэй.",
                    "• Энгийн арга: сүүдэр тань өөрөөсөө богино байвал хэт ягаан туяа хүчтэй байна. Сүүдэрт ороорой.",
                ),
                ExplainerPicture.SHADOW_RULE,
            ),
            ExplainerSection(
                "Монголд",
                listOf("Хэт ягаан туяа өндөрлөгт хүчтэй: 1000 метр тутамд 10 орчим хувиар нэмэгддэг. Шинэ цас түүний 80 хүртэлх хувийг ойлгодог. Тиймээс хүйтэн нартай өдөр ч тал нутагт арьс түлэгдэж болно."),
            ),
            ExplainerSection(
                "Цасан дээр ба ууланд",
                listOf(
                    "Шинэ цас хэт ягаан туяаны 80 хүртэл хувийг ойлгодог тул нүдэнд дээрээс ч, доороос ч тусдаг. Цасны харалган хэдэн цагийн дараа илэрдэг: нүд өвдөж, элс орсон мэт хорсож, нулимс гоожиж, хараа бүдгэрнэ.",
                    "• Үүлтэй өдөр ч нүүрийг тойруулан хаадаг нарны шил эсвэл цасны нүдний шил зүүгээрэй.",
                    "• Хэрэв тохиолдвол нүдээ харанхуй өрөөнд амрааж, эмчид үзүүлээрэй. Ихэвчлэн хэдэн хоногт эдгэрдэг.",
                ),
            ),
            ExplainerSection(
                "Үүл түүнийг хаадаггүй",
                listOf("Хэт ягаан туяаны 80 хүртэлх хувь нимгэн үүлийг нэвтэрдэг тул бүүдгэр эсвэл багавтар үүлтэй өдөр ч цэлмэг өдрийнх шиг түлэгдэж болно."),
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
            ExplainerSection(
                "Нарны тосыг зөв хэрэглэх",
                listOf(
                    "• UVA, UVB хоёуланг нь хаадаг өргөн хүрээний (broad-spectrum) тос сонгоорой.",
                    "• Хангалттай түрхээрэй: нүүр, хүзүүнд цайны халбага орчим, насанд хүрэгчийн бүх биед 30–35 мл.",
                    "• Гарахаасаа 15–20 минутын өмнө түрхэж, 2 цаг тутам, мөн усанд орсон эсвэл хөлөрсний дараа дахин түрхээрэй.",
                    "• Нарны тос нь нарнаас зайлсхийх боломжгүй үед хэрэглэх зүйл болохоос гадаа удаан байх шалтгаан биш.",
                ),
            ),
            ExplainerSection(
                "Хүүхэд",
                listOf(
                    "Хүүхдийн арьс амархан түлэгддэг бөгөөд бага насандаа наранд түлэгдэх нь хожим арьсны хорт хавдар тусах эрсдэлийг нэмэгдүүлдэг.",
                    "• 6 сар хүрээгүй нярайг шууд нарны гэрэлд бүү гаргаарай: сүүдэр, хувцас, малгай хэрэглээрэй. Нарны тос түрхэхээсээ өмнө эмчээс асуугаарай.",
                    "• Том хүүхдэд хувцас, малгай, сүүдэр дээр нь нарны тос нэмээрэй.",
                ),
            ),
            ExplainerSection(
                "Арьс, нүд, эм",
                listOf(
                    "Цайвар арьс хамгийн хурдан түлэгддэг ч хэт ягаан туяа бараан арьсыг ч гэмтээдэг бөгөөд хүн бүрийн нүд эрсдэлтэй.",
                    "Зарим эм, тухайлбал зарим антибиотик (доксициклин гэх мэт), батга болон зүрхний зарим эм арьсыг илүү хурдан түлэгдүүлдэг. Эмийн зааврыг уншиж, эсвэл эм зүйчээс асуугаарай.",
                ),
            ),
            ExplainerSection(
                "Д аминдэм",
                listOf("Арьс нарны гэрэлд Д аминдэм үүсгэдэг ч бага хэмжээ хангалттай: зун долоо хоногт 2–3 удаа гар, нүүр, шуугаа 5–15 минут наранд гаргах нь ихэнх хүнд хангалттай."),
            ),
        ),
        "Эх сурвалж: Дэлхийн эрүүл мэндийн байгууллага; АНУ-ын Хүнс, эмийн захиргаа (FDA).",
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
                "Хурд бүр ямар мэдрэгддэг вэ",
                listOf(
                    "• 2 м/с-ээс бага: тайван. Утаа бараг босоо дээшилнэ.",
                    "• 2–5 м/с: нүүрэнд мэдрэгдэж, навч шаржигнана.",
                    "• 6–10 м/с: тоос шороо, цаас хийсч, жижиг мөчир найгана.",
                    "• 11–17 м/с: хүчтэй. Том мөчир хөдөлж, салхины эсрэг алхахад хэцүү.",
                    "• 18–24 м/с: шуурга. Модны мөчир хугарч, дээвэр гэмтэж болно.",
                    "• 25 м/с ба түүнээс дээш: хүчтэй шуурга. Мод унаж, барилга гэмтэнэ.",
                ),
            ),
            ExplainerSection(
                "Хүйтэнд",
                listOf("Салхи арьснаас дулааныг хурдан зөөдөг тул температураасаа илүү хүйтэн мэдрэгддэг. Энэ нь \"мэдрэгдэх\" температур юм. Лавлахын \"Хүйтэн ба халуун\" хэсгийг үзээрэй."),
            ),
            ExplainerSection(
                "Шороон шуурга",
                listOf(
                    "Хавар, 3-р сараас 5-р сарын хооронд хуурай Говь, тал нутагт хүчтэй салхи шороон шуурга босгодог. Үзэгдэх орчин хэдхэн минутад 1 км-ээс бага болж болно.",
                    "• Гэртээ байж, цонх болон гэрийн өрхөө хаа.",
                    "• Гадаа N95 эсвэл KN95 респиратор, хамгаалалтын шил уушги, нүдийг хамгаална.",
                    "• Жолооч гэрлээ асааж хурдаа сааруулах, эсвэл замаас хол зогсох хэрэгтэй.",
                    "• Хаврын гэнэтийн шуурга малчдыг гэрээсээ хол байхад нь гэнэдүүлж байсан: мал хариулах, хол явахаасаа өмнө цаг агаарын мэдээг шалгаарай.",
                ),
            ),
        ),
        "Эх сурвалж: Дэлхийн цаг уурын байгууллага (Бофортын хэмжүүр); АНУ-ын EPA.",
    )
    Topic.HUMIDITY -> Explainer(
        listOf(
            ExplainerSection(
                "Харьцангуй чийгшил",
                listOf("Тухайн температурт агаарт багтах дээд хэмжээтэй харьцуулахад агаарт хэр их усны уур байгааг заана."),
            ),
            ExplainerSection(
                "Хувь өдрийн турш яагаад өөрчлөгддөг вэ",
                listOf(
                    "Харьцангуй чийгшил температураас хамаардаг. Шөнө агаар хөрөхөд ижил хэмжээний чийг нь агаарын багтаах хэмжээний илүү их хувийг эзэлдэг. Тиймээс агаар дахь усны хэмжээ өөрчлөгдөөгүй байсан ч хувь нь үүрээр хамгийн өндөр, үдээс хойш хамгийн бага байдаг.",
                ),
            ),
            ExplainerSection(
                "Шүүдэр цэг",
                listOf("Агаар хэдэн хэм хүртэл хөрвөл шүүдэр, цан тогтохыг заана. Энэ нь агаарт бодитоор хэр их чийг байгааг харуулдаг: −18° шүүдэр цэг бол хувь хэд ч байсан маш хуурай агаар."),
            ),
            ExplainerSection(
                "Шүүдэр цэг ба тав тух",
                listOf(
                    "Зун агаар хэр бүгчим мэдрэгдэхийг хувиас илүү шүүдэр цэг сайн харуулдаг (АНУ-ын Цаг агаарын үндэсний алба):",
                    "• 13° хүртэл: хуурай, тав тухтай.",
                    "• 13–18°: наалдамхай болж, орой бүгчим болно.",
                    "• 18°-аас дээш: бүгчим, хүнд.",
                    "Монголд зуны шүүдэр цэг ихэвчлэн бага байдаг нь эндхийн халуун Бээжин, Сөүлийнхээс хуурай мэдрэгддэг нэг шалтгаан.",
                ),
                ExplainerPicture.DEW_POINT,
            ),
            ExplainerSection(
                "Халуунд",
                listOf("Чийглэг агаар биеийг хөргөдөг хөлсний ууршилтыг удаашруулдаг. Тиймээс чийглэг үед халуун илүү хүнд мэдрэгдэж, илүү аюултай болдог."),
            ),
            ExplainerSection(
                "Гэр дотор",
                listOf(
                    "Өвөл халаалттай агаар ихэвчлэн маш хуурай байдаг нь арьс, нүд, хоолойг хатаадаг. Гэр дотор 30–50% нь тав тухтай.",
                    "60 орчим хувиас дээш удаан байвал хөгц үүсдэг. Өвөл хүйтэн цонхоор ус гоожих нь өрөөний агаар хүйтэн гадаргуудаа хэт чийглэг байгаагийн шинж: өрөөгөө богино хугацаанд агааржуулаарай.",
                ),
            ),
            ExplainerSection(
                "Өвлийн гэрийн агаар",
                listOf(
                    "−30°-ийн агаарт маш бага ус багтдаг. Үүнийг гэрт оруулж 22° хүртэл халаавал харьцангуй чийгшил нь 3%-иас ч бага болно. Хоол хийх, угаах, ургамал, хүмүүс чийг нэмдэг ч Улаанбаатарын өвлийн халаалттай өрөөнд чийгшил ихэвчлэн 30%-иас нэлээд доогуур байдаг.",
                ),
            ),
            ExplainerSection(
                "Хуурай агаарын нөлөө",
                listOf(
                    "Арьс хуурайших, уруул хагарах, нүд загатнах, хоолой хатах, хамраас цус гарах, цахилгаанд цохиулах.",
                    "• Агаар чийгшүүлэгч тусална. Доторх зогсонги усанд хөгц, нян үрждэг тул үйлдвэрлэгчийн зааврын дагуу цэвэрлээрэй.",
                    "• Угаасан хувцсаа гэртээ хатаах, савтай ус тавих нь бага зэрэг чийг нэмнэ.",
                    "• Тос, уруулын тос түрхэж, хангалттай ус уугаарай.",
                    "• 30–50%-ийг баримтлаарай; үүнээс дээш бол хөгц үүсэх эрсдэлтэй.",
                ),
            ),
            ExplainerSection(
                "Мөсөн манан",
                listOf(
                    "Хүчтэй хүйтэнд яндан, машин, цахилгаан станц, тэр байтугай хүний амьсгалаас гарах усны уур шууд жижиг мөсөн талст болон хөлдөж, агаарт хөвдөг. Энэ мөсөн манан −30°-аас дулаанд ховор бөгөөд −45° орчимд чийгийн эх үүсвэр байгаа газар бараг үргэлж үүсдэг (Америкийн цаг уурын нийгэмлэг). Улаанбаатарт утаатай холилдож, өвлийн утааг улам өтгөрүүлдэг.",
                ),
            ),
        ),
        "Эх сурвалж: АНУ-ын EPA; АНУ-ын Цаг агаарын үндэсний алба (шүүдэр цэг ба тав тух); Америкийн цаг уурын нийгэмлэг (мөсөн манан).",
    )
    Topic.PRESSURE -> Explainer(
        listOf(
            ExplainerSection(
                "Агаарын даралт",
                listOf("Дээрх агаарын жин бөгөөд гектопаскалаар (hPa) хэмждэг. Өөр өөр өндөрт буй газруудыг харьцуулах боломжтой болгох үүднээс далайн түвшинд шилжүүлсэн утгыг харуулна."),
            ),
            ExplainerSection(
                "Өөрчлөлт юу гэсэн үг вэ",
                listOf("Даралт буурах нь ихэвчлэн үүл, салхи, хур тунадас авчирдаг. Өсөх нь ихэвчлэн тогтуун, цэлмэг цаг агаар авчирдаг. Монголд өвөл тогтдог Сибирийн антициклон дэлхийн хамгийн хүчтэйн нэг бөгөөд ихэвчлэн 1040 hPa-аас давдаг."),
            ),
            ExplainerSection(
                "Өндөр ба нам даралт",
                listOf(
                    "Өндөр даралтын төвд (антициклон) агаар доош сууж дулаарах тусам хуурайшдаг тул тэнгэр ихэвчлэн цэлмэг, салхи сул байдаг. Хойд хагас бөмбөрцөгт салхи антициклоныг цагийн зүүний дагуу тойрч, гадагшаа тархдаг.",
                    "Нам даралтын төвд (циклон) агаар дээш хөөрч хөрөх тул чийг нь үүл болж, ихэвчлэн бороо, цас ордог. Салхи циклоныг цагийн зүүний эсрэг тойрч, дотогшоо татагддаг бөгөөд газрын зураг дээр даралт хурдан өөрчлөгдөх тусам хүчтэй салхилдаг.",
                ),
                ExplainerPicture.HIGH_LOW,
            ),
            ExplainerSection(
                "Хандлагыг унших",
                listOf(
                    "Сүүлийн хэдэн цагийн өөрчлөлт нь тооноос илүү ихийг хэлдэг.",
                    "• Тогтвортой: цаг агаар одоогийнхоороо үргэлжлэх магадлалтай.",
                    "• Аажим буурч байна: өөрчлөлт ирж байна, ихэвчлэн нэг хоногийн дотор үүл, салхи.",
                    "• Хурдан буурч байна, гурван цагт хэдэн hPa: хүчтэй салхи, цаг агаарын огцом өөрчлөлт хүлээгээрэй.",
                    "• Өсч байна: цаг агаар цэлмэж, тогтворжиж байна. Хурдан өсөлт богино хугацааны ширүүн, үелзсэн салхи авчирч болно.",
                ),
            ),
            ExplainerSection(
                "Монголд тогтсон дэлхийн дээд амжилт",
                listOf(
                    "750 метрээс дээш өндөрт орших станцад бүртгэгдсэн далайн түвшний хамгийн өндөр даралт 1089.1 hPa-ийг 2004 оны 12-р сарын 30-нд Завхан аймгийн Тосонцэнгэлд хэмжсэн (Дэлхийн цаг уурын байгууллага). Сибирийн антициклоны үед баруун Монголын хотгор газарт хуримтлагдах хүйтэн, нягт агаар ийм туйлын утгыг үүсгэдэг.",
                    "Өндөрт орших маш хүйтэн станцын даралтыг далайн түвшинд шилжүүлэхэд утга нь бага зэрэг өсдөг тул Дэлхийн цаг уурын байгууллага ийм станцуудыг тусдаа ангилалд бүртгэдэг.",
                ),
            ),
            ExplainerSection(
                "Өндөрлөгт",
                listOf("Улаанбаатар 1350 орчим метрийн өндөрт оршдог бөгөөд бодит даралт нь 860 hPa орчим: амьсгал бүрт далайн түвшнийхээс 15 орчим хувиар бага агаар орно. Ихэнх хүн үүнийг мэдэрдэггүй ч зочид эхний хэдэн өдөр илүү хурдан амьсгаадаж болно."),
            ),
            ExplainerSection(
                "Өндөрлөгт хоол хийх",
                listOf(
                    "Даралт бага байхад усны буцлах цэг буурдаг: Улаанбаатарт ус 100° биш 95–96° орчимд буцалдаг. Хоол арай удаан болдог тул гоймон, будаа, махыг илүү удаан чанах хэрэгтэй.",
                ),
            ),
            ExplainerSection(
                "Даралт ба биеийн байдал",
                listOf(
                    "Мигрень эсвэл үе мөчний өвдөлттэй зарим хүн цаг агаар өөрчлөгдөхөд өвдөлт нь сэдэрдэг гэдэг. Зарим хүнд холбоо байгааг судалгаа илрүүлсэн ч нотолгоо зөрүүтэй бөгөөд нөлөө байлаа ч бага.",
                ),
            ),
        ),
        "Эх сурвалж: Дэлхийн цаг уурын байгууллага (цаг агаар, уур амьсгалын туйлын үзэгдлийн архив); АНУ-ын Цаг агаарын үндэсний алба.",
    )
    Topic.VISIBILITY -> Explainer(
        listOf(
            ExplainerSection(
                "Үзэгдэх орчин",
                listOf("Том, бараан биетийг хэр хол зайнаас тод харж болохыг заана. Манан, цас, тоос шороо, утаа униар үүнийг багасгадаг."),
            ),
            ExplainerSection(
                "Зай юу гэсэн үг вэ",
                listOf(
                    "• 10 км-ээс дээш: тунгалаг.",
                    "• 1–10 км: униар, бүүдгэр эсвэл утаанаас болж багассан.",
                    "• 1 км-ээс бага: тодорхойлолтоор манан, эсвэл өтгөн тоос, цас.",
                    "• 400 орчим м-ээс бага: өтгөн манан, жолоодоход аюултай.",
                ),
            ),
            ExplainerSection(
                "Мөсөн манан",
                listOf("−30 орчим хэмээс доош хахир хүйтэнд яндан, машин, хүнээс гарсан усны уур шууд жижиг мөсөн талст болж хөлддөг. Хөндийд түгжигдсэн утаатай хамт энэ нь өвлийн өглөө Улаанбаатарын гудамжийг бүрхэж болно."),
            ),
            ExplainerSection(
                "Үзэгдэх орчин муу үед жолоодох",
                listOf(
                    "• Хурдаа сааруулж, урдах машинаас хамаагүй хол зай бариарай.",
                    "• Ойрын гэрэл, манангийн гэрэл хэрэглээрэй. Холын гэрэл мананд ойж, харагдах байдлыг улам муутгадаг.",
                ),
            ),
        ),
        "Эх сурвалж: Дэлхийн цаг уурын байгууллага; АНУ-ын Цаг уурын үндэсний алба.",
    )
    Topic.SUN -> Explainer(
        listOf(
            ExplainerSection(
                "Нар мандах, жаргах",
                listOf("Агаар мандал гэрлийг хугалдгийг тооцож, нарны дээд зах тэнгэрийн хаяанд хүрэх мөч. Өдрийн урт нь тэдгээрийн хоорондох хугацаа."),
            ),
            ExplainerSection(
                "Жилийн туршид",
                listOf("Улаанбаатарт өдрийн урт өвлийн туйлд 8 цаг 25 орчим минут, зуны туйлд 16 цаг орчим байдаг. Дэлхийн тэнхлэг 23.4°-аар хазайсан тул өвөл хойд хагас бөмбөрцөг нарнаас хазайсан байдаг."),
            ),
            ExplainerSection(
                "Үд оройтдог",
                listOf("Нар жинхэнэ үдэд хамгийн өндөрт гардаг. Улаанбаатарт энэ нь 12:00 биш, 12:40-өөс 13:10 орчмын хооронд байдаг, учир нь цаг нь илүү зүүн талд төвтэй цагийн бүсийг баримталдаг."),
            ),
            ExplainerSection(
                "Үүр, бүрэнхий",
                listOf("Нар мандахаас өмнө болон жаргасны дараа хагас цаг орчим гэгээтэй байдаг. Үүнийг иргэний бүрэнхий гэдэг."),
            ),
        ),
        "Байршил бүрийн нарны байрлалаас тооцоолсон.",
    )
    Topic.COLD_HEAT -> Explainer(
        listOf(
            ExplainerSection(
                "Мэдрэгдэх температур",
                listOf("\"Мэдрэгдэх\" температур нь агаарын температурыг салхи, чийгшил, нарны гэрэлтэй нэгтгэж, арьсанд хэр мэдрэгдэхийг илэрхийлдэг. Хүйтэнд салхи илүү хүйтэн, халуунд чийгшил илүү халуун мэдрэгдүүлдэг."),
            ),
            ExplainerSection(
                "Хөлдөлт",
                listOf(
                    "Салхитай хамт хүйтэн мэдрэгдэх тусам ил арьс хурдан хөлддөг. −27° хүртэл хөлдөх магадлал бага ч олон цаг гадаа байвал даарч хөрөх эрсдэлтэй. −28°-аас ил арьс 10–30 минутад, −55°-аас 2 минут хүрэхгүй хугацаанд хөлдөж болно.",
                    "Шинж тэмдэг: эхлээд улайх эсвэл өвдөх; дараа нь арьс цагаан эсвэл саарал шаргал болж, хэвийн бусаар хатуу, лав мэт болж, мэдээ алдана. Чих, хамар, хацар, эрүү, гар, хөлийн хуруу хамгийн түрүүнд хөлддөг.",
                    "• Дулаан газар орж, хөлдсөн хэсгийг халуун биш бүлээн усаар эсвэл биеийн дулаанаар, жишээ нь хуруугаа сугандаа хийж дулаацуул.",
                    "• Үрж, иллэж болохгүй.",
                    "• Зуух, галд бүү ээ: мэдээ алдсан арьс амархан түлэгддэг.",
                    "• Эмчид үзүүлээрэй.",
                ),
                ExplainerPicture.FROSTBITE,
            ),
            ExplainerSection(
                "Даарч хөрөх (гипотерми)",
                listOf(
                    "Бие дулаанаа үйлдвэрлэхээсээ хурдан алдахад биеийн температур 35°-аас доош унадаг. Шинж тэмдэг: чичрэх, туйлдах, ухаан балартах, гар болхи болох, санах ой муудах, хэл ээдрэх, нойрмоглох. Нялх хүүхдийн арьс тод улаан, хүйтэн болж, маш сульдаж болно.",
                    "• 103 дугаарт түргэн тусламж дуудаарай.",
                    "• Хүнийг дулаан газар оруулж, нойтон хувцсыг нь тайл.",
                    "• Эхлээд биеийн төв хэсэг буюу цээж, хүзүү, толгой, цавийг хөнжлөөр эсвэл арьсаар нь арьсанд хүргэж дулаацуул.",
                    "• Ухаантай бол бүлээн ундаа өг, харин согтууруулах ундаа бүү өг.",
                ),
            ),
            ExplainerSection(
                "Хүйтэнд хэрхэн хувцаслах вэ",
                listOf(
                    "Нэг зузаан хувцаснаас хэд хэдэн давхарга илүү дулаан бөгөөд хөлрөхөөсөө өмнө нэгийг нь тайлж болно.",
                    "• 1. Арьсанд ойр: ноосон эсвэл синтетик дотуур хувцас. Хөвөн даавуу хөлс шингээж, даруулдаг тул тохиромжгүй.",
                    "• 2. Дунд нь: ноолуур, ноос эсвэл өд сөдтэй дулаан хувцас.",
                    "• 3. Гадна нь: салхи, цас нэвтрүүлдэггүй давхарга.",
                    "• Малгай, нүүрээ ороох ороолт, бээлий (хуруутайгаас сарвуутай нь дулаан), дулаан, ус нэвтэрдэггүй гутал нэм.",
                    "• Согтууруулах ундаа дулаан мэт санагдуулдаг ч бие дулаанаа илүү хурдан алдахад хүргэдэг.",
                ),
                ExplainerPicture.LAYERS,
            ),
            ExplainerSection(
                "Халуун",
                listOf(
                    "Халуунд ядрах: их хөлрөх, арьс хүйтэн, цайвар, чийглэг болох, судасны цохилт түргэн сул, дотор муухайрах, булчин татах, ядрах, толгой эргэх, толгой өвдөх, ухаан алдах. Сэрүүн газар орж, хувцсаа сулруулж, биедээ сэрүүн нойтон даавуу тавьж, ус балгаарай. Бөөлжвөл, улам дордвол эсвэл нэг цагаас удаан үргэлжилбэл тусламж аваарай.",
                    "Халуун цохилт яаралтай тусламж шаарддаг: биеийн температур 39.4° ба түүнээс дээш, арьс халуун, улаан, судасны цохилт түргэн хүчтэй, ухаан балартах эсвэл алдах. 103 дугаарт залгаж, хүнийг сэрүүн газар оруулж хөргөөрэй. Юу ч бүү уулга.",
                    "• Өдрийн турш ус ууж, үд дунд сүүдэрт амраарай.",
                    "• Зогсоосон машинд хүүхэд, амьтныг хэзээ ч бүү орхи.",
                ),
            ),
        ),
        "Эх сурвалж: АНУ-ын CDC; Канадын Байгаль орчин, уур амьсгалын өөрчлөлтийн яам (салхины хүйтрэл).",
    )
    Topic.PRECIPITATION -> Explainer(
        listOf(
            ExplainerSection(
                "Хур тунадас орох магадлал",
                listOf("Тухайн цаг эсвэл өдөрт таны байгаа газар 0.1 мм орчим ч гэсэн бороо, цас орох магадлал. 30% гэдэг нь ийм цаг агаарт 10 удаагийн 3-т нь бага ч гэсэн тунадас ордог гэсэн үг. Хэр их, хэр удаан орохыг заадаггүй."),
            ),
            ExplainerSection(
                "Хэмжээ",
                listOf(
                    "1 мм гэдэг нь нэг хавтгай дөрвөлжин метр тутамд 1 литр ус гэсэн үг.",
                    "• Бага зэргийн бороо: цагт 2.5 мм хүртэл.",
                    "• Дунд зэргийн: цагт 2.5–7.6 мм.",
                    "• Хүчтэй: цагт 7.6 мм-ээс их.",
                    "Цасны хувьд 1 мм ус ойролцоогоор 1 см шинэ цас болдог бөгөөд маш хүйтэнд цас хуурай, сэвсгэр байх тул түүнээс их болдог.",
                ),
            ),
            ExplainerSection(
                "Монголд",
                listOf(
                    "Жилийн хур тунадасны ихэнх нь зун, 6-р сараас 8-р сарын хооронд ордог бол өвөл хуурай байдаг.",
                    "Зуны богино хугацааны аадар бороо хуурай гол, жалгаар үер буулгаж болно, үүнд Улаанбаатарын гэр хороолол ч хамаарна. Хуурай голын ёроолд хэзээ ч бүү буудаллаж, машинаа бүү зогсоо.",
                ),
            ),
            ExplainerSection(
                "Аянга цахилгаантай бороо",
                listOf(
                    "Аянга нүргэлбэл байранд ор: аянга шуурганаас 16 орчим км хүртэл зайд буудаг.",
                    "• Аюулгүй: цахилгааны утас, ус хангамжтай барилга, эсвэл цонхоо хаасан төмөр дээвэртэй машин.",
                    "• Аюултай: майхан, жижиг саравч, үүнд аянга зайлуулагчгүй гэр ч хамаарна.",
                    "• Гадаа байвал толгод, нуруунаас бууж, ганц мод, ус, төмөр хашаа, цахилгааны шугамаас хол бай. Задгай талд морьтой хүн хамгийн өндөр биет болж болно.",
                    "• Сүүлчийн аянга нүргэлснээс хойш 30 минут хүлээж байж гадагш гар.",
                ),
            ),
        ),
        "Эх сурвалж: АНУ-ын Цаг уурын үндэсний алба; Америкийн цаг уурын нийгэмлэг; Open-Meteo.",
    )
    Topic.HAZARDS -> Explainer(
        listOf(
            ExplainerSection(
                "Зуд",
                listOf(
                    "Мал бэлчээрийн өвсөнд хүрч чадахгүй эсвэл хангалттай өвс олохгүй, их хэмжээгээр хорогддог өвлийн гамшиг. Ихэвчлэн өвс тэжээл бага бэлтгэгдсэн ган гачигтай зуны дараа болдог.",
                    "• Цагаан зуд: цас хэт зузаан тул мал бэлчиж чадахгүй.",
                    "• Хар зуд: огт цасгүй тул малд ус байхгүй.",
                    "• Төмөр зуд: гэсэж, дахин хөлдсөнөөр бэлчээр мөсөн бүрхүүлд дарагдана.",
                    "• Хүйтэн зуд: удаан үргэлжлэх хахир хүйтэн.",
                    "Их цас, удаан хүйтрэлийн урьдчилсан мэдээ малчдад өвс тэжээл, хашаа хороогоо бэлдэх хугацаа олгодог.",
                ),
            ),
            ExplainerSection(
                "Цасан шуурга",
                listOf(
                    "Хүчтэй салхитай цас голдуу өвлийн сүүл, хавар болж, үзэгдэх орчныг бараг тэг болгодог.",
                    "• Цасан шуурга болно гэсэн мэдээтэй бол бүү гар.",
                    "• Машинтайгаа гацвал машинаасаа бүү холд. Цагт 10 орчим минут хөдөлгүүрээ асааж дулаацах ба угаарын хий хуримтлагдахгүйн тулд цонхоо бага зэрэг онгойлгож, яндангийн хоолойг цаснаас цэвэрлээрэй.",
                ),
            ),
            ExplainerSection(
                "Шороон шуурга",
                listOf("Хавар болдог; \"Салхи\" хэсгийг үзээрэй. Гэртээ байж, гадаа N95 эсвэл KN95 респиратор, хамгаалалтын шил зүүгээрэй."),
            ),
            ExplainerSection(
                "Үер ба аянга цахилгаан",
                listOf("Зун болдог; \"Хур тунадас\" хэсгийг үзээрэй. Хуурай голын ёроолоос хол байж, аянга нүргэлбэл байранд ороорой."),
            ),
            ExplainerSection(
                "Хахир хүйтэн ба аагим халуун",
                listOf("Хойд нутгийн хөндийд өвлийн шөнө −40°-аас доош, Говьд зуны өдөр 40°-аас дээш гарч болно. \"Хүйтэн ба халуун\" хэсгийг үзээрэй."),
            ),
            ExplainerSection(
                "Мөстөлт",
                listOf(
                    "Дагтаршсан цас, нимгэн мөс өвлийн турш зам, явган хүний замыг гулгаатай болгодог бөгөөд гадаргуу нойтон байдаг 0° орчимд хамгийн аюултай.",
                    "• Богино алхмаар аажуу алхаж, жингээ хөл дээрээ төвлөрүүлж, гараа халааснаасаа гаргаж яваарай.",
                    "• Зөөлөн жолоод: тоормос, жолоо, хурдаа аажмаар өөрчилж, хамаагүй хол зай бариарай.",
                ),
            ),
        ),
        "Эх сурвалж: НҮБ-ын OCHA, FAO (зуд); АНУ-ын Цаг уурын үндэсний алба; АНУ-ын CDC.",
    )
    Topic.FORECAST -> Explainer(
        listOf(
            ExplainerSection(
                "Урьдчилсан мэдээ хэрхэн гардаг вэ",
                listOf(
                    "Супер компьютерууд цаг уурын станц, бөмбөлөг, хиймэл дагуул, онгоцны сая сая хэмжилтээс эхлэн физикийн хуулиар агаар мандал хэрхэн өөрчлөгдөхийг тооцоолдог. Эдгээрийг цаг агаарын загвар гэдэг. Европын ECMWF, Германы DWD, АНУ-ын NOAA зэрэг дэлхийн төвүүд өөр өөрийн загвартай.",
                    "Open-Meteo байршил бүрт эдгээр загварын хамгийн сайныг сонгодог. Цаг уур, орчны шинжилгээний газрын (NAMEM) мэдээг Монголын өөрийн синоптикчид гаргадаг. AccuWeather өөрийн мэдээг гаргадаг.",
                ),
            ),
            ExplainerSection(
                "Хэр холын мэдээнд итгэх вэ",
                listOf(
                    "• 5 хоног хүртэл: 90 орчим хувь нь зөв.",
                    "• 7 хоног: 80 орчим хувь.",
                    "• 10 хоног ба түүнээс дээш: зөвхөн тал орчим нь зөв. Эдгээр өдрийг ерөнхий хандлагаар нь харах хэрэгтэй: дулаарах уу, хүйтрэх үү, чийглэг үү, хуурай юу.",
                    "Бороо яг хэзээ, хаана орохоос температурыг урьдчилан хэлэх нь илүү амархан.",
                ),
            ),
            ExplainerSection(
                "Танай гудамжнаас яагаад зөрж болох вэ",
                listOf(
                    "Загварууд газрыг хэдэн километрийн хэмжээтэй дөрвөлжинд хувааж, тус бүрд нэг утга гаргадаг. Хөндий, толгод, хот өөрөө дөрвөлжин доторх цаг агаарыг өөрчилдөг. Салхигүй өвлийн шөнө хүйтэн агаар Улаанбаатар шиг хөндийд тунадаг тул тэнд мэдээнээс илүү хүйтэн байж болно.",
                    "Цаг ойртох үед дахин шалгаарай: мэдээг өдөрт хэд хэдэн удаа шинэчилдэг.",
                ),
            ),
        ),
        "Эх сурвалж: АНУ-ын NOAA; ECMWF; Open-Meteo.",
    )
}
