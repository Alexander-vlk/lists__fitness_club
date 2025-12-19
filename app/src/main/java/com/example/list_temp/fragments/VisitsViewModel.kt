package com.example.list_temp.fragments

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.list_temp.data.Membership
import com.example.list_temp.data.Visit
import com.example.list_temp.repository.AppRepository
import java.util.Date

class VisitsViewModel : ViewModel() {
    var visitList: MutableLiveData<List<Visit>> = MutableLiveData()

    private var _visit : Visit? = null
    val visit
        get()=_visit

    lateinit var membership :Membership

    fun set_Membership(membership: Membership){
            this.membership=membership
           AppRepository.getInstance().listOfVisit.observeForever {
            visitList.postValue(AppRepository.getInstance().getMembershipVisits(membership.id))
        }
        AppRepository.getInstance().visit.observeForever{
            _visit=it
        }
    }

    fun deleteVisit(){
        if (visit!=null)
            AppRepository.getInstance().deleteVisit(visit!!)
    }

    fun appendVisit(lastName : String, firstName : String, middleName:String,
                      birthDate : Date, phone :String){
        val visit= Visit()
        visit.lastName=lastName
        visit.firstName=firstName
        visit.middleName=middleName
        visit.birthDate=birthDate
        visit.phone=phone
        visit.membershipID= membership.id
        AppRepository.getInstance().updateVisit(visit)
    }
    fun updateVisit(lastName : String, firstName : String, middleName:String,
                      birthDate : Date, phone: String){
        if (_visit!=null){
            _visit!!.lastName=lastName
            _visit!!.firstName=firstName
            _visit!!.middleName=middleName
            _visit!!.birthDate=birthDate
            _visit!!.phone=phone
            AppRepository.getInstance().updateVisit(_visit!!)
        }
    }
    fun setCurrentVisit(visit: Visit){
        AppRepository.getInstance().setCurrentVisit(visit)
    }
}