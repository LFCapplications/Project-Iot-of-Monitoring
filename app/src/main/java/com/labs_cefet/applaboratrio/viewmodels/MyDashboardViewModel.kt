// C:/Users/Carvalho Gay/AndroidStudioProjects/AppLaboratrio/app/src/main/java/com/labs_cefet/applaboratrio/viewmodels/MyDashboardViewModel.kt

package com.labs_cefet.applaboratorio.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.json.JSONObject

class MyDashboardViewModel : ViewModel() {

    private val _visualizer_temp = MutableLiveData<Double>()
    val visualizer_temp: LiveData<Double> get() = _visualizer_temp

    private val _visualizer_umid = MutableLiveData<Double>()
    val visualizer_umid: LiveData<Double> get() = _visualizer_umid

    fun parseMessage(message: String) {
        Log.d("EventHubDebug", "Mensagem recebida no ViewModel: $message")
        try {
            val json = JSONObject(message)
            // Certifique-se que os nomes das chaves ("temperatura", "umidade") 
            // coincidem com o que o sensor envia
            if (json.has("temperature")) {
                val t = json.getDouble("temperature")
                Log.d("EventHubDebug", "Postando temperatura: $t")
                _visualizer_temp.postValue(json.getDouble("temperature"))
            }
            if (json.has("humidity")) {
                val h = json.getDouble("humidity")
                Log.d("EventHubDebug", "Postando umidade: $h")
                _visualizer_umid.postValue(json.getDouble("humidity"))
            }
        } catch (e: Exception) {
            Log.e("EventHubDebug", "Erro ao processar JSON: $message", e)
        }
    }
}