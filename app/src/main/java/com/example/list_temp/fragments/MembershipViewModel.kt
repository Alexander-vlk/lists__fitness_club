package com.example.list_temp.fragments

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.list_temp.MyConsts.TAG
import com.example.list_temp.data.Membership
import com.example.list_temp.repository.AppRepository
import java.util.Date

class MembershipViewModel : ViewModel() {

    var membershipList: MutableLiveData<List<Membership>> = MutableLiveData()
    private var _membership : Membership? = null
    val membership
        get()=_membership

    init {
        AppRepository.getInstance().listOfMembership.observeForever {
            membershipList.postValue(AppRepository.getInstance().clientMemberships)
        }

        AppRepository.getInstance().membership.observeForever{
            _membership=it
            Log.d(TAG, "MembershipViewModel Текущий абонемент $it")
        }

        AppRepository.getInstance().client.observeForever{
            membershipList.postValue(AppRepository.getInstance().clientMemberships)
        }
    }
    fun deleteMembership(){
        if (membership!=null)
            AppRepository.getInstance().deleteMembership(membership!!)
    }
    fun appendMembership(membershipName : String, dateStart: Date, dateEnd: Date){
        val membership=Membership()
        membership.name=membershipName
        membership.dateStart=dateStart
        membership.dateEnd=dateEnd
        membership.clientID=client?.id
        AppRepository.getInstance().updateMembership(membership)
    }
    fun updateMembership(membershipName: String, dateStart: Date, dateEnd: Date){
        if (_membership!=null){
            _membership!!.name=membershipName
            AppRepository.getInstance().updateMembership(_membership!!)
        }
        _membership!!.dateStart = dateStart
        _membership!!.dateEnd = dateEnd
    }
    fun setCurrentMembership(position: Int){
        if ((membershipList.value?.size ?: 0) > position)
            membershipList.value?.let { AppRepository.getInstance().setCurrentMembership(it.get(position))}
    }
    fun setCurrentMembership(membership : Membership){
        AppRepository.getInstance().setCurrentMembership(membership)
    }
    val getMembershipListPosition
        get()= membershipList.value?.indexOfFirst {it.id==membership?.id} ?:-1
    val client
        get()=AppRepository.getInstance().client.value
}