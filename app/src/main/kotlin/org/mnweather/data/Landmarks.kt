package org.mnweather.data

import java.time.LocalDate
import org.mnweather.data.Landmark.*

/** The building that stands in the weather picture, chosen by city, then by country. */
enum class Landmark {
    /** Mongolia, and Mongolian and Turkic steppe regions next to it. */
    GER,
    /** Beijing: the Hall of Prayer for Good Harvests at the Temple of Heaven. */
    TEMPLE_OF_HEAVEN,
    /** The rest of China. */
    PAGODA,
    /** Shanghai: the Lujiazui skyline across the Huangpu, with the Oriental Pearl Tower. */
    LUJIAZUI,
    /** Moscow: Saint Basil's Cathedral. */
    SAINT_BASILS,
    /** The rest of Russia: a white church with golden onion domes. */
    ONION_DOMES,
    /** Astana: the Bayterek tower. */
    BAYTEREK,
    /** Rome and Italy. */
    COLOSSEUM,
    /** London and the United Kingdom. */
    BIG_BEN,
    /** Paris and France. */
    EIFFEL_TOWER,
    /** New York: the Statue of Liberty. */
    STATUE_OF_LIBERTY,
    /** San Francisco: the Golden Gate Bridge. */
    GOLDEN_GATE,
    /** Washington, D.C.: the Capitol. */
    CAPITOL,
    /** Seattle: the Space Needle. */
    SPACE_NEEDLE,
    /** St. Louis: the Gateway Arch. */
    GATEWAY_ARCH,
    /** Chicago: Willis Tower and its neighbours. */
    WILLIS_TOWER,
    /** Los Angeles, Miami and Honolulu: palm trees and low pastel buildings. */
    PALMS,
    /** The rest of the United States: downtown skyscrapers. */
    SKYLINE,
    /** Tokyo: Tokyo Tower. */
    TOKYO_TOWER,
    /** The rest of Japan: a torii gate with Mount Fuji behind. */
    TORII,
    /** Seoul: N Seoul Tower on Namsan. */
    N_SEOUL_TOWER,
    /** The rest of South Korea: a palace gate like Gwanghwamun. */
    KOREAN_PALACE_GATE,
    /** Istanbul and Turkey: a domed mosque with minarets. */
    MOSQUE,
    /** Dubai and the United Arab Emirates: Burj Khalifa. */
    BURJ_KHALIFA,
    /** Berlin and Germany: the Brandenburg Gate. */
    BRANDENBURG_GATE,
    /** Barcelona and Spain: the Sagrada Família. */
    SAGRADA_FAMILIA,
    /** Amsterdam: tall gabled canal houses. */
    CANAL_HOUSES,
    /** The rest of the Netherlands: a windmill. */
    WINDMILL,
    /** Ulaanbaatar: the Zaisan memorial on its hill. */
    ZAISAN,
    /** Ulaanbaatar: Migjid Janraisig Süm, the tall white temple of Gandan Monastery. */
    GANDAN,
    /** Ulaanbaatar: the Government Palace on Sükhbaatar Square, with its Chinggis Khaan colonnade. */
    GOVERNMENT_PALACE,
    /** Ulaanbaatar: the Blue Sky Tower, a sail of blue glass by Sükhbaatar Square. */
    BLUE_SKY_TOWER,
    /** Darkhan: the Morin Khuur statue, a giant horse-head fiddle. */
    MORIN_KHUUR,
    /** Kharkhorin: Erdene Zuu Monastery's long white wall of stupas, with its temple roofs behind. */
    ERDENE_ZUU,
    /** Mörön: the Bronze Age deer stones of Uushigiin Uver. */
    DEER_STONES,
    /** Around Tsonjin Boldog: the Chinggis Khaan equestrian statue. */
    CHINGGIS_STATUE,
    /** Ulaanbaatar: the Choijin Lama Temple among the glass towers. */
    CHOIJIN_LAMA,
    /** Ulaanbaatar: the gate and winter house of the Bogd Khan's palace. */
    BOGD_KHAN_PALACE,
    /** Ulaanbaatar: Damdin Sükhbaatar on horseback in his square. */
    SUKHBAATAR_STATUE,
    /** Gorkhi-Terelj: Turtle Rock. */
    TURTLE_ROCK,
    /** Zuunmod: Manzushir Monastery. */
    MANZUSHIR,
    /** Selenge: Amarbayasgalant Monastery. */
    AMARBAYASGALANT,
    /** Bulgan: the extinct volcano Uran Togoo. */
    URAN_TOGOO,
    /** Arkhangai: Taikhar Rock. */
    TAIKHAR_ROCK,
    /** Övörkhangai: the Orkhon waterfall. */
    ORKHON_WATERFALL,
    /** Khövsgöl: the lake and its old steamer. */
    KHUVSGUL_LAKE,
    /** Northern Khövsgöl: the Tsaatan and their reindeer. */
    REINDEER_CAMP,
    /** South Gobi: Bayanzag, the Flaming Cliffs. */
    FLAMING_CLIFFS,
    /** South Gobi: the Khongor sand dunes and camels. */
    KHONGOR_DUNES,
    /** Middle Gobi: the Tsagaan Suvarga cliffs. */
    TSAGAAN_SUVARGA,
    /** East Gobi: the Shambhala stupas at Khamar Monastery. */
    SHAMBHALA,
    /** Western Mongolia: the glaciers and snow peaks of the Altai. */
    ALTAI_PEAKS,
    /** Bayan-Ölgii: a Kazakh eagle hunter. */
    EAGLE_HUNTER,
    /** Zavkhan: the sacred mountain Otgontenger. */
    OTGONTENGER,
    /** Khentii: Burkhan Khaldun. */
    BURKHAN_KHALDUN,
    /** Sükhbaatar province: Altan Ovoo at Dariganga. */
    ALTAN_OVOO,
    /** Dornod: gazelles on the eastern steppe. */
    GAZELLES,
    /** Govi-Altai and Khustai: takhi, wild horses. */
    TAKHI,
    /** Bayankhongor: the Shargaljuut hot springs. */
    HOT_SPRINGS,
    /** Erdenet: the open copper mine. */
    ERDENET_MINE,
    /** Ulan-Ude: the largest head of Lenin. */
    LENIN_HEAD,
    /** Hohhot: the Five Pagoda Temple. */
    FIVE_PAGODAS,
    /** Ordos: the Chinggis Khaan mausoleum. */
    ORDOS_MAUSOLEUM,
    /** Erenhot: the two dinosaurs over the road. */
    ERENHOT_DINOSAURS,
    /** Kyzyl: the Centre of Asia monument. */
    CENTRE_OF_ASIA,
    /** Elista: the Golden Abode of Buddha Shakyamuni. */
    GOLDEN_ABODE,
    /** Irkutsk: Shaman Rock on Lake Baikal. */
    BAIKAL,
    /** Beijing: the Great Wall. */
    GREAT_WALL,
    /** Lhasa: the Potala Palace. */
    POTALA,
    /** Guangzhou: the Canton Tower. */
    CANTON_TOWER,
    /** Hong Kong: Central and a junk in the harbour. */
    HONG_KONG,
    /** Xi'an: the Giant Wild Goose Pagoda. */
    WILD_GOOSE_PAGODA,
    /** Harbin: Saint Sophia, with ice towers in winter. */
    HARBIN_SOPHIA,
    /** Tianjin: the Eye. */
    TIANJIN_EYE,
    /** Chengdu: a giant panda. */
    PANDA,
    /** Saint Petersburg: the Peter and Paul Fortress. */
    PETER_AND_PAUL,
    /** Kazan: the Kul Sharif mosque. */
    KUL_SHARIF,
    /** Vladivostok: the Russky Bridge. */
    RUSSKY_BRIDGE,
    /** Novosibirsk: the opera house. */
    NOVOSIBIRSK_OPERA,
    /** Almaty: the wooden Ascension Cathedral. */
    ASCENSION_CATHEDRAL,
    /** Turkistan: the mausoleum of Khoja Ahmed Yasawi. */
    YASAWI,
    /** Osaka: the castle. */
    OSAKA_CASTLE,
    /** Kyoto: the Golden Pavilion. */
    GOLDEN_PAVILION,
    /** Taipei: Taipei 101. */
    TAIPEI_101,
    /** Cambodia: Angkor Wat. */
    ANGKOR_WAT,
    /** Bangkok and Thailand: Wat Arun. */
    WAT_ARUN,
    /** Kuala Lumpur and Malaysia: the Petronas Towers. */
    PETRONAS,
    /** Singapore: Marina Bay and the Merlion. */
    MARINA_BAY,
    /** Indonesia: Borobudur. */
    BOROBUDUR,
    /** Hanoi and Vietnam: the Turtle Tower. */
    TURTLE_TOWER,
    /** Agra and India: the Taj Mahal. */
    TAJ_MAHAL,
    /** Kathmandu and Nepal: the Boudhanath stupa. */
    BOUDHANATH,
    /** Samarkand and Uzbekistan: the Registan. */
    REGISTAN,
    /** Tehran and Iran: the Azadi Tower. */
    AZADI_TOWER,
    /** Baku and Azerbaijan: the Flame Towers. */
    FLAME_TOWERS,
    /** Riyadh and Saudi Arabia: the Kingdom Centre. */
    KINGDOM_CENTRE,
    /** Jordan: the Treasury at Petra. */
    PETRA,
    /** London: Tower Bridge. */
    TOWER_BRIDGE,
    /** Edinburgh: the castle. */
    EDINBURGH_CASTLE,
    /** Salisbury: Stonehenge. */
    STONEHENGE,
    /** Ireland: the Cliffs of Moher. */
    CLIFFS_OF_MOHER,
    /** Paris: the Arc de Triomphe. */
    ARC_DE_TRIOMPHE,
    /** Normandy: Mont-Saint-Michel. */
    MONT_SAINT_MICHEL,
    /** Lisbon and Portugal: the Belém Tower. */
    BELEM_TOWER,
    /** Pisa: the Leaning Tower. */
    LEANING_TOWER,
    /** Venice: Saint Mark's and a gondola. */
    VENICE,
    /** Milan: the cathedral. */
    MILAN_DUOMO,
    /** Athens and Greece: the Parthenon. */
    ACROPOLIS,
    /** Santorini: white houses and blue domes. */
    SANTORINI,
    /** Cologne: the cathedral. */
    COLOGNE_CATHEDRAL,
    /** Munich and the Alps of Bavaria: Neuschwanstein Castle. */
    NEUSCHWANSTEIN,
    /** Prague and Czechia: Charles Bridge and the castle. */
    PRAGUE,
    /** Budapest and Hungary: the Parliament. */
    BUDAPEST_PARLIAMENT,
    /** Vienna and Austria: the giant wheel and Saint Stephen's. */
    VIENNA,
    /** Brussels and Belgium: the Atomium. */
    ATOMIUM,
    /** Switzerland: the Matterhorn. */
    MATTERHORN,
    /** Warsaw and Poland: the Palace of Culture and Science. */
    PALACE_OF_CULTURE,
    /** Kyiv and Ukraine: Saint Michael's Golden-Domed Monastery. */
    GOLDEN_DOMES,
    /** Copenhagen and Denmark: Nyhavn. */
    NYHAVN,
    /** Stockholm and Sweden: the City Hall. */
    STOCKHOLM_CITY_HALL,
    /** Helsinki and Finland: the cathedral. */
    HELSINKI_CATHEDRAL,
    /** Norway: a fjord. */
    FJORD,
    /** Reykjavík and Iceland: Hallgrímskirkja, with northern lights. */
    HALLGRIMSKIRKJA,
    /** Cairo and Egypt: the pyramids and the Sphinx. */
    PYRAMIDS,
    /** Marrakesh and Morocco: the Koutoubia minaret. */
    KOUTOUBIA,
    /** Kenya and Tanzania: Kilimanjaro and the savanna. */
    KILIMANJARO,
    /** Cape Town and South Africa: Table Mountain. */
    TABLE_MOUNTAIN,
    /** Madagascar: the avenue of baobabs. */
    BAOBABS,
    /** New York: Brooklyn Bridge. */
    BROOKLYN_BRIDGE,
    /** Los Angeles: the Hollywood sign. */
    HOLLYWOOD,
    /** Las Vegas: the Strip. */
    LAS_VEGAS,
    /** Rapid City: Mount Rushmore. */
    MOUNT_RUSHMORE,
    /** Arizona and Utah: Monument Valley. */
    MONUMENT_VALLEY,
    /** Alaska: Denali and a moose. */
    DENALI,
    /** Toronto and Canada: the CN Tower. */
    CN_TOWER,
    /** Niagara Falls. */
    NIAGARA,
    /** Banff and Calgary: Moraine Lake. */
    MORAINE_LAKE,
    /** Mexico City and Mexico: the Angel of Independence. */
    ANGEL_OF_INDEPENDENCE,
    /** Yucatán: El Castillo at Chichén Itzá. */
    CHICHEN_ITZA,
    /** Havana and Cuba: the Capitolio and an old convertible. */
    HAVANA,
    /** Rio de Janeiro and Brazil: Christ the Redeemer. */
    CHRIST_REDEEMER,
    /** Cusco and Peru: Machu Picchu. */
    MACHU_PICCHU,
    /** Easter Island and Chile: the moai. */
    MOAI,
    /** Buenos Aires and Argentina: the Obelisk. */
    OBELISK,
    /** Sydney and Australia: the Opera House. */
    SYDNEY_OPERA,
    /** Central Australia: Uluru. */
    ULURU,
    /** Auckland and New Zealand: the Sky Tower. */
    SKY_TOWER,
    /** Antarctica: penguins. */
    PENGUINS,
    /** Anywhere without its own picture: a few low houses. */
    TOWN,
}

