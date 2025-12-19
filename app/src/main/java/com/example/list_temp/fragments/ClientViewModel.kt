package com.example.list_temp.fragments

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import com.example.list_temp.data.Client
import com.example.list_temp.data.ListOfClient
import com.example.list_temp.repository.AppRepository

class ClientViewModel : ViewModel() {
    var facultyList: MutableLiveData<ListOfClient?> = MutableLiveData()
    private var _client : Client? = null
    val faculty
        get()=_client

    private val facultyListObserver = Observer<ListOfClient?>{
            list ->
        facultyList.postValue(list)
    }
    
    init {
        AppRepository.getInstance().listOfClient.observeForever(facultyListObserver)
        AppRepository.getInstance().client.observeForever{
            _client=it
        }
    }

    fun deleteFaculty(){
        if (faculty!=null)
            AppRepository.getInstance().deleteFaculty(faculty!!)
    }

    fun appendFaculty(facultyName : String){
        val client=Client()
        client.name=facultyName
        AppRepository.getInstance().updateFaculty(client)
    }


    fun updateFaculty(facultyName : String){
        if (_client!=null){
            _client!!.name=facultyName
            AppRepository.getInstance().updateFaculty(_client!!)
        }
    }

    fun setCurrentFaculty(client: Client){
        AppRepository.getInstance().setCurrentFaculty(client)
    }
}



