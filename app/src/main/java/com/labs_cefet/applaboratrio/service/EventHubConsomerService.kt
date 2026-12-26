// C:/Users/Carvalho Gay/AndroidStudioProjects/AppLaboratrio/app/src/main/java/com/labs_cefet/applaboratrio/service/EventHubConsomerService.kt

package com.labs_cefet.applaboratorio.service

import android.util.Log
import com.azure.messaging.eventhubs.EventHubClientBuilder
import com.azure.messaging.eventhubs.models.EventPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.time.Duration

class EventHubConsomerService {

    private val conectionstring = ""
    private val eventhubname = "sensores"
    private val consumerGroup = EventHubClientBuilder.DEFAULT_CONSUMER_GROUP_NAME
    var conexao: Boolean = false
    var isOffline: Boolean = false



    suspend fun startListening(onMessageReceived: (String) -> Unit, onConnected: () -> Unit, onError: (String) -> Unit) = withContext(Dispatchers.IO) {

        if (conectionstring.isEmpty())
        {
            Log.e("EventHubDebug", "Conexão n foi possível, entrando modo offline")
            onError("ConnectionString ausente, entrando em modo offline...")
            isOffline = true
            return@withContext
        }

        val consumer = EventHubClientBuilder()
            .connectionString(conectionstring, eventhubname)
            .consumerGroup(consumerGroup)
            .buildConsumerClient()

        try {
            // Se conseguir listar as partições, a conexão com a nuvem está OK!
            val partitionIds = consumer.partitionIds.toList()
            Log.d("EventHubDebug", "CONECTADO COM SUCESSO! Partições encontradas: $partitionIds")
            conexao = true
            onConnected()

            while (isActive) {
                // Monitora todas as partições para garantir que os dados sejam capturados
                for (partitionId in partitionIds) {
                    val events = consumer.receiveFromPartition(
                        partitionId,
                        10,
                        EventPosition.latest(),
                        Duration.ofSeconds(1)
                    )

                    for (event in events) {
                        val mensagem = event.data.bodyAsString
                        Log.d("EventHubDebug", "Mensagem recebida da partição $partitionId: $mensagem")
                        onMessageReceived(mensagem)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("EventHubDebug", "ERRO na conexão ou recepção: ${e.message}", e)
        } finally {
            consumer.close()
            Log.d("EventHubDebug", "Conexão encerrada.")
        }
    }
}