object Landmarks {
    /** A city or sight and its pictures. With more than one, the picture changes each day. */
    private class Spot(val lat: Double, val lon: Double, val km: Double, vararg val landmarks: Landmark)

    /** Ulaanbaatar's sights, one a day in this order. */
    val ulaanbaatar = listOf(
        ZAISAN, GANDAN, GOVERNMENT_PALACE, BLUE_SKY_TOWER, CHOIJIN_LAMA, BOGD_KHAN_PALACE, SUKHBAATAR_STATUE,
    )

    /** A place within this distance of a city's centre counts as that city. */
    const val CITY_KM = 40.0

    private fun city(lat: Double, lon: Double, vararg landmarks: Landmark) = Spot(lat, lon, CITY_KM, *landmarks)

    private val spots = listOf(
        // ---- Mongolia. Small radii, so the steppe between keeps the ger.
        Spot(47.9184, 106.9177, 20.0, *ulaanbaatar.toTypedArray()),
        Spot(47.8081, 107.5364, 15.0, CHINGGIS_STATUE), // Tsonjin Boldog
        Spot(47.9078, 107.4225, 15.0, TURTLE_ROCK), // Gorkhi-Terelj
        Spot(47.9850, 107.4600, 15.0, TURTLE_ROCK), // Terelj village
        Spot(47.7069, 106.9494, 12.0, MANZUSHIR), // Zuunmod
        Spot(47.6900, 105.8700, 25.0, TAKHI), // Khustai
        Spot(49.4867, 105.9228, 15.0, MORIN_KHUUR), // Darkhan
        Spot(49.0278, 104.0444, 15.0, ERDENET_MINE), // Erdenet
        Spot(50.2314, 106.2078, 15.0, AMARBAYASGALANT), // Sükhbaatar, Selenge's centre; not as far as Kyakhta
        Spot(49.4786, 105.0842, 25.0, AMARBAYASGALANT), // the monastery
        Spot(48.8125, 103.5347, 25.0, URAN_TOGOO), // Bulgan
        Spot(48.9950, 102.7400, 25.0, URAN_TOGOO), // the volcano
        Spot(47.1975, 102.8238, 15.0, ERDENE_ZUU), // Kharkhorin
        Spot(47.4769, 101.4503, 30.0, TAIKHAR_ROCK), // Tsetserleg
        Spot(46.2639, 102.7750, 25.0, ORKHON_WATERFALL), // Arvaikheer
        Spot(46.7850, 101.9600, 25.0, ORKHON_WATERFALL), // the waterfall
        // Wide enough to take in Uushigiin Uver, about 20 km west of the town.
        Spot(49.6342, 100.1625, 25.0, DEER_STONES, KHUVSGUL_LAKE), // Mörön
        Spot(50.4420, 100.1600, 50.0, KHUVSGUL_LAKE), // Khatgal
        Spot(51.1000, 100.5000, 60.0, KHUVSGUL_LAKE), // the lake
        Spot(51.3500, 99.3500, 60.0, REINDEER_CAMP), // Tsagaannuur
        Spot(43.5708, 104.4250, 30.0, FLAMING_CLIFFS, KHONGOR_DUNES), // Dalanzadgad
        Spot(44.1386, 103.7277, 30.0, FLAMING_CLIFFS), // Bayanzag
        Spot(43.7700, 102.2000, 60.0, KHONGOR_DUNES), // Khongoryn Els
        Spot(45.7625, 106.2708, 30.0, TSAGAAN_SUVARGA), // Mandalgovi
        Spot(44.5750, 105.7500, 30.0, TSAGAAN_SUVARGA), // the cliffs
        Spot(44.8917, 110.1167, 45.0, SHAMBHALA), // Sainshand
        Spot(48.0050, 91.6419, 30.0, ALTAI_PEAKS), // Khovd
        Spot(49.9811, 92.0667, 30.0, ALTAI_PEAKS), // Ulaangom
        Spot(48.9683, 89.9625, 40.0, EAGLE_HUNTER, ALTAI_PEAKS), // Ölgii
        Spot(49.1500, 87.8300, 50.0, ALTAI_PEAKS), // Altai Tavan Bogd
        Spot(47.7417, 96.8444, 30.0, OTGONTENGER), // Uliastai
        Spot(47.6083, 97.5528, 30.0, OTGONTENGER), // the mountain
        Spot(46.3722, 96.2583, 30.0, TAKHI), // Altai
        Spot(46.1944, 100.7181, 30.0, HOT_SPRINGS), // Bayankhongor
        Spot(46.3300, 101.2300, 25.0, HOT_SPRINGS), // Shargaljuut
        Spot(47.3194, 110.6556, 30.0, BURKHAN_KHALDUN), // Chinggis, formerly Öndörkhaan
        Spot(48.7600, 109.0100, 50.0, BURKHAN_KHALDUN), // the mountain
        Spot(46.6806, 113.2792, 30.0, ALTAN_OVOO), // Baruun-Urt
        Spot(45.3100, 113.8500, 40.0, ALTAN_OVOO), // Dariganga
        Spot(48.0781, 114.5350, 40.0, GAZELLES), // Choibalsan

        // ---- China
        city(39.9042, 116.4074, TEMPLE_OF_HEAVEN, GREAT_WALL), // Beijing
        Spot(40.4319, 116.5704, 30.0, GREAT_WALL), // Mutianyu
        city(31.2304, 121.4737, LUJIAZUI), // Shanghai
        city(40.8424, 111.7490, FIVE_PAGODAS), // Hohhot
        Spot(39.8170, 109.9800, 60.0, ORDOS_MAUSOLEUM), // Ordos
        city(43.6532, 111.9770, ERENHOT_DINOSAURS), // Erenhot
        city(29.6520, 91.1721, POTALA), // Lhasa
        city(23.1291, 113.2644, CANTON_TOWER), // Guangzhou
        Spot(22.3193, 114.1694, 20.0, HONG_KONG), // not as far as Shenzhen
        city(34.3416, 108.9398, WILD_GOOSE_PAGODA), // Xi'an
        city(45.8038, 126.5350, HARBIN_SOPHIA), // Harbin
        city(39.3434, 117.3616, TIANJIN_EYE), // Tianjin
        city(30.5728, 104.0668, PANDA), // Chengdu

        // ---- Russia and Kazakhstan
        city(55.7558, 37.6173, SAINT_BASILS), // Moscow
        city(51.8335, 107.5841, LENIN_HEAD), // Ulan-Ude
        city(51.7191, 94.4378, CENTRE_OF_ASIA), // Kyzyl
        city(46.3078, 44.2558, GOLDEN_ABODE), // Elista
        Spot(52.2870, 104.3050, 75.0, BAIKAL), // Irkutsk and Listvyanka
        Spot(53.1950, 107.3430, 80.0, BAIKAL), // Olkhon
        city(59.9311, 30.3609, PETER_AND_PAUL), // Saint Petersburg
        city(55.7963, 49.1088, KUL_SHARIF), // Kazan
        city(43.1155, 131.8855, RUSSKY_BRIDGE), // Vladivostok
        city(55.0084, 82.9357, NOVOSIBIRSK_OPERA), // Novosibirsk
        city(51.1694, 71.4491, BAYTEREK), // Astana
        city(43.2220, 76.8512, ASCENSION_CATHEDRAL), // Almaty
        city(43.2973, 68.2517, YASAWI), // Turkistan

        // ---- The rest of Asia
        city(35.6762, 139.6503, TOKYO_TOWER), // Tokyo
        city(34.6937, 135.5022, OSAKA_CASTLE), // Osaka
        city(35.0116, 135.7681, GOLDEN_PAVILION), // Kyoto
        city(37.5665, 126.9780, N_SEOUL_TOWER), // Seoul
        city(25.0330, 121.5654, TAIPEI_101), // Taipei
        city(41.0082, 28.9784, MOSQUE), // Istanbul
        city(25.2048, 55.2708, BURJ_KHALIFA), // Dubai

        // ---- Europe
        city(51.5074, -0.1278, BIG_BEN, TOWER_BRIDGE), // London
        city(55.9533, -3.1883, EDINBURGH_CASTLE), // Edinburgh
        Spot(51.0688, -1.7945, 25.0, STONEHENGE), // Salisbury
        city(48.8566, 2.3522, EIFFEL_TOWER, ARC_DE_TRIOMPHE), // Paris
        city(48.6361, -1.5115, MONT_SAINT_MICHEL),
        city(41.3874, 2.1686, SAGRADA_FAMILIA), // Barcelona
        city(41.9028, 12.4964, COLOSSEUM), // Rome
        Spot(43.7228, 10.4017, 25.0, LEANING_TOWER), // Pisa
        city(45.4408, 12.3155, VENICE), // Venice
        city(45.4642, 9.1900, MILAN_DUOMO), // Milan
        city(36.4072, 25.4567, SANTORINI),
        city(52.5200, 13.4050, BRANDENBURG_GATE), // Berlin
        city(50.9375, 6.9603, COLOGNE_CATHEDRAL), // Cologne
        city(48.1351, 11.5820, NEUSCHWANSTEIN), // Munich
        city(47.5576, 10.7498, NEUSCHWANSTEIN), // the castle
        city(52.3676, 4.9041, CANAL_HOUSES), // Amsterdam

        // ---- The Americas
        city(40.7128, -74.0060, STATUE_OF_LIBERTY, BROOKLYN_BRIDGE), // New York
        city(37.7749, -122.4194, GOLDEN_GATE), // San Francisco
        city(38.9072, -77.0369, CAPITOL), // Washington, D.C.
        city(47.6062, -122.3321, SPACE_NEEDLE), // Seattle
        city(38.6270, -90.1994, GATEWAY_ARCH), // St. Louis
        city(41.8781, -87.6298, WILLIS_TOWER), // Chicago
        city(34.0522, -118.2437, PALMS, HOLLYWOOD), // Los Angeles
        city(25.7617, -80.1918, PALMS), // Miami
        city(21.3069, -157.8583, PALMS), // Honolulu
        city(36.1699, -115.1398, LAS_VEGAS), // Las Vegas
        Spot(44.0805, -103.2310, 50.0, MOUNT_RUSHMORE), // Rapid City
        Spot(36.9980, -110.0985, 70.0, MONUMENT_VALLEY),
        Spot(61.2181, -149.9003, 60.0, DENALI), // Anchorage
        Spot(64.8378, -147.7164, 60.0, DENALI), // Fairbanks
        Spot(63.1148, -151.1926, 120.0, DENALI), // the mountain
        Spot(43.0896, -79.0849, 25.0, NIAGARA),
        Spot(51.0447, -114.0719, 50.0, MORAINE_LAKE), // Calgary
        Spot(51.1784, -115.5708, 60.0, MORAINE_LAKE), // Banff
        Spot(20.9674, -89.5926, 50.0, CHICHEN_ITZA), // Mérida
        Spot(20.6843, -88.5678, 50.0, CHICHEN_ITZA),
        Spot(21.1619, -86.8515, 70.0, CHICHEN_ITZA), // Cancún

        // ---- Oceania
        Spot(-25.3444, 131.0369, 120.0, ULURU),
        Spot(-23.6980, 133.8807, 60.0, ULURU), // Alice Springs
    )

