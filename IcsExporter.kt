package org.fdroid.peoplegifts
import java.time.LocalDate
import java.time.format.DateTimeFormatter
object IcsExporter {
  fun buildIcs(people: List<Person>): String {
    val fmt = DateTimeFormatter.ofPattern("yyyyMMdd")
    val sb = StringBuilder().apply { appendLine("BEGIN:VCALENDAR"); appendLine("VERSION:2.0"); appendLine("PRODID:-//PeopleGifts//Birthday Export//EN") }
    for (p in people) {
      val d = p.birthdayEpochDay?.let { LocalDate.ofEpochDay(it) } ?: continue
      sb.appendLine("BEGIN:VEVENT")
      sb.appendLine("UID:${p.id}@peoplegifts")
      sb.appendLine("SUMMARY:Birthday: ${escape(p.name)}")
      sb.appendLine("DESCRIPTION:${escape("Relationship: ${p.relationship}\nLikes: ${p.likes}\nIdeas: ${p.ideas}")}")
      sb.appendLine("DTSTART;VALUE=DATE:${d.format(fmt)}")
      sb.appendLine("RRULE:FREQ=YEARLY")
      sb.appendLine("END:VEVENT")
    }
    sb.appendLine("END:VCALENDAR"); return sb.toString()
  }
  private fun escape(s: String) = s.replace("\", "\\").replace("
", "\n").replace(",", "\,").replace(";", "\;")
}
