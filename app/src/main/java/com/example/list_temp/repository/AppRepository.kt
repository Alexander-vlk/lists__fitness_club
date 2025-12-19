package com.example.list_temp.repository

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.preference.PreferenceManager
import com.example.list_temp.MyApplication
import com.example.list_temp.MyConsts.TAG
import com.example.list_temp.R
import com.example.list_temp.data.Client
import com.example.list_temp.data.Membership
import com.example.list_temp.data.ListOfClient
import com.example.list_temp.data.ListOfMembership
import com.example.list_temp.data.ListOfVisit
import com.example.list_temp.data.Visit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

import java.lang.IllegalStateException
import java.util.UUID

class AppRepository {

    companion object{
        private var INSTANCE: AppRepository?=null

        fun getInstance(): AppRepository{
            if(INSTANCE ==null){
                INSTANCE = AppRepository()
            }
            return INSTANCE ?:
            throw IllegalStateException("Репозиторий не инициализирован")
        }
    }

    var listOfClient: MutableLiveData<ListOfClient?> = MutableLiveData()
    var client : MutableLiveData<Client> = MutableLiveData()

    var listOfMembership: MutableLiveData<ListOfMembership?> = MutableLiveData()
    var membership : MutableLiveData<Membership> = MutableLiveData()

    var listOfVisit: MutableLiveData<ListOfVisit?> = MutableLiveData()
    var visit : MutableLiveData<Visit> = MutableLiveData()

    fun addFaculty(client: Client){
        val listTmp = (listOfClient.value ?: ListOfClient()).apply {
            items.add(client)
        }
        listOfClient.postValue(listTmp)
        setCurrentFaculty(client)
    }

    fun getFacultyPosition(client: Client):Int = listOfClient.value?.items?.indexOfFirst {
        it.id==client.id} ?: -1

    fun setCurrentFaculty(position: Int){
        if(listOfClient.value==null || position<0 ||
            (listOfClient.value?.items?.size!!<=position))
            return
        setCurrentFaculty(listOfClient.value?.items!![position])
    }
    fun setCurrentFaculty(_client:Client){
        client.postValue(_client)
    }
    fun updateFaculty(client: Client){
        val position = getFacultyPosition(client)
        if (position < 0) addFaculty(client)
        else {
            val listTmp = listOfClient.value!!
            listTmp.items[position]=client
            listOfClient.postValue(listTmp)
        }
    }

    fun deleteFaculty(client: Client){
        val listTmp = listOfClient.value!!
        if(listTmp.items.remove(client)){
            listOfClient.postValue(listTmp)
        }
        setCurrentFaculty(0)
    }

    fun saveData(){
        val context= MyApplication.context
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        sharedPreferences.edit().apply{
            val gson = Gson()
            val lst=listOfClient.value?.items ?: listOf<Client>()
            val jsonString =gson.toJson(lst)
            Log.d(TAG,"Сохранение $jsonString")
            putString(context.getString(R.string.preference_key_client_list), jsonString)
            putString(context.getString(R.string.preference_key_membership_list), gson.toJson(listOfMembership.value?.items ?: listOf<Membership>()))
            putString(context.getString(R.string.preference_key_visit_list), gson.toJson(listOfVisit.value?.items ?: listOf<Visit>()))
            apply()
        }
    }
    fun loadData(){
        val context= MyApplication.context
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        sharedPreferences.apply{
            val jsonString =getString(context.getString(R.string.preference_key_client_list),null)
            if (jsonString!=null) {
                Log.d(TAG, "Чтение $jsonString")
                val listType = object : TypeToken<List<Client>>() {}.type
                val tempList = Gson().fromJson<List<Client>>(jsonString, listType)
                val temp = ListOfClient()
                temp.items = tempList.toMutableList()
                Log.d(TAG, "Загрузка ${temp.toString()}")
                listOfClient.postValue(temp)

            }
            val jsonStringG =getString(context.getString(R.string.preference_key_membership_list),null)
            if (jsonStringG!=null) {
                val listTypeG = object : TypeToken<List<Membership>>() {}.type
                val tempListG = Gson().fromJson<List<Membership>>(jsonStringG, listTypeG)
                val tempG = ListOfMembership()
                tempG.items = tempListG.toMutableList()
                listOfMembership.postValue(tempG)

            }
            val jsonStringS =getString(context.getString(R.string.preference_key_visit_list),null)
            if (jsonStringS!=null) {
                val listTypeS = object : TypeToken<List<Visit>>() {}.type
                val tempListS = Gson().fromJson<List<Visit>>(jsonStringS, listTypeS)
                val tempS = ListOfVisit()
                tempS.items = tempListS.toMutableList()
                listOfVisit.postValue(tempS)
            }
        }
    }

