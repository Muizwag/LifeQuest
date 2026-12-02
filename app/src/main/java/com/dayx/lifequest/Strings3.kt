package com.dayx.lifequest

// Registry for extra language packs. Strings.kt calls pack3() to find them.
// Each language gets its translation list plus the newer texts from StringsNew.kt.
// Russian (StringsRu.kt) already contains those newer texts inside its own pack.

// German, Spanish and French are stored inside Strings.kt (ROWS_1 to ROWS_4). They are read here so the newer texts
// can be added to them. If that is not possible, those three languages are left exactly as they were.
@Suppress("UNCHECKED_CAST")
private fun builtIn(): Map<String, Map<String, String>> {
    val de = HashMap<String, String>()
    val es = HashMap<String, String>()
    val fr = HashMap<String, String>()
    try {
        val c = Class.forName("com.dayx.lifequest.StringsKt")
        for (n in 1..4) {
            val f = c.getDeclaredField("ROWS_$n")
            f.isAccessible = true
            for (row in f.get(null) as List<Array<String>>) { de[row[0]] = row[1]; es[row[0]] = row[2]; fr[row[0]] = row[3] }
        }
    } catch (e: Throwable) { }
    val out = HashMap<String, Map<String, String>>()
    if (de.isNotEmpty() && es.isNotEmpty() && fr.isNotEmpty()) {
        out["de"] = de + packNew("de")
        out["es"] = es + packNew("es")
        out["fr"] = fr + packNew("fr")
    }
    return out
}

fun pack3(): Map<String, Map<String, String>> {
    val out = HashMap<String, Map<String, String>>(builtIn())
    out["nl"] = packNl() + packNew("nl")
    out["ar"] = packAr() + packNew("ar")
    out["hi"] = packHi() + packNew("hi")
    out["ja"] = packJa() + packNew("ja")
    out["zh"] = packZh() + packNew("zh")
    out["ru"] = packRu()
    return out
}