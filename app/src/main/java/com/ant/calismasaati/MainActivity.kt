package com.ant.calismasaati

import android.app.*
import android.os.Bundle
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.*
import android.text.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {

    lateinit var store: Store
    lateinit var body: LinearLayout

    val red = Color.rgb(185, 28, 28)
    val green = Color.rgb(0, 125, 65)
    val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun number(v: Double) =
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("tr-TR")
        ).apply {
            maximumFractionDigits = 1
        }.format(v)

    fun parse(s: String) =
        s.trim().replace(".", "").replace(',', '.').toDouble()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        store = Store(this)

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                arrayOf("android.permission.POST_NOTIFICATIONS"), 1
            )
        }

        Reminder.schedule(this)
        home()
    }

    fun page(title: String) {
        val scroll = ScrollView(this)

        body = LinearLayout(this).apply {
            orientation = 1
            setPadding(24, 48, 24, 32)
        }

        scroll.addView(body)
        setContentView(scroll)
        label(title, 25)
    }

    fun label(s: String, size: Int = 18) {
        body.addView(TextView(this).apply {
            text = s
            textSize = size.toFloat()
            setPadding(0, 12, 0, 12)
        })
    }

    fun button(s: String, action: () -> Unit): Button =
        Button(this).apply {
            text = s
            isAllCaps = false
            setTextColor(Color.WHITE)

            backgroundTintList = ColorStateList(
                arrayOf(
                    intArrayOf(android.R.attr.state_pressed),
                    intArrayOf()
                ),
                intArrayOf(Color.GRAY, red)
            )

            setOnClickListener { action() }
            body.addView(this)
        }

    fun field(h: String, v: String = ""): EditText =
        EditText(this).apply {
            hint = h
            setText(v)
            setSingleLine()
            body.addView(this)
        }

    fun error(e: Throwable) {
        AlertDialog.Builder(this)
            .setMessage(e.message ?: "İşlem başarısız")
            .setPositiveButton("Tamam", null)
            .show()
    }

    fun attempt(f: () -> Unit) {
        try {
            f()
        } catch (e: Exception) {
            error(e)
        }
    }

    fun normalize(s: String) =
        s.filterNot { it.isWhitespace() }.uppercase(Locale.ROOT)

    fun home() {
        page("Çalışma Saati")

        val ids = store.ids()
        val left = store.remaining()

        val pct = if (ids.isEmpty()) {
            0
        } else {
            (ids.size - left.size) * 100 / ids.size
        }

        label("%$pct Tamam")

        body.addView(
            ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
            ).apply {
                max = 100
                progress = pct
                progressTintList = ColorStateList.valueOf(green)
            }
        )

        button("Bu hafta kalan ekipmanlar (${left.size})") {
            remaining()
        }

        val input = field("Ekipman No")

        button("GİR") {
            val id = normalize(input.text.toString())

            when {
                id.length != 10 ->
                    error(
                        Exception(
                            "Ekipman Adı 10 karakter olmalı. Örn: TFLU000013"
                        )
                    )

                id !in ids ->
                    error(Exception("Envanterde yok"))

                else -> entry(id)
            }
        }

        val suggestions = LinearLayout(this).apply {
            orientation = 1
        }

        body.addView(suggestions)

        input.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                a: Int,
                c: Int,
                d: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                a: Int,
                b: Int,
                c: Int
            ) {
                val q = normalize(s.toString())

                suggestions.removeAllViews()

                if (q.isNotEmpty()) {
                    ids.filter { it.contains(q) }
                        .sortedWith(
                            compareBy<String> {
                                when {
                                    it == q -> 0
                                    it.endsWith(q) -> 1
                                    it.startsWith(q) -> 2
                                    else -> 3
                                }
                            }.thenBy { it }
                        )
                        .take(12)
                        .forEach { id ->
                            suggestions.addView(
                                Button(this@MainActivity).apply {
                                    text = id

                                    setBackgroundColor(
                                        Color.rgb(255, 220, 235)
                                    )

                                    setOnClickListener {
                                        input.setText(id)
                                    }
                                }
                            )
                        }
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        button("Veriler") {
            data()
        }

        button("◉ Paylaş · WhatsApp / Excel") {
            attempt {
                Export.share(this, store)
            }
        }
    }

    fun remaining(type: String? = null) {
        page("Sayaç Girişi Yapılmamış Ekipmanlar")

        val left = store.remaining()

        if (type == null && left.size > 20) {

            store.ids()
                .map { it.take(4) }
                .distinct()
                .forEach { t ->

                    button(
                        "$t (${left.count { it.startsWith(t) }})"
                    ) {
                        remaining(t)
                    }
                }

        } else {

            left.filter {
                type == null || it.startsWith(type)
            }.forEach { id ->

                button(id) {
                    entry(id)
                }
            }
        }

        button("Geri Dön") {
            if (type == null) {
                home()
            } else {
                remaining()
            }
        }
    }

    fun entry(id: String) {
        page(id)

        val prev = store.readings(id).lastOrNull()

        label(
            "Önceki Sayaç Değeri: " +
                (prev?.let { number(it.value) } ?: "—")
        )

        label(
            "Önceki Sayaç Tarihi: " +
                (prev?.date?.format(fmt) ?: "—")
        )

        val v = field("Yeni Değer")

        v.inputType =
            android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

        var formatting = false

        v.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                a: Int,
                c: Int,
                d: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                a: Int,
                b: Int,
                c: Int
            ) {}

            override fun afterTextChanged(s: Editable?) {

                if (formatting) return

                val raw = s.toString().replace(".", "")

                if (!raw.matches(Regex("[0-9]*(,[0-9]?)?"))) {
                    return
                }

                val parts = raw.split(',')

                val formatted =
                    parts[0]
                        .reversed()
                        .chunked(3)
                        .joinToString(".")
                        .reversed() +
                        if (parts.size > 1) {
                            "," + parts[1]
                        } else {
                            ""
                        }

                if (formatted != s.toString()) {
                    formatting = true
                    v.setText(formatted)
                    v.setSelection(formatted.length)
                    formatting = false
                }
            }
        })

        lateinit var save: Button

        save = button("GİR") {
            attempt {
                store.save(
                    id,
                    Reading(
                        LocalDate.now(),
                        parse(v.text.toString()),
                        "normal"
                    )
                )

                save.backgroundTintList =
                    ColorStateList.valueOf(green)

                save.isEnabled = false

                save.postDelayed({
                    home()
                }, 250)
            }
        }

        button("Bu Ekipman Arızalı") {
            attempt {
                require(prev != null) {
                    "Önce sayaç değeri girilmeli"
                }

                store.save(
                    id,
                    Reading(
                        LocalDate.now(),
                        prev.value,
                        "fault"
                    )
                )

                home()
            }
        }

        button("Geri Dön") {
            home()
        }
    }

    fun data() {
        page("Veriler · Envanter")

        val id = field("Yeni ekipman numarası")

        button("Ekipman ekle") {
            attempt {
                val n = normalize(id.text.toString())

                require(n.matches(Regex("[A-Z0-9]{10}"))) {
                    "Ekipman No 10 karakter olmalı"
                }

                store.add(n)
                data()
            }
        }

        store.ids().forEach { n ->
            button(n) {
                history(n)
            }
        }

        button("Geri Dön") {
            home()
        }
    }

    fun history(id: String) {
        page(id)

        button("Yeni tarihli kayıt") {
            edit(id, null, false)
        }

        button("Sayaç değişikliği") {
            edit(id, null, true)
        }

        store.readings(id).reversed().forEach { r ->

            button(
                "${r.date.format(fmt)} · ${number(r.value)} · ${r.kind}"
            ) {
                edit(id, r, r.kind == "reset")
            }
        }

        button("Ekipmanı sil") {
            confirm("Ekipman ve tüm geçmişi silinsin mi?") {
                store.delete(id)
                data()
            }
        }

        button("Geri Dön") {
            data()
        }
    }

    fun confirm(s: String, f: () -> Unit) {
        AlertDialog.Builder(this)
            .setMessage(s)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Onayla") { _, _ ->
                attempt(f)
            }
            .show()
    }

    fun edit(id: String, r: Reading?, reset: Boolean) {

        page(
            if (reset) {
                "Sayaç değişikliği"
            } else {
                "Kayıt düzenle"
            }
        )

        val d = field(
            "Tarih (gg.aa.yyyy)",
            (r?.date ?: LocalDate.now()).format(fmt)
        )

        val v = field(
            "Sayaç değeri",
            r?.let { number(it.value) } ?: ""
        )

        button("Kaydet") {
            attempt {
                store.save(
                    id,
                    Reading(
                        LocalDate.parse(d.text.toString(), fmt),
                        parse(v.text.toString()),
                        if (reset) {
                            "reset"
                        } else {
                            r?.kind ?: "normal"
                        }
                    ),
                    r?.date
                )

                history(id)
            }
        }

        if (r != null) {
            button("Kaydı sil") {
                confirm("Kayıt silinsin mi?") {
                    store.remove(id, r.date)
                    history(id)
                }
            }
        }

        button("Geri Dön") {
            history(id)
        }
    }

    override fun onBackPressed() {
        home()
    }
}
