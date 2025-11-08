package com.example.domaassistencia // Certifique-se que este é o nome do seu pacote

import AudioHelper
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    // Código para identificar nosso pedido de permissão
    private val SENSOR_PERMISSION_REQUEST_CODE = 101

    private lateinit var audioManager: AudioManager
    private lateinit var audioHelper: AudioHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializa o AudioManager e nosso AudioHelper
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioHelper = AudioHelper(this)

        // NOVO: Chama a função para verificar a permissão
        verificarPermissaoDeSensor()
    }

    // NOVO: Função que verifica se já temos a permissão
    private fun verificarPermissaoDeSensor() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED) {
            // Se não temos a permissão, pedimos ao usuário
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BODY_SENSORS), SENSOR_PERMISSION_REQUEST_CODE)
        } else {
            // Se já temos a permissão, executamos a lógica de áudio
            configurarLogicaDeAudio()
        }
    }

    // NOVO: Função que é chamada DEPOIS que o usuário responde ao pedido de permissão
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            SENSOR_PERMISSION_REQUEST_CODE -> {
                if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    // Permissão concedida pelo usuário! Executamos a lógica de áudio.
                    configurarLogicaDeAudio()
                } else {
                    // Permissão negada. Informamos o usuário.
                    Toast.makeText(this, "Permissão de sensores necessária para o app funcionar.", Toast.LENGTH_LONG).show()
                    findViewById<TextView>(R.id.status_text).text = "Permissão negada.\nO app não pode funcionar."
                }
                return
            }
        }
    }

    private fun configurarLogicaDeAudio() {
        // Atualiza o texto na tela
        findViewById<TextView>(R.id.status_text).text = "DOMA Assistência\n\nSistema de áudio ativo!"

        // Verifica os dispositivos e mostra os Toasts
        verificarDispositivos()

        // Registra o callback para detectar mudanças (conectar/desconectar fone)
        audioManager.registerAudioDeviceCallback(object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesAdded(addedDevices)
                if (audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(applicationContext, "Fone Bluetooth conectado!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesRemoved(removedDevices)
                if (!audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(applicationContext, "Fone Bluetooth desconectado.", Toast.LENGTH_SHORT).show()
                }
            }
        }, null)
    }

    // Função para verificar os dispositivos
    private fun verificarDispositivos() {
        // NOVO: Toast de teste para garantir que a função está sendo chamada
        Toast.makeText(this, "Verificando áudio...", Toast.LENGTH_SHORT).show()

        val hasSpeaker = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
        val hasBluetooth = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

        // Verificação do alto-falante com feedback para ambos os casos
        if (hasSpeaker) {
            Toast.makeText(this, "Alto-falante disponível!", Toast.LENGTH_SHORT).show()
        } else {
            // NOVO: Mensagem caso o alto-falante não seja detectado
            Toast.makeText(this, "Alto-falante NÃO detectado.", Toast.LENGTH_SHORT).show()
        }

        // Verificação do Bluetooth
        if (!hasBluetooth) {
            Toast.makeText(this, "Nenhum fone Bluetooth conectado.", Toast.LENGTH_LONG).show()
        }
    }

    // Função para verificar a disponibilidade de um tipo de saída de áudio (sem alterações)
    private fun audioOutputAvailable(type: Int): Boolean {
        return audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { it.type == type }
    }
}