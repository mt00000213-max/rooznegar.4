package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.DailyPrayerTimes
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.ui.theme.AmiriFamily

data class QuranVerseItem(
    val id: String,
    val refFa: String,
    val arabic: String,
    val translationFa: String
)

val MUSHARATAH_VERSES = listOf(
    QuranVerseItem(
        "ahzab23",
        "سوره احزاب، آیه ۲۳",
        "مِنَ الْمُؤْمِنِينَ رِجَالٌ صَدَقُوا مَا عَاهَدُوا اللَّهَ عَلَيْهِ فَمِنْهُمْ مَنْ قَضَىٰ نَحْبَهُ وَمِنْهُمْ مَنْ يَنْتَظِرُ وَمَا بَدَّلُوا تَبْدِيلًا",
        "از میان مؤمنان مردانی هستند که بر پیمانی که با خدا بستند راست و استوار ماندند؛ برخی پیمان خود را به پایان بردند و برخی در انتظارند و هرگز تغییری ندادند."
    ),
    QuranVerseItem(
        "nur37",
        "سوره نور، آیه ۳۷",
        "رِجَالٌ لَا تُلْهِيهِمْ تِجَارَةٌ وَلَا بَيْعٌ عَنْ ذِكْرِ اللَّهِ وَإِقَامِ الصَّلَاةِ وَإِيتَاءِ الزَّكَاةِ",
        "مردانی که نه تجارت و نه معامله، آنان را از یاد خدا و برپاداشتن نماز و پرداخت زکات غافل نمی‌کند."
    ),
    QuranVerseItem(
        "nahl91",
        "سوره نحل، آیه ۹۱",
        "وَأَوْفُوا بِعَهْدِ اللَّهِ إِذَا عَاهَدْتُمْ وَلَا تَنْقُضُوا الْأَيْمَانَ بَعْدَ تَوْكِيدِهَا وَقَدْ جَعَلْتُمُ اللَّهَ عَلَيْكُمْ كَفِيلًا إِنَّ اللَّهَ يَعْلَمُ مَا تَفْعَلُونَ",
        "و هرگاه با خدا پیمان بستید به آن وفا کنید و سوگندها را پس از استوار کردن نشکنید؛ زیرا خدا را بر خود ضامن قرار داده‌اید و او به آنچه می‌کنید آگاه است."
    ),
    QuranVerseItem(
        "rad20",
        "سوره رعد، آیات ۲۰ و ۲۳–۲۴",
        "الَّذِينَ يُوفُونَ بِعَهْدِ اللَّهِ وَلَا يَنْقُضُونَ الْمِيثَاقَ ... جَنَّاتُ عَدْنٍ يَدْخُلُونَهَا ... وَالْمَلَائِكَةُ يَدْخُلُونَ عَلَيْهِمْ مِنْ كُلِّ بَابٍ سَلَامٌ عَلَيْكُمْ بِمَا صَبَرْتُمْ",
        "آنان که به عهد خدا وفا می‌کنند و پیمان را نمی‌شکنند، وارد باغ‌های عدن می‌شوند و فرشتگان از هر در بر آنان وارد شده و می‌گویند: سلام بر شما باد به پاداش صبرتان."
    ),
    QuranVerseItem(
        "fath10",
        "سوره فتح، آیه ۱۰",
        "وَمَنْ أَوْفَىٰ بِمَا عَاهَدَ عَلَيْهُ اللَّهَ فَسَيُؤْتِيهِ أَجْرًا عَظِيمًا",
        "و هر کس به آنچه با خدا پیمان بسته وفا کند، خداوند پاداش بزرگی به او خواهد داد."
    ),
    QuranVerseItem(
        "tawbah111",
        "سوره توبه، آیه ۱۱۱",
        "إِنَّ اللَّهَ اشْتَرَىٰ مِنَ الْمُؤْمِنِينَ أَنْفُسَهُمْ وَأَمْوَالَهُمْ بِأَنَّ لَهُمُ الْجَنَّةَ ... وَعْدًا عَلَيْهِ حَقًّا فِي التَّوْرَاةِ وَالْإِنْجِيلِ وَالْقُرْآنِ",
        "همانا خداوند جان‌ها و اموال مؤمنان را به بهای بهشت خریداری کرده است؛ وعده‌ای حق بر عهده او در تورات و انجیل و قرآن."
    ),
    QuranVerseItem(
        "alimran77",
        "سوره آل‌عمران، آیه ۷۷",
        "إِنَّ الَّذِينَ يَشْتَرُونَ بِعَهْدِ اللَّهِ وَأَيْمَانِهِمْ ثَمَنًا قَلِيلًا أُولَٰئِكَ لَا خَلَاقَ لَهُمْ فِي الْآخِرَةِ ... وَلَهُمْ عَذَابٌ أَلِيمٌ",
        "آنان که پیمان خدا و سوگندهای خود را به بهای ناچیز می‌فروشند، در آخرت بهره‌ای ندارند و عذابی دردناک برایشان خواهد بود."
    ),
    QuranVerseItem(
        "baqarah40",
        "سوره بقره، آیه ۴۰",
        "يَا بَنِي إِسْرَائِيلَ اذْكُرُوا نِعْمَتِيَ الَّتِي أَنْعَمْتُ عَلَيْكُمْ وَأَوْفُوا بِعَهْدِي أُوفِ بِعَهْدِكُمْ وَإِيَّايَ فَارْهَبُونِ",
        "نعمتم را که بر شما ارزانی داشتم یاد کنید و به پیمان من وفا کنید تا به پیمان شما وفا کنم، و تنها از من پروا داشته باشید."
    ),
    QuranVerseItem(
        "baqarah284",
        "سوره بقره، آیه ۲۸۴",
        "وَإِنْ تُبْدُوا مَا فِي أَنْفُسِكُمْ أَوْ تُخْفُوهُ يُحَاسِبْكُمْ بِهِ اللَّهُ",
        "و آنچه در دل‌هایتان هست را آشکار کنید یا پنهان بدارید، خداوند شما را بر اساس آن محاسبه می‌کند."
    ),
    QuranVerseItem(
        "hashr18",
        "سوره حشر، آیه ۱۸",
        "يَا أَيُّهَا الَّذِينَ آمَنُوا اتَّقُوا اللَّهَ وَلْتَنْظُرْ نَفْسٌ مَا قَدَّمَتْ لِغَدٍ",
        "ای کسانی که ایمان آورده‌اید، از خدا پروا کنید و هر کس بنگرد چه چیزی برای فردای خود پیش فرستاده است."
    ),
    QuranVerseItem(
        "maidah105",
        "سوره مائده، آیه ۱۰۵",
        "يَا أَيُّهَا الَّذِينَ آمَنُوا عَلَيْكُمْ أَنْفُسَكُمْ لَا يَضُرُّكُمْ مَنْ ضَلَّ إِذَا اهْتَدَيْتُمْ",
        "ای کسانی که ایمان آورده‌اید، مراقب خود باشید؛ اگر شما راه هدایت را بیابید، گمراهی دیگران به شما زیانی نمی‌رساند."
    ),
    QuranVerseItem(
        "qaf21",
        "سوره ق، آیه ۲۱",
        "وَجَاءَتْ كُلُّ نَفْسٍ مَعَهَا سَائِقٌ وَشَهِيدٌ",
        "و هر انسانی می‌آید در حالی که یک راهنما و یک گواه همراه اوست."
    ),
    QuranVerseItem(
        "yusuf53",
        "سوره یوسف، آیه ۵۳",
        "وَمَا أُبَرِّئُ نَفْسِي إِنَّ النَّفْسَ لَأَمَّارَةٌ بِالسُّوءِ إِلَّا مَا رَحِمَ رَبِّي",
        "و نفس خود را تبرئه نمی‌کنم؛ زیرا نفس پیوسته به بدی فرمان می‌دهد، مگر آنکه پروردگارم رحم کند."
    )
)

