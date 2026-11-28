package com.htg.yesaid

data class QuoteClip(val videoId: String, val start: Int, val end: Int)

// Pre-set video id and lyric timestamps (seconds) for every playable quote.
val QUOTE_CLIPS: Map<String, QuoteClip> = mapOf(
    "Can we get much higher?" to QuoteClip("UTH1VNHLjng", 25, 30),
    "Can't tell me nothing." to QuoteClip("Vcljvd4Ef_o", 62, 67),
    "Closed on Sunday, you my Chick-fil-A." to QuoteClip("MKM90u7pf3U", 34, 40),
    "Did you realize that you were a champion in their eyes?" to QuoteClip("jKT4ArZCkso", 16, 21),
    "Everything I'm not made me everything I am." to QuoteClip("ZtkNfC5Oymw", 9, 15),
    "Father, stretch my hands." to QuoteClip("wuO4_P_8p-Q", 29, 34),
    "For me, giving up's way harder than trying." to QuoteClip("jKT4ArZCkso", 83, 86),
    "God show me the way because the devil's trying to break me down." to QuoteClip("MYF7H_fpc-g", 36, 40),
    "Hard to be humble when you're stunting on a Jumbotron." to QuoteClip("sk3rpYkiHe8", 63, 67),
    "Having money's not everything, not having it is." to QuoteClip("U-N8gJ4HdYc", 167, 172),
    "Hey Mama, I wanna scream so loud for you, so proud of you." to QuoteClip("B3NmMKfl3Ic", 15, 20),
    "Hurry up with my damn croissants." to QuoteClip("KuQoQgL63Xo", 118, 122),
    "I always find something wrong." to QuoteClip("Bm5iA4Zupek", 62, 68),
    "I am a god." to QuoteClip("KuQoQgL63Xo", 47, 53),
    "I guess every superhero need his theme music." to QuoteClip("L53gjP-TtGE", 21, 26),
    "I know you're tired of loving, of loving with nobody to love." to QuoteClip("wVRF3SqLUi0", 107, 113),
    "I love you like Kanye loves Kanye." to QuoteClip("ch8g-sJb6ow", 40, 47),
    "I miss the old Kanye." to QuoteClip("ch8g-sJb6ow", 1, 4),
    "I'd rather be a dick than a swallower." to QuoteClip("vQ0u09mFodw", 60, 64),
    "I'm ahead of my time, sometimes years out." to QuoteClip("TwPCaWQIJME", 254, 257),
    "I'm not out of control, I'm just not in their control." to QuoteClip("ppsTjmgTncM", 42, 46),
    "I'm so appalled." to QuoteClip("0o9HzQ3zAcE", 21, 25),
    "I'm trying to right my wrongs, but it's funny them same wrongs helped me write this song." to QuoteClip("B95OUKk7alM", 124, 129),
    "Is hip hop just a euphemism for a new religion?" to QuoteClip("miJAfs7jhak", 124, 128),
    "Keep your nose out the sky, keep your heart to God, and keep your face to the rising sun." to QuoteClip("JwAjANmjajc", 159, 162),
    "Let's have a toast for the douchebags." to QuoteClip("Bm5iA4Zupek", 82, 86),
    "Name one genius that ain't crazy." to QuoteClip("wcKkSyAip7c", 71, 74),
    "No one man should have all that power." to QuoteClip("L53gjP-TtGE", 24, 29),
    "Nothing hurts anymore, I feel kinda free." to QuoteClip("qAsHVwl-MU4", 169, 178),
    "Now I could let these dream killers kill my self-esteem, or use my arrogance as steam to power my dreams." to QuoteClip("cpbeS15sHZ0", 158, 162),
    "People never get the flowers while they can still smell them." to QuoteClip("HInIGGXhJHs", 248, 252),
    "Reach for the stars so if you fall you land on a cloud." to QuoteClip("EzU0ofo3jOs", 131, 135),
    "Real friends, how many of us?" to QuoteClip("fWD9GF-Ogf4", 21, 25),
    "That that don't kill me can only make me stronger." to QuoteClip("PsO6ZnUZI0g", 4, 10),
    "This is a God dream." to QuoteClip("6oHdAA3AqnE", 30, 33),
    "Use this gospel for protection." to QuoteClip("8yQVcGkbpAc", 31, 36),
    "Wait 'til I get my money right." to QuoteClip("Vcljvd4Ef_o", 2, 8),
    "We're all self-conscious, I'm just the first to admit it." to QuoteClip("W0VnPiyXSRQ", 166, 169),
    "Welcome to the good life." to QuoteClip("U-N8gJ4HdYc", 23, 26),
)

fun clipFor(quote: Quote): QuoteClip? = QUOTE_CLIPS[quote.text]