    /** One picture for a whole country, where no city nearer has its own. */
    private val countries = mapOf(
        "MN" to GER,
        // Kazakh and Kyrgyz yurts are the same kind of round felt tent.
        "KZ" to GER, "KG" to GER,
        "CN" to PAGODA, "HK" to HONG_KONG, "TW" to TAIPEI_101, "JP" to TORII, "KR" to KOREAN_PALACE_GATE,
        "KH" to ANGKOR_WAT, "TH" to WAT_ARUN, "MY" to PETRONAS, "SG" to MARINA_BAY, "ID" to BOROBUDUR, "VN" to TURTLE_TOWER,
        "IN" to TAJ_MAHAL, "NP" to BOUDHANATH, "UZ" to REGISTAN, "IR" to AZADI_TOWER, "AZ" to FLAME_TOWERS,
        "SA" to KINGDOM_CENTRE, "AE" to BURJ_KHALIFA, "JO" to PETRA, "TR" to MOSQUE,
        "RU" to ONION_DOMES, "UA" to GOLDEN_DOMES, "PL" to PALACE_OF_CULTURE, "CZ" to PRAGUE, "HU" to BUDAPEST_PARLIAMENT,
        "AT" to VIENNA, "CH" to MATTERHORN, "DE" to BRANDENBURG_GATE, "NL" to WINDMILL, "BE" to ATOMIUM,
        "GB" to BIG_BEN, "IE" to CLIFFS_OF_MOHER, "FR" to EIFFEL_TOWER, "ES" to SAGRADA_FAMILIA, "PT" to BELEM_TOWER,
        "IT" to COLOSSEUM, "GR" to ACROPOLIS,
        "DK" to NYHAVN, "SE" to STOCKHOLM_CITY_HALL, "FI" to HELSINKI_CATHEDRAL, "NO" to FJORD, "IS" to HALLGRIMSKIRKJA,
        "EG" to PYRAMIDS, "MA" to KOUTOUBIA, "KE" to KILIMANJARO, "TZ" to KILIMANJARO, "ZA" to TABLE_MOUNTAIN, "MG" to BAOBABS,
        "US" to SKYLINE, "CA" to CN_TOWER, "MX" to ANGEL_OF_INDEPENDENCE, "CU" to HAVANA,
        "BR" to CHRIST_REDEEMER, "PE" to MACHU_PICCHU, "CL" to MOAI, "AR" to OBELISK,
        "AU" to SYDNEY_OPERA, "NZ" to SKY_TOWER, "AQ" to PENGUINS,
    )

