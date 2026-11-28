package com.htg.yesaid

import androidx.compose.ui.graphics.Color

data class AlbumTheme(
    val name: String,
    val bg: Color,
    val fg: Color,
    val accent: Color,
    val lightStatus: Boolean
)

val THEMES = listOf(
    AlbumTheme("Ye Said", Color(0xFFF26B1D), Color(0xFF111111), Color(0xFFFFFFFF), true),
    AlbumTheme("The College Dropout", Color(0xFFF3EADB), Color(0xFF2B1A10), Color(0xFFAC6829), true),
    AlbumTheme("Late Registration", Color(0xFF2B1B12), Color(0xFFF2E4C8), Color(0xFFC8943F), false),
    AlbumTheme("Graduation", Color(0xFF8C3A85), Color(0xFFFFEDF6), Color(0xFFF26DB4), false),
    AlbumTheme("808s & Heartbreak", Color(0xFFE9EEED), Color(0xFF141414), Color(0xFFC0392B), true),
    AlbumTheme("My Beautiful Dark Twisted Fantasy", Color(0xFFB31217), Color(0xFFFFF1E6), Color(0xFF1A1A1A), false),
    AlbumTheme("Yeezus", Color(0xFFF4F4F4), Color(0xFF0B0B0B), Color(0xFFD0021B), true),
    AlbumTheme("The Life of Pablo", Color(0xFFF7A072), Color(0xFF151515), Color(0xFF3C6E71), true),
    AlbumTheme("ye", Color(0xFF1A5F75), Color(0xFFF4F1DE), Color(0xFFDDB771), false),
    AlbumTheme("Kids See Ghosts", Color(0xFF6EC6FF), Color(0xFF101820), Color(0xFFFF6FA5), true),
    AlbumTheme("Jesus Is King", Color(0xFF1E3A8A), Color(0xFFF8F5E9), Color(0xFFE6B84A), false),
    AlbumTheme("Donda", Color(0xFF0B0B0B), Color(0xFFF5F5F5), Color(0xFF8A8A8A), false),
    AlbumTheme("Vultures", Color(0xFF262626), Color(0xFFFF7A1A), Color(0xFFEDEDED), false),
    AlbumTheme("OUT OF MY MIND", Color(0xFF0A0A0A), Color(0xFFF2F2F2), Color(0xFF7C9296), false),
    AlbumTheme("Twitter", Color(0xFFFFFFFF), Color(0xFF0F1419), Color(0xFF1D9BF0), true)
)

fun themeFor(name: String): AlbumTheme = THEMES.firstOrNull { it.name == name } ?: THEMES.first()

data class Quote(val text: String, val song: String? = null)

