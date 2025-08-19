package org.fdroid.peoplegifts
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.nio.charset.Charset
object Storage {
  private const val FILE_NAME = "people.json"
  private val gson = Gson()
  private val listType = object: TypeToken<MutableList<Person>>(){}.type
  fun load(ctx: Context): MutableList<Person> {
    val f = File(ctx.filesDir, FILE_NAME); if (!f.exists()) return mutableListOf()
    return gson.fromJson(f.readText(Charset.forName("UTF-8")), listType) ?: mutableListOf()
  }
  fun save(ctx: Context, people: List<Person>) {
    File(ctx.filesDir, FILE_NAME).writeText(gson.toJson(people), Charset.forName("UTF-8"))
  }
}