private val DUA_AHD_SECTIONS = listOf(
    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ" to "به نام خداوند بخشنده مهربان",
    "اللَّهُمَّ رَبَّ النُّورِ الْعَظِيمِ، وَرَبَّ الْكُرْسِيِّ الرَّفِيعِ، وَرَبَّ الْبَحْرِ الْمَسْجُورِ، وَمُنْزِلَ التَّوْرَاةِ وَالْإِنْجِيلِ وَالزَّبُورِ، وَرَبَّ الظِّلِّ وَالْحَرُورِ، وَمُنْزِلَ الْقُرْآنِ الْعَظِيمِ، وَرَبَّ الْمَلَائِكَةِ الْمُقَرَّبِينَ وَالْأَنْبِيَاءِ وَالْمُرْسَلِينَ." to "خدایا! ای پروردگار نور بزرگ و کرسی بلند، ای پروردگار دریای لبریز و فرستنده‌ی تورات و انجیل و زبور، ای پروردگار سایه و گرما و فرستنده‌ی قرآن عظیم، ای پروردگار فرشتگان مقرب و پیامبران و رسولان.",
    "اللَّهُمَّ إِنِّي أَسْأَلُكَ بِوَجْهِكَ الْكَرِيمِ، وَبِنُورِ وَجْهِكَ الْمُنِيرِ، وَمُلْكِكَ الْقَدِيمِ، يَا حَيُّ يَا قَيُّومُ أَسْأَلُكَ بِاسْمِكَ الَّذِي أَشْرَقَتْ بِهِ السَّمَاوَاتُ وَالْأَرَضُونَ، وَبِاسْمِكَ الَّذِي يَصْلَحُ بِهِ الْأَوَّلُونَ وَالْآخِرُونَ، يَا حَيًّا قَبْلَ كُلِّ حَيٍّ، وَيَا حَيًّا بَعْدَ كُلِّ حَيٍّ، وَيَا حَيًّا حِينَ لَا حَيَّ، يَا مُحْيِيَ الْمَوْتَى وَمُمِيتَ الْأَحْيَاءِ، يَا حَيُّ لَا إِلَٰهَ إِلَّا أَنْتَ." to "خدایا از تو می‌خواهم به حق ذات کریمانه‌ات و به نورِ رخسار روشنی‌بخشت و فرمانروایی دیرینه‌ات، ای زنده و پاینده! تو را به آن نامت می‌خوانم که آسمان‌ها و زمین‌ها با آن درخشید و گذشتگان و آیندگان به واسطه‌اش سامان یافتند، ای زنده پیش از هر زنده و پس از هر زنده، ای زنده در آن هنگام که زنده‌ای نبود، ای زنده‌کننده مردگان، معبودی جز تو نیست.",
    "اللَّهُمَّ بَلِّغْ مَوْلَانَا الْإِمَامَ الْهَادِيَ الْمَهْدِيَّ الْقَائِمَ بِأَمْرِكَ، صَلَوَاتُ اللَّهِ عَلَيْهِ وَعَلَى آبَائِهِ الطَّاهِرِينَ، عَنْ جَمِيعِ الْمُؤْمِنِينَ وَالْمُؤْمِنَاتِ فِي مَشَارِقِ الْأَرْضِ وَمَغَارِبِهَا، سَهْلِهَا وَجَبَلِهَا، وَبَرِّهَا وَبَحْرِهَا، وَعَنِّي وَعَنْ وَالِدَيَّ مِنَ الصَّلَوَاتِ زِنَةَ عَرْشِ اللَّهِ وَمِدَادَ كَلِمَاتِهِ." to "خدایا، از سوی همه مردان و زنان مؤمن در شرق و غرب زمین، دشت و کوه و خشکی و دریا، و از سوی من و پدر و مادرم، به پیشگاه مولایمان امام هادی مهدی قائم به امر تو — درود خدا بر او و پدران پاکش — درودهایی هم‌وزن عرش خدا و به اندازه مرکب کلمات او برسان.",
    "اللَّهُمَّ إِنِّي أُجَدِّدُ لَهُ فِي صَبِيحَةِ يَوْمِي هَٰذَا وَمَا عِشْتُ مِنْ أَيَّامِي عَهْدًا وَعَقْدًا وَبَيْعَةً لَهُ فِي عُنُقِي، لَا أَحُولُ عَنْهَا وَلَا أَزُولُ أَبَدًا." to "خدایا، در بامداد این روز و تا هرگاه از روزهای عمرم زنده باشم، عهد و پیمان و بیعتی استوار برای او بر گردن خویش تازه می‌کنم که هرگز از آن رویگردان نشوم.",
    "اللَّهُمَّ اجْعَلْنِي مِنْ أَنْصَارِهِ وَأَعْوَانِهِ، وَالذَّابِّينَ عَنْهُ، وَالْمُسَارِعِينَ إِلَيْهِ فِي قَضَاءِ حَوَائِجِهِ، وَالْمُمْتَثِلِينَ لِأَوَامِرِهِ، وَالْمُحَامِينَ عَنْهُ، وَالسَّابِقِينَ إِلَى إِرَادَتِهِ، وَالْمُسْتَشْهَدِينَ بَيْنَ يَدَيْهِ." to "خدایا مرا از یاران و مددکاران او و از مدافعانش و شتابندگان در برآوردن خواسته‌هایش و فرمانبرداران اوامر او قرار ده.",
    "اللَّهُمَّ إِنْ حَالَ بَيْنِي وَبَيْنَهُ الْمَوْتُ الَّذِي جَعَلْتَهُ عَلَى عِبَادِكَ حَتْمًا مَقْضِيًّا، فَأَخْرِجْنِي مِنْ قَبْرِي مُؤْتَزِرًا كَفَنِي، شَاهِرًا سَيْفِي، مُجَرِّدًا قَنَاتِي، مُلَبِّيًا دَعْوَةَ الدَّاعِي فِي الْحَاضِرِ وَالْبَادِي." to "خدایا، اگر مرگی که بر بندگانت حتمی گردانیده‌ای میان من و او فاصله انداخت، مرا کفن‌پوش و آماده از قبرم برانگیز تا دعوت دعوت‌کننده را لبیک گویم.",
    "اللَّهُمَّ أَرِنِي الطَّلْعَةَ الرَّشِيدَةَ، وَالْغُرَّةَ الْحَمِيدَةَ، وَاكْحُلْ نَاظِرِي بِنَظْرَةٍ مِنِّي إِلَيْهِ، وَعَجِّلْ فَرَجَهُ، وَسَهِّلْ مَخْرَجَهُ، وَأَوْسِعْ مَنْهَجَهُ، وَاسْلُكْ بِي مَحَجَّتَهُ." to "خدایا، آن سیمای هدایت‌گر و رخسار ستوده را به من بنمایان، دیده مرا به نگاهی به سوی او سرمه بکش، در فرجش شتاب فرما و راهش را هموار گردان.",
    "اللَّهُمَّ وَاشْدُدْ بِهِ أَزْرَنَا، وَأَحْيِ بِهِ بِلَادَكَ، وَأَحْيِ بِهِ عِبَادَكَ، فَإِنَّكَ قُلْتَ وَقَوْلُكَ الْحَقُّ: ظَهَرَ الْفَسَادُ فِي الْبَرِّ وَالْبَحْرِ بِمَا كَسَبَتْ أَيْدِي النَّاسِ." to "خدایا به واسطه او پشتوانه ما را استوار گردان و سرزمین‌ها و بندگانت را زنده کن؛ زیرا فرموده‌ای و سخن تو حق است.",
    "الْعَجَلَ الْعَجَلَ يَا مَوْلَايَ يَا صَاحِبَ الزَّمَانِ." to "شتاب کن، شتاب کن ای مولای من، ای صاحب‌الزمان."
)