    fun addGroup(membership: Membership){
        val listTmp = (listOfMembership.value ?: ListOfMembership()).apply {
            items.add(membership)
        }
        listOfMembership.postValue(listTmp)
        setCurrentGroup(membership)
    }

    fun getGroupPosition(membership: Membership):Int = listOfMembership.value?.items?.indexOfFirst {
        it.id==membership.id} ?:-1

    fun setCurrentGroup(position: Int){
        if(listOfMembership.value==null || position<0 ||
            (listOfMembership.value?.items?.size!!<=position))
            return
        setCurrentGroup(listOfMembership.value?.items!![position])
    }

    fun setCurrentGroup (_membership:Membership){
        membership.postValue(_membership)
    }

    fun updateGroup(membership: Membership){
        val position = getGroupPosition(membership)
        if (position < 0) addGroup(membership)
        else {
            val listTmp = listOfMembership.value!!
            listTmp.items[position]=membership
            listOfMembership.postValue(listTmp)
        }
    }

    fun deleteGroup(membership: Membership){
        val listTmp = listOfMembership.value ?: ListOfMembership()
        if(listTmp.items.remove(membership))
            listOfMembership.postValue(listTmp)
        setCurrentGroup(0)
    }

    val facultyGroups
      get()= listOfMembership.value?.items?.filter{
          it.clientID == (client.value?.id ?: 0)}?.sortedBy { it.name } ?: listOf()

    fun addStudent(visit: Visit){
        val listTmp = (listOfVisit.value ?: ListOfVisit()).apply {
            items.add(visit)
        }
        listOfVisit.postValue(listTmp)
        setCurrentStudent(visit)
    }

    fun getStudentPosition(visit: Visit):Int = listOfVisit.value?.items?.indexOfFirst {
        it.id==visit.id} ?:-1

    fun setCurrentStudent(position: Int){
        if(listOfVisit.value==null || position<0 ||
            (listOfVisit.value?.items?.size!!<=position))
            return
        setCurrentStudent(listOfVisit.value?.items!![position])
    }

    fun setCurrentStudent (_visit:Visit){
        visit.postValue(_visit)
    }

    fun updateStudent(visit: Visit){
        val position = getStudentPosition(visit)
        if (position < 0) addStudent(visit)
        else {
            val listTmp = listOfVisit.value!!
            listTmp.items[position]=visit
            listOfVisit.postValue(listTmp)
        }
    }

    fun deleteStudent(visit: Visit){
        val listTmp = listOfVisit.value ?: ListOfVisit()
        if(listTmp.items.remove(visit)) listOfVisit.postValue(listTmp)
        setCurrentStudent(0)
    }

    val groupStudents
       get()= listOfVisit.value?.items?.filter {
           it.membershipID== (membership.value?.id ?: 0) }?.sortedBy { it.shortName } ?: listOf()

    fun getGroupStudents(groupID: UUID) =
        listOfVisit.value?.items?.filter { it.membershipID == groupID }?.sortedBy {it.shortName } ?: listOf()
}