package com.example.list_temp.fragments

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import com.example.list_temp.data.Client
import com.example.list_temp.data.ListOfClient
import com.example.list_temp.repository.AppRepository

class ClientViewModel : ViewModel() {
    var clientList: MutableLiveData<ListOfClient?> = MutableLiveData()
    private var _client : Client? = null
    val client
        get()=_client

    private val clientListObserver = Observer<ListOfClient?>{
            list ->
        clientList.postValue(list)
    }
    
    init {
        AppRepository.getInstance().listOfClient.observeForever(clientListObserver)
        AppRepository.getInstance().client.observeForever{
            _client=it
        }
    }

    fun deleteClient(){
        if (client!=null)
            AppRepository.getInstance().deleteClient(client!!)
    }

    fun appendClient(clientName : String){
        val client=Client()
        client.name=clientName
        AppRepository.getInstance().updateClient(client)
    }


    fun updateClient(clientName : String){
        if (_client!=null){
            _client!!.name=clientName
            AppRepository.getInstance().updateClient(_client!!)
        }
    }

    fun setCurrentClient(client: Client){
        AppRepository.getInstance().setCurrentClient(client)
    }
}



