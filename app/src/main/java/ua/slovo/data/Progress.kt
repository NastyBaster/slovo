package ua.slovo.data

import android.content.Context

/** Where the player got to. One integer, because a level is what there is to remember. */
object Progress {
    private const val PREFS = "slovo"
    private const val KEY_LEVEL = "level"

    fun level(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_LEVEL, 1)

    fun setLevel(context: Context, id: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_LEVEL, id)
            .apply()
    }
}
