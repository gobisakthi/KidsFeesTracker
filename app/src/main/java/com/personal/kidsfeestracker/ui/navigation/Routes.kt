package com.personal.kidsfeestracker.ui.navigation

object Routes {
    const val Home = "home"
    const val AddKid = "add_kid"
    const val EditKid = "edit_kid/{kidId}"
    const val KidDetail = "kid_detail/{kidId}"
    const val AddFee = "add_fee/{kidId}"
    const val EditFee = "edit_fee/{kidId}/{feeId}"
    const val DataBackup = "data_backup"

    fun editKid(kidId: Long) = "edit_kid/$kidId"
    fun kidDetail(kidId: Long) = "kid_detail/$kidId"
    fun addFee(kidId: Long) = "add_fee/$kidId"
    fun editFee(kidId: Long, feeId: Long) = "edit_fee/$kidId/$feeId"
}