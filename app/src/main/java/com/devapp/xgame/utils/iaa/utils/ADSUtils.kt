package com.devapp.xgame.utils.iaa.utils

import java.util.Random

object ADSUtils {
    const val AD_PLACEMENT_DEFAULT = "{\n" +
            "  \"open\": [\n" +
            "    {\n" +
            "      \"id\": \"splash_ads\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/9257395921\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": false,\n" +
            "      \"ad_type\": \"normal\",\n" +
            "      \"is_load_n_show\": false,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": true,\n" +
            "      \"ad_close\": false\n" +
            "    }\n" +
            "  ],\n" +
            "  \"native\": [\n" +
            "    {\n" +
            "      \"id\": \"nt_cl_home\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/2247696110\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"nt_cl_detail\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"nt_cl_detail\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"nt_cl_record\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"nt_cl_intro\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"swipe\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"nt_cl_my_record\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"ads_space_language\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"nt_intro\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"medium\",\n" +
            "      \"is_load_n_show\": false,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"ads_space_exit\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"collapsible\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"ads_inter_all_native\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1044960115\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"full\",\n" +
            "      \"is_load_n_show\": false,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    }\n" +
            "  ],\n" +
            "  \"banner\": [\n" +
            "    {\n" +
            "      \"id\": \"bn_splash\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/6300978111\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": false,\n" +
            "      \"ad_type\": \"medium\",\n" +
            "      \"is_load_n_show\": true,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    }\n" +
            "  ],\n" +
            "  \"interstitial\": [\n" +
            "    {\n" +
            "      \"id\": \"ads_full_resume\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1033173712\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"normal\",\n" +
            "      \"is_load_n_show\": false,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"ads_inter_all\",\n" +
            "      \"ad_unit_id\": \"ca-app-pub-3940256099942544/1033173712\",\n" +
            "      \"ad_delta_time\": 0,\n" +
            "      \"ad_show_at\": 0,\n" +
            "      \"is_reload\": true,\n" +
            "      \"ad_type\": \"normal\",\n" +
            "      \"is_load_n_show\": false,\n" +
            "      \"is_await_show\": false,\n" +
            "      \"is_force_show\": false,\n" +
            "      \"ad_close\": false\n" +
            "    }\n" +
            "  ]\n" +
            "}"

    fun splitList(listString: String): List<Int> {
        try {
            return listString.split(";").map { it.toInt() }
        }
        catch (e: Exception){
            e.printStackTrace()
            return listOf()
        }
    }
}



/**
 * For add more call back
 * @ThaiAUM
 */
infix fun <T, A : ((T) -> Unit)?, B : (T) -> Unit> A.and(that: B?): (T) -> Unit {
    return {
        this?.invoke(it)
        that?.invoke(it)
    }
}

/**
 * For add more call back
 * @ThaiAUM
 */
infix fun <T, K, A : ((T, K) -> Unit)?, B : (T, K) -> Unit> A.and(that: B?): (T, K) -> Unit {
    return { t: T, k: K ->
        this?.invoke(t, k)
        that?.invoke(t, k)
    }
}

/**
 * For pop the first or null
 * @ThaiAUM
 */
fun <E> MutableList<E>.pop(): E? {
    if (size == 0) return null
    val rs = get(0)
    removeAt(0)
    return rs
}

/**
 * Check bit
 * same like: this and (1 shl bit) != 0
 * @ThaiAUM
 */
infix fun Int.has(that: Int): Boolean = this and that == that


/**
 * Up case boolean
 * @ThaiAUM
 */
fun Boolean.up(): String {
    return this.toString().uppercase()
}

val rd = Random()
fun <T : Any> MutableList<T>.getRD(): T? {
    return if (size == 0) null else get(rd.nextInt(size))
}