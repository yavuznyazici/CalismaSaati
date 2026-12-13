package com.ant.calismasaati
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry
import java.time.format.DateTimeFormatter
object Export {
 fun share(c:Context,s:Store){val dir=File(c.cacheDir,"exports").apply{mkdirs()};val f=File(dir,"Calisma_Saati.xlsx");val ids=s.ids();val rows=ids.associateWith{s.readings(it)};val dates=rows.values.flatten().map{it.date}.distinct().sorted();val fmt=DateTimeFormatter.ofPattern("dd.MM.yyyy")
 fun col(n:Int):String{var x=n;var out="";while(x>0){x--;out=('A'+x%26)+out;x/=26};return out}
 fun str(ref:String,v:String)="<c r=\"$ref\" t=\"inlineStr\"><is><t>$v</t></is></c>"
 val sheet=buildString{append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData><row r=\"1\">");append(str("A1","Ekipman No"));dates.forEachIndexed{i,d->append(str(col(i+2)+"1",d.format(fmt)))};append("</row>");ids.forEachIndexed{i,id->val n=i+2;append("<row r=\"$n\">");append(str("A$n",id));val m=rows.getValue(id).associateBy{it.date};dates.forEachIndexed{j,d->m[d]?.let{append("<c r=\"${col(j+2)}$n\"><v>${it.value}</v></c>")}};append("</row>")};append("</sheetData></worksheet>")}
 ZipOutputStream(f.outputStream()).use{z->fun put(n:String,v:String){z.putNextEntry(ZipEntry(n));z.write(v.toByteArray(Charsets.UTF_8));z.closeEntry()};put("[Content_Types].xml","""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""");put("_rels/.rels","""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""");put("xl/workbook.xml","""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Çalışma Saati" sheetId="1" r:id="rId1"/></sheets></workbook>""");put("xl/_rels/workbook.xml.rels","""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>""");put("xl/worksheets/sheet1.xml",sheet)}
 val uri=FileProvider.getUriForFile(c,"com.ant.calismasaati.files",f);c.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";putExtra(Intent.EXTRA_STREAM,uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},"Excel paylaş"))
 }
}
