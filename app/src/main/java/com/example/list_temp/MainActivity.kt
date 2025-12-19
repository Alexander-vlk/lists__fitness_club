package com.example.list_temp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.addCallback
import com.example.list_temp.data.Visit
import com.example.list_temp.fragments.ClientFragment
import com.example.list_temp.fragments.MembershipFragment
import com.example.list_temp.fragments.StudentInputFragment
import com.example.list_temp.interfaces.MainActivityCallbacks
import com.example.list_temp.repository.AppRepository

class MainActivity : AppCompatActivity(), MainActivityCallbacks {
    interface Edit {
        fun append()
        fun update()
        fun delete()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
            if (supportFragmentManager.backStackEntryCount > 0) {
                                                                                                        /*
                    val myFragment = supportFragmentManager.findFragmentByTag(SETTINGS_TAG)
                    if (myFragment != null && myFragment.isVisible) {
                        binding.activityMainToolbar.title=""
                        checkPreference()
                    }
*/
                supportFragmentManager.popBackStack()
                when (activeFragment){
                    NamesOfFragment.CLIENT ->{
                        finish()
                    }
                    NamesOfFragment.MEMBERSHIP ->{
                        activeFragment=NamesOfFragment.CLIENT
                    }
                    NamesOfFragment.VISIT ->{
                        activeFragment=NamesOfFragment.MEMBERSHIP
                    }
                    else -> {}
                }
                updateMenu(activeFragment)
            } else {
                   finish()
                }
        }
        showFragment(activeFragment,null)
    }

    var activeFragment : NamesOfFragment=NamesOfFragment.CLIENT

    private  var  _miAppendClient: MenuItem? =null
    private  var  _miUpdateClient: MenuItem? =null
    private  var  _miDeleteClient: MenuItem? =null
    private  var  _miAppendMembership: MenuItem? =null
    private  var  _miUpdateMembership: MenuItem? =null
    private  var  _miDeleteMembership: MenuItem? =null

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        _miAppendClient = menu?.findItem(R.id.miAppendClient)
        _miUpdateClient = menu?.findItem(R.id.miUpdateClient)
        _miDeleteClient = menu?.findItem(R.id.miDeleteClient)
        _miAppendMembership = menu?.findItem(R.id.miAppendMembership)
        _miUpdateMembership = menu?.findItem(R.id.miUpdateMembership)
        _miDeleteMembership = menu?.findItem(R.id.miDeleteMembership)
        updateMenu(activeFragment)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.miAppendClient -> {
                val fedit: Edit = ClientFragment.getInstance()
                fedit.append()
                true
            }
            R.id.miUpdateClient -> {
                val fedit: Edit = ClientFragment.getInstance()
                fedit.update()
                true
            }
            R.id.miDeleteClient -> {
                val fedit: Edit = ClientFragment.getInstance()
                fedit.delete()
                true
            }
            R.id.miAppendMembership -> {
                val fedit: Edit = MembershipFragment.getInstance()
                fedit.append()
                true
            }
            R.id.miUpdateMembership -> {
                val fedit: Edit = MembershipFragment.getInstance()
                fedit.update()
                true
            }
            R.id.miDeleteMembership -> {
                val fedit: Edit = MembershipFragment.getInstance()
                fedit.delete()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun newTitle(_title: String) {
        title=_title
    }

    private fun updateMenu(fragmentType: NamesOfFragment){
        _miAppendClient?.isVisible = fragmentType==NamesOfFragment.CLIENT
        _miUpdateClient?.isVisible = fragmentType==NamesOfFragment.CLIENT
        _miDeleteClient?.isVisible = fragmentType==NamesOfFragment.CLIENT
        _miAppendMembership?.isVisible = fragmentType==NamesOfFragment.MEMBERSHIP
        _miUpdateMembership?.isVisible = fragmentType==NamesOfFragment.MEMBERSHIP
        _miDeleteMembership?.isVisible = fragmentType==NamesOfFragment.MEMBERSHIP
    }

    override fun showFragment(fragmentType: NamesOfFragment, visit: Visit?) {
        when (fragmentType){
            NamesOfFragment.CLIENT ->{
                supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.fcMain, ClientFragment.getInstance())
                    .addToBackStack("client")
                    .commit()
            }
            NamesOfFragment.MEMBERSHIP ->{
                supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.fcMain, MembershipFragment.newInstance())
                    .addToBackStack(null)
                    .commit()
            }
            NamesOfFragment.VISIT -> {
                if (visit != null)
                    supportFragmentManager
                        .beginTransaction()
                        .replace(R.id.fcMain, StudentInputFragment.newInstance(visit))
                        .addToBackStack(null)
                        .commit()
                }
        }
        activeFragment=fragmentType
        updateMenu(fragmentType)
    }

    override fun onDestroy() {
        AppRepository.getInstance().saveData()
        super.onDestroy()
    }
}