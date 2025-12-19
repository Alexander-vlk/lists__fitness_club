package com.example.list_temp.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.list_temp.NamesOfFragment
import com.example.list_temp.R
import com.example.list_temp.data.Membership
import com.example.list_temp.data.Visit
import com.example.list_temp.databinding.FragmentStudentsBinding
import com.example.list_temp.interfaces.MainActivityCallbacks
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class VisitsFragment : Fragment() {

    companion object {
        private lateinit var  membership: Membership
        fun newInstance(membership: Membership) : VisitsFragment{
            this.membership=membership
            return VisitsFragment()
        }
    }

    private lateinit var viewModel: VisitsViewModel
    private lateinit var  _binding : FragmentStudentsBinding
    val binding
        get()=_binding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding= FragmentStudentsBinding.inflate(inflater,container,false)
        binding.rvStudent.layoutManager=
            LinearLayoutManager(context, LinearLayoutManager.VERTICAL ,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(VisitsViewModel::class.java)
        viewModel.set_Group(membership)
        viewModel.visitList.observe(viewLifecycleOwner){
            binding.rvStudent.adapter=StudentAdapter(it)
        }
        binding.fabAppendStudent.setOnClickListener {
            editStudent(Visit().apply{membershipID = viewModel.membership.id})
        }
    }

    private fun deleteDialog(){
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление!") // заголовок
            .setMessage("Вы действительно хотите удалить студента ${viewModel.student?.shortName ?: ""}?") // сообщение
            .setPositiveButton("ДА") { _, _ ->
                viewModel.deleteStudent()
            }
            .setNegativeButton("НЕТ", null)
            .setCancelable(true)
            .create()
            .show()
    }

    private fun editStudent(visit: Visit){
        (requireActivity() as MainActivityCallbacks).showFragment(NamesOfFragment.VISIT,visit)
        (requireActivity() as MainActivityCallbacks).newTitle("Абонемент ${viewModel.membership.name}")
    }

    private inner class StudentAdapter(private val items: List<Visit>)
        : RecyclerView.Adapter<StudentAdapter.ItemHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): StudentAdapter.ItemHolder {
            val view = layoutInflater
                .inflate(R.layout.element_student_list, parent, false)
            return ItemHolder(view)
        }
        override fun getItemCount(): Int = items.size
        override fun onBindViewHolder(holder: StudentAdapter.ItemHolder, position: Int) {
            holder.bind(viewModel.visitList.value!![position])
        }
        private var lastView : View? =null
        private fun updateCurrentView(view: View){ // вот тут (вторник)
            val ll=lastView?.findViewById<LinearLayout>(R.id.llStudentButtons)
            ll?.visibility=View.INVISIBLE
            ll?.layoutParams=ll?.layoutParams.apply { this?.width=1 }
            val ib = lastView?.findViewById<ImageButton>(R.id.ibCall)
            ib?.visibility=View.INVISIBLE
            ib?.layoutParams=ib?.layoutParams.apply { this?.width=1 }

            lastView?.findViewById<ConstraintLayout>(R.id.clStudent)?.setBackgroundColor(
                ContextCompat.getColor(requireContext(),R.color.white))
            view.findViewById<ConstraintLayout>(R.id.clStudent).setBackgroundColor(
                ContextCompat.getColor(requireContext(),R.color.pink))
            lastView=view
        }

        private inner class ItemHolder(view: View)
            : RecyclerView.ViewHolder(view) {

            private lateinit var visit: Visit
                                                                                                                                    //            @OptIn(DelicateCoroutinesApi::class)
            fun bind(visit: Visit) {
                this.visit=visit
                if (visit==viewModel.student)
                    updateCurrentView(itemView)
                val tv = itemView.findViewById<TextView>(R.id.tvStudentName)
                tv.text=visit.shortName
                val cl= itemView.findViewById<ConstraintLayout>(R.id.clStudent)
                cl.setOnClickListener {
                    viewModel.setCurrentStudent(visit)
                    updateCurrentView(itemView)
                }
                itemView.findViewById<ImageButton>(R.id.ibEditStudent).setOnClickListener {
                    editStudent(visit)
                 }
                itemView.findViewById<ImageButton>(R.id.ibDeleteStudent).setOnClickListener {
                    deleteDialog()
                }

                val llb=itemView.findViewById<LinearLayout>(R.id.llStudentButtons)
                llb.visibility=View.INVISIBLE
                llb?.layoutParams=llb?.layoutParams.apply { this?.width=1 }
                val ib=itemView.findViewById<ImageButton>(R.id.ibCall)
                ib.visibility = View.INVISIBLE
                cl.setOnLongClickListener {
                    cl.callOnClick()
                    llb.visibility=View.VISIBLE
                    if (visit.phone.isNotBlank())
                        ib.visibility = View.VISIBLE
                    MainScope().
                        launch {
                            val lp = llb?.layoutParams
                            lp?.width = 1
                            val ip = ib.layoutParams
                            ip.width = 1
                            while (lp?.width!! < 350) {
                                lp?.width = lp?.width!! + 35
                                llb?.layoutParams = lp
                                ip.width=ip.width+10
                                if (ib.visibility == View.VISIBLE)
                                    ib.layoutParams=ip
                                delay(50)
                            }
                        }
                    true
                }
                itemView.findViewById<ImageButton>(R.id.ibCall).setOnClickListener {
                    if (ContextCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:${visit.phone}"))
                        startActivity(intent)
                    } else {
                        ActivityCompat.requestPermissions(requireActivity(),
                            arrayOf(Manifest.permission.CALL_PHONE), 2)
                    }
                }
            }
        }

    }

}