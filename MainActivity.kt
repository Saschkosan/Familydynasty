package org.fdroid.peoplegifts
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import java.io.File
import java.time.LocalDate
class MainActivity: ComponentActivity(){
  private lateinit var adapter: PeopleAdapter
  private lateinit var emptyView: TextView
  private lateinit var saveOrUpdate: Button
  private lateinit var editingLabel: TextView
  private var editingId: Long? = null
  private var selectedBirthday: LocalDate? = null
  private val createDoc = registerForActivityResult(ActivityResultContracts.CreateDocument("text/calendar")){ uri->
    if(uri!=null){ val ics=IcsExporter.buildIcs(Storage.load(this)); contentResolver.openOutputStream(uri)?.use{it.write(ics.toByteArray())} }
  }
  override fun onCreate(savedInstanceState: Bundle?){ super.onCreate(savedInstanceState); setContentView(R.layout.activity_main)
    val name:EditText=findViewById(R.id.inputName); val rel:EditText=findViewById(R.id.inputRelationship); val birthday:EditText=findViewById(R.id.inputBirthday); val likes:EditText=findViewById(R.id.inputLikes); val ideas:EditText=findViewById(R.id.inputIdeas)
    saveOrUpdate=findViewById(R.id.buttonSaveOrUpdate); val export:Button=findViewById(R.id.buttonExport); val share:Button=findViewById(R.id.buttonShare); val help:Button=findViewById(R.id.buttonHelp); val sortUpcoming:Button=findViewById(R.id.buttonSortUpcoming); val sortName:Button=findViewById(R.id.buttonSortName); val recycler:androidx.recyclerview.widget.RecyclerView=findViewById(R.id.recycler); emptyView=findViewById(R.id.emptyView); editingLabel=findViewById(R.id.editingLabel)
    val people=Storage.load(this)
    adapter=PeopleAdapter(people, onDelete={p-> adapter.remove(p); Storage.save(this,people); toggleEmpty(); if(editingId==p.id) clearEditor(name,rel,birthday,likes,ideas) }, onClick={p-> editingId=p.id; editingLabel.text=getString(R.string.editing)+" "+p.name; editingLabel.visibility=android.view.View.VISIBLE; saveOrUpdate.setText(R.string.update); name.setText(p.name); rel.setText(p.relationship); likes.setText(p.likes); ideas.setText(p.ideas); selectedBirthday=p.birthdayEpochDay?.let{LocalDate.ofEpochDay(it)}; birthday.setText(selectedBirthday?.toString() ?: "") })
    recycler.layoutManager=LinearLayoutManager(this); recycler.adapter=adapter; toggleEmpty()
    birthday.setOnClickListener{ val now=selectedBirthday?:LocalDate.now(); DatePickerDialog(this,{_,y,m,d-> selectedBirthday=LocalDate.of(y,m+1,d); birthday.setText(selectedBirthday.toString()) }, now.year, now.monthValue-1, now.dayOfMonth).show() }
    saveOrUpdate.setOnClickListener{ val n=name.text.toString().trim(); if(n.isEmpty()) return@setOnClickListener; val person=Person(id=editingId?:System.currentTimeMillis(), name=n, relationship=rel.text.toString().trim(), birthdayEpochDay=selectedBirthday?.toEpochDay(), likes=likes.text.toString().trim(), ideas=ideas.text.toString().trim()); if(editingId==null) adapter.add(person) else adapter.update(person); Storage.save(this,people); clearEditor(name,rel,birthday,likes,ideas); toggleEmpty() }
    export.setOnClickListener{ createDoc.launch("peoplegifts_birthdays.ics") }
    share.setOnClickListener{ val ics=IcsExporter.buildIcs(people); val tmp=File.createTempFile("peoplegifts",".ics",cacheDir); tmp.writeText(ics); val uri=FileProvider.getUriForFile(this,"${packageName}.provider",tmp); val it=Intent(Intent.ACTION_SEND).apply{ type="text/calendar"; putExtra(Intent.EXTRA_STREAM,uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }; startActivity(Intent.createChooser(it, getString(R.string.share_ics))) }
    help.setOnClickListener{ android.app.AlertDialog.Builder(this).setTitle(R.string.help).setMessage(R.string.help_text).setPositiveButton(android.R.string.ok,null).show() }
    sortUpcoming.setOnClickListener{ adapter.sortByUpcoming() }
    sortName.setOnClickListener{ adapter.sortByName() }
  }
  private fun toggleEmpty(){ emptyView.visibility= if(adapter.itemCount==0) android.view.View.VISIBLE else android.view.View.GONE }
  private fun clearEditor(n:EditText,r:EditText,b:EditText,l:EditText,i:EditText){ editingId=null; editingLabel.visibility=android.view.View.GONE; saveOrUpdate.setText(R.string.save); n.text.clear(); r.text.clear(); b.text.clear(); l.text.clear(); i.text.clear(); selectedBirthday=null }
}