@Composable
fun DuaAhdReaderDialog(
    streakDays: Int,
    alreadyReadToday: Boolean,
    onMarkReadToday: () -> Unit,
    onDismiss: () -> Unit
) {
    var showTranslation by remember { mutableStateOf(true) }
    var arabicSize by remember { mutableStateOf(20f) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top serene header
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.ArrowForward, contentDescription = "بازگشت")
                                }
                                Column {
                                    Text("دعای عهد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        "چله صبحگاهی: روز ${TripleCalendar.toPersianDigits(streakDays)} از ۴۰",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { arabicSize = (arabicSize - 2f).coerceAtLeast(16f) }, modifier = Modifier.size(32.dp)) {
                                    Text("−", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                                IconButton(onClick = { arabicSize = (arabicSize + 2f).coerceAtMost(30f) }, modifier = Modifier.size(32.dp)) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = showTranslation,
                                onClick = { showTranslation = !showTranslation },
                                label = { Text(if (showTranslation) "ترجمه: روشن" else "ترجمه: خاموش", fontSize = 11.sp) }
                            )
                            Button(
                                onClick = onMarkReadToday,
                                enabled = !alreadyReadToday,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(if (alreadyReadToday) Icons.Default.CheckCircle else Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (alreadyReadToday) "امروز خوانده شد" else "ثبت قرائت امروز", fontSize = 11.sp)
                            }
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DUA_AHD_SECTIONS.forEach { (ar, fa) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    ar,
                                    fontFamily = AmiriFamily,
                                    fontSize = (arabicSize + 2f).sp,
                                    lineHeight = ((arabicSize + 2f) * 2.05f).sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                )
                                if (showTranslation) {
                                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                    Text(
                                        fa,
                                        fontSize = (arabicSize * 0.66f).coerceIn(12f, 17f).sp,
                                        lineHeight = (arabicSize * 1.15f).coerceIn(20f, 28f).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
