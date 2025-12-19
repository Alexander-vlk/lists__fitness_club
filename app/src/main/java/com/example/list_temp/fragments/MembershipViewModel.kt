package com.example.list_temp.fragments

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.list_temp.MyConsts.TAG
import com.example.list_temp.data.Membership
import com.example.list_temp.repository.AppRepository

class MembershipViewModel : ViewModel() {

    var membershipList: MutableLiveData<List<Membership>> = MutableLiveData()
    private var _membership : Membership? = null
    val group
        get()=_membership

    init {
        AppRepository.getInstance().listOfMembership.observeForever {
            membershipList.postValue(AppRepository.getInstance().clientMemberships)
        }

        AppRepository.getInstance().membership.observeForever{
            _membership=it
            Log.d(TAG, "GroupViewModel Текущий абонемент $it")
        }

        AppRepository.getInstance().client.observeForever{
            membershipList.postValue(AppRepository.getInstance().clientMemberships)
        }
    }
    fun deleteGroup(){
        if (group!=null)
            AppRepository.getInstance().deleteGroup(group!!)
    }
    fun appendGroup(groupName : String){
        val membership=Membership()
        membership.name=groupName
        membership.clientID=client?.id
        AppRepository.getInstance().updateGroup(membership)
    }
    fun updateGroup(groupName: String){
        if (_membership!=null){
            _membership!!.name=groupName
            AppRepository.getInstance().updateGroup(_membership!!)
        }
    }
    fun setCurrentGroup(position: Int){
        if ((membershipList.value?.size ?: 0) > position)
            membershipList.value?.let { AppRepository.getInstance().setCurrentGroup(it.get(position))}
    }
    fun setCurrentGroup(membership : Membership){
        AppRepository.getInstance().setCurrentGroup(membership)
    }
    val getGroupListPosition
        get()= membershipList.value?.indexOfFirst {it.id==group?.id} ?:-1
    val client
        get()=AppRepository.getInstance().client.value
}