package com.ant.calismasaati
import android.app.*
import android.os.Bundle
import android.content.Intent
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.*
import android.text.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.text.NumberFormat
import java.util.Locale

class MainActivity: Activity(){
 lateinit var store:Store; lateinit var body:LinearLayout; lateinit var footer:LinearLayout
 val red=Color.rgb(185,28,28);val green=Color.rgb(0,125,65);val fmt=DateTimeFormatter.ofPattern("dd.MM.yyyy")
 fun number(v:Double)=NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR")).apply{maximumFractionDigits=1}.format(v)
 fun parse(s:String)=s.trim().replace(".","").replace(',','.').toDouble()
 override fun onCreate(b:Bundle?){super.onCreate(b);store=Store(this);if(android.os.Build.VERSION.SDK_INT>=33)requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"),1);Reminder.schedule(this);home()}
 val blue=Color.rgb(198,223,245); val mint=Color.rgb(189,229,200); val orange=Color.rgb(255,211,165); val pink=Color.rgb(242,184,181); val gray=Color.rgb(220,226,233); val navy=Color.rgb(40,102,170); val purple=Color.rgb(220,210,245)
 fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 fun Button.tall(){minimumHeight=dp(72);minHeight=dp(72)}
 fun AlertDialog.Builder.showTall(){create().showTall()}
 fun AlertDialog.showTall(){show();listOf(DialogInterface.BUTTON_POSITIVE,DialogInterface.BUTTON_NEGATIVE,DialogInterface.BUTTON_NEUTRAL).forEach{getButton(it)?.tall()}}
 fun success(){
  (getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).hideSoftInputFromWindow(body.windowToken,0)
  val panel=LinearLayout(this).apply{orientation=1;gravity=android.view.Gravity.CENTER;setBackgroundColor(Color.WHITE);setPadding(dp(24),dp(24),dp(24),dp(24))}
  val tick=TextView(this).apply{text="✓";textSize=88f;setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER; background=android.graphics.drawable.GradientDrawable().apply{shape=android.graphics.drawable.GradientDrawable.OVAL;setColor(green)};scaleX=0.25f;scaleY=0.25f;alpha=0f}
  panel.addView(tick,LinearLayout.LayoutParams(dp(132),dp(132)))
  panel.addView(TextView(this).apply{text="Kayıt başarılı!";textSize=25f;setTextColor(green);gravity=android.view.Gravity.CENTER;setPadding(0,dp(20),0,0)})
  setContentView(panel)
  tick.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(350).setInterpolator(android.view.animation.OvershootInterpolator()).start()
  panel.postDelayed({if(!isFinishing&&!isDestroyed&&panel.isAttachedToWindow)home()},1000)
 }
 fun page(title:String){
  val root=LinearLayout(this).apply{orientation=1;setPadding(dp(16),dp(16),dp(16),dp(12))}
  val scroll=ScrollView(this); body=LinearLayout(this).apply{orientation=1}; scroll.addView(body)
  root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); footer=LinearLayout(this).apply{orientation=1};root.addView(footer);setContentView(root);label(title,25)
 }
 fun label(s:String,size:Int=18){body.addView(TextView(this).apply{text=s;textSize=size.toFloat();setPadding(0,12,0,12)})}
 fun button(s:String,color:Int=blue,bottom:Boolean=false,icon:String="",action:()->Unit):Button=Button(this).apply{
  tall();text=if(icon.isEmpty())s else "$icon  $s";isAllCaps=false;setTextColor(if(color==navy)Color.WHITE else Color.rgb(30,40,50));backgroundTintList=ColorStateList(arrayOf(intArrayOf(android.R.attr.state_pressed),intArrayOf()),intArrayOf(Color.GRAY,color));setOnClickListener{action()};(if(bottom)footer else body).addView(this)
 }
 fun field(h:String,v:String=""):EditText=EditText(this).apply{hint=h;setText(v);setSingleLine();body.addView(this)}
 fun error(e:Throwable){AlertDialog.Builder(this).setMessage(e.message?:"İşlem başarısız").setPositiveButton("Tamam",null).showTall()}
 fun attempt(f:()->Unit){try{f()}catch(e:Exception){error(e)}}
 fun normalize(s:String)=s.filterNot{it.isWhitespace()}.uppercase(Locale.ROOT)
 fun home(){page("Çalışma Saati");val ids=store.ids();val left=store.remaining();val pct=if(ids.isEmpty())0 else (ids.size-left.size)*100/ids.size;label("%$pct Tamam");body.addView(ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=100;progress=pct;progressTintList=ColorStateList.valueOf(green);scaleY=3f},LinearLayout.LayoutParams(-1,dp(24)));button("Bu hafta kalan ekipmanlar (${left.size})"){remaining()};val input=field("Ekipman No");button("ARA",mint,icon="⌕"){val id=normalize(input.text.toString());when{ id.length!=10->error(Exception("Ekipman Adı 10 karakter olmalı. Örn: TFLU000013"));id !in ids->error(Exception("Envanterde yok"));else->entry(id)}};val suggestions=LinearLayout(this).apply{orientation=1};body.addView(suggestions);input.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,a:Int,c:Int,d:Int){};override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){val q=normalize(s.toString());suggestions.removeAllViews();if(q.isNotEmpty())ids.filter{it.contains(q)}.sortedWith(compareBy<String>{when{it==q->0;it.endsWith(q)->1;it.startsWith(q)->2;else->3}}.thenBy{it}).take(12).forEach{id->suggestions.addView(Button(this@MainActivity).apply{tall();text=id;setBackgroundColor(Color.rgb(255,220,235));setOnClickListener{input.setText(id)}})} };override fun afterTextChanged(s:Editable?){} });button("Veriler",navy,true,"▤"){data()};button("Paylaş · WhatsApp / Excel",navy,true,"↗"){attempt{Export.share(this,store)}}}
 fun remaining(type:String?=null){page("Sayaç Girişi Yapılmamış Ekipmanlar");val left=store.remaining();if(type==null&&left.size>20){left.map{it.take(4)}.distinct().forEach{t->button("$t (${left.count{it.startsWith(t)}})"){remaining(t)}}}else{left.filter{type==null||it.startsWith(type)}.forEach{id->button(id){entry(id)}}};button("Geri Dön",gray,icon="←"){if(type==null)home() else remaining()}}
 fun entry(id:String){page(id);val prev=store.readings(id).lastOrNull();label("Önceki Sayaç Değeri: ${prev?.let{number(it.value)}?:"—"}");label("Önceki Sayaç Tarihi: ${prev?.date?.format(fmt)?:"—"}");val v=field("Yeni Değer");v.inputType=android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL;var formatting=false;v.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,a:Int,c:Int,d:Int){};override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){};override fun afterTextChanged(s:Editable?){if(formatting)return;val raw=s.toString().replace(".","");if(!raw.matches(Regex("[0-9]*(,[0-9]?)?")))return;val parts=raw.split(',');val formatted=parts[0].reversed().chunked(3).joinToString(".").reversed()+if(parts.size>1)","+parts[1] else "";if(formatted!=s.toString()){formatting=true;v.setText(formatted);v.setSelection(formatted.length);formatting=false}}});lateinit var save:Button;save=button("GİR",orange,icon="✎"){attempt{store.save(id,Reading(LocalDate.now(),parse(v.text.toString()),"normal"));save.isEnabled=false;success()}};button("Bu Ekipman Arızalı",pink,true,"⚒"){AlertDialog.Builder(this).setMessage("Ekipmanın sayacı ilerlemedi olarak işlenecek").setNegativeButton("Geri Dön",null).setPositiveButton("Evet"){_,_->attempt{require(prev!=null){"Önce sayaç değeri girilmeli"};store.save(id,Reading(LocalDate.now(),prev.value,"fault"));home()}}.showTall()};button("Geri Dön",gray,true,"←"){home()}}
 fun data(){page("Veriler · Envanter");val id=field("Yeni ekipman numarası");button("Ekipman ekle",mint,icon="＋"){attempt{val n=normalize(id.text.toString());require(n.matches(Regex("[A-Z0-9]{10}"))){"Ekipman No 10 karakter olmalı"};store.add(n);data()}};button("İstatistikler",purple,icon="▥"){stats()};store.ids().forEach{n->button(n,blue,icon="⚙"){history(n)}};button("Geri Dön",gray,icon="←"){home()}}
 fun history(id:String){page(id);button("Yeni tarihli kayıt",mint,icon="＋"){edit(id,null,false)};button("Sayaç değişikliği",orange,icon="↻"){edit(id,null,true)};store.readings(id).reversed().forEach{r->button("${r.date.format(fmt)} · ${number(r.value)} · ${r.kind}",blue,icon="◷"){edit(id,r,r.kind=="reset")}};button("Ekipmanı sil",pink,icon="×"){confirm("Ekipman ve tüm geçmişi silinsin mi?"){store.delete(id);data()}};button("Geri Dön",gray,icon="←"){data()}}
 fun confirm(s:String,f:()->Unit){AlertDialog.Builder(this).setMessage(s).setNegativeButton("Vazgeç",null).setPositiveButton("Onayla"){_,_->attempt(f)}.showTall()}
 fun edit(id:String,r:Reading?,reset:Boolean){page(if(reset)"Sayaç değişikliği" else "Kayıt düzenle");val d=field("Tarih (gg.aa.yyyy)",(r?.date?:LocalDate.now()).format(fmt));val v=field("Sayaç değeri",r?.let{number(it.value)}?:"");button("Kaydet",mint,icon="✓"){attempt{store.save(id,Reading(LocalDate.parse(d.text.toString(),fmt),parse(v.text.toString()),if(reset)"reset" else r?.kind?:"normal"),r?.date);history(id)}};if(r!=null)button("Kaydı sil",pink,icon="×"){confirm("Kayıt silinsin mi?"){store.remove(id,r.date);history(id)}};button("Geri Dön",gray,icon="←"){history(id)}}
 data class Delta(val id:String,val day:LocalDate,val hours:Double)
 fun stats(){
  val ids=store.ids();val all=ids.associateWith{store.readings(it)}
  var start=LocalDate.of(2026,12,8);var end=all.values.flatten().maxOfOrNull{it.date}?:start
  if(end<start)start=end
  page("İstatistikler")
  val startButton=button("Başlangıç: ${start.format(fmt)}",blue,icon="◷"){}
  val endButton=button("Bitiş: ${end.format(fmt)}",blue,icon="◷"){}
  val types=listOf("Tüm makine tipleri")+ids.map{it.take(4)}.distinct().sorted()
  val spinner=Spinner(this);spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,types);body.addView(spinner)
  val results=LinearLayout(this).apply{orientation=1};body.addView(results)
  fun line(t:String){results.addView(TextView(this).apply{text=t;textSize=17f;setPadding(0,dp(8),0,dp(8))})}
  fun render(){
   results.removeAllViews();if(end<start){line("Bitiş tarihi başlangıçtan önce olamaz");return}
   val type=types[spinner.selectedItemPosition.coerceAtLeast(0)];val selected=ids.filter{type==types[0]||it.startsWith(type)}
   val deltas=selected.flatMap{id->all.getValue(id).zipWithNext().mapNotNull{(a,b)->if(b.date>start&&b.date<=end&&a.date>=start&&b.kind!="reset"&&b.value>=a.value)Delta(id,b.date,b.value-a.value)else null}}
   val faults=selected.flatMap{id->all.getValue(id).filter{it.kind=="fault"&&it.date>=start&&it.date<=end}.map{id to it}}
   val total=deltas.sumOf{it.hours};val days=java.time.temporal.ChronoUnit.DAYS.between(start,end)
   val measured=deltas.map{it.id}.distinct().size
   line("Toplam çalışma saati: ${if(deltas.isEmpty())"Yetersiz veri" else number(total)}")
   line("Ekipman başına ortalama: ${if(measured==0)"Yetersiz veri" else number(total/measured)}")
   line("Günlük ortalama: ${if(days==0L||deltas.isEmpty())"Yetersiz veri" else number(total/days)}")
   line("Arızalı kayıt sayısı: ${faults.size}")
   line("Ölçülebilen ekipman: $measured / ${selected.size}. Yalnızca iki ucu da tarih aralığında olan sayaç farkları dahil; sıfırlama aralığı hariç.")
   val byType=deltas.groupBy{it.id.take(4)}.mapValues{it.value.sumOf{d->d.hours}}.toList().sortedBy{it.first}
   val byDay=deltas.groupBy{it.day}.toSortedMap().map{it.key.format(fmt) to it.value.sumOf{d->d.hours}}
   val top=deltas.groupBy{it.id}.mapValues{it.value.sumOf{d->d.hours}}.toList().sortedByDescending{it.second}.take(10)
   val faultTypes=selected.map{it.take(4)}.distinct().sorted().map{t->t to faults.count{it.first.startsWith(t)}.toDouble()}
   fun chart(title:String,values:List<Pair<String,Double>>,mode:Int=0){line(title);if(values.isEmpty()){line("Yetersiz veri");return};results.addView(Plot(values,mode),LinearLayout.LayoutParams(-1,dp(if(mode==0)maxOf(150,values.size*34+20)else 240)));if(mode==2)values.forEach{line("${it.first}: ${number(it.second)} sa")}}
   chart("1. Makine tiplerine göre çalışma saati",byType)
   chart("2. Kayıt tarihlerine göre çalışma saati",byDay,1)
   chart("3. Kullanım dağılımı",byType,2)
   chart("4. En çok çalışan 10 ekipman",top)
   chart("5. Makine tiplerine göre arızalı kayıtlar",faultTypes)
  }
  fun pick(date:LocalDate,change:(LocalDate)->Unit){DatePickerDialog(this,{_,y,m,d->change(LocalDate.of(y,m+1,d));render()},date.year,date.monthValue-1,date.dayOfMonth).showTall()}
  startButton.setOnClickListener{pick(start){start=it;startButton.text="◷ Başlangıç: ${it.format(fmt)}"}}
  endButton.setOnClickListener{pick(end){end=it;endButton.text="◷ Bitiş: ${it.format(fmt)}"}}
  spinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{override fun onNothingSelected(p:AdapterView<*>?){};override fun onItemSelected(p:AdapterView<*>?,v:View?,position:Int,id:Long){render()}}
  button("Geri Dön",gray,true,"←"){data()};render()
 }
 inner class Plot(val values:List<Pair<String,Double>>,val mode:Int):View(this@MainActivity){
  val paint=android.graphics.Paint(3);val palette=intArrayOf(navy,Color.rgb(62,145,110),Color.rgb(230,150,65),Color.rgb(140,105,190),Color.rgb(190,90,110))
  override fun onDraw(c:android.graphics.Canvas){super.onDraw(c);val w=width.toFloat();val h=height.toFloat();val max=values.maxOfOrNull{it.second}?.coerceAtLeast(1.0)?:1.0
   paint.textSize=dp(11).toFloat();paint.color=Color.DKGRAY
   if(mode==0){val row=h/values.size;values.forEachIndexed{i,(name,v)->val y=i*row;paint.color=Color.DKGRAY;c.drawText(name,0f,y+dp(13),paint);paint.color=palette[i%palette.size];c.drawRect(w*.34f,y+dp(3),w*.34f+(w*.45f*v/max).toFloat(),y+dp(20),paint);paint.color=Color.DKGRAY;c.drawText(number(v),w*.81f,y+dp(15),paint)}}
   else if(mode==1){val left=dp(28).toFloat();val bottom=h-dp(35);val top=dp(15).toFloat();val step=(w-left-dp(15))/maxOf(1,values.size-1);paint.color=Color.GRAY;c.drawLine(left,top,left,bottom,paint);c.drawLine(left,bottom,w-dp(10),bottom,paint);values.forEachIndexed{i,(name,v)->val x=left+i*step;val y=bottom-((bottom-top)*v/max).toFloat();paint.color=navy;if(i>0){val py=bottom-((bottom-top)*values[i-1].second/max).toFloat();c.drawLine(x-step,py,x,y,paint)};c.drawCircle(x,y,dp(3).toFloat(),paint);if(i==0||i==values.lastIndex){paint.color=Color.DKGRAY;c.drawText(name.take(5),x.coerceAtMost(w-dp(34)),bottom+dp(16),paint)}}}
   else{val total=values.sumOf{it.second};if(total<=0){c.drawText("Çalışma saati yok",dp(10).toFloat(),dp(25).toFloat(),paint);return};val r=minOf(w,h)*.42f;val rect=android.graphics.RectF(w/2-r,h/2-r,w/2+r,h/2+r);var angle=-90f;values.forEachIndexed{i,(_,v)->val sweep=(360*v/total).toFloat();paint.color=palette[i%palette.size];c.drawArc(rect,angle,sweep,true,paint);angle+=sweep}}
  }
 }
 override fun onBackPressed(){home()}
}
