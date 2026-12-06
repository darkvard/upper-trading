package com.upper.trading.core.network.engine

import okhttp3.Request

/** Matches Retrofit's API prefix, HTTP verb, and individual path segments. */
internal fun Request.matchesSimulationRoute(verb: String, vararg route: String): Boolean {
    if (method != verb) return false
    val segments = url.pathSegments
    if (segments.size != route.size + 2 || segments[0] != "api" || segments[1] != "v1") return false
    return route.withIndex().all { (index, expected) ->
        val actual = segments[index + 2]
        actual == expected || expected == "*" && actual.isNotBlank()
    }
}
