package com.example.testapplication

fun ideas(A: String, P: String) : Int{
    val bobIdeas = A.toCharArray()
    val aliceIdeas = P.toCharArray()

    return bobIdeas.zip(aliceIdeas).count { it.first == it.second }

}

fun main() {
    println(ideas("1110100", "1011010"))
}

