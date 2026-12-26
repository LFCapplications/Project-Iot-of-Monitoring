package fragments

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.labs_cefet.applaboratorio.R
import com.labs_cefet.applaboratorio.service.EventHubConsomerService
import com.labs_cefet.applaboratorio.viewmodels.MyDashboardViewModel
import android.view.View
import androidx.lifecycle.ViewModel
import kotlin.isNaN
import androidx.lifecycle.ViewModelProvider
import android.util.Log

//when I created the class lab314_Fragment : Fragment(R.Layout.screen2) I need to talk to compilor "hey, this is'nt a normal class
//but a real fragment. For do this, I need to add a heritage on the file .kt about the file screen2.xml. Doing this the button will
//open the correct screen.
class lab314_Fragment : Fragment(R.layout.screen2){

    private lateinit var tvTemperatura: TextView
    private lateinit var tvUmidade: TextView
    private lateinit var viewModel: MyDashboardViewModel
    private lateinit var eventHubService: EventHubConsomerService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        Log.d("ActionSystem","Fragment Iniciado")

        viewModel = ViewModelProvider(requireActivity())[MyDashboardViewModel::class.java]

        view.findViewById<Button>(R.id.btnVoltar)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        tvTemperatura = view.findViewById(R.id.visualizer_temp)
        tvUmidade = view.findViewById(R.id.visualizer_umid)

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Log.d("ActionSystem","Fragment Carregada e valores a serem atualizados")



        viewModel.visualizer_temp.observe(viewLifecycleOwner) { temp ->
            if (temp == null || temp.isNaN()) return@observe
            tvTemperatura.text = "Temperatura: $temp°C"
        }

        viewModel.visualizer_umid.observe(viewLifecycleOwner) { umid ->
            if (umid == null || umid.isNaN()) return@observe
            tvUmidade.text = "Umidade: $umid%"
        }


    }

}