    /** Built-in cities outside Mongolia, without a sight here, where the ger belongs: Inner Mongolia and Buryatia. */
    private val gerCities = setOf("Baotou", "Hailar", "Chifeng", "Xilinhot", "Tongliao", "Kyakhta")

    /** Every picture [place] can have, in the order the days show them. */
    fun picturesOf(place: Place): List<Landmark> {
        spots.map { it to distanceKm(place.lat, place.lon, it.lat, it.lon) }
            .filter { (spot, km) -> km <= spot.km }
            .minByOrNull { (_, km) -> km }
            ?.let { (spot, _) -> return spot.landmarks.asList() }
        Places.all.firstOrNull { it.nameEn in gerCities && distanceKm(place.lat, place.lon, it.lat, it.lon) <= CITY_KM }
            ?.let { return listOf(GER) }
        // Places saved by older versions, or named only by coordinates, may have no country:
        // borrow it from a built-in city nearby.
        val country = place.country ?: Places.nearest(place.lat, place.lon, NEARBY_COUNTRY_KM)?.country
        return listOf(countries[country] ?: TOWN)
    }

    /** The picture for [place] on [date]: the same all day, so home and widgets agree. */
    fun forPlace(place: Place, date: LocalDate = LocalDate.now()): Landmark {
        val pictures = picturesOf(place)
        return pictures[Math.floorMod(date.toEpochDay(), pictures.size.toLong()).toInt()]
    }

    private const val NEARBY_COUNTRY_KM = 250.0
}
