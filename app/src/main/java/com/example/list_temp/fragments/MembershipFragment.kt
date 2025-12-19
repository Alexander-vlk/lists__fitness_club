package com.example.list_temp.fragments

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.list_temp.MainActivity
import com.example.list_temp.R
import com.example.list_temp.data.Membership
import com.example.list_temp.databinding.FragmentMembershipBinding
import com.example.list_temp.interfaces.MainActivityCallbacks
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MembershipFragment : Fragment(), MainActivity.Edit {

    companion object {
        private var INSTANCE : MembershipFragment? = null
        fun getInstance(): MembershipFragment{
            if (INSTANCE == null) INSTANCE =MembershipFragment()
            return INSTANCE ?: throw Exception("MemberShipFragment не создан")
        }
        fun newInstance() : MembershipFragment{
            INSTANCE = MembershipFragment()
            return INSTANCE!!
        }
    }

    private lateinit var viewModel: MembershipViewModel
    private var tabPosition : Int=0
    private lateinit  var _binding: FragmentMembershipBinding
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMembershipBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(MembershipViewModel::class.java)
        val ma = (requireActivity() as MainActivityCallbacks)
        ma.newTitle("Клиент \"${viewModel.client?.name}\"")

        viewModel.membershipList.observe(viewLifecycleOwner) {
            createUI(it)
        }
    }

    private inner class MembershipPageAdapter(fa: FragmentActivity,
                                         private val memberships: List<Membership>?): FragmentStateAdapter(fa) {
        override fun getItemCount(): Int {
            return (memberships?.size ?: 0)
        }

        override fun createFragment(position: Int): Fragment {
            return VisitsFragment.newInstance(memberships!![position])
        }
    }
    private fun createUI(membershipList : List<Membership>){
        binding.tlMembership.clearOnTabSelectedListeners()
        binding.tlMembership.removeAllTabs()

        for (i in 0 until (membershipList.size)){
            binding.tlMembership.addTab(binding.tlMembership.newTab().apply{
                text= membershipList.get(i).name
            })
        }
        val adapter= MembershipPageAdapter(requireActivity(), viewModel.membershipList.value)
        binding.vpMembership.adapter=adapter
        TabLayoutMediator(binding.tlMembership,binding.vpMembership,true,true){
                tab,pos ->
            tab.text= membershipList.get(pos).name
        }.attach()

        tabPosition=0
        if (viewModel.membership != null)
            tabPosition= if(viewModel.getMembershipListPosition>=0)
                            viewModel.getMembershipListPosition
                         else
                             0
        viewModel.setCurrentMembership(tabPosition)
        binding.tlMembership.selectTab(binding.tlMembership.getTabAt(tabPosition),true)

        binding.tlMembership.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tabPosition= tab?.position!!
                viewModel.setCurrentMembership(membershipList[tabPosition])
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}

            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    override fun append() {
        editMembership()
    }

    override fun update() {
        val membership = viewModel.membership

        editMembership(
            membershipName = membership?.name ?: "",
            dateStart = membership?.dateStart ?: Date(),
            dateEnd = membership?.dateEnd ?: Date()
        )
    }

    override fun delete() {
        deleteDialog()
    }

    private fun deleteDialog(){
        if (viewModel.membership==null) return
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление!") // заголовок
            .setMessage("Вы действительно хотите удалить абонемент ${viewModel.membership?.name ?: ""}?") // сообщение
            .setPositiveButton("ДА") { _, _ ->
                viewModel.deleteMembership()
            }
            .setNegativeButton("НЕТ", null)
            .setCancelable(true)
            .create()
            .show()
    }

    private fun parseDate(value: String): Date {
        val formatter = SimpleDateFormat(
            "EEE MMM dd HH:mm:ss zzz yyyy",
            Locale.ENGLISH
        )
        return formatter.parse(value) ?: Date()
    }

    private fun editMembership(
        membershipName: String = "",
        dateStart: Date = Date(),
        dateEnd: Date = Date()
    ) {
        val mDialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialo_membership, null)
        val messageText= mDialogView.findViewById<TextView>(R.id.tvInfo)
        val inputString= mDialogView.findViewById<EditText>(R.id.etString)
        val dateStartInput = mDialogView.findViewById<EditText>(R.id.dateStart)
        val dateEndInput = mDialogView.findViewById<EditText>(R.id.dateEnd)
        inputString.setText(membershipName)
        dateStartInput.setText(dateStart.toString())
        dateEndInput.setText(dateEnd.toString())
        messageText.text="Укажите наименование абонемента"

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("ИЗМЕНЕНИЕ ДАННЫХ")
            .setView(mDialogView)
            .setPositiveButton("подтверждаю") { _, _ ->
                if (inputString.text.isNotBlank()) {
                    if (membershipName.isBlank())
                        viewModel.appendMembership(inputString.text.toString(), parseDate(dateStartInput.text.toString()), parseDate(dateEndInput.text.toString()))
                    else
                        viewModel.updateMembership(inputString.text.toString(), parseDate(dateStartInput.text.toString()), parseDate(dateEndInput.text.toString()))
                }
            }
            .setNegativeButton("отмена",null)
            .setCancelable(true)
            .create()
            .show()
    }
}