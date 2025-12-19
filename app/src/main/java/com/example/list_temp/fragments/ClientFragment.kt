package com.example.list_temp.fragments

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.list_temp.MainActivity
import com.example.list_temp.NamesOfFragment
import com.example.list_temp.R
import com.example.list_temp.databinding.FragmentClientBinding
import com.example.list_temp.data.Client
import com.example.list_temp.interfaces.MainActivityCallbacks

class ClientFragment : Fragment() , MainActivity.Edit{

    companion object {
        private var INSTANCE : ClientFragment? = null
        fun getInstance(): ClientFragment{
            if (INSTANCE== null) INSTANCE=ClientFragment()
            return INSTANCE ?: throw Exception("ClientFragment не создан")
        }
    }

    private lateinit var viewModel: ClientViewModel
    private lateinit var  _binding : FragmentClientBinding
    val binding
        get()=_binding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View {

        val ma = (requireActivity() as MainActivityCallbacks)
        ma.newTitle("Список клиентов")
        _binding= FragmentClientBinding.inflate(inflater, container,false)
        binding.rvClient.layoutManager=
            LinearLayoutManager(context, LinearLayoutManager.VERTICAL ,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(ClientViewModel::class.java)
        viewModel.clientList.observe(viewLifecycleOwner){
            if (it != null)
                binding.rvClient.adapter=ClientAdapter(it.items)
        }
    }

    override fun append() {
        editClient()
    }

    override fun update() {
        editClient(viewModel.client?.name ?: "")
    }

    override fun delete() {
        deleteDialog()
    }

    private fun deleteDialog(){
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление!") // заголовок
            .setMessage("Вы действительно хотите удалить клиента " +
                    "${viewModel.client?.name ?: ""}?")
            .setPositiveButton("ДА") { _, _ ->
                viewModel.deleteClient()
            }
            .setNegativeButton("НЕТ", null)
            .setCancelable(true)
            .create()
            .show()
    }

    private fun editClient(clientName : String=""){
        val mDialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_string, null)
        val messageText= mDialogView.findViewById<TextView>(R.id.tvInfo)
        val inputString= mDialogView.findViewById<EditText>(R.id.etString)
        inputString.setText(clientName)
        messageText.text="Укажите имя клиента"

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("ИЗМЕНЕНИЕ ДАННЫХ")
            .setView(mDialogView)
            .setPositiveButton("подтверждаю") { _, _ ->
                if (inputString.text.isNotBlank()) {
                    if (clientName.isBlank())
                        viewModel.appendClient(inputString.text.toString())
                    else
                        viewModel.updateClient(inputString.text.toString())
                }
            }
            .setNegativeButton("отмена",null)
            .setCancelable(true)
            .create()
            .show()
    }

    private inner class ClientAdapter(private val items: List<Client>)
        : RecyclerView.Adapter<ClientAdapter.ItemHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ClientAdapter.ItemHolder {
            val view = layoutInflater.inflate(R.layout.element_client_list, parent, false)
            return ItemHolder(view)
        }
        override fun getItemCount(): Int = items.size
        override fun onBindViewHolder(holder: ClientAdapter.ItemHolder, position: Int) {
            holder.bind(viewModel.clientList.value!!.items[position])
        }
        private var lastView : View? =null
        private fun updateCurrentView(view: View){
            lastView?.findViewById<ConstraintLayout>(R.id.clClient)?.setBackgroundColor(
                ContextCompat.getColor(requireContext(),R.color.white))

            view.findViewById<ConstraintLayout>(R.id.clClient).setBackgroundColor(
                ContextCompat.getColor(requireContext(),R.color.pink))
            lastView=view
        }

        private inner class ItemHolder(view: View)
            : RecyclerView.ViewHolder(view) {

            private lateinit var client : Client

            fun bind(client : Client) {
                this.client = client
                if (client==viewModel.client)
                    updateCurrentView(itemView)
                val tv = itemView.findViewById<TextView>(R.id.tvClient)
                tv.text = client.name
                tv.setOnClickListener {
                    viewModel.setCurrentClient(client)
                    updateCurrentView(itemView)
                }
                tv.setOnLongClickListener {
                    tv.callOnClick()
                    mainActivity?.showFragment( NamesOfFragment.MEMBERSHIP)
                    true
                }
            }
        }
    }
    var mainActivity :MainActivityCallbacks? =null
    override fun onAttach(context: Context) {
        mainActivity = (context as MainActivityCallbacks)
        mainActivity?.newTitle("Список клиентов")
        super.onAttach(context)
    }

}