package com.htg.yesaid

/** Which album each quoted song comes from. */
val SONG_ALBUM: Map<String, String> = mapOf(
    // The College Dropout
    "We Don't Care" to "The College Dropout",
    "All Falls Down" to "The College Dropout",
    "Jesus Walks" to "The College Dropout",
    "Family Business" to "The College Dropout",
    "Last Call" to "The College Dropout",
    // Late Registration
    "Touch the Sky" to "Late Registration",
    "Hey Mama" to "Late Registration",
    "Gone" to "Late Registration",
    // Graduation
    "Good Life" to "Graduation",
    "Stronger" to "Graduation",
    "Everything I Am" to "Graduation",
    "Homecoming" to "Graduation",
    "Can't Tell Me Nothing" to "Graduation",
    "Champion" to "Graduation",
    "Big Brother" to "Graduation",
    // 808s & Heartbreak
    "Heartless" to "808s & Heartbreak",
    // My Beautiful Dark Twisted Fantasy
    "Dark Fantasy" to "My Beautiful Dark Twisted Fantasy",
    "Gorgeous" to "My Beautiful Dark Twisted Fantasy",
    "POWER" to "My Beautiful Dark Twisted Fantasy",
    "Devil in a New Dress" to "My Beautiful Dark Twisted Fantasy",
    "Runaway" to "My Beautiful Dark Twisted Fantasy",
    "So Appalled" to "My Beautiful Dark Twisted Fantasy",
    // Yeezus
    "New Slaves" to "Yeezus",
    "I Am a God" to "Yeezus",
    "Bound 2" to "Yeezus",
    // The Life of Pablo
    "Ultralight Beam" to "The Life of Pablo",
    "Father Stretch My Hands Pt. 1" to "The Life of Pablo",
    "Feedback" to "The Life of Pablo",
    "I Love Kanye" to "The Life of Pablo",
    "30 Hours" to "The Life of Pablo",
    "Real Friends" to "The Life of Pablo",
    "Saint Pablo" to "The Life of Pablo",
    // ye
    "Ghost Town" to "ye",
    // Jesus Is King
    "Closed on Sunday" to "Jesus Is King",
    "Use This Gospel" to "Jesus Is King",
    // 2026 single
    "OUT OF MY MIND" to "OUT OF MY MIND"
)

fun albumFor(quote: Quote): String? = quote.song?.let { SONG_ALBUM[it] }

/**
 * Quotes without a song are tweets/interviews: white card theme.
 * Song quotes follow their album, falling back to the theme the user picked.
 */
fun themeForQuote(quote: Quote, fallback: String): AlbumTheme {
    if (quote.song == null) return themeFor("Twitter")
    val album = albumFor(quote) ?: return themeFor(fallback)
    return THEMES.firstOrNull { it.name == album } ?: themeFor(fallback)
}
