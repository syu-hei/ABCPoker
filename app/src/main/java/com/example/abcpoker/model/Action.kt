package com.example.abcpoker.model

sealed class Action {
    object CHECK : Action()
    object CALL : Action()
    data class RAISE(val amount: Int) : Action()
    object FOLD : Action()
    object ALL_IN : Action()
}
