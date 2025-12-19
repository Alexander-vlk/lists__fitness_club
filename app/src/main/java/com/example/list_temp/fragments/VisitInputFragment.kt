package com.example.list_temp.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.example.list_temp.R
import com.example.list_temp.data.Visit
import com.example.list_temp.databinding.FragmentStudentInputBinding
import com.example.list_temp.repository.AppRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat

private const val ARG_PARAM1 = "student_param"

class StudentInputFragment : Fragment() {
    private lateinit var visit: Visit
    private lateinit var  _binding : FragmentStudentInputBinding

    val binding
        get()=_binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val param1 = it.getString(ARG_PARAM1)
            if (param1==null)
                visit=Visit()
            else {
                val paramType = object : TypeToken<Visit>() {}.type
                visit = Gson().fromJson<Visit>(param1, paramType)
            }
        }
    }

    @SuppressLint("SimpleDateFormat")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding=FragmentStudentInputBinding.inflate(inflater,container,false)

        val sexArray = resources.getStringArray(R.array.SEX)
        val adapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_item, sexArray)
        binding.spSex.adapter = adapter
        binding.spSex.setSelection(visit.sex)
        binding.spSex.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener{
                override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                    visit.sex=position
                }
                 override fun onNothingSelected(parent: AdapterView<*>) { }
            }
        binding.cwBirthDate.setOnDateChangeListener { view, year, month, dayOfMonth ->
            visit.birthDate.time =
                SimpleDateFormat("yyyy.MM.dd")
                    .parse("$year.$month.$dayOfMonth")?.time ?: visit.birthDate.time
        }
        binding.etFirstName.setText(visit.firstName)
        binding.etLastName.setText(visit.lastName)
        binding.etMiddleName.setText(visit.middleName)
        binding.etPhone.setText(visit.phone)
        binding.cwBirthDate.date = visit.birthDate.time
        binding.btnCancel.setOnClickListener{
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.btnSave.setOnClickListener {
            visit.lastName = binding.etLastName.text.toString()
            visit.firstName = binding.etFirstName.text.toString()
            visit.middleName = binding.etMiddleName.text.toString()
            visit.phone = binding.etPhone.text.toString()
            AppRepository.getInstance().updateStudent(visit)
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        return binding.root
    }

    companion object {
        @JvmStatic
        fun newInstance(visit: Visit) =
            StudentInputFragment().apply {
                    arguments = Bundle().apply {
                        putString(ARG_PARAM1, Gson().toJson(visit))
                }
            }
    }
}