val QUOTES: List<Quote> = listOf(
    Quote("I hate when I'm on a flight and I wake up with a water bottle next to me like oh great now I gotta be responsible for this water bottle."),
    Quote("Sometimes I get emotional over fonts."),
    Quote("Fur pillows are hard to actually sleep on."),
    Quote("Man... whatever happened to my antique fish tank?"),
    Quote("I specifically ordered Persian rugs with cherub imagery, what do I have to do to get a simple Persian rug with cherub imagery?!"),
    Quote("I make awesome decisions in bike stores!!!"),
    Quote("Believe in your flyness, conquer your shyness."),
    Quote("I wish I had a friend like me."),
    Quote("I am Shakespeare in the flesh. Walt Disney. Nike. Google."),
    Quote("I am Warhol. I am the number one most impactful artist of our generation."),
    Quote("I'm a creative genius, and there's no other way to word it."),
    Quote("My greatest pain in life is that I will never be able to see myself perform live."),
    Quote("I will go down as the voice of this generation, of this decade. I will be the loudest voice."),
    Quote("I'm doing pretty good as far as geniuses go."),
    Quote("For me to say I wasn't a genius, I would just be lying to you and to myself."),
    Quote("I feel like I'm too busy writing history to read it."),
    Quote("I'm the greatest living rock star on the planet."),
    Quote("I don't do fashion. I am fashion."),
    Quote("I am God's vessel."),
    Quote("I think I'm the greatest rapper of all time."),
    Quote("No one man should have all that power.", "POWER"),
    Quote("Can we get much higher?", "Dark Fantasy"),
    Quote("Is hip hop just a euphemism for a new religion?", "Gorgeous"),
    Quote("Everything I'm not made me everything I am.", "Everything I Am"),
    Quote("We're all self-conscious, I'm just the first to admit it.", "All Falls Down"),
    Quote("Reach for the stars so if you fall you land on a cloud.", "Homecoming"),
    Quote("Keep your nose out the sky, keep your heart to God, and keep your face to the rising sun.", "Family Business"),
    Quote("Having money's not everything, not having it is.", "Good Life"),
    Quote("I guess every superhero need his theme music.", "POWER"),
    Quote("I'm living in the future so the present is my past, my presence is a present, kiss my ass.", "POWER"),
    Quote("Soon as they like you, make 'em unlike you.", "New Slaves"),
    Quote("I'd rather be a dick than a swallower.", "New Slaves"),
    Quote("I am a god.", "I Am a God"),
    Quote("Hurry up with my damn croissants.", "I Am a God"),
    Quote("I miss the old Kanye.", "I Love Kanye"),
    Quote("I love you like Kanye loves Kanye.", "I Love Kanye"),
    Quote("Name one genius that ain't crazy.", "Feedback"),
    Quote("I hate being Bi-Polar, it's awesome."),
    Quote("Closed on Sunday, you my Chick-fil-A.", "Closed on Sunday"),
    Quote("Use this gospel for protection.", "Use This Gospel"),
    Quote("Let's have a toast for the douchebags.", "Runaway"),
    Quote("I always find something wrong.", "Runaway"),
    Quote("I'm so appalled.", "So Appalled"),
    Quote("Hard to be humble when you're stunting on a Jumbotron.", "Devil in a New Dress"),
    Quote("For me, giving up's way harder than trying.", "Champion"),
    Quote("Nothing in life is promised except death.", "Champion"),
    Quote("Now I could let these dream killers kill my self-esteem, or use my arrogance as steam to power my dreams.", "Last Call"),
    Quote("Everybody feel a way about K, but at least y'all feel something.", "30 Hours"),
    Quote("I'm not out of control, I'm just not in their control.", "Saint Pablo"),
    Quote("If you're afraid of being lonely, don't try to be right."),
    Quote("Like a star, how could I not shine?", "Good Life"),
    Quote("People never get the flowers while they can still smell them.", "Big Brother"),
    Quote("Welcome to the good life.", "Good Life"),
    Quote("I'm trying to right my wrongs, but it's funny them same wrongs helped me write this song.", "Touch the Sky"),
    Quote("I'm ahead of my time, sometimes years out.", "Gone"),
    Quote("Can't tell me nothing.", "Can't Tell Me Nothing"),
    Quote("Wait 'til I get my money right.", "Can't Tell Me Nothing"),
    Quote("That that don't kill me can only make me stronger.", "Stronger"),
    Quote("Did you realize that you were a champion in their eyes?", "Champion"),
    Quote("God show me the way because the devil's trying to break me down.", "Jesus Walks"),
    Quote("Hey Mama, I wanna scream so loud for you, so proud of you.", "Hey Mama"),
    Quote("Real friends, how many of us?", "Real Friends"),
    Quote("Nothing hurts anymore, I feel kinda free.", "Ghost Town"),
    Quote("This is a God dream.", "Ultralight Beam"),
    Quote("Father, stretch my hands.", "Father Stretch My Hands Pt. 1"),
    Quote("I know you're tired of loving, of loving with nobody to love.", "Bound 2"),
    Quote("I just told you who I thought I was: a god."),
    Quote("You ain't got the answers, Sway."),
    Quote("I am the nucleus."),
    Quote("I'm a blowfish. I'm not a shark, I'm a blowfish."),
    Quote("If you admire somebody, you should go ahead and tell 'em."),
    Quote("Yeezy, Yeezy, Yeezy just jumped over Jumpman."),
    Quote("I'm a motherfucking monster."),
    Quote("They say people in your life are seasons, and anything that happen is for a reason."),
    Quote("I'm so gifted at finding what I don't like the most."),
    Quote("I must be out of MY mind.", "OUT OF MY MIND")
)

fun randomQuote(exclude: String? = null): Quote {
    if (QUOTES.size <= 1) return QUOTES.first()
    var quote = QUOTES.random()
    while (quote.text == exclude) quote = QUOTES.random()
    return quote
}
