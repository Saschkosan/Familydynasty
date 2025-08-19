package org.fdroid.peoplegifts
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import java.time.LocalDate
import java.time.MonthDay
import java.time.format.DateTimeFormatter
class PeopleAdapter(private val people: MutableList<Person>, private val onDelete:(Person)->Unit, private val onClick:(Person)->Unit): RecyclerView.Adapter<PeopleAdapter.VH>(){
  class VH(v:View):RecyclerView.ViewHolder(v){ val name:TextView=v.findViewById(R.id.textName); val birthday:TextView=v.findViewById(R.id.textBirthday); val likes:TextView=v.findViewById(R.id.textLikes); val ideas:TextView=v.findViewById(R.id.textIdeas); val delete:Button=v.findViewById(R.id.buttonDelete) }
  override fun onCreateViewHolder(p:ViewGroup,vt:Int)=VH(LayoutInflater.from(p.context).inflate(R.layout.item_person,p,false))
  override fun onBindViewHolder(h:VH,pos:Int){ val p=people[pos]; h.itemView.setOnClickListener{onClick(p)}; h.name.text="${p.name} • ${p.relationship}"; h.likes.text=if(p.likes.isNotBlank())"Likes: ${p.likes}" else ""; h.ideas.text=if(p.ideas.isNotBlank())"Ideas: ${p.ideas}" else ""; h.birthday.text=p.birthdayEpochDay?.let{ val d=LocalDate.ofEpochDay(it); val md=MonthDay.of(d.month,d.dayOfMonth); val today=LocalDate.now(); val next=md.atYear(today.year).let{if(it.isBefore(today))it.plusYears(1) else it}; val days=java.time.temporal.ChronoUnit.DAYS.between(today,next); "Birthday: ${d.format(DateTimeFormatter.ISO_LOCAL_DATE)}  (in ${days} days)" }?:"Birthday: —"; h.delete.setOnClickListener{onDelete(p)} }
  override fun getItemCount()=people.size
  fun remove(p:Person){ val i=people.indexOfFirst{it.id==p.id}; if(i!=-1){people.removeAt(i); notifyItemRemoved(i)}}
  fun add(p:Person){ people.add(0,p); notifyItemInserted(0)}
  fun update(p:Person){ val i=people.indexOfFirst{it.id==p.id}; if(i!=-1){people[i]=p; notifyItemChanged(i)}}
  fun sortByName(){ people.sortBy{it.name.lowercase()}; notifyDataSetChanged()}
  fun sortByUpcoming(){ val t=LocalDate.now(); fun du(p:Person):Long{ val d=p.birthdayEpochDay?.let{LocalDate.ofEpochDay(it)}?:return Long.MAX_VALUE; val nx=d.withYear(t.year).let{if(it.isBefore(t))it.plusYears(1) else it}; return java.time.temporal.ChronoUnit.DAYS.between(t,nx)}; people.sortBy{du(it)}; notifyDataSetChanged()}
}
