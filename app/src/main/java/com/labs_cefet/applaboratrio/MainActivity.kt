package com.labs_cefet.applaboratorio

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.widget.Button
import android.widget.TextView
import com.labs_cefet.applaboratorio.service.EventHubConsomerService
import com.labs_cefet.applaboratorio.viewmodels.MyDashboardViewModel
import androidx.lifecycle.ViewModelProvider
import android.animation.ObjectAnimator
import android.view.View
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import fragments.lab314_Fragment
import android.util.Log
import android.graphics.Color

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MyDashboardViewModel
    private lateinit var eventHubService: EventHubConsomerService
    private lateinit var tvTemperatura: TextView
    private lateinit var tvUmidade: TextView




    private fun showMainscreen () {

        setContentView(R.layout.initial_fragment)
    findViewById<Button>(R.id.btnVoltar).visibility = View.GONE
        val tvStatusConexao = findViewById<TextView>(R.id.tvConnectionStatus)

        if (eventHubService.conexao){tvStatusConexao?.text="● Connected"
            tvStatusConexao?.setTextColor(Color.parseColor("#00FF87"))}
        else {tvStatusConexao?.text="● Offline"
            tvStatusConexao?.setTextColor(Color.parseColor("#FF3B30"))
        }

        val tvData = findViewById<TextView>(R.id.tvDatNow)
        tvData.text = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())
        findViewById<Button>(R.id.buttonLab314D)?.setOnClickListener {
            Log.d("ActionSystem","Botao 314 foi apertado")
            supportFragmentManager.beginTransaction()
                .replace(R.id.contraintmain, lab314_Fragment())

                .addToBackStack(null)
                .commit()
        }
    }

    private fun showscreen () {
        setContentView(R.layout.screen2)

        tvTemperatura = findViewById(R.id.visualizer_temp)
        tvUmidade = findViewById(R.id.visualizer_umid)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // 4. Observers — só atualizam as TextViews
        viewModel.visualizer_temp.observe(this) { temp ->
            if (temp == null || temp.isNaN()) return@observe
            tvTemperatura.text = "Temperatura: $temp°C"
        }

        viewModel.visualizer_umid.observe(this) { umid ->
            tvUmidade.text = "Umidade: $umid%"
        }

    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 1. Inicializa a tela de carregamento
        setContentView(R.layout.loading_screen)
        val glow = findViewById<View>(R.id.loadingGlow)

        ObjectAnimator.ofFloat(glow, View.ALPHA, 0.15f, 1f).apply {
            duration = 800
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            start()
        }

        // 2. Inicializa ViewModel e Service
        viewModel = ViewModelProvider(owner = this).get(MyDashboardViewModel::class.java)
        eventHubService = EventHubConsomerService()

        // 3. Inicia conexão em background
        lifecycleScope.launch {
            eventHubService.startListening(
                onMessageReceived = { message ->
                    viewModel.parseMessage(message)
                },
                onConnected = {
                    runOnUiThread {
                        findViewById<TextView>(R.id.textloading).text =
                            "Conexão realizada com sucesso!"

                        lifecycleScope.launch {
                            delay(1500)
                            showMainscreen()
                        }
                    }
                },
                onError = { messageError ->
                    runOnUiThread {
                    findViewById<TextView>(R.id.textloading).text = "Conexão n foi estabelecida. Modo Offline"

                        lifecycleScope.launch {
                            delay(1500)
                            showMainscreen()
                        }

                    }
                }


            )
        }




            // 5. Busca views
            //chart = findViewById(R.id.lineChart)



        /*
        // 3. Configura o dataset — lista vazia, sem atribuir ao gráfico ainda
        tempDataSet = LineDataSet(mutableListOf(), "Temperatura (°C)").apply {
            color = Color.RED
            setCircleColor(Color.RED)
            lineWidth = 2f
            setDrawValues(false)
            circleRadius = 3f
        }

        // 4. Configura visual do gráfico
        chart.apply {
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            description.isEnabled = false

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(true)
                granularity = 1f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "${value.toInt()}s"
                    }
                }
            }

            axisLeft.apply {
                axisMinimum = 15f  // ajusta pro mínimo real do seu sensor
                axisMaximum = 40f  // ajusta pro máximo real do seu sensor
                granularity = 1f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "${value.toInt()}°C"
                    }
                }
            }

            axisRight.isEnabled = false
        }

        // 5. Inicia conexão em background
        lifecycleScope.launch(Dispatchers.IO) {
            eventHubService.startListening { message ->
                viewModel.parseMessage(message)
            }
        }

        // 6. Observer — atualiza gráfico e TextView
        viewModel.visualizer_temp.observe(this) { temp ->
            if (temp == null || temp.isNaN()) return@observe

            tvTemperatura.text = "Temperatura: $temp°C"

            val novaEntrada = Entry(index1.toFloat(), temp.toFloat())
            index1++
            tempDataSet.addEntry(novaEntrada)

            android.util.Log.d("GRAFICO", "Entradas: ${tempDataSet.entryCount}, index: $index1")

            // Primeira entrada: cria o LineData e atribui ao gráfico
            if (chart.data == null) {
                chart.data = LineData(tempDataSet)
            }

            if (tempDataSet.entryCount < 2) return@observe

            runOnUiThread {
                tempDataSet.notifyDataSetChanged()
                chart.data.notifyDataChanged()
                chart.setVisibleXRangeMaximum(20f)
                chart.moveViewToX(tempDataSet.entryCount.toFloat())
                chart.invalidate()
            }
        }
        viewModel.visualizer_umid.observe(this) { umid ->
            tvUmidade.text = "Umidade: $umid%"

            /* val novaEntrada = Entry (index2.toFloat() , umid.toFloat())
            umidadeGraf.add(novaEntrada)

            index2++
            humDataSet.notifyDataSetChanged()
            chart.data.notifyDataChanged()
            chart.invalidate()
            */
        }
        */
    }